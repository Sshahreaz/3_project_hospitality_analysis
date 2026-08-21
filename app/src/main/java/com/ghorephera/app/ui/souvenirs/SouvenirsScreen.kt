package com.ghorephera.app.ui.souvenirs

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
import androidx.compose.foundation.rememberScrollState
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
import com.ghorephera.app.data.model.Souvenir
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
import com.ghorephera.app.ui.theme.GpTeal
import com.ghorephera.app.ui.theme.GpTextPrimary
import com.ghorephera.app.ui.theme.GpTextSecondary
import com.ghorephera.app.ui.theme.InstrumentSerif
import com.ghorephera.app.ui.theme.ScreenHorizontalPadding
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SouvenirsScreen(viewModel: SouvenirsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAdd by remember { mutableStateOf(false) }
    val allowance = state.settings?.baggageKg ?: 46.0
    val ratio = (state.totalKg / allowance).toFloat()
    val barColor = when {
        ratio > 1f -> GpOverweight
        ratio > 0.8f -> GpGold
        else -> GpTeal
    }

    Box(modifier = Modifier.fillMaxSize().background(GpBackground)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ScreenHorizontalPadding)
                .padding(top = 16.dp, bottom = 120.dp)
        ) {
            Text("Souvenirs", fontFamily = InstrumentSerif, fontSize = 32.sp, color = GpTextPrimary)
            Text(
                text = "Things to bring back from Dhaka. Weight adds up against your ${allowance.roundToInt()}kg allowance.",
                fontFamily = DmSans,
                fontSize = 14.sp,
                color = GpTextSecondary,
                modifier = Modifier.padding(top = 6.dp)
            )
            Spacer(Modifier.height(BlockGap))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(CardCorner))
                    .background(GpGoldTint10)
                    .border(1.dp, GpGold.copy(alpha = 0.28f), RoundedCornerShape(CardCorner))
                    .padding(CardPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format("%.1f", state.totalKg),
                            fontFamily = InstrumentSerif,
                            fontSize = 28.sp,
                            color = GpTextPrimary
                        )
                        Text(
                            text = " kg",
                            fontFamily = DmSans,
                            fontSize = 13.sp,
                            color = GpTextSecondary,
                            modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                        )
                    }
                    Text(
                        text = "of ${allowance.roundToInt()}kg checked",
                        fontFamily = DmSans,
                        fontSize = 13.sp,
                        color = GpTextSecondary
                    )
                }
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
                            .fillMaxWidth(ratio.coerceIn(0f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(barColor)
                    )
                }
            }

            Spacer(Modifier.height(BlockGap))

            state.items.forEachIndexed { index, item ->
                SouvenirRow(
                    item = item,
                    onToggle = { viewModel.setPacked(item, it) },
                    onDelete = {
                        viewModel.delete(item) {
                            scope.launch {
                                val result = snackbar.showSnackbar(
                                    message = "Removed ${item.name}",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete()
                            }
                        }
                    }
                )
                if (index != state.items.lastIndex) {
                    HorizontalDivider(color = GpBorder)
                }
            }

            Text(
                text = "+ Add souvenir",
                fontFamily = DmSans,
                fontSize = 13.sp,
                color = GpGold,
                modifier = Modifier
                    .clickable { showAdd = true }
                    .padding(vertical = 16.dp)
            )
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp)
        )
    }

    if (showAdd) {
        AddSouvenirSheet(
            onDismiss = { showAdd = false },
            onSave = { name, note, kg, price ->
                viewModel.add(name, note, kg, price)
                showAdd = false
            }
        )
    }
}

@Composable
private fun SouvenirRow(
    item: Souvenir,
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
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text("Delete", color = GpOverweight, fontFamily = DmSans, fontSize = 13.sp)
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GpBackground)
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GpCheckbox(
                checked = item.packed,
                onCheckedChange = onToggle,
                checkedColor = GpTeal,
                size = 20.dp,
                circular = true
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(
                    text = item.name,
                    fontFamily = DmSans,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.5.sp,
                    color = GpTextPrimary.copy(alpha = if (item.packed) 0.4f else 1f),
                    textDecoration = if (item.packed) TextDecoration.LineThrough else null
                )
                if (!item.note.isNullOrBlank()) {
                    Text(
                        text = item.note,
                        fontFamily = DmMono,
                        fontSize = 11.sp,
                        color = GpTextSecondary.copy(alpha = if (item.packed) 0.4f else 1f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            Text(
                text = String.format("%.1fkg", item.weightKg),
                fontFamily = DmMono,
                fontSize = 12.sp,
                color = GpTextSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSouvenirSheet(
    onDismiss: () -> Unit,
    onSave: (name: String, note: String?, weightKg: Double, priceUsd: Double?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = GpSurface) {
        Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)) {
            Text("Add souvenir", fontFamily = InstrumentSerif, fontSize = 24.sp, color = GpTextPrimary)
            Spacer(Modifier.height(16.dp))
            Field("Name", name) { name = it }
            Field("Note", note) { note = it }
            Field("Weight (kg)", weight, KeyboardType.Decimal) { weight = it }
            Field("Price USD (optional)", price, KeyboardType.Decimal) { price = it }
            TextButton(
                onClick = {
                    val kg = weight.toDoubleOrNull() ?: return@TextButton
                    if (name.isBlank()) return@TextButton
                    onSave(name.trim(), note.ifBlank { null }, kg, price.toDoubleOrNull())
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
private fun Field(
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
