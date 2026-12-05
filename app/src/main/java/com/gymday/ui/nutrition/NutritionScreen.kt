package com.gymday.ui.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

    Column(Modifier.fillMaxSize().background(Background).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = TextPrimary) }
            Text("Nutrition", fontWeight = FontWeight.Black, fontSize = 22.sp, color = TextPrimary)
        }
        Spacer(Modifier.height(10.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .border(1.dp, Border, RoundedCornerShape(18.dp))
                .background(Surface, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Text("DAILY TARGET (THIS PLAN)", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
            Text(
                "Calculated from standard nutrition values for each food — eat in a surplus to gain weight.",
                color = TextSecondary, fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("WEEKLY SHOPPING LIST", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.id }) { item -> NutritionRow(item) { vm.toggle(item) } }
        }
    }
}

@Composable
private fun NutritionRow(item: NutritionItemEntity, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .background(Surface, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isPurchased, onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = NeonLime, checkmarkColor = Color.Black)
        )
        Column(Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("Buy ${item.weeklyAmountLabel}  •  ${item.dailyAmountLabel}/day", color = TextSecondary, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${item.dailyCalories} kcal", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("${"%.1f".format(item.dailyProteinG)} g protein", color = TextSecondary, fontSize = 11.sp)
        }
    }
}
