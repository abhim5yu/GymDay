package com.gymday.ui.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymday.data.DailyTargets
import com.gymday.data.NutritionItemEntity
import com.gymday.ui.theme.*

@Composable
fun NutritionScreen(onBack: () -> Unit, vm: NutritionViewModel = hiltViewModel()) {
    val items by vm.items.collectAsState()
    val totalCalories = items.sumOf { it.dailyCalories }
    val totalProtein = items.sumOf { it.dailyProteinG }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<NutritionItemEntity?>(null) }

    Column(Modifier.fillMaxSize().background(Background).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Text("Nutrition", fontWeight = FontWeight.Black, fontSize = 24.sp, color = TextPrimary)
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Column(Modifier.fillMaxWidth().premiumCard(22.dp).padding(18.dp)) {
                    SectionLabel("Daily total")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Protein: ${"%.0f".format(totalProtein)} g  (target ${DailyTargets.PROTEIN_MIN_G}-${DailyTargets.PROTEIN_MAX_G} g)",
                        color = NeonLime, fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Calories: ~$totalCalories kcal  (target ${DailyTargets.CALORIE_MIN}-${DailyTargets.CALORIE_MAX} kcal)",
                        color = TextPrimary, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Totals of the foods you add below.", color = TextSecondary, fontSize = 11.sp)
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel("Weekly shopping list", Modifier.weight(1f))
                    OutlinedButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null); Text(" Add") }
                }
            }
            if (items.isEmpty()) {
                item { Text("Nothing here yet. Tap Add, or import a plan.", color = TextSecondary, fontSize = 13.sp) }
            }
            items(items, key = { it.id }) { item ->
                NutritionRow(item, onToggle = { vm.toggle(item) }, onEdit = { editing = item }, onDelete = { vm.delete(item.id) })
            }
        }
    }

    if (showAdd) FoodDialog(null, onDismiss = { showAdd = false }) { vm.save(it); showAdd = false }
    editing?.let { current ->
        FoodDialog(current, onDismiss = { editing = null }) { vm.save(it); editing = null }
    }
}

@Composable
private fun NutritionRow(item: NutritionItemEntity, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().premiumCard(18.dp).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isPurchased, onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = NeonLime, checkmarkColor = Color.Black)
        )
        Column(Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.Bold, color = TextPrimary)
            val buy = if (item.weeklyAmountLabel.isBlank()) "" else "Buy ${item.weeklyAmountLabel}"
            val daily = if (item.dailyAmountLabel.isBlank()) "" else "${item.dailyAmountLabel}/day"
            Text(listOf(buy, daily).filter { it.isNotEmpty() }.joinToString("  •  "), color = TextSecondary, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${item.dailyCalories} kcal", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("${"%.1f".format(item.dailyProteinG)} g protein", color = TextSecondary, fontSize = 11.sp)
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Edit, "Edit", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.DeleteOutline, "Delete", tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun FoodDialog(initial: NutritionItemEntity?, onDismiss: () -> Unit, onSave: (NutritionItemEntity) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var daily by remember { mutableStateOf(initial?.dailyAmountLabel ?: "") }
    var weekly by remember { mutableStateOf(initial?.weeklyAmountLabel ?: "") }
    var kcal by remember { mutableStateOf(initial?.dailyCalories?.toString() ?: "") }
    var protein by remember { mutableStateOf(initial?.dailyProteinG?.toString() ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add food" else "Edit food") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Food name") }, singleLine = true)
                OutlinedTextField(daily, { daily = it }, label = { Text("Per day (e.g. 4 pcs, 150 g)") }, singleLine = true)
                OutlinedTextField(weekly, { weekly = it }, label = { Text("To buy per week (e.g. 28 pcs)") }, singleLine = true)
                OutlinedTextField(
                    kcal, { kcal = it }, label = { Text("Calories per day") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    protein, { protein = it }, label = { Text("Protein g per day") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    val base = initial ?: NutritionItemEntity(
                        name = "", dailyAmountLabel = "", weeklyAmountLabel = "",
                        dailyCalories = 0, dailyProteinG = 0.0, basis = ""
                    )
                    onSave(
                        base.copy(
                            name = name.trim(), dailyAmountLabel = daily.trim(), weeklyAmountLabel = weekly.trim(),
                            dailyCalories = kcal.toIntOrNull() ?: 0, dailyProteinG = protein.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
