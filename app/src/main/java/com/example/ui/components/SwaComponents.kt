package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun SwaTopBar(
    title: String,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        color = SwaSurface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SwaCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(SwaAcidLime, RoundedCornerShape(100))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title.uppercase(),
                        color = SwaWarmOffWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = SwaMutedText,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                actions()
            }
        }
    }
}

@Composable
fun SalesTrendChart(
    modifier: Modifier = Modifier
) {
    var selectedView by remember { mutableStateOf(0) } // 0: Hourly Sales, 1: Category Split
    val points = remember { listOf(450f, 1100f, 1650f, 2100f, 2850f, 3450f) }
    val timeLabels = remember { listOf("09:00", "11:00", "13:00", "15:00", "17:00", "19:00") }
    
    val categoryData = remember {
        listOf(
            "Grocery" to 1450f,
            "Personal Care" to 950f,
            "Beverages" to 650f,
            "Dairy" to 400f
        )
    }

    Surface(
        color = SwaSurface,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
        modifier = modifier.fillMaxWidth().testTag("sales_trend_chart")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "BUSINESS ANALYTICS VISUALIZER",
                        color = SwaMutedText,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = if (selectedView == 0) "Today's Hourly Revenue (₹3,450)" else "Sales Distribution by Category",
                        color = SwaWarmOffWhite,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        color = if (selectedView == 0) SwaAcidLime else SwaSurfaceVariant,
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.clickable { selectedView = 0 }
                    ) {
                        Text(
                            text = "HOURLY",
                            color = if (selectedView == 0) Color.Black else SwaMutedText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = if (selectedView == 1) SwaAcidLime else SwaSurfaceVariant,
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.clickable { selectedView = 1 }
                    ) {
                        Text(
                            text = "CATEGORY",
                            color = if (selectedView == 1) Color.Black else SwaMutedText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedView == 0) {
                // Canvas Line Chart
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val width = size.width
                    val height = size.height - 24.dp.toPx() // Leave space for labels
                    val maxVal = 4000f

                    // Draw Horizontal Grid lines
                    val gridLines = 3
                    for (i in 0..gridLines) {
                        val y = height * (1 - i.toFloat() / gridLines)
                        drawLine(
                            color = SwaCardBorder,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Build Chart Path
                    val path = androidx.compose.ui.graphics.Path()
                    val fillPath = androidx.compose.ui.graphics.Path()
                    
                    val stepX = width / (points.size - 1)
                    
                    points.forEachIndexed { index, value ->
                        val x = index * stepX
                        val y = height - (value / maxVal * height)
                        
                        if (index == 0) {
                            path.moveTo(x, y)
                            fillPath.moveTo(x, height)
                            fillPath.lineTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                        
                        if (index == points.size - 1) {
                            fillPath.lineTo(x, height)
                            fillPath.close()
                        }
                    }

                    // Draw Fill Gradient
                    drawPath(
                        path = fillPath,
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(SwaAcidLime.copy(alpha = 0.25f), Color.Transparent)
                        )
                    )

                    // Draw Line Path
                    drawPath(
                        path = path,
                        color = SwaAcidLime,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.cornerPathEffect(8.dp.toPx())
                        )
                    )

                    // Draw Points and Outer Rings
                    points.forEachIndexed { index, value ->
                        val x = index * stepX
                        val y = height - (value / maxVal * height)
                        
                        drawCircle(
                            color = SwaAcidLime,
                            radius = 4.dp.toPx(),
                            center = Offset(x, y)
                        )
                        drawCircle(
                            color = Color.Black,
                            radius = 2.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    timeLabels.forEach { label ->
                        Text(
                            text = label,
                            color = SwaMutedText,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            } else {
                // Category Bar Progress Breakdown
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryData.forEach { (category, amount) ->
                        val progress = amount / 1450f
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = category,
                                    color = SwaWarmOffWhite,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "₹${amount.toInt()}",
                                    color = SwaAcidLime,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = SwaAcidLime,
                                trackColor = SwaSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SwaMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color = SwaAcidLime,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SwaSurface,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SwaCardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    color = SwaMutedText,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                color = SwaWarmOffWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = accentColor,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun SwaStatusChip(
    text: String,
    isActive: Boolean = true,
    testTagStr: String = "status_chip"
) {
    Surface(
        color = if (isActive) Color(0xFF1E2B0E) else SwaSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isActive) SwaAcidLime else SwaCardBorder
        ),
        shape = RoundedCornerShape(2.dp),
        modifier = Modifier.testTag(testTagStr)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(if (isActive) SwaAcidLime else SwaMutedText, RoundedCornerShape(100))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = if (isActive) SwaAcidLime else SwaMutedText,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun LiveAudioWaveform(
    level: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    Canvas(modifier = modifier.fillMaxWidth().height(40.dp)) {
        val width = size.width
        val height = size.height
        val barWidth = 6.dp.toPx()
        val gap = 4.dp.toPx()
        val barCount = (width / (barWidth + gap)).toInt()

        for (i in 0 until barCount) {
            val sinVal = kotlin.math.sin((i * 15f + phase) * Math.PI / 180f).toFloat()
            val barHeight = ((sinVal * 0.5f + 0.5f) * level * height).coerceAtLeast(6f)

            val x = i * (barWidth + gap)
            val yTop = (height - barHeight) / 2f

            drawRect(
                color = SwaAcidLime,
                topLeft = Offset(x, yTop),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
            )
        }
    }
}
