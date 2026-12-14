package taxcalc.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import taxcalc.core.Entry
import taxcalc.core.Receipt
import taxcalc.core.TaxGroup

private val Orange = Color(0xFFFF7A1A)
private val Red = Color(0xFFD23B3B)
private val StdBlue = Color(0xFF1F7AC4)
private val GroGreen = Color(0xFF2F9E5B)

private val TaxGroup.short get() = if (this == TaxGroup.STANDARD) "Std" else "Gro"
private val TaxGroup.title get() = if (this == TaxGroup.STANDARD) "Standard" else "Grocery"
private val TaxGroup.color get() = if (this == TaxGroup.STANDARD) StdBlue else GroGreen

fun money(cents: Long): String {
    val sign = if (cents < 0) "−" else ""
    val a = kotlin.math.abs(cents)
    return "$sign$" + "${a / 100}.${(a % 100).toString().padStart(2, '0')}"
}

fun percent(hundredths: Int): String = "${hundredths / 100}.${(hundredths % 100).toString().padStart(2, '0')}%"

fun day(millis: Long): String = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(millis))

@Composable
fun App(state: AppState) {
    state.version // read so every change redraws
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.safeDrawingPadding()) {
            when (state.screen) {
                Screen.ENTRY -> EntryScreen(state)
                Screen.RECEIPTS -> ReceiptsScreen(state)
                Screen.DETAIL -> DetailScreen(state)
            }
        }
    }
}

@Composable
private fun TopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (onBack != null) TextButton(onClick = onBack) { Text("‹ Back") }
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable
private fun RateAreaChip(state: AppState, receipt: Receipt, rememberAsLast: Boolean) {
    var picking by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { picking = true }) {
        Text("${receipt.rateAreaName} · ${percent(receipt.standardRate)} ▾")
    }
    if (picking) RateAreaPicker(state, receipt.id, rememberAsLast) { picking = false }
}

@Composable
private fun RateAreaPicker(state: AppState, receiptId: Long, rememberAsLast: Boolean, onDone: () -> Unit) {
    var query by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDone,
        confirmButton = { TextButton(onClick = onDone) { Text("Cancel") } },
        title = { Text("Store's city or area") },
        text = {
            Column {
                Text("Utah rates effective ${state.rates.effectiveDate}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    placeholder = { Text("Type to search, e.g. leh") },
                    singleLine = true, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                )
                LazyColumn(Modifier.height(320.dp)) {
                    items(state.book.searchAreas(query), key = { it.name }) { area ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                state.change { setRateArea(receiptId, area.name, rememberAsLast) }
                                onDone()
                            }.padding(vertical = 12.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(area.name)
                                if (area.county.isNotEmpty()) Text("${area.county} County", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(percent(area.standardRate))
                        }
                        HorizontalDivider()
                    }
                }
            }
        },
    )
}

@Composable
private fun GroupTag(group: TaxGroup) {
    Text(
        group.short,
        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(10.dp))
            .background(group.color)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
private fun EntryRow(entry: Entry, onLabel: (() -> Unit)?, onRemove: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        GroupTag(entry.group)
        Text(
            entry.label.ifEmpty { if (onLabel != null) "Add label" else "" },
            color = if (entry.label.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                .let { if (onLabel != null) it.clickable(onClick = onLabel) else it },
        )
        Text(money(entry.signedCents), fontWeight = FontWeight.SemiBold, color = if (entry.subtract) Red else Color.Unspecified)
        if (onRemove != null) TextButton(onClick = onRemove) { Text("×", fontSize = 18.sp) }
    }
    HorizontalDivider()
}

@Composable
private fun TotalsBlock(state: AppState, receipt: Receipt) {
    val t = state.book.totals(receipt)
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        TotalLine("Standard ${money(t.standardSubtotal)} at ${percent(receipt.standardRate)}", money(t.standardTax))
        TotalLine("Grocery ${money(t.grocerySubtotal)} at ${percent(receipt.groceryRate)}", money(t.groceryTax))
        TotalLine("Tax (rounded once)", money(t.receiptTax))
        Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
            Text("Total", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(money(t.total), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TotalLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value, fontSize = 14.sp)
    }
}

@Composable
private fun LabelDialog(state: AppState, receiptId: Long, entry: Entry, onDone: () -> Unit) {
    var text by remember { mutableStateOf(entry.label) }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text("Label") },
        text = { OutlinedTextField(text, { text = it }, singleLine = true, placeholder = { Text("Optional, e.g. milk") }) },
        confirmButton = {
            TextButton(onClick = {
                state.change { relabel(receiptId, entry.id, text) }
                onDone()
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDone) { Text("Cancel") } },
    )
}

