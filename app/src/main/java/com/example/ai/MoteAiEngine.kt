package com.example.ai

import com.example.data.ActionKind
import com.example.data.AiWorkspaceAnalysis
import com.example.data.DuplicatePair
import com.example.data.ExtractedTask
import com.example.data.MoteNote
import com.example.data.NextActionSuggestion
import com.example.data.NoteCluster
import com.example.data.NoteLink
import com.example.data.NoteType
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

object MoteAiEngine {

    private val stopwords = setOf(
        "the", "a", "an", "to", "with", "before", "after", "for", "of", "in", "on", "at",
        "is", "are", "was", "were", "be", "been", "and", "or", "but", "if", "we", "you",
        "can", "will", "this", "that", "these", "those", "by", "from", "as", "it", "its",
        "into", "about", "over", "every", "all", "note", "notes", "per", "via"
    )

    private val actionVerbs = listOf(
        "lock", "sign", "send", "email", "call", "review", "deploy", "run", "rotate",
        "fix", "update", "schedule", "pay", "create", "check", "follow up", "prepare",
        "verify", "submit", "merge", "add", "remove", "test", "configure", "share",
        "confirm", "draft", "book", "renew", "ship", "refactor", "backup"
    )

    private val buildRegex = Regex(
        "\\b(deploy|api|bug|code|build|fix|release|endpoint|webhook|server|schema|test|ui|app|docker|fly|git|script|ssh|worker|token|repo)\\b"
    )
    private val miscRegex = Regex(
        "\\b(lunch|coffee|flight|hotel|grocery|idea|book|gift|weekend|dinner|personal|travel|gym)\\b"
    )
    private val explicitLinePrefixRegex = Regex("^[-*•]\\s*\\[|^\\s*(TODO|TASK|ACTION)\\s*:", RegexOption.IGNORE_CASE)
    private val bulletStripRegex = Regex("^[-*•]\\s*(\\[\\s*[x ]?\\s*])?\\s*", RegexOption.IGNORE_CASE)
    private val todoStripRegex = Regex("^(TODO|TASK|ACTION)\\s*:\\s*", RegexOption.IGNORE_CASE)
    private val modalActionRegex = Regex("\\b(need to|must|should|remember to|make sure to|don't forget to)\\b", RegexOption.IGNORE_CASE)
    private val deadlineRegex = Regex(
        "\\b((?:before|by)\\s+(?:Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday|EOD|today|tomorrow|Q[1-4])(?:\\s+\\d{1,2}(?::\\d{2})?\\s*(?:AM|PM)?)?|today|tomorrow|asap|EOD)\\b",
        RegexOption.IGNORE_CASE
    )
    private val capitalizedEntityRegex = Regex("\\b[A-Z][a-z]{2,}(?:\\s+[A-Z][a-z]{2,})?\\b")
    private val personNameRegex = Regex("^[A-Z][a-z]+\\s+[A-Z][a-z]+$")
    private val emailHintRegex = Regex("\\b(email|send|reply|elena|sign|addendum|follow up|rate|confirm)\\b")
    private val calendarHintRegex = Regex("\\b(friday|monday|tuesday|wednesday|thursday|pm|am|schedule|meeting|q1|q2|rotate|before)\\b")

    fun normalizeTokens(text: String): List<String> {
        return text.lowercase()
            .replace(Regex("[^\\w$@#.-]+"), " ")
            .split(Regex("\\s+"))
            .map { it.trimStart { c -> !c.isLetterOrDigit() && c != '$' }.trimEnd { c -> !c.isLetterOrDigit() } }
            .filter { it.length > 1 && it !in stopwords }
    }

    private fun trigrams(text: String): Map<String, Int> {
        val clean = text.lowercase().replace(Regex("\\s+"), " ").trim()
        if (clean.length < 3) return emptyMap()
        val counts = HashMap<String, Int>()
        for (i in 0..clean.length - 3) {
            val gram = clean.substring(i, i + 3)
            counts[gram] = (counts[gram] ?: 0) + 1
        }
        return counts
    }

    private fun cosineTrigramSim(a: String, b: String): Double {
        val ma = trigrams(a)
        val mb = trigrams(b)
        if (ma.isEmpty() || mb.isEmpty()) return 0.0
        var dot = 0.0
        var magA = 0.0
        var magB = 0.0
        for ((k, va) in ma) {
            magA += va * va
            val vb = mb[k]
            if (vb != null) dot += va * vb
        }
        for (vb in mb.values) magB += vb * vb
        val denom = sqrt(magA) * sqrt(magB)
        return if (denom > 0.0) dot / denom else 0.0
    }

    private fun tokenJaccardSim(tokA: List<String>, tokB: List<String>): Double {
        val sa = tokA.toSet()
        val sb = tokB.toSet()
        if (sa.isEmpty() || sb.isEmpty()) return 0.0
        var inter = 0.0
        for (t in sa) {
            if (t in sb) {
                inter += 1.0
            } else {
                val prefixMatch = sb.any { u ->
                    t.length >= 4 && u.length >= 4 && (t.startsWith(u) || u.startsWith(t))
                }
                if (prefixMatch) inter += 0.75
            }
        }
        val union = sa.size + sb.size - inter
        return if (union > 0.0) inter / union else 0.0
    }

