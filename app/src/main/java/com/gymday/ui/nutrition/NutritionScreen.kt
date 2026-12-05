package com.gymday.ui.nutrition

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymday.data.DailyTargets
import com.gymday.data.NutritionItemEntity
import com.gymday.ui.theme.*
import org.json.JSONArray
import org.json.JSONObject

private val foodCategories = listOf("All", "Grains", "Dairy", "Fruits", "Protein", "Vegetables", "Fats & Oils", "Other")
private data class SavedRecipe(val title: String, val ingredients: List<String>, val instructions: String)

@Composable
fun NutritionScreen(onBack: () -> Unit, vm: NutritionViewModel = hiltViewModel()) {
    val items by vm.items.collectAsState()
    val totalCalories = items.sumOf { it.dailyCalories }
    val totalProtein = items.sumOf { it.dailyProteinG }
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("nutrition_recipes", Context.MODE_PRIVATE) }
    val recipes = remember {
        mutableStateListOf<SavedRecipe>().apply {
            val raw = prefs.getString("saved", "[]") ?: "[]"
            runCatching {
                val array = JSONArray(raw)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val ingredients = obj.optJSONArray("ingredients") ?: JSONArray()
                    add(SavedRecipe(obj.optString("title"), (0 until ingredients.length()).map { ingredients.optString(it) }, obj.optString("instructions")))
                }
            }
        }
    }
    var selectedCategory by remember { mutableStateOf("All") }
    val selectedIds = remember { mutableStateListOf<Long>() }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<NutritionItemEntity?>(null) }
    var showRecipeDialog by remember { mutableStateOf(false) }

    val visibleItems = items.filter { selectedCategory == "All" || (it.basis.ifBlank { "Other" } == selectedCategory) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Column {
                Text("DAILY TRACKING", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Nutrition", fontWeight = FontWeight.Bold, fontSize = 25.sp, color = TextPrimary)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            item {
                Column(Modifier.fillMaxWidth().premiumCard(20.dp).padding(18.dp)) {
                    SectionLabel("Daily intake")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f).background(Lavender.copy(alpha = 0.14f), RoundedCornerShape(14.dp)).padding(13.dp)) {
                            Text("PROTEIN", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(Modifier.height(5.dp))
                            Text("${"%.0f".format(totalProtein)} g", color = Lavender, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                            Text("Target ${DailyTargets.PROTEIN_MIN_G}–${DailyTargets.PROTEIN_MAX_G} g", color = TextSecondary, fontSize = 10.sp)
                        }
                        Column(Modifier.weight(1f).background(Peach.copy(alpha = 0.14f), RoundedCornerShape(14.dp)).padding(13.dp)) {
                            Text("CALORIES", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(Modifier.height(5.dp))
                            Text("${totalCalories} kcal", color = Peach, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                            Text("Target ${DailyTargets.CALORIE_MIN}–${DailyTargets.CALORIE_MAX} kcal", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Text("Totals are calculated from your saved food list.", color = TextSecondary, fontSize = 11.sp)
                }
            }
            item {
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Food list", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("${items.size} saved items", color = TextSecondary, fontSize = 12.sp)
                    }
                    FilledTonalButton(onClick = { showAdd = true }, colors = ButtonDefaults.filledTonalButtonColors(containerColor = NeonLime, contentColor = OnLime)) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.width(5.dp)); Text("Add food")
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    foodCategories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonLime, selectedLabelColor = OnLime)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                }
            }
            if (items.isEmpty()) item { Text("Nothing here yet. Tap Add, or import a plan.", color = TextSecondary, fontSize = 13.sp) }
            items(visibleItems, key = { it.id }) { item ->
                NutritionRow(
                    item = item,
                    recipeSelected = item.id in selectedIds,
                    onSelectRecipe = { if (item.id in selectedIds) selectedIds.remove(item.id) else selectedIds.add(item.id) },
                    onToggle = { vm.toggle(item) },
                    onEdit = { editing = item },
                    onDelete = { vm.delete(item.id); selectedIds.remove(item.id) }
                )
            }
            item {
                Column(Modifier.fillMaxWidth().premiumCard(18.dp).padding(16.dp)) {
                    SectionLabel("Recipe builder")
                    Spacer(Modifier.height(5.dp))
                    Text("Tap the bookmark on foods above to add them, then save a reusable recipe.", color = TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(10.dp))
                    AccentButton(
                        text = "Create recipe · ${selectedIds.size} selected",
                        onClick = { showRecipeDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedIds.isNotEmpty()
                    )
                }
            }
            if (recipes.isNotEmpty()) {
                item { SectionLabel("Saved recipes") }
                items(recipes.size) { index ->
                    val recipe = recipes[index]
                    Column(Modifier.fillMaxWidth().premiumCard(18.dp).padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(recipe.title, color = TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                recipes.removeAt(index)
                                saveRecipes(prefs, recipes)
                            }) { Text("Delete", color = TextSecondary) }
                        }
                        Text(recipe.ingredients.joinToString(" · "), color = TextSecondary, fontSize = 12.sp)
                        if (recipe.instructions.isNotBlank()) {
                            Spacer(Modifier.height(5.dp))
                            Text(recipe.instructions, color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) FoodDialog(null, onDismiss = { showAdd = false }) { vm.save(it); showAdd = false }
    editing?.let { current -> FoodDialog(current, onDismiss = { editing = null }) { vm.save(it); editing = null } }
    if (showRecipeDialog) {
        val chosen = items.filter { it.id in selectedIds }
        RecipeDialog(chosen, onDismiss = { showRecipeDialog = false }) { title, instructions ->
            recipes.add(SavedRecipe(title, chosen.map { it.name }, instructions))
            saveRecipes(prefs, recipes)
            selectedIds.clear()
            showRecipeDialog = false
        }
    }
}

private fun saveRecipes(context: android.content.SharedPreferences, recipes: List<SavedRecipe>) {
    val array = JSONArray()
    recipes.forEach { recipe ->
        array.put(JSONObject().put("title", recipe.title).put("instructions", recipe.instructions).put("ingredients", JSONArray(recipe.ingredients)))
    }
    context.edit().putString("saved", array.toString()).apply()
}

/**
 * One primary checkbox (bought / shopping) plus a small bookmark toggle for recipe
 * selection — replaces the earlier stacked "Bought" + "Recipe" checkbox pair, which
 * read as two duplicate, unlabelled actions stacked on top of each other.
 */
@Composable
private fun NutritionRow(
    item: NutritionItemEntity,
    recipeSelected: Boolean,
    onSelectRecipe: () -> Unit,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(Modifier.fillMaxWidth().premiumCard(18.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = item.isPurchased,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = NeonLime, checkmarkColor = OnLime)
        )
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 14.sp)
            Text(item.basis.ifBlank { "Other" }, color = NeonLime, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            val buy = if (item.weeklyAmountLabel.isBlank()) "" else "Weekly: ${item.weeklyAmountLabel}"
            val daily = if (item.dailyAmountLabel.isBlank()) "" else "Daily: ${item.dailyAmountLabel}"
            val line = listOf(buy, daily).filter { it.isNotEmpty() }.joinToString("  ·  ")
            if (line.isNotEmpty()) Text(line, color = TextSecondary, fontSize = 11.sp)
        }
        if (item.dailyCalories > 0 || item.dailyProteinG > 0.0) {
            Column(horizontalAlignment = Alignment.End) {
                if (item.dailyCalories > 0) Text("${item.dailyCalories} kcal", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                if (item.dailyProteinG > 0.0) Text("${"%.1f".format(item.dailyProteinG)} g protein", color = TextSecondary, fontSize = 10.sp)
            }
            Spacer(Modifier.width(4.dp))
        }
        IconButton(onClick = onSelectRecipe, modifier = Modifier.size(32.dp)) {
            Icon(
                if (recipeSelected) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (recipeSelected) "Remove from recipe" else "Add to recipe",
                tint = if (recipeSelected) NeonLime else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column {
            IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.Edit, "Edit", tint = TextSecondary, modifier = Modifier.size(16.dp)) }
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.DeleteOutline, "Delete", tint = TextSecondary, modifier = Modifier.size(16.dp)) }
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
    var category by remember { mutableStateOf(initial?.basis?.ifBlank { "Other" } ?: "Other") }
    var categoryMenu by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add food" else "Edit food") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Food name") }, singleLine = true)
                Text("Category", color = TextSecondary, fontSize = 12.sp)
                Box {
                    OutlinedButton(onClick = { categoryMenu = true }) { Text(category); Text("  ▾") }
                    DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                        foodCategories.filter { it != "All" }.forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { category = option; categoryMenu = false })
                        }
                    }
                }
                OutlinedTextField(daily, { daily = it }, label = { Text("Per day (e.g. 4 pcs, 150 g)") }, singleLine = true)
                OutlinedTextField(weekly, { weekly = it }, label = { Text("To buy per week (e.g. 28 pcs)") }, singleLine = true)
                OutlinedTextField(kcal, { kcal = it }, label = { Text("Calories per day") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(protein, { protein = it }, label = { Text("Protein g per day") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    val base = initial ?: NutritionItemEntity(name = "", dailyAmountLabel = "", weeklyAmountLabel = "", dailyCalories = 0, dailyProteinG = 0.0, basis = "")
                    onSave(base.copy(name = name.trim(), dailyAmountLabel = daily.trim(), weeklyAmountLabel = weekly.trim(), dailyCalories = kcal.toIntOrNull() ?: 0, dailyProteinG = protein.toDoubleOrNull() ?: 0.0, basis = category))
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun RecipeDialog(foods: List<NutritionItemEntity>, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create recipe") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ingredients", color = NeonLime, fontWeight = FontWeight.Bold)
                foods.forEach { food ->
                    Text("• ${food.name} · ${food.dailyAmountLabel.ifBlank { "Quantity not set" }}", color = TextPrimary, fontSize = 13.sp)
                }
                OutlinedTextField(title, { title = it }, label = { Text("Recipe name") }, singleLine = true)
                OutlinedTextField(instructions, { instructions = it }, label = { Text("Preparation / recipe steps") }, minLines = 3)
            }
        },
        confirmButton = { TextButton(onClick = { if (title.isNotBlank()) onSave(title.trim(), instructions.trim()) }) { Text("Save recipe") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
