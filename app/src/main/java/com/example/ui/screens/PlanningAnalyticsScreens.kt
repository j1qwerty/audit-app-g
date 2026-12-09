package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditEntity
import com.example.data.DepartmentEntity
import com.example.data.FindingEntity
import com.example.data.FlaggedTransactionEntity
import com.example.data.NotificationEntity
import com.example.data.ObservationEntity
import com.example.data.TeamEntity
import com.example.data.UserEntity
import com.example.ui.components.AuditCard
import com.example.ui.components.AuditProgressBar
import com.example.ui.components.CircularGaugeRing
import com.example.ui.components.CodePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormatUtils
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpotlightKpiCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.auditFilterChipColors
import com.example.ui.components.isDarkSurface
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle

// =========================================================================
// 1. AUDIT PLANNING & QUARTERLY CALENDAR SCREEN
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanningScreen(
    audits: List<AuditEntity>,
    departments: List<DepartmentEntity>,
    users: List<UserEntity>,
    canCreateAudit: Boolean,
    onOpenAudit: (String) -> Unit,
    onCreateAudit: (String, String, DepartmentEntity, String, UserEntity, Double) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val dark = isDarkSurface()
    var showScheduleSheet by remember { mutableStateOf(false) }

    val quarters = remember(audits) {
        listOf(
            QuarterSummary(
                label = "Q1 · Apr–Jun",
                sub = "Completed Cycle",
                audits = audits.filter { it.status == "Closed" || it.startDate.contains("Jun") },
                accent = AuditStatusColors.Success
            ),
            QuarterSummary(
                label = "Q2 · Jul–Sep",
                sub = "Reporting & Review",
                audits = audits.filter { it.startDate.contains("Aug") || it.startDate.contains("Sep") },
                accent = AuditStatusColors.Info
            ),
            QuarterSummary(
                label = "Q3 · Oct–Dec",
                sub = "Active Fieldwork",
                audits = audits.filter { it.startDate.contains("Oct") || it.startDate.contains("Nov") || it.startDate.contains("Dec") },
                accent = AuditStatusColors.Purple
            ),
            QuarterSummary(
                label = "Q4 · Jan–Mar",
                sub = "Upcoming Pipeline",
                audits = audits.filter { it.startDate.contains("Jan") || it.startDate.contains("Feb") },
                accent = AuditStatusColors.Warning
            )
        )
    }

    val workload = remember(audits, users) {
        val officers = users.filter { it.role in listOf("senior", "junior") }
        officers.map { officer ->
            val assigned = audits.filter {
                it.leadAuditorId == officer.id || it.teamSummary.contains(officer.name, ignoreCase = true)
            }
            val totalDays = assigned.sumOf { it.estimatedDays }.coerceAtMost(240)
            Triple(officer, assigned.size, totalDays)
        }.sortedByDescending { it.third }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, tonalElevation = 0.dp) {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Audit Planning", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "FY 2026-27 Annual Programme · ${audits.size} audits",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("planning_back_btn")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                }
            }
        },
        floatingActionButton = {
            if (canCreateAudit) {
                FloatingActionButton(
                    onClick = { showScheduleSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("planning_schedule_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Schedule Audit")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Horizontal Q1-Q4 Calendar Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(
                        title = "Quarterly Audit Calendar",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.testTag("planning_quarters_row")
                    ) {
                        items(quarters) { q ->
                            val avg = if (q.audits.isEmpty()) 0 else q.audits.map { it.progress }.average().toInt()
                            val totalDays = q.audits.sumOf { it.estimatedDays }
                            val totalBudget = q.audits.sumOf { it.allocatedBudgetLakh }
                            AuditCard(
                                shape = RoundedCornerShape(18.dp),
                                elevation = 7.dp,
                                borderColor = q.accent.copy(alpha = 0.35f),
                                shadowTint = if (dark) Color.Black else q.accent,
                                modifier = Modifier.width(214.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                q.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                q.sub,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        CircularGaugeRing(
                                            progress = avg / 100f,
                                            color = q.accent,
                                            centerText = "$avg%",
                                            size = 42.dp,
                                            strokeWidth = 4.5.dp
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("${q.audits.size}", style = MonoMetricStyle.copy(fontSize = 18.sp), color = q.accent)
                                            Text("Audits", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("$totalDays d", style = MonoCodeStyle, fontWeight = FontWeight.Bold)
                                            Text(FormatUtils.formatAmountLakh(totalBudget), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Risk-Based Prioritisation Queue
            item {
                SectionHeader(
                    title = "Risk-Based Prioritisation",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(audits.sortedByDescending { it.riskScore }.take(6), key = { it.id }) { audit ->
                AuditCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = 6.dp,
                    onClick = { onOpenAudit(audit.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val riskColor = when {
                            audit.riskScore >= 80 -> if (dark) AuditStatusColors.DangerOnDark else AuditStatusColors.Danger
                            audit.riskScore >= 65 -> if (dark) AuditStatusColors.WarningOnDark else AuditStatusColors.Warning
                            else -> if (dark) AuditStatusColors.InfoOnDark else AuditStatusColors.Info
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(riskColor.copy(alpha = if (dark) 0.22f else 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${audit.riskScore}",
                                style = MonoMetricStyle.copy(fontSize = 16.sp),
                                color = riskColor
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                CodePill(audit.code)
                                StatusBadge(audit.status)
                            }
                            Text(audit.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${audit.startDate} → ${audit.endDate} · ${audit.estimatedDays} officer-days",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Officer Workload Distribution
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeader(title = "Officer Workload Allocation")
                    AuditCard(
                        shape = RoundedCornerShape(16.dp),
                        elevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            workload.take(6).forEach { (officer, count, days) ->
                                val pct = ((days / 200f) * 100).toInt().coerceIn(8, 100)
                                val barColor = when {
                                    pct >= 85 -> AuditStatusColors.Danger
                                    pct >= 65 -> AuditStatusColors.Warning
                                    else -> AuditStatusColors.Success
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "${officer.name} (${officer.roleLabel.substringBefore(" ")})",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            "$count audits · $days d",
                                            style = MonoCodeStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AuditProgressBar(progressPercent = pct, color = barColor)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showScheduleSheet && departments.isNotEmpty() && users.isNotEmpty()) {
        QuickScheduleAuditSheet(
            departments = departments,
            users = users,
            onDismiss = { showScheduleSheet = false },
            onSubmit = { title, type, dept, priority, lead, budget ->
                onCreateAudit(title, type, dept, priority, lead, budget)
                showScheduleSheet = false
            }
        )
    }
}

private data class QuarterSummary(
    val label: String,
    val sub: String,
    val audits: List<AuditEntity>,
    val accent: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickScheduleAuditSheet(
    departments: List<DepartmentEntity>,
    users: List<UserEntity>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, DepartmentEntity, String, UserEntity, Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Financial") }
    var selectedPriority by remember { mutableStateOf("High") }
    var selectedDeptIdx by remember { mutableIntStateOf(0) }
    val leads = remember(users) { users.filter { it.role in listOf("senior", "cao") }.ifEmpty { users } }
    var selectedLeadIdx by remember { mutableIntStateOf(0) }
    var budgetText by remember { mutableStateOf("8.5") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Schedule New Audit", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Audit Title") },
                placeholder = { Text("e.g., Compliance Audit of Procurement Wing") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Audit Type", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Financial", "Performance", "Compliance", "IT", "Forensic")) { t ->
                    FilterChip(selected = selectedType == t, onClick = { selectedType = t }, label = { Text(t) })
                }
            }
            Text("Department", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(departments.size) { idx ->
                    FilterChip(
                        selected = selectedDeptIdx == idx,
                        onClick = { selectedDeptIdx = idx },
                        label = { Text(departments[idx].code) }
                    )
                }
            }
            Text("Priority & Lead Auditor", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Critical", "High", "Medium", "Low")) { p ->
                    FilterChip(selected = selectedPriority == p, onClick = { selectedPriority = p }, label = { Text(p) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(leads.size) { idx ->
                    FilterChip(
                        selected = selectedLeadIdx == idx,
                        onClick = { selectedLeadIdx = idx },
                        label = { Text(leads[idx].name.substringBefore(" ")) }
                    )
                }
            }
            OutlinedTextField(
                value = budgetText,
                onValueChange = { budgetText = it },
                label = { Text("Budget Allocation (₹ Lakh)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val dept = departments[selectedDeptIdx.coerceIn(0, departments.lastIndex)]
                    val lead = leads[selectedLeadIdx.coerceIn(0, leads.lastIndex)]
                    onSubmit(
                        title.ifBlank { "$selectedType Audit of ${dept.name}" },
                        selectedType,
                        dept,
                        selectedPriority,
                        lead,
                        budgetText.toDoubleOrNull() ?: 8.5
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Add to Annual Plan")
            }
        }
    }
}

// =========================================================================
// 2. ANALYTICS, 5x5 RISK HEATMAP & PFMS FLAGGED PAYMENTS SCREEN
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    departments: List<DepartmentEntity>,
    audits: List<AuditEntity>,
    findings: List<FindingEntity>,
    flaggedTransactions: List<FlaggedTransactionEntity>,
    canReviewAnomalies: Boolean,
    onReviewTransaction: (FlaggedTransactionEntity, Boolean, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val dark = isDarkSurface()
    var selectedTab by remember { mutableIntStateOf(0) }
    var txnFilter by remember { mutableStateOf("All") }
    var activeTxn by remember { mutableStateOf<FlaggedTransactionEntity?>(null) }
    var selectedHeatCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val pendingTxns = remember(flaggedTransactions) {
        flaggedTransactions.filter { it.reviewStatus == "Pending review" }
    }
    val acceptedTxns = remember(flaggedTransactions) {
        flaggedTransactions.filter { it.reviewStatus == "Accepted" }
    }
    val totalFlaggedLakh = remember(flaggedTransactions) { flaggedTransactions.sumOf { it.amountLakh } }

    val filteredTxns = remember(flaggedTransactions, txnFilter) {
        when (txnFilter) {
            "Pending" -> flaggedTransactions.filter { it.reviewStatus == "Pending review" }
            "Accepted" -> flaggedTransactions.filter { it.reviewStatus == "Accepted" }
            "False Positive" -> flaggedTransactions.filter { it.reviewStatus.startsWith("Rejected") }
            else -> flaggedTransactions
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, tonalElevation = 0.dp) {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Analytics & Risk Center", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "5×5 Matrix · PFMS Payment Anomalies",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("analytics_back_btn")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val segColors = SegmentedButtonDefaults.colors(
                    inactiveContainerColor = MaterialTheme.colorScheme.surface,
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                listOf("PFMS Anomalies", "5×5 Heatmap", "Benchmarking").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                        colors = segColors,
                        modifier = Modifier.testTag("analytics_tab_$idx")
                    ) {
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Horizontal KPI Strip
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    SpotlightKpiCard(
                                        title = "Flagged Volume",
                                        value = FormatUtils.formatAmountLakh(totalFlaggedLakh),
                                        subtitle = "${flaggedTransactions.size} alerts",
                                        badgeLabel = "PFMS/RTGS",
                                        icon = Icons.Rounded.Analytics,
                                        accentColor = if (dark) AuditStatusColors.RoseOnDark else AuditStatusColors.Rose,
                                        sparkline = listOf(42f, 48f, 64f, 86f, 145f, 250f),
                                        onClick = { txnFilter = "All" }
                                    )
                                }
                                item {
                                    SpotlightKpiCard(
                                        title = "Pending Triage",
                                        value = "${pendingTxns.size}",
                                        subtitle = "need remark",
                                        badgeLabel = "Action Req",
                                        icon = Icons.Rounded.ReportProblem,
                                        accentColor = if (dark) AuditStatusColors.WarningOnDark else AuditStatusColors.WarningDark,
                                        ringProgress = if (flaggedTransactions.isEmpty()) 0f else (flaggedTransactions.size - pendingTxns.size).toFloat() / flaggedTransactions.size,
                                        ringLabel = "${flaggedTransactions.size - pendingTxns.size}/${flaggedTransactions.size}",
                                        onClick = { txnFilter = "Pending" }
                                    )
                                }
                                item {
                                    SpotlightKpiCard(
                                        title = "Confirmed Alerts",
                                        value = "${acceptedTxns.size}",
                                        subtitle = "escalated",
                                        badgeLabel = "Accepted",
                                        icon = Icons.Rounded.VerifiedUser,
                                        accentColor = if (dark) AuditStatusColors.SuccessOnDark else AuditStatusColors.SuccessDark,
                                        onClick = { txnFilter = "Accepted" }
                                    )
                                }
                            }
                        }

                        // Filter Chips
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(listOf("All", "Pending", "Accepted", "False Positive")) { filter ->
                                    FilterChip(
                                        selected = txnFilter == filter,
                                        onClick = { txnFilter = filter },
                                        label = { Text(filter) },
                                        colors = auditFilterChipColors()
                                    )
                                }
                            }
                        }

                        items(filteredTxns, key = { it.id }) { txn ->
                            AuditCard(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = 6.dp,
                                borderColor = if (txn.riskScore >= 88) AuditStatusColors.Danger.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outline,
                                onClick = { activeTxn = txn }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            CodePill(txn.refNo)
                                            StatusBadge(txn.mode)
                                            if (txn.syncState == "PENDING") StatusBadge("Queued")
                                        }
                                        Text(
                                            text = FormatUtils.formatAmountLakh(txn.amountLakh),
                                            style = MonoMetricStyle.copy(fontSize = 16.sp),
                                            color = if (dark) AuditStatusColors.DangerOnDark else AuditStatusColors.DangerDark
                                        )
                                    }
                                    Text(
                                        text = "${txn.vendor} · ${txn.departmentName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = txn.anomalyReason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusBadge(label = txn.reviewStatus, showDot = true)
                                        Text(
                                            text = "Risk ${txn.riskScore}/100 · ${txn.date}",
                                            style = MonoCodeStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (txn.reviewNote.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = "${txn.reviewedBy ?: "Reviewer"}: ${txn.reviewNote}",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // 5x5 Interactive Risk Heatmap
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            AuditCard(
                                shape = RoundedCornerShape(18.dp),
                                elevation = 6.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("5×5 Audit Risk Matrix", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Likelihood (vertical) × Financial & Governance Impact (horizontal). Tap any cell to inspect mapped departments.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        for (row in 5 downTo 1) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "L$row",
                                                    style = MonoCodeStyle,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.width(24.dp)
                                                )
                                                for (col in 1..5) {
                                                    val score = row * col * 4
                                                    val cellDepts = departments.filter { d ->
                                                        val l = ((d.riskScore / 20) + 1).coerceIn(1, 5)
                                                        val c = when {
                                                            d.annualBudgetCrore >= 4000 -> 5
                                                            d.annualBudgetCrore >= 2500 -> 4
                                                            d.annualBudgetCrore >= 1800 -> 3
                                                            d.annualBudgetCrore >= 800 -> 2
                                                            else -> 1
                                                        }
                                                        l == row && c == col
                                                    }
                                                    val cellColor = when {
                                                        score >= 64 -> AuditStatusColors.Danger
                                                        score >= 36 -> AuditStatusColors.Warning
                                                        score >= 16 -> AuditStatusColors.Info
                                                        else -> AuditStatusColors.Success
                                                    }
                                                    val isSelected = selectedHeatCell == (row to col)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .aspectRatio(1.1f)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(
                                                                cellColor.copy(
                                                                    alpha = if (cellDepts.isNotEmpty()) 0.85f else if (dark) 0.22f else 0.16f
                                                                )
                                                            )
                                                            .clickable { selectedHeatCell = row to col },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Text(
                                                                text = if (cellDepts.isNotEmpty()) "${cellDepts.size}" else "·",
                                                                style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                                                                color = if (cellDepts.isNotEmpty()) Color.White
                                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                            if (isSelected) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(5.dp)
                                                                        .clip(CircleShape)
                                                                        .background(Color.White)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 30.dp),
                                            horizontalArrangement = Arrangement.SpaceAround
                                        ) {
                                            listOf("I1", "I2", "I3", "I4", "I5").forEach { lbl ->
                                                Text(lbl, style = MonoCodeStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        selectedHeatCell?.let { (r, c) ->
                            val matched = departments.filter { d ->
                                val l = ((d.riskScore / 20) + 1).coerceIn(1, 5)
                                val col = when {
                                    d.annualBudgetCrore >= 4000 -> 5
                                    d.annualBudgetCrore >= 2500 -> 4
                                    d.annualBudgetCrore >= 1800 -> 3
                                    d.annualBudgetCrore >= 800 -> 2
                                    else -> 1
                                }
                                l == r && col == c
                            }
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            "Selected Cell: Likelihood L$r × Impact I$c",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        if (matched.isEmpty()) {
                                            Text(
                                                "No departments currently sit in this exact risk band.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        } else {
                                            matched.forEach { d ->
                                                Text(
                                                    "• ${d.name} (${d.code}) — Risk ${d.riskScore}/100 · Budget ₹${d.annualBudgetCrore.toInt()} Cr",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Department Benchmarking
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(departments, key = { it.id }) { dept ->
                            val deptFindings = findings.filter { it.departmentId == dept.id && it.status !in listOf("Resolved", "Closed") }
                            val deptAudits = audits.filter { it.departmentId == dept.id }
                            val exposure = deptFindings.sumOf { it.amountLakh }
                            AuditCard(
                                shape = RoundedCornerShape(16.dp),
                                elevation = 6.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            CodePill(dept.code)
                                            Text(dept.name, style = MaterialTheme.typography.titleSmall)
                                        }
                                        Text(
                                            "${dept.riskScore}/100",
                                            style = MonoCodeStyle,
                                            fontWeight = FontWeight.Bold,
                                            color = if (dept.riskScore >= 80) AuditStatusColors.Danger else AuditStatusColors.Warning
                                        )
                                    }
                                    AuditProgressBar(
                                        progressPercent = dept.riskScore,
                                        color = if (dept.riskScore >= 80) AuditStatusColors.Danger else if (dept.riskScore >= 65) AuditStatusColors.Warning else AuditStatusColors.Info
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${deptAudits.size} audits · ${deptFindings.size} open findings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(FormatUtils.formatAmountLakh(exposure), style = MonoCodeStyle, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeTxn?.let { txn ->
        FlaggedTransactionReviewSheet(
            txn = txn,
            canReview = canReviewAnomalies,
            onDismiss = { activeTxn = null },
            onSubmit = { accept, note ->
                onReviewTransaction(txn, accept, note)
                activeTxn = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlaggedTransactionReviewSheet(
    txn: FlaggedTransactionEntity,
    canReview: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Boolean, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var note by remember { mutableStateOf(txn.reviewNote) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CodePill(txn.refNo)
                StatusBadge(txn.reviewStatus)
            }
            Text(txn.vendor, style = MaterialTheme.typography.titleLarge)
            Text(
                "${txn.departmentName} · ${FormatUtils.formatAmountLakh(txn.amountLakh)} via ${txn.mode} on ${txn.date}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Automated Detection Reason", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(txn.anomalyReason, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (canReview) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Audit Reviewer Remarks (required)") },
                    placeholder = { Text("Document verification basis or linked finding reference...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSubmit(false, note.ifBlank { "Verified genuine against voucher & rate contract." }) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("False Positive")
                    }
                    Button(
                        onClick = { onSubmit(true, note.ifBlank { "Accepted anomaly for formal audit para / requisition." }) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Danger)
                    ) {
                        Text("Accept Alert")
                    }
                }
            } else {
                Text(
                    "Your current role has read-only access to PFMS anomaly reviews.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// =========================================================================
// 3. WORK INBOX & ACTIONABLE NOTIFICATIONS SCREEN
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkInboxScreen(
    notifications: List<NotificationEntity>,
    findings: List<FindingEntity>,
    observations: List<ObservationEntity>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onNavigateTarget: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val dark = isDarkSurface()
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val overdueFindings = remember(findings) { findings.count { it.dueDate.contains("Overdue") } }
    val escalatedObs = remember(observations) { observations.count { it.status == "Escalated" } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, tonalElevation = 0.dp) {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Work Inbox", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "$unreadCount unread alerts · $overdueFindings overdue findings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("inbox_back_btn")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        },
                        actions = {
                            if (unreadCount > 0) {
                                TextButton(onClick = onMarkAllRead, modifier = Modifier.testTag("inbox_mark_all_btn")) {
                                    Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Read all")
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InboxCountChip("Unread", unreadCount, AuditStatusColors.Purple, Modifier.weight(1f))
                    InboxCountChip("Overdue", overdueFindings, AuditStatusColors.Danger, Modifier.weight(1f))
                    InboxCountChip("Escalated", escalatedObs, AuditStatusColors.WarningDark, Modifier.weight(1f))
                }
            }

            if (notifications.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inbox,
                        title = "Inbox is clear",
                        subtitle = "No notifications or pending tasks at the moment."
                    )
                }
            } else {
                items(notifications, key = { it.id }) { notif ->
                    val (accent, icon) = when (notif.type) {
                        "Escalation" -> (if (dark) AuditStatusColors.DangerOnDark else AuditStatusColors.Danger) to Icons.Rounded.WarningAmber
                        "Finding" -> (if (dark) AuditStatusColors.RoseOnDark else AuditStatusColors.Rose) to Icons.Rounded.ErrorOutline
                        "Deadline" -> (if (dark) AuditStatusColors.WarningOnDark else AuditStatusColors.WarningDark) to Icons.Rounded.Schedule
                        "Review" -> (if (dark) AuditStatusColors.InfoOnDark else AuditStatusColors.Info) to Icons.Rounded.Analytics
                        else -> (if (dark) AuditStatusColors.PurpleOnDark else AuditStatusColors.Purple) to Icons.Rounded.NotificationsActive
                    }

                    AuditCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = if (!notif.isRead) 7.dp else 4.dp,
                        containerColor = if (!notif.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        borderColor = if (!notif.isRead) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline,
                        onClick = {
                            onMarkRead(notif.id)
                            onNavigateTarget(notif.targetModule)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = if (dark) 0.24f else 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (!notif.isRead) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(accent)
                                            )
                                        }
                                        Text(
                                            notif.type,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        notif.timestamp,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    notif.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (!notif.isRead) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    notif.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InboxCountChip(label: String, count: Int, accent: Color, modifier: Modifier = Modifier) {
    AuditCard(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        elevation = 5.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$count", style = MonoMetricStyle.copy(fontSize = 20.sp), color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// =========================================================================
// 4. AUDIT TEAMS MANAGEMENT SCREEN
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamsScreen(
    teams: List<TeamEntity>,
    canManageTeams: Boolean,
    onToggleTeamStatus: (TeamEntity) -> Unit,
    onCreateTeam: (String, String, String, Int, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showCreateSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, tonalElevation = 0.dp) {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Audit Teams", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${teams.count { it.status == "Active" }} active · ${teams.sumOf { it.memberCount }} officer assignments",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("teams_back_btn")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                }
            }
        },
        floatingActionButton = {
            if (canManageTeams) {
                FloatingActionButton(
                    onClick = { showCreateSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("teams_create_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create Team")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(teams, key = { it.id }) { team ->
                AuditCard(
                    shape = RoundedCornerShape(18.dp),
                    elevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(team.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        team.specialisation,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (canManageTeams) {
                                Switch(
                                    checked = team.status == "Active",
                                    onCheckedChange = { onToggleTeamStatus(team) }
                                )
                            } else {
                                StatusBadge(team.status)
                            }
                        }
                        Text(team.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = team.membersSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                CodePill("${team.memberCount} officers")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var name by remember { mutableStateOf("") }
        var lead by remember { mutableStateOf("Priya Yadav") }
        var spec by remember { mutableStateOf("Special Compliance Audit") }
        var members by remember { mutableStateOf("Priya Yadav (Lead), Amit Kumar") }
        var desc by remember { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { showCreateSheet = false }, sheetState = sheetState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Create Reusable Audit Team", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Team Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = lead, onValueChange = { lead = it }, label = { Text("Team Lead") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Specialisation") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = members, onValueChange = { members = it }, label = { Text("Members") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Scope / Mandate") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateTeam(name, lead, members, members.split(",").size, spec, desc)
                            showCreateSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Audit Team")
                }
            }
        }
    }
}
