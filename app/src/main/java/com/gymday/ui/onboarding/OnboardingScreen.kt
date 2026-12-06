package com.gymday.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymday.data.UserProfile
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

private val Forest = Color(0xFF0B5E41)
private val Mint = Color(0xFFB7F27E)
private val Paper = Color(0xFFF3FAE0)
private val Track = Color(0xFFCFEBA8)
private val Ink = Color(0xFF0F3B2B)

private const val AGE_MIN = 10
private const val AGE_MAX = 80
private const val LB_PER_KG = 2.20462

/**
 * Three-step onboarding: Age (wheel), Weight (ruler, kg/lb), Height (vertical ruler, cm).
 * Saves the result as a [UserProfile] and calls [onFinish].
 */
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val context = LocalContext.current
    var step by rememberSaveable { mutableStateOf(0) }
    var age by rememberSaveable { mutableStateOf(25) }
    var weightKg by rememberSaveable { mutableStateOf(70.0) }
    var heightCm by rememberSaveable { mutableStateOf(170.0) }
    var weightInKg by rememberSaveable { mutableStateOf(true) }
    val titles = listOf("Age", "Weight", "Height")

    Column(
        Modifier
            .fillMaxSize()
            .background(Paper)
            .statusBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Mint)
                    .clickable(enabled = step > 0) { step-- },
                contentAlignment = Alignment.Center
            ) {
                Text("‹", color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                titles[step], Modifier.weight(1f),
                color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center
            )
            Spacer(Modifier.size(44.dp))
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            titles.indices.forEach { i ->
                Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(if (i <= step) Forest else Track))
            }
        }

        Spacer(Modifier.height(26.dp))
        val (question, hint) = when (step) {
            0 -> "How Old Are You?" to "Your age helps us recommend safe and effective workouts for your level."
            1 -> "What's Your Weight?" to "Enter your current weight. Don't worry, you can always update it later."
            else -> "What's Your Height?" to "Add your height. This information helps us calculate your fitness stats."
        }
        Text(
            question, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Text(
            hint, color = Ink.copy(alpha = 0.6f), fontSize = 13.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (step) {
                0 -> AgeWheel(age) { age = it }
                1 -> {
                    val shown = if (weightInKg) weightKg else weightKg * LB_PER_KG
                    val range = if (weightInKg) 30.0..150.0 else 66.0..330.0
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Mint)
                                .padding(vertical = 18.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${shown.roundToInt()} ${if (weightInKg) "kg" else "lb"}",
                                    color = Forest, fontSize = 30.sp, fontWeight = FontWeight.Black
                                )
                                Spacer(Modifier.height(12.dp))
                                Ruler(
                                    value = shown, range = range, vertical = false,
                                    onChange = { v -> weightKg = if (weightInKg) v else v / LB_PER_KG },
                                    modifier = Modifier.fillMaxWidth().height(70.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Forest)
                                .clickable { weightInKg = !weightInKg }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(if (weightInKg) "KG ▾" else "LB ▾", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${heightCm.roundToInt()} cm", color = Forest, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier
                            .width(150.dp)
                            .height(280.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Mint)
                            .padding(vertical = 16.dp, horizontal = 14.dp)
                    ) {
                        Ruler(
                            value = heightCm, range = 120.0..220.0, vertical = true,
                            onChange = { heightCm = it },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton("Previous", Mint, Forest, Modifier.weight(1f), enabled = step > 0) { step-- }
            ActionButton(
                if (step == 2) "Finish" else "Next", Forest, Color.White, Modifier.weight(1f), enabled = true
            ) {
                if (step < 2) {
                    step++
                } else {
                    UserProfile.save(
                        context,
                        UserProfile(
                            age = age,
                            height = heightCm.roundToInt(),
                            heightUnit = "cm",
                            weight = weightKg,
                            weightUnit = "kg"
                        )
                    )
                    onFinish()
                }
            }
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    background: Color,
    foreground: Color,
    modifier: Modifier,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) background else background.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = foreground, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

/** Scroll-snapped age wheel; the centred item is the selected age. */
@Composable
private fun AgeWheel(age: Int, onChange: (Int) -> Unit) {
    val ages = (AGE_MIN..AGE_MAX).toList()
    val itemHeight = 56.dp
    val wheelHeight = 280.dp
    val edge = (wheelHeight - itemHeight) / 2
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) { listState.scrollToItem(ages.indexOf(age).coerceAtLeast(0)) }

    val selected by remember(age) {
        derivedStateOf {
            val info = listState.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo
                .minByOrNull { abs(it.offset + it.size / 2 - center) }
                ?.let { ages.getOrNull(it.index) } ?: age
        }
    }
    LaunchedEffect(selected) { if (selected != age) onChange(selected) }

    LazyColumn(
        state = listState,
        flingBehavior = rememberSnapFlingBehavior(listState),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = edge),
        modifier = Modifier.height(wheelHeight).width(140.dp)
    ) {
        items(ages) { a ->
            val isSel = a == selected
            Box(Modifier.fillMaxWidth().height(itemHeight), contentAlignment = Alignment.Center) {
                if (isSel) Box(Modifier.width(100.dp).height(56.dp).clip(RoundedCornerShape(18.dp)).background(Mint))
                Text(
                    "$a",
                    color = if (isSel) Forest else Ink.copy(alpha = 0.35f),
                    fontSize = if (isSel) 30.sp else 20.sp,
                    fontWeight = if (isSel) FontWeight.Black else FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Drag-to-set ruler. Horizontal for weight, vertical for height. Dragging moves the value;
 * the centre line marks the current value; longer ticks every 5 units.
 */
@Composable
private fun Ruler(
    value: Double,
    range: ClosedFloatingPointRange<Double>,
    vertical: Boolean,
    onChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val pxPerUnit = with(LocalDensity.current) { 12.dp.toPx() }
    val currentValue by rememberUpdatedState(value)
    val currentOnChange by rememberUpdatedState(onChange)
    Canvas(
        modifier.pointerInput(vertical) {
            detectDragGestures { change, drag ->
                change.consume()
                val delta = -(if (vertical) drag.y else drag.x) / pxPerUnit
                val next = ((currentValue + delta) * 2).roundToInt() / 2.0
                currentOnChange(next.coerceIn(range.start, range.endInclusive))
            }
        }
    ) {
        val axis = if (vertical) size.height else size.width
        val cross = if (vertical) size.width else size.height
        val center = axis / 2f
        val span = center / pxPerUnit + 1.0
        var t = floor((value - span) * 2) / 2.0
        while (t <= value + span) {
            val pos = center + ((t - value) * pxPerUnit).toFloat()
            val major = ((t * 2).roundToInt() % 10) == 0
            val len = cross * (if (major) 0.9f else 0.5f)
            val start = if (vertical) Offset(0f, pos) else Offset(pos, 0f)
            val end = if (vertical) Offset(len, pos) else Offset(pos, len)
            drawLine(
                color = Forest.copy(alpha = if (major) 0.9f else 0.45f),
                start = start, end = end,
                strokeWidth = if (major) 2.5f else 1.5f
            )
            t += 0.5
        }
        val mid = if (vertical) Offset(0f, center) else Offset(center, 0f)
        val midEnd = if (vertical) Offset(cross, center) else Offset(center, cross)
        drawLine(color = Forest, start = mid, end = midEnd, strokeWidth = 4f)
    }
}
