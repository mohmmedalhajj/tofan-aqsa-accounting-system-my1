package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.Helpers
import java.util.Calendar

@Composable
fun LocalPeriodFilterHeader(
    selectedPeriod: String,
    onPeriodSelected: (String) -> Unit,
    customValue: String,
    onCustomValueChange: (String) -> Unit,
    customType: String,
    onCustomTypeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    val todayStr = remember { Helpers.getCurrentDate() }

    var weekFilterYearMonth by remember {
        val initialYM = if (customValue.startsWith("WEEK_FILTER|")) {
            customValue.split("|").getOrNull(1) ?: Helpers.getCurrentDate().substring(0, 7)
        } else {
            Helpers.getCurrentDate().substring(0, 7)
        }
        mutableStateOf(initialYM)
    }

    var weekFilterNum by remember {
        val initialWeek = if (customValue.startsWith("WEEK_FILTER|")) {
            customValue.split("|").getOrNull(2)?.toIntOrNull() ?: 1
        } else {
            1
        }
        mutableStateOf(initialWeek)
    }

    LaunchedEffect(selectedPeriod, weekFilterYearMonth, weekFilterNum) {
        if (selectedPeriod == "أسبوعي" || selectedPeriod == "اسبوعي") {
            onCustomValueChange("WEEK_FILTER|$weekFilterYearMonth|$weekFilterNum")
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = PalBlackNormal),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PalBlackLight),
        modifier = modifier
            .fillMaxWidth()
            .testTag("local_filter_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        tint = PalGreenLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "نظام تصفية الفترة الزمنية ⏳",
                        color = PalWhitePure,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                val periodLabel = when (selectedPeriod) {
                    "الكل" -> "جميع السجلات"
                    "أسبوعي" -> if (customValue.startsWith("WEEK_FILTER|")) Helpers.formatCustomPeriodToArabic("أسبوعي", customValue) else "الأسبوع الحالي"
                    "شهري" -> "الشهر الحالي"
                    "سنوي" -> "السنة الحالية"
                    "تقويم مخصص" -> Helpers.formatCustomPeriodToArabic(customType, customValue)
                    else -> selectedPeriod
                }

                Text(
                    text = periodLabel,
                    color = PalGoldCalligraphy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .background(PalBlackDark, RoundedCornerShape(6.dp))
                        .border(BorderStroke(0.5.dp, PalBlackLight), RoundedCornerShape(6.dp))
                        .clickable { isExpanded = !isExpanded }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Expanded Selector Controls
            AnimatedVisibility(
                visible = isExpanded || selectedPeriod == "تقويم مخصص",
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Divider(color = PalBlackLight, thickness = 0.5.dp)

                    // Period Choice Chips
                    val periods = listOf("الكل", "أسبوعي", "شهري", "سنوي", "تقويم مخصص")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        periods.forEach { period ->
                            val isSel = selectedPeriod == period
                            val bg = if (isSel) PalGreenNormal else PalBlackLight
                            val fg = if (isSel) Color.White else Color.Gray
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .clickable {
                                        val defaultVal = if (period == "تقويم مخصص") {
                                            if (customValue.isEmpty()) "${Helpers.getCurrentDate()}|${Helpers.getCurrentDate()}" else customValue
                                        } else ""
                                        onPeriodSelected(period)
                                        if (defaultVal.isNotEmpty()) {
                                            onCustomValueChange(defaultVal)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (period) {
                                        "الكل" -> "الكل"
                                        "أسبوعي" -> "أسبوعي"
                                        "شهري" -> "شهري"
                                        "سنوي" -> "سنوي"
                                        "تقويم مخصص" -> "تقويم مخصص"
                                        else -> period
                                    },
                                    color = fg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (selectedPeriod == "أسبوعي" || selectedPeriod == "اسبوعي") {
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        val years = listOf("2024", "2025", "2026", "2027", "2028", "2029", "2030")
                        val arabicMonths = arrayOf(
                            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
                        )
                        val currentYear = weekFilterYearMonth.split("-").getOrNull(0) ?: todayStr.substring(0, 4)
                        val currentMonthNum = weekFilterYearMonth.split("-").getOrNull(1)?.toIntOrNull() ?: todayStr.substring(5, 7).toInt()

                        val totalWeeks = remember(weekFilterYearMonth) {
                            try {
                                val parts = weekFilterYearMonth.split("-")
                                val y = parts[0].toInt()
                                val m = parts[1].toInt()
                                val cal = Calendar.getInstance()
                                cal.set(Calendar.YEAR, y)
                                cal.set(Calendar.MONTH, m - 1)
                                val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                                if (maxDays >= 29) 5 else 4
                            } catch (e: Exception) {
                                5
                            }
                        }

                        LaunchedEffect(totalWeeks) {
                            if (weekFilterNum > totalWeeks) {
                                weekFilterNum = totalWeeks
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // 1. Year Selector
                            Text(
                                text = "اختيار السنة:",
                                color = PalWhiteSoft,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                years.forEach { y ->
                                    val isSel = currentYear == y
                                    val bg = if (isSel) PalGreenNormal else PalBlackLight
                                    val fg = if (isSel) Color.White else Color.Gray
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bg)
                                            .clickable {
                                                weekFilterYearMonth = String.format(java.util.Locale.US, "%s-%02d", y, currentMonthNum)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = y,
                                            color = fg,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // 2. Month Selector
                            Text(
                                text = "اختيار الشهر:",
                                color = PalWhiteSoft,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                arabicMonths.forEachIndexed { idx, mName ->
                                    val mVal = idx + 1
                                    val isSel = currentMonthNum == mVal
                                    val bg = if (isSel) PalGreenNormal else PalBlackLight
                                    val fg = if (isSel) Color.White else Color.Gray
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(bg)
                                            .clickable {
                                                weekFilterYearMonth = String.format(java.util.Locale.US, "%s-%02d", currentYear, mVal)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$mName (${idx + 1})",
                                            color = fg,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // 3. Week Selector
                            Text(
                                text = "اختيار الأسبوع من الشهر (الأسبوع الخامس عند وجوده):",
                                color = PalWhiteSoft,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                (1..totalWeeks).forEach { w ->
                                    val isSel = weekFilterNum == w
                                    val weekLabels = arrayOf("", "الأول", "الثاني", "الثالث", "الرابع", "الخامس")
                                    val label = "الأسبوع ${weekLabels.getOrElse(w) { w.toString() }}"
                                    
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) PalGreenNormal else PalBlackLight)
                                            .clickable { weekFilterNum = w }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSel) Color.White else Color.Gray,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (selectedPeriod == "تقويم مخصص") {
                        Spacer(modifier = Modifier.height(4.dp))

                        val customFilterTypes = listOf("يوم", "شهر", "سنة")
                        val currentCustomType = if (customType == "month" || customType == "شهر") "شهر"
                                                else if (customType == "year" || customType == "سنة") "سنة"
                                                else "يوم"

                        val defaultCustomYear = if (customValue.length >= 4) {
                            if (customValue.contains("|")) {
                                customValue.split("|")[0].substring(0, 4)
                            } else {
                                customValue.substring(0, 4)
                            }
                        } else todayStr.substring(0, 4)

                        val defaultCustomMonth = if (customValue.contains("-") && !customValue.contains("|")) {
                            val parts = customValue.split("-")
                            if (parts.size >= 2) parts[1] else todayStr.substring(5, 7)
                        } else todayStr.substring(5, 7)

                        var selectedYearForCustom by remember(customValue) { mutableStateOf(defaultCustomYear) }
                        var selectedMonthForCustom by remember(customValue) { mutableStateOf(defaultCustomMonth) }

                        val initStartDay: String
                        val initEndDay: String
                        if (customValue.contains("|")) {
                            val parts = customValue.split("|")
                            initStartDay = parts.getOrElse(0) { Helpers.getCurrentDate() }
                            initEndDay = parts.getOrElse(1) { Helpers.getCurrentDate() }
                        } else {
                            initStartDay = if (customValue.length == 10) customValue else Helpers.getCurrentDate()
                            initEndDay = if (customValue.length == 10) customValue else Helpers.getCurrentDate()
                        }

                        var selectedDayStart by remember(customValue) { mutableStateOf(initStartDay) }
                        var selectedDayEnd by remember(customValue) { mutableStateOf(initEndDay) }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Sub-chips for Custom period types
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                customFilterTypes.forEach { type ->
                                    val isSel = currentCustomType == type
                                    val label = when (type) {
                                        "يوم" -> "من تاريخ → إلى تاريخ"
                                        "شهر" -> "حسب الشهر"
                                        "سنة" -> "حسب السنة"
                                        else -> type
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) PalGreenNormal else PalBlackLight)
                                            .clickable {
                                                onCustomTypeChange(type)
                                                val newVal = when (type) {
                                                    "يوم" -> "$selectedDayStart|$selectedDayEnd"
                                                    "شهر" -> String.format(java.util.Locale.US, "%s-%02d", selectedYearForCustom, selectedMonthForCustom.toIntOrNull() ?: 1)
                                                    "سنة" -> selectedYearForCustom
                                                    else -> "$selectedDayStart|$selectedDayEnd"
                                                }
                                                onCustomValueChange(newVal)
                                            }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSel) Color.White else Color.Gray,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Divider(color = PalBlackLight, thickness = 0.5.dp)

                            when (currentCustomType) {
                                "يوم" -> {
                                    // Start Date
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("من تاريخ (السنة-الشهر-اليوم):", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    try {
                                                        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                                        val date = sdf.parse(selectedDayStart) ?: java.util.Date()
                                                        val cal = Calendar.getInstance()
                                                        cal.time = date
                                                        cal.add(Calendar.DAY_OF_YEAR, -1)
                                                        selectedDayStart = sdf.format(cal.time)
                                                        onCustomValueChange("$selectedDayStart|$selectedDayEnd")
                                                    } catch (e: Exception) {}
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(Icons.Default.ChevronRight, contentDescription = "السابق", tint = PalGreenLight)
                                            }

                                            OutlinedTextField(
                                                value = selectedDayStart,
                                                onValueChange = {
                                                    selectedDayStart = it
                                                    if (it.length == 10) {
                                                        onCustomValueChange("$it|$selectedDayEnd")
                                                    }
                                                },
                                                placeholder = { Text("yyyy-MM-dd", color = PalWhiteMuted) },
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = PalGreenLight,
                                                    unfocusedBorderColor = PalBlackLight,
                                                    focusedTextColor = PalWhitePure,
                                                    unfocusedTextColor = PalWhiteSoft,
                                                    focusedContainerColor = PalBlackDark,
                                                    unfocusedContainerColor = PalBlackDark
                                                ),
                                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(6.dp)
                                            )

                                            IconButton(
                                                onClick = {
                                                    try {
                                                        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                                        val date = sdf.parse(selectedDayStart) ?: java.util.Date()
                                                        val cal = Calendar.getInstance()
                                                        cal.time = date
                                                        cal.add(Calendar.DAY_OF_YEAR, 1)
                                                        selectedDayStart = sdf.format(cal.time)
                                                        onCustomValueChange("$selectedDayStart|$selectedDayEnd")
                                                    } catch (e: Exception) {}
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(Icons.Default.ChevronLeft, contentDescription = "التالي", tint = PalGreenLight)
                                            }
                                        }
                                    }

                                    // End Date
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("إلى تاريخ (السنة-الشهر-اليوم):", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    try {
                                                        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                                        val date = sdf.parse(selectedDayEnd) ?: java.util.Date()
                                                        val cal = Calendar.getInstance()
                                                        cal.time = date
                                                        cal.add(Calendar.DAY_OF_YEAR, -1)
                                                        selectedDayEnd = sdf.format(cal.time)
                                                        onCustomValueChange("$selectedDayStart|$selectedDayEnd")
                                                    } catch (e: Exception) {}
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(Icons.Default.ChevronRight, contentDescription = "السابق", tint = PalGreenLight)
                                            }

                                            OutlinedTextField(
                                                value = selectedDayEnd,
                                                onValueChange = {
                                                    selectedDayEnd = it
                                                    if (it.length == 10) {
                                                        onCustomValueChange("$selectedDayStart|$it")
                                                    }
                                                },
                                                placeholder = { Text("yyyy-MM-dd", color = PalWhiteMuted) },
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = PalGreenLight,
                                                    unfocusedBorderColor = PalBlackLight,
                                                    focusedTextColor = PalWhitePure,
                                                    unfocusedTextColor = PalWhiteSoft,
                                                    focusedContainerColor = PalBlackDark,
                                                    unfocusedContainerColor = PalBlackDark
                                                ),
                                                textStyle = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(6.dp)
                                            )

                                            IconButton(
                                                onClick = {
                                                    try {
                                                        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                                                        val date = sdf.parse(selectedDayEnd) ?: java.util.Date()
                                                        val cal = Calendar.getInstance()
                                                        cal.time = date
                                                        cal.add(Calendar.DAY_OF_YEAR, 1)
                                                        selectedDayEnd = sdf.format(cal.time)
                                                        onCustomValueChange("$selectedDayStart|$selectedDayEnd")
                                                    } catch (e: Exception) {}
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(Icons.Default.ChevronLeft, contentDescription = "التالي", tint = PalGreenLight)
                                            }
                                        }
                                    }
                                }
                                "شهر" -> {
                                    val years = listOf("2024", "2025", "2026", "2027", "2028", "2029", "2030")
                                    val arabicMonths = arrayOf(
                                        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
                                        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
                                    )
                                    val currentCustomYear = selectedYearForCustom
                                    val currentCustomMonthNum = selectedMonthForCustom.toIntOrNull() ?: 1

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("اختيار السنة للبحث:", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            years.forEach { y ->
                                                val isSel = currentCustomYear == y
                                                val bg = if (isSel) PalGreenNormal else PalBlackLight
                                                val fg = if (isSel) Color.White else Color.Gray
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(bg)
                                                        .clickable {
                                                            selectedYearForCustom = y
                                                            val newVal = String.format(java.util.Locale.US, "%s-%02d", y, currentCustomMonthNum)
                                                            onCustomValueChange(newVal)
                                                        }
                                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = y,
                                                        color = fg,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text("اختيار الشهر للبحث:", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            arabicMonths.forEachIndexed { idx, mName ->
                                                val mVal = idx + 1
                                                val isSel = currentCustomMonthNum == mVal
                                                val bg = if (isSel) PalGreenNormal else PalBlackLight
                                                val fg = if (isSel) Color.White else Color.Gray
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(bg)
                                                        .clickable {
                                                            selectedMonthForCustom = String.format(java.util.Locale.US, "%02d", mVal)
                                                            val newVal = String.format(java.util.Locale.US, "%s-%02d", currentCustomYear, mVal)
                                                            onCustomValueChange(newVal)
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "$mName (${idx + 1})",
                                                        color = fg,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                "سنة" -> {
                                    val years = listOf("2024", "2025", "2026", "2027", "2028", "2029", "2030")
                                    val currentCustomYear = selectedYearForCustom

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("اختيار السنة للبحث الكلي:", color = PalWhiteSoft, fontSize = 10.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            years.forEach { y ->
                                                val isSel = currentCustomYear == y
                                                val bg = if (isSel) PalGreenNormal else PalBlackLight
                                                val fg = if (isSel) Color.White else Color.Gray
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(bg)
                                                        .clickable {
                                                            selectedYearForCustom = y
                                                            onCustomValueChange(y)
                                                        }
                                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = y,
                                                        color = fg,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
