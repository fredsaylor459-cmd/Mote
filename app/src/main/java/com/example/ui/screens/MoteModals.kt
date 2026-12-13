package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.NotePaperColor
import com.example.data.NoteType
import com.example.data.PlanTier
import com.example.ui.ActionModalState
import com.example.ui.CheckoutSheetState
import com.example.ui.theme.LocalMoteColors
import com.example.ui.theme.MoteMonoStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteComposerDialog(
    initialType: NoteType,
    isFreeLimitReached: Boolean,
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit,
    onCreateNote: (
        type: NoteType,
        title: String,
        body: String,
        secret: String,
        shell: String,
        command: String,
        color: NotePaperColor,
        pinned: Boolean
    ) -> Unit
) {
    val moteColors = LocalMoteColors.current
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var secret by remember { mutableStateOf("") }
    var shell by remember { mutableStateOf("Bash") }
    var shellMenuExpanded by remember { mutableStateOf(false) }
    var command by remember { mutableStateOf("") }
    var selectedColor by remember(initialType) {
        mutableStateOf(if (initialType == NoteType.KEY) NotePaperColor.CREAM else NotePaperColor.SAGE)
    }
    var pinned by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Create Mote Note", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close composer")
                    }
                }

                if (isFreeLimitReached) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = moteColors.noteRose,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = moteColors.duplicateBadge)
                                Text(
                                    text = "Starter 5-note free limit reached",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = moteColors.duplicateBadge
                                )
                            }
                            Text(
                                text = "Upgrade to Business ($10/mo) for unlimited sticky notes and folders — or delete/merge an existing note.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = moteColors.noteInk
                            )
                            Button(
                                onClick = onUpgradeClick,
                                shape = CircleShape
                            ) {
                                Text("Upgrade to Business — $10/mo")
                            }
                        }
                    }
                }

                // Type Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NoteType.entries.forEach { type ->
                        val active = selectedType == type
                        val icon = when (type) {
                            NoteType.STANDARD -> Icons.Default.StickyNote2
                            NoteType.KEY -> Icons.Default.Key
                            NoteType.TERMINAL -> Icons.Default.Terminal
                        }
                        Surface(
                            onClick = { selectedType = type },
                            modifier = Modifier.weight(1f).testTag("composer_type_${type.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) moteColors.noteSage else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = null,
                                    tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = type.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) moteColors.noteInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("e.g. Northstar Freight Follow-up") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("composer_title_input")
                )

                if (selectedType == NoteType.KEY) {
                    OutlinedTextField(
                        value = secret,
                        onValueChange = { secret = it },
                        label = { Text("API Key / Secret Value (masked by default)") },
                        placeholder = { Text("e.g. sk_live_9834_x7k2") },
                        singleLine = true,
                        textStyle = MoteMonoStyle,
                        modifier = Modifier.fillMaxWidth().testTag("composer_secret_input")
                    )
                }

                if (selectedType == NoteType.TERMINAL) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(
                            expanded = shellMenuExpanded,
                            onExpandedChange = { shellMenuExpanded = !shellMenuExpanded },
                            modifier = Modifier.weight(0.38f)
                        ) {
                            OutlinedTextField(
                                value = shell,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Shell") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = shellMenuExpanded) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = shellMenuExpanded,
                                onDismissRequest = { shellMenuExpanded = false }
                            ) {
                                listOf("Bash", "Zsh", "Docker", "SQL").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            shell = option
                                            shellMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = command,
                            onValueChange = { command = it },
                            label = { Text("Command Snippet") },
                            placeholder = { Text("fly deploy --remote-only") },
                            singleLine = true,
                            textStyle = MoteMonoStyle,
                            modifier = Modifier.weight(0.62f).testTag("composer_command_input")
                        )
                    }
                }

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Note Content (AI auto-groups & extracts tasks)") },
                    placeholder = { Text("Email Elena Vance before Friday 4 PM...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("composer_body_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Paper:", style = MaterialTheme.typography.labelSmall)
                        NotePaperColor.entries.forEach { paperColor ->
                            val swatch = when (paperColor) {
                                NotePaperColor.SAGE -> moteColors.noteSage
                                NotePaperColor.CREAM -> moteColors.noteCream
                                NotePaperColor.ROSE -> moteColors.noteRose
                            }
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (selectedColor == paperColor) 2.dp else 1.dp,
                                        color = if (selectedColor == paperColor) moteColors.noteInk else MaterialTheme.colorScheme.outlineVariant,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = paperColor }
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { pinned = !pinned }
                    ) {
                        Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                        Text("Float now", style = MaterialTheme.typography.labelSmall)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.size(8.dp))
                    Button(
                        onClick = {
                            onCreateNote(selectedType, title, body, secret, shell, command, selectedColor, pinned)
                        },
                        enabled = !isFreeLimitReached && title.isNotBlank(),
                        shape = CircleShape,
                        modifier = Modifier.testTag("composer_submit_button")
                    ) {
                        Text("Create & Run AI")
                    }
                }
            }
        }
    }
}

