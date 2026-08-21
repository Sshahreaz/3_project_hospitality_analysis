package com.ghorephera.app.ui.gifts

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghorephera.app.data.model.Gift
import com.ghorephera.app.ui.components.GpCheckbox
import com.ghorephera.app.ui.theme.BlockGap
import com.ghorephera.app.ui.theme.CardCorner
import com.ghorephera.app.ui.theme.CardPadding
import com.ghorephera.app.ui.theme.DmMono
import com.ghorephera.app.ui.theme.DmSans
import com.ghorephera.app.ui.theme.GpBackground
import com.ghorephera.app.ui.theme.GpBorder
import com.ghorephera.app.ui.theme.GpGold
import com.ghorephera.app.ui.theme.GpGoldTint10
import com.ghorephera.app.ui.theme.GpOverweight
import com.ghorephera.app.ui.theme.GpSurface
import com.ghorephera.app.ui.theme.GpTextPrimary
import com.ghorephera.app.ui.theme.GpTextSecondary
import com.ghorephera.app.ui.theme.InstrumentSerif
import com.ghorephera.app.ui.theme.ScreenHorizontalPadding
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftsScreen(viewModel: GiftsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var addGiftFor by remember { mutableStateOf<PersonGifts?>(null) }
    var showAddPerson by remember { mutableStateOf(false) }
    val budget = state.settings?.budgetUsd ?: 900.0
    val rate = state.settings?.usdToBdt ?: 122.0
    val spentBdt = (state.spentUsd * rate).roundToInt()

    Box(modifier = Modifier.fillMaxSize().background(GpBackground)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenHorizontalPadding)
                .padding(top = 16.dp, bottom = 120.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text("Gifts", fontFamily = InstrumentSerif, fontSize = 32.sp, color = GpTextPrimary)
                Text(
                    text = "${state.boughtCount}/${state.totalCount} packed",
                    fontFamily = DmMono,
                    fontSize = 12.sp,
                    color = GpTextSecondary
                )
            }
            Spacer(Modifier.height(BlockGap))

            BudgetCard(
                spent = state.spentUsd,
                budget = budget,
                spentBdt = spentBdt,
                rate = rate
            )
            Spacer(Modifier.height(BlockGap))

            state.people.forEach { group ->
                PersonCard(
                    group = group,
                    expanded = state.expandedPersonId == group.person.id,
                    onToggle = { viewModel.toggleExpanded(group.person.id) },
                    onToggleGift = { gift, bought -> viewModel.setBought(gift, bought) },
                    onDeleteGift = { gift ->
                        viewModel.deleteGift(gift) {
                            scope.launch {
                                val result = snackbar.showSnackbar(
                                    message = "Removed ${gift.name}",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete()
                            }
                        }
                    },
                    onAddIdea = { addGiftFor = group }
                )
                Spacer(Modifier.height(12.dp))
            }

            Text(
                text = "+ Add person",
                fontFamily = DmSans,
                fontSize = 13.sp,
                color = GpGold,
                modifier = Modifier
                    .clickable { showAddPerson = true }
                    .padding(vertical = 12.dp)
            )
        }

        SnackbarHost(hostState = snackbar, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp))
    }

    addGiftFor?.let { group ->
        AddGiftSheet(
            personName = group.person.name,
            rate = rate,
            onDismiss = { addGiftFor = null },
            onSave = { name, price, note, shop ->
                viewModel.addGift(group.person.id, name, price, note, shop)
                addGiftFor = null
            }
        )
    }

    if (showAddPerson) {
        AddPersonSheet(
            onDismiss = { showAddPerson = false },
            onSave = { name, relationship ->
                viewModel.addPerson(name, relationship)
                showAddPerson = false
            }
        )
    }
}