    fun classifyFolder(note: MoteNote): String {
        if (note.type == NoteType.KEY) return "Key Notes"
        if (note.type == NoteType.TERMINAL) return "Terminal Notes"
        val txt = "${note.title} ${note.body}".lowercase()
        val buildScore = buildRegex.findAll(txt).count()
        val miscScore = miscRegex.findAll(txt).count()
        return when {
            buildScore > miscScore && buildScore >= 1 -> "Build"
            miscScore > buildScore && miscScore >= 1 -> "Misc"
            else -> "General"
        }
    }

    private fun extractEntities(note: MoteNote): List<String> {
        val text = "${note.title} ${note.body}"
        val entities = linkedSetOf<String>()
        capitalizedEntityRegex.findAll(text).forEach { m ->
            val value = m.value
            if (value.lowercase() !in stopwords && value.lowercase() !in actionVerbs) {
                entities.add(value)
            }
        }
        return entities.take(5)
    }

    private fun extractTasksFromNote(
        note: MoteNote,
        completedTaskKeys: Map<String, Boolean>
    ): List<ExtractedTask> {
        val lines = note.body.split(Regex("[\\n;.]+")).map { it.trim() }.filter { it.isNotEmpty() }
        val tasks = mutableListOf<ExtractedTask>()
        for (line in lines) {
            val clean = line.replace(bulletStripRegex, "").replace(todoStripRegex, "").trim()
            if (clean.length < 5) continue
            val lower = clean.lowercase()
            val isExplicit = explicitLinePrefixRegex.containsMatchIn(line)
            val startsWithVerb = actionVerbs.any { v -> lower == v || lower.startsWith("$v ") }
            val containsModalAction = modalActionRegex.containsMatchIn(lower)
            if (isExplicit || startsWithVerb || containsModalAction) {
                val deadline = deadlineRegex.find(clean)?.value
                val taskKey = "${note.id}::${clean.lowercase().take(48)}"
                tasks.add(
                    ExtractedTask(
                        key = taskKey,
                        noteId = note.id,
                        noteTitle = note.title.ifBlank { "Untitled Note" },
                        text = clean.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                        deadline = deadline,
                        done = completedTaskKeys[taskKey] == true
                    )
                )
            }
        }
        return tasks
    }

    private fun generateNextActions(note: MoteNote, tasks: List<ExtractedTask>): List<NextActionSuggestion> {
        val text = "${note.title} ${note.body}".lowercase()
        val actions = mutableListOf<NextActionSuggestion>()
        if (note.type == NoteType.KEY) {
            actions.add(
                NextActionSuggestion(
                    id = "${note.id}_copy_key",
                    kind = ActionKind.COPY_KEY,
                    label = "Copy key securely",
                    noteId = note.id
                )
            )
        }
        if (note.type == NoteType.TERMINAL) {
            actions.add(
                NextActionSuggestion(
                    id = "${note.id}_copy_cmd",
                    kind = ActionKind.COPY_COMMAND,
                    label = "Copy command",
                    noteId = note.id
                )
            )
        }
        if (emailHintRegex.containsMatchIn(text)) {
            val entities = extractEntities(note)
            val recipient = entities.firstOrNull { personNameRegex.matches(it) } ?: "Team"
            val firstName = recipient.substringBefore(' ')
            val bullets = if (tasks.isNotEmpty()) {
                tasks.joinToString("\n") { "• ${it.text}" }
            } else {
                "• ${note.body}"
            }
            actions.add(
                NextActionSuggestion(
                    id = "${note.id}_email",
                    kind = ActionKind.DRAFT_EMAIL,
                    label = "Draft email to $recipient",
                    noteId = note.id,
                    modalTitle = "Email Draft: ${note.title}",
                    modalSubtitle = "Sample action draft generated locally from your sticky note context (connect Firebase for Gemini cloud synthesis).",
                    draftBody = "Hi $firstName,\n\nFollowing up on \"${note.title}\" — we're ready to proceed.\n\nNext steps from my notes:\n$bullets\n\nBest,\nMote Workspace"
                )
            )
        }
        if (calendarHintRegex.containsMatchIn(text)) {
            val checklist = if (tasks.isNotEmpty()) {
                tasks.joinToString("\n") { "[ ] ${it.text}" }
            } else {
                "[ ] Review note"
            }
            actions.add(
                NextActionSuggestion(
                    id = "${note.id}_calendar",
                    kind = ActionKind.CALENDAR_BLOCK,
                    label = "Schedule reminder block",
                    noteId = note.id,
                    modalTitle = "Calendar Block: ${note.title}",
                    modalSubtitle = "Suggested 20-minute focus block with source note attached.",
                    draftBody = "Event: ${note.title}\nWhen: Before upcoming deadline mentioned in note\nNotes:\n${note.body}\n\nChecklist:\n$checklist"
                )
            )
        }
        return actions
    }