@Composable
fun EntryScreen(state: AppState) {
    val receipt = state.book.get(state.currentId) ?: return
    var labelling by remember { mutableStateOf<Entry?>(null) }
    val listState = rememberLazyListState()
    LaunchedEffect(receipt.entries.size) {
        if (receipt.entries.isNotEmpty()) listState.animateScrollToItem(receipt.entries.size - 1)
    }
    Column(Modifier.fillMaxSize()) {
        TopBar(day(receipt.createdAt)) {
            AppearanceMenu(state)
            TextButton(onClick = { state.screen = Screen.RECEIPTS }) { Text("Receipts") }
            TextButton(onClick = { state.newReceipt() }) { Text("+ New") }
        }
        Row(Modifier.padding(horizontal = 16.dp)) { RateAreaChip(state, receipt, rememberAsLast = true) }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), state = listState) {
            if (receipt.entries.isEmpty()) item {
                Text("No entries yet. Type an amount.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(24.dp))
            }
            items(receipt.entries, key = { it.id }) { e ->
                EntryRow(e, onLabel = { labelling = e }, onRemove = { state.change { remove(receipt.id, e.id) } })
            }
        }
        HorizontalDivider()
        TotalsBlock(state, receipt)
        Text(
            "$" + state.typed.ifEmpty { "0" }, fontSize = 38.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (g in TaxGroup.entries) GroupButton(g, state, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth().height(240.dp).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(3f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (row in listOf("789", "456", "123", ".0<")) {
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (k in row) Key(if (k == '<') "⌫" else k.toString(), Modifier.weight(1f)) { state.key(k) }
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionKey("+", Orange, "Add", Modifier.weight(1f)) { state.addTyped() }
                ActionKey("−", Red, "Subtract", Modifier.weight(1f)) { state.addTyped(subtract = true) }
            }
        }
    }
    labelling?.let { LabelDialog(state, receipt.id, it) { labelling = null } }
}

@Composable
private fun AppearanceMenu(state: AppState) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }) { Text("◐", fontSize = 20.sp) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (a in Appearance.entries) DropdownMenuItem(
                text = { Text((if (a == state.appearance) "✓ " else "    ") + a.label) },
                onClick = { state.chooseAppearance(a); open = false },
            )
        }
    }
}

@Composable
private fun ActionKey(symbol: String, color: Color, description: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(color)
            .clickable(onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(symbol, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun GroupButton(group: TaxGroup, state: AppState, modifier: Modifier) {
    val on = state.group == group
    Button(
        onClick = { state.group = group },
        modifier = modifier.height(44.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (on) group.color else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (on) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) { Text(group.title) }
}

@Composable
private fun Key(text: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.fillMaxHeight().clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun ReceiptsScreen(state: AppState) {
    BackHandler { state.screen = Screen.ENTRY }
    Column(Modifier.fillMaxSize()) {
        TopBar("Receipts", onBack = { state.screen = Screen.ENTRY }) {
            Button(onClick = { state.newReceipt() }, colors = ButtonDefaults.buttonColors(containerColor = Orange)) { Text("+ New") }
        }
        val all = state.book.receipts()
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            if (all.isEmpty()) item { Text("No receipts yet.", modifier = Modifier.padding(24.dp)) }
            items(all, key = { it.id }) { r ->
                Row(
                    Modifier.fillMaxWidth().clickable { state.detailId = r.id; state.screen = Screen.DETAIL }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(day(r.createdAt))
                        Text("${r.rateAreaName} · ${r.entries.size} entries", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(money(state.book.totals(r).total), fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun DetailScreen(state: AppState) {
    val receipt = state.detailId?.let { state.book.get(it) }
    BackHandler { state.screen = Screen.RECEIPTS }
    if (receipt == null) { state.screen = Screen.RECEIPTS; return }
    var confirming by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        TopBar(day(receipt.createdAt), onBack = { state.screen = Screen.RECEIPTS })
        Row(Modifier.padding(horizontal = 16.dp)) { RateAreaChip(state, receipt, rememberAsLast = receipt.id == state.currentId) }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(receipt.entries, key = { it.id }) { e -> EntryRow(e, onLabel = null, onRemove = null) }
        }
        HorizontalDivider()
        TotalsBlock(state, receipt)
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { confirming = true }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Delete", color = Red) }
            Button(
                onClick = { state.reopen(receipt.id) },
                modifier = Modifier.weight(1f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange),
            ) { Text("Reopen to edit") }
        }
    }
    if (confirming) AlertDialog(
        onDismissRequest = { confirming = false },
        title = { Text("Delete the ${day(receipt.createdAt)} receipt?") },
        text = { Text("This can't be undone.") },
        confirmButton = {
            TextButton(onClick = {
                confirming = false
                state.change { delete(receipt.id) }
                if (state.currentId == receipt.id) state.currentId = state.latestId()
                state.screen = Screen.RECEIPTS
            }) { Text("Delete", color = Red) }
        },
        dismissButton = { TextButton(onClick = { confirming = false }) { Text("Cancel") } },
    )
}