@Composable
fun CheckoutUpgradeDialog(
    state: CheckoutSheetState,
    onDismiss: () -> Unit,
    onSelectPlan: (PlanTier) -> Unit,
    onSelectCycle: (Boolean) -> Unit,
    onAdjustSeats: (Int) -> Unit,
    onApplyPromo: (String) -> Unit,
    onCompleteCheckout: (email: String, totalFormatted: String) -> Unit,
    onLaunchOverlay: () -> Unit
) {
    val moteColors = LocalMoteColors.current
    var promoInput by remember(state.promoCode) { mutableStateOf(state.promoCode) }
    var email by remember { mutableStateOf("") }
    var cardholder by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var zip by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val isTeam = state.selectedPlan == PlanTier.TEAM
    val unitMonthly = if (isTeam) 15.0 else 10.0
    val units = if (isTeam) state.teamSeats else 1
    val cycleMonths = if (state.isAnnual) 12 else 1
    val cycleMult = if (state.isAnnual) 0.8 else 1.0
    val rawSubtotal = unitMonthly * units * cycleMonths * cycleMult
    val discountAmt = rawSubtotal * (state.discountPct / 100.0)
    val total = (rawSubtotal - discountAmt).coerceAtLeast(0.0)
    val totalFormatted = String.format(Locale.US, "$%.2f", total)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(moteColors.noteSage)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Upgrade Mote", style = MaterialTheme.typography.titleLarge, color = moteColors.noteInk)
                        Text(
                            text = "Unlimited notes, folders & actions",
                            style = MaterialTheme.typography.bodyMedium,
                            color = moteColors.noteInk.copy(alpha = 0.75f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close upgrade dialog", tint = moteColors.noteInk)
                    }
                }

                if (state.isSuccess) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Welcome to Mote ${state.selectedPlan.displayName}!",
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Unlimited floating sticky notes and folders are now active for ${state.receiptEmail}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = "Receipt #${state.receiptId} · Paid ${state.receiptTotal}",
                                style = MoteMonoStyle,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        Button(
                            onClick = {
                                onDismiss()
                                onLaunchOverlay()
                            },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Launch Unlimited Overlay")
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Plan & Billing Cycle
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSelectPlan(PlanTier.BUSINESS) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (!isTeam) moteColors.noteSage else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text("Business ($10)", color = if (!isTeam) moteColors.noteInk else MaterialTheme.colorScheme.onSurface)
                            }
                            OutlinedButton(
                                onClick = { onSelectPlan(PlanTier.TEAM) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isTeam) moteColors.noteSage else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text("Team ($15/seat)", color = if (isTeam) moteColors.noteInk else MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onSelectCycle(false) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (!state.isAnnual) moteColors.noteSage else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text("Monthly", color = if (!state.isAnnual) moteColors.noteInk else MaterialTheme.colorScheme.onSurface)
                            }
                            OutlinedButton(
                                onClick = { onSelectCycle(true) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (state.isAnnual) moteColors.noteSage else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text("Annual (-20%)", color = if (state.isAnnual) moteColors.noteInk else MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        if (isTeam) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Team Seats", style = MaterialTheme.typography.labelLarge)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(onClick = { onAdjustSeats(-1) }, shape = CircleShape) { Text("-") }
                                    Text("${state.teamSeats}", style = MoteMonoStyle)
                                    OutlinedButton(onClick = { onAdjustSeats(1) }, shape = CircleShape) { Text("+") }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = promoInput,
                                onValueChange = { promoInput = it.uppercase() },
                                label = { Text("Promo code (try MOTE20)") },
                                singleLine = true,
                                textStyle = MoteMonoStyle,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { onApplyPromo(promoInput) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Apply")
                            }
                        }
                        if (state.promoFeedback.isNotEmpty()) {
                            Text(
                                text = state.promoFeedback,
                                style = MoteMonoStyle,
                                color = if (state.discountPct > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                        }

                        // Summary box
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Subtotal", style = MaterialTheme.typography.bodyMedium)
                                    Text(String.format(Locale.US, "$%.2f", rawSubtotal), style = MoteMonoStyle)
                                }
                                if (discountAmt > 0) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Discount", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                        Text(String.format(Locale.US, "-$%.2f", discountAmt), style = MoteMonoStyle, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total due today", style = MaterialTheme.typography.titleMedium)
                                    Text(totalFormatted, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Work Email") },
                            placeholder = { Text("elena@northstarfreight.com") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_email_input")
                        )
                        OutlinedTextField(
                            value = cardholder,
                            onValueChange = { cardholder = it },
                            label = { Text("Cardholder Name") },
                            placeholder = { Text("Elena Vance") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.take(16)
                                cardNumber = digits.chunked(4).joinToString(" ")
                            },
                            label = { Text("Card Number") },
                            placeholder = { Text("4242 4242 4242 4242") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            textStyle = MoteMonoStyle,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_card_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = expiry,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(4)
                                    expiry = if (digits.length >= 3) "${digits.take(2)}/${digits.drop(2)}" else digits
                                },
                                label = { Text("MM/YY") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                textStyle = MoteMonoStyle,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = cvc,
                                onValueChange = { cvc = it.filter { ch -> ch.isDigit() }.take(4) },
                                label = { Text("CVC") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                textStyle = MoteMonoStyle,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = zip,
                                onValueChange = { zip = it.take(10) },
                                label = { Text("ZIP") },
                                singleLine = true,
                                textStyle = MoteMonoStyle,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (errorMsg != null) {
                            Text(
                                text = errorMsg.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                val cardDigits = cardNumber.filter { it.isDigit() }
                                when {
                                    email.isBlank() || !email.contains("@") -> errorMsg = "Please enter a valid work email."
                                    cardDigits.length < 13 -> errorMsg = "Please enter a valid card number (at least 13 digits)."
                                    !Regex("^\\d{2}/\\d{2}$").matches(expiry) -> errorMsg = "Please enter expiry as MM/YY."
                                    cvc.length < 3 -> errorMsg = "Please enter a valid 3 or 4 digit CVC."
                                    else -> {
                                        errorMsg = null
                                        onCompleteCheckout(email.trim(), totalFormatted)
                                    }
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_submit_button")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Pay $totalFormatted & Activate ${state.selectedPlan.displayName}")
                        }

                        Text(
                            text = "Simulated instant checkout · Cancel anytime",
                            style = MoteMonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActionDraftDialog(
    state: ActionModalState,
    onDraftChange: (String) -> Unit,
    onCopyAndClose: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val moteColors = LocalMoteColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(moteColors.noteSage)
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(state.title, style = MaterialTheme.typography.titleMedium, color = moteColors.noteInk)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close draft modal", tint = moteColors.noteInk)
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = state.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = state.draft,
                        onValueChange = onDraftChange,
                        minLines = 6,
                        maxLines = 9,
                        modifier = Modifier.fillMaxWidth().testTag("action_draft_editor")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Close") }
                        Spacer(Modifier.size(8.dp))
                        Button(
                            onClick = { onCopyAndClose(state.draft) },
                            shape = CircleShape,
                            modifier = Modifier.testTag("copy_action_draft_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Copy & Mark Done")
                        }
                    }
                }
            }
        }
    }
}
