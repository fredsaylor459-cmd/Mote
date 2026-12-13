package com.example

import com.example.ai.MoteAiEngine
import com.example.data.MoteSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun aiEngine_detectsDuplicateAndExtractsTasks() {
        val notes = MoteSeedData.createDefaultNotes()
        val analysis = MoteAiEngine.analyze(notes, emptyMap())

        assertEquals("Key Notes", analysis.folders["n3"])
        assertEquals("Terminal Notes", analysis.folders["n4"])
        assertTrue(analysis.duplicates.isNotEmpty())
        assertTrue(analysis.tasks.isNotEmpty())
        assertTrue(analysis.clusters.size < notes.size)
    }

    @Test
    fun aiEngine_mergesNotesWithoutDroppingUniqueSentences() {
        val notes = MoteSeedData.createDefaultNotes()
        val n1 = notes[0]
        val n2 = notes[1]
        val merged = MoteAiEngine.mergeNotes(n1, n2)
        assertTrue(merged.body.contains("$4,280"))
    }
}