    fun analyze(
        notes: List<MoteNote>,
        completedTaskKeys: Map<String, Boolean>
    ): AiWorkspaceAnalysis {
        val folders = mutableMapOf<String, String>()
        val tokenMap = mutableMapOf<String, List<String>>()
        val tasks = mutableListOf<ExtractedTask>()
        val nextActions = mutableMapOf<String, List<NextActionSuggestion>>()
        val links = mutableMapOf<String, MutableList<NoteLink>>()
        val adj = mutableMapOf<String, MutableSet<String>>()

        for (note in notes) {
            folders[note.id] = classifyFolder(note)
            tokenMap[note.id] = normalizeTokens("${note.title} ${note.body} ${note.command}")
            val noteTasks = extractTasksFromNote(note, completedTaskKeys)
            tasks.addAll(noteTasks)
            nextActions[note.id] = generateNextActions(note, noteTasks)
            links[note.id] = mutableListOf()
            adj[note.id] = linkedSetOf()
        }

        val duplicates = mutableListOf<DuplicatePair>()

        for (i in notes.indices) {
            for (j in i + 1 until notes.size) {
                val a = notes[i]
                val b = notes[j]
                val textA = "${a.title} ${a.body} ${a.command}"
                val textB = "${b.title} ${b.body} ${b.command}"

                val jac = tokenJaccardSim(tokenMap[a.id].orEmpty(), tokenMap[b.id].orEmpty())
                val tri = cosineTrigramSim(textA, textB)
                val score = min(99, ((0.62 * jac + 0.38 * tri) * 100.0).roundToInt())

                val tokBSet = tokenMap[b.id].orEmpty().toSet()
                val uniqueShared = tokenMap[a.id].orEmpty().filter { it in tokBSet }.distinct()
                val isDup = score >= 45 && a.type == b.type

                if (uniqueShared.size >= 2 || score >= 30) {
                    adj[a.id]?.add(b.id)
                    adj[b.id]?.add(a.id)
                    links[a.id]?.add(NoteLink(b.id, uniqueShared.take(4), score, isDup))
                    links[b.id]?.add(NoteLink(a.id, uniqueShared.take(4), score, isDup))
                }

                if (isDup) {
                    val primary = if (a.updatedAt >= b.updatedAt) a else b
                    val secondary = if (a.updatedAt >= b.updatedAt) b else a
                    duplicates.add(
                        DuplicatePair(
                            id = "${a.id}_${b.id}",
                            primaryId = primary.id,
                            duplicateId = secondary.id,
                            score = score,
                            sharedTerms = uniqueShared.take(4)
                        )
                    )
                }
            }
        }

        val visited = hashSetOf<String>()
        val clusters = mutableListOf<NoteCluster>()
        for (note in notes) {
            if (!visited.add(note.id)) continue
            val queue = ArrayDeque<String>()
            val compIds = mutableListOf<String>()
            queue.add(note.id)
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                compIds.add(curr)
                for (nbr in adj[curr].orEmpty()) {
                    if (visited.add(nbr)) queue.add(nbr)
                }
            }
            val compNotes = compIds.mapNotNull { id -> notes.find { it.id == id } }
            val termFreq = mutableMapOf<String, Int>()
            compNotes.forEach { n ->
                tokenMap[n.id].orEmpty().distinct().forEach { term ->
                    termFreq[term] = (termFreq[term] ?: 0) + 1
                }
            }
            val topTerms = termFreq.entries
                .sortedByDescending { it.value }
                .take(2)
                .map { (w, _) -> w.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } }

            val clusterName = if (compNotes.size > 1) {
                "${topTerms.joinToString(" · ")} Cluster"
            } else {
                "${folders[compNotes.first().id] ?: "General"} Standalone"
            }

            clusters.add(
                NoteCluster(
                    id = "cluster_${compIds.joinToString("_")}",
                    name = clusterName,
                    noteIds = compIds,
                    sharedTerms = topTerms
                )
            )
        }

        return AiWorkspaceAnalysis(
            folders = folders,
            clusters = clusters,
            duplicates = duplicates,
            tasks = tasks,
            links = links,
            nextActions = nextActions
        )
    }

    fun mergeNotes(primary: MoteNote, secondary: MoteNote): MoteNote {
        val mergedBody = if (secondary.body.isNotBlank() && !primary.body.contains(secondary.body, ignoreCase = true)) {
            val primaryWords = normalizeTokens(primary.body).toSet()
            val extraSentences = secondary.body
                .split(Regex("[\\n.]+"))
                .map { it.trim() }
                .filter { s -> s.isNotBlank() && normalizeTokens(s).any { it !in primaryWords } }
            if (extraSentences.isNotEmpty()) {
                "${primary.body.trim()} ${extraSentences.joinToString(". ")}."
            } else {
                primary.body
            }
        } else {
            primary.body
        }
        return primary.copy(body = mergedBody, updatedAt = System.currentTimeMillis())
    }
}