@Composable
private fun BudgetCard(spent: Double, budget: Double, spentBdt: Int, rate: Double) {
    val progress = (spent / budget).toFloat().coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardCorner))
            .background(GpSurface)
            .border(1.dp, GpBorder, RoundedCornerShape(CardCorner))
            .padding(CardPadding)
    ) {
        Text("Budget used", fontFamily = DmSans, fontSize = 12.sp, color = GpTextSecondary)
        Text(
            text = "$${spent.roundToInt()} / $${budget.roundToInt()}",
            fontFamily = InstrumentSerif,
            fontSize = 28.sp,
            color = GpTextPrimary,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(GpBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(GpGold)
            )
        }
        Text(
            text = "≈ ৳$spentBdt · 1 USD = ${rate.roundToInt()} BDT",
            fontFamily = DmMono,
            fontSize = 11.sp,
            color = GpTextSecondary,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
private fun PersonCard(
    group: PersonGifts,
    expanded: Boolean,
    onToggle: () -> Unit,
    onToggleGift: (Gift, Boolean) -> Unit,
    onDeleteGift: (Gift) -> Unit,
    onAddIdea: () -> Unit
) {
    val person = group.person
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardCorner))
            .background(GpSurface)
            .border(1.dp, GpBorder, RoundedCornerShape(CardCorner))
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(CardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(GpGoldTint10),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = person.name.first().uppercase(),
                    fontFamily = InstrumentSerif,
                    fontSize = 17.sp,
                    color = GpGold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = person.name,
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.5.sp,
                    color = GpTextPrimary
                )
                Text(
                    text = "${person.relationship} · ${group.bought} of ${group.total} bought",
                    fontFamily = DmSans,
                    fontSize = 12.sp,
                    color = GpTextSecondary
                )
            }
            Text(if (expanded) "▾" else "▸", color = GpTextSecondary)
        }

        if (expanded) {
            HorizontalDivider(color = GpBorder)
            group.gifts.forEachIndexed { index, gift ->
                GiftRow(
                    gift = gift,
                    onToggle = { onToggleGift(gift, it) },
                    onDelete = { onDeleteGift(gift) }
                )
                if (index != group.gifts.lastIndex) {
                    HorizontalDivider(color = GpBorder, modifier = Modifier.padding(start = 54.dp))
                }
            }
            Text(
                text = "+ Add idea for ${person.name}",
                fontFamily = DmSans,
                fontSize = 12.5.sp,
                color = GpGold,
                modifier = Modifier
                    .clickable(onClick = onAddIdea)
                    .padding(horizontal = CardPadding, vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun GiftRow(
    gift: Gift,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart || it == SwipeToDismissBoxValue.StartToEnd) {
                onDelete()
                true
            } else false
        }
    )
    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GpOverweight.copy(alpha = 0.25f))
                    .padding(horizontal = CardPadding),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text("Delete", color = GpOverweight, fontFamily = DmSans, fontSize = 13.sp)
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GpSurface)
                .padding(horizontal = CardPadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GpCheckbox(checked = gift.bought, onCheckedChange = onToggle, checkedColor = GpGold)
            Spacer(Modifier.width(12.dp))
            Text(
                text = gift.name,
                fontFamily = DmSans,
                fontSize = 14.sp,
                color = GpTextPrimary.copy(alpha = if (gift.bought) 0.4f else 1f),
                textDecoration = if (gift.bought) TextDecoration.LineThrough else null,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$${gift.priceUsd.roundToInt()}",
                fontFamily = DmMono,
                fontSize = 12.sp,
                color = GpTextSecondary.copy(alpha = if (gift.bought) 0.4f else 1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGiftSheet(
    personName: String,
    rate: Double,
    onDismiss: () -> Unit,
    onSave: (name: String, priceUsd: Double, note: String?, shop: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var inBdt by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var shop by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GpSurface
    ) {
        Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)) {
            Text("Add idea for $personName", fontFamily = InstrumentSerif, fontSize = 24.sp, color = GpTextPrimary)
            Spacer(Modifier.height(16.dp))
            SheetField("Name", name) { name = it }
            SheetField(
                label = if (inBdt) "Price (BDT)" else "Price (USD)",
                value = price,
                keyboardType = KeyboardType.Decimal
            ) { price = it }
            Text(
                text = if (inBdt) "Enter in USD instead" else "Enter in BDT instead",
                color = GpGold,
                fontFamily = DmSans,
                fontSize = 12.sp,
                modifier = Modifier.clickable { inBdt = !inBdt }.padding(bottom = 10.dp)
            )
            SheetField("Note (optional)", note) { note = it }
            SheetField("Shop (optional)", shop) { shop = it }
            TextButton(
                onClick = {
                    val raw = price.toDoubleOrNull() ?: return@TextButton
                    val usd = if (inBdt) raw / rate else raw
                    if (name.isBlank()) return@TextButton
                    onSave(name.trim(), usd, note.ifBlank { null }, shop.ifBlank { null })
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GpGold, RoundedCornerShape(12.dp))
            ) {
                Text("Save", color = GpBackground, fontFamily = DmSans, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPersonSheet(
    onDismiss: () -> Unit,
    onSave: (name: String, relationship: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = GpSurface) {
        Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)) {
            Text("Add person", fontFamily = InstrumentSerif, fontSize = 24.sp, color = GpTextPrimary)
            Spacer(Modifier.height(16.dp))
            SheetField("Name", name) { name = it }
            SheetField("Relationship", relationship) { relationship = it }
            TextButton(
                onClick = {
                    if (name.isBlank()) return@TextButton
                    onSave(name.trim(), relationship.ifBlank { "Family" })
                },
                modifier = Modifier.fillMaxWidth().background(GpGold, RoundedCornerShape(12.dp))
            ) {
                Text("Save", color = GpBackground, fontFamily = DmSans, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SheetField(
    label: String,
    value: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit
) {
    Text(label, fontFamily = DmSans, fontSize = 12.sp, color = GpTextSecondary)
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = GpTextPrimary,
            unfocusedTextColor = GpTextPrimary,
            focusedContainerColor = GpBackground,
            unfocusedContainerColor = GpBackground,
            focusedBorderColor = GpGold,
            unfocusedBorderColor = GpBorder,
            cursorColor = GpGold
        ),
        shape = RoundedCornerShape(CardCorner)
    )
}
