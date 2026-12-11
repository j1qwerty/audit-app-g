package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.AuditNoticeReceiptEntity
import com.example.data.AuditTemplateEntity
import com.example.data.AuditeeEntity
import com.example.data.DepartmentEntity
import com.example.data.UserEntity
import com.example.ui.components.AuditCard
import com.example.ui.components.AuditProgressBar
import com.example.ui.components.CodePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpandableSearchFilterSortBar
import com.example.ui.components.FilterGroupSpec
import com.example.ui.components.ModuleTabSpec
import com.example.ui.components.ModuleTopTabs
import com.example.ui.components.PastelStatCard
import com.example.ui.components.PastelTone
import com.example.ui.components.StatusBadge
import com.example.ui.components.SwipeableTabContent
import com.example.ui.components.UserAvatar
import com.example.ui.components.auditFilterChipColors
import com.example.ui.components.auditSearchFieldColors
import com.example.ui.components.demoHighlight
import com.example.ui.components.formatAuditFrequency
import com.example.ui.components.isDarkSurface
import com.example.ui.components.parseDepartmentUnits
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle

private val AUDIT_TYPES = listOf("Financial", "Performance", "Compliance", "IT", "Forensic")
private val AUDIT_MODES = listOf("Standard", "Pre-audit", "Post-audit", "Concurrent", "Special")
private val AUDIT_FREQUENCIES = listOf("One-time", "Monthly", "Quarterly", "Yearly", "Custom")
private val AUDIT_PRIORITIES = listOf("Critical", "High", "Medium", "Low")
private val AUDITEE_CATEGORIES = listOf(
    "DDO / Treasury",
    "Works Division",
    "Health Store",
    "Autonomous Body",
    "Scheme Unit",
    "Revenue Unit",
    "IT Infrastructure"
)

data class PlanAuditPayload(
    val title: String,
    val type: String,
    val department: DepartmentEntity,
    val priority: String,
    val leadAuditor: UserEntity,
    val budgetLakh: Double,
    val unitName: String,
    val auditMode: String,
    val frequency: String,
    val customIntervalLabel: String,
    val startDate: String,
    val endDate: String,
    val estimatedDays: Int,
    val objectives: String,
    val scope: String,
    val templateId: String?,
    val requirePeriodicReturn: Boolean,
    val returnFrequency: String,
    val returnDueDate: String,
    val returnTitle: String,
    val returnInstructions: String
)

/**
 * Simplified 5-tab Audit Planning screen matching AuditManagement-g-main/src/pages/Planning.jsx:
 * 1. Annual Plan (with Office/Unit, Method, Frequency, Periodic Return pill, Notice Read Status, Edit/Delete)
 * 2. Audit Universe & Templates (4 pastel KPI cards + Audit Templates & Auditees CRUD + one-click Plan Audit)
 * 3. Calendar (Month & Year FY view with Dept & Office/Unit filters)
 * 4. Risk Assessment (Department risk breakdown + Recalculate)
 * 5. Resources (Officer workload + coverage/budget/duration stats)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlanningScreen(
    audits: List<AuditEntity>,
    departments: List<DepartmentEntity>,
    users: List<UserEntity>,
    auditees: List<AuditeeEntity>,
    auditTemplates: List<AuditTemplateEntity>,
    noticeReceipts: List<AuditNoticeReceiptEntity>,
    canCreateAudit: Boolean,
    onOpenAudit: (String) -> Unit,
    onCreateAudit: (PlanAuditPayload) -> Unit,
    onUpdateAudit: (AuditEntity) -> Unit,
    onDeleteAudit: (AuditEntity) -> Unit,
    onSaveAuditee: (AuditeeEntity, Boolean) -> Unit,
    onDeleteAuditee: (AuditeeEntity) -> Unit,
    onSaveTemplate: (AuditTemplateEntity, Boolean) -> Unit,
    onDeleteTemplate: (AuditTemplateEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0..4
    var showPlanAuditSheet by remember { mutableStateOf(false) }
    var editingAudit by remember { mutableStateOf<AuditEntity?>(null) }
    var deletingAudit by remember { mutableStateOf<AuditEntity?>(null) }
    var prefillTemplate by remember { mutableStateOf<AuditTemplateEntity?>(null) }
    var prefillAuditee by remember { mutableStateOf<AuditeeEntity?>(null) }

    // Tab 0 (Annual Plan) filters
    var planQuery by rememberSaveable { mutableStateOf("") }
    var planStatusFilter by rememberSaveable { mutableStateOf("All") }
    var planDeptFilter by rememberSaveable { mutableStateOf("All") }
    var planUnitFilter by rememberSaveable { mutableStateOf("All") }
    var planPriorityFilter by rememberSaveable { mutableStateOf("All") }
    var planSort by rememberSaveable { mutableStateOf("Risk (High-Low)") }

    // Tab 1 (Audit Universe & Templates) state
    var universeSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Audit Templates, 1 = Auditees
    var uniQuery by rememberSaveable { mutableStateOf("") }
    var uniDeptFilter by rememberSaveable { mutableStateOf("All") }
    var editingAuditee by remember { mutableStateOf<AuditeeEntity?>(null) }
    var showAuditeeSheet by remember { mutableStateOf(false) }
    var deletingAuditee by remember { mutableStateOf<AuditeeEntity?>(null) }
    var editingTemplate by remember { mutableStateOf<AuditTemplateEntity?>(null) }
    var showTemplateSheet by remember { mutableStateOf(false) }
    var deletingTemplate by remember { mutableStateOf<AuditTemplateEntity?>(null) }

    // Tab 2 (Calendar) filters
    var calendarMode by rememberSaveable { mutableStateOf("Month") } // Month, Year (FY)
    var calQuery by rememberSaveable { mutableStateOf("") }
    var calStatusFilter by rememberSaveable { mutableStateOf("All") }
    var calDeptFilter by rememberSaveable { mutableStateOf("All") }
    var calUnitFilter by rememberSaveable { mutableStateOf("All") }

    // Tab 3 (Risk Assessment) state
    var riskRecalcCount by remember { mutableIntStateOf(0) }
    var riskQuery by rememberSaveable { mutableStateOf("") }
    var riskBandFilter by rememberSaveable { mutableStateOf("All") }
    var riskSort by rememberSaveable { mutableStateOf("Risk Score (High-Low)") }

    // Tab 4 (Resources) state
    var resQuery by rememberSaveable { mutableStateOf("") }
    var resAvailFilter by rememberSaveable { mutableStateOf("All") }
    var resSort by rememberSaveable { mutableStateOf("Load (High-Low)") }

    val auditors = remember(users) {
        users.filter { it.role in listOf("director", "cao", "senior", "junior") }
    }
    val deptNames = remember(departments) { listOf("All") + departments.map { it.name }.distinct() }

    val topTabs = remember(audits.size, auditTemplates.size, auditees.size, departments.size, auditors.size) {
        listOf(
            ModuleTabSpec("annual_plan", "Annual Plan", audits.size),
            ModuleTabSpec("universe", "Universe & Templates", auditTemplates.size + auditees.size),
            ModuleTabSpec("calendar", "Calendar"),
            ModuleTabSpec("risk_assessment", "Risk Assessment", departments.size),
            ModuleTabSpec("resources", "Resources", auditors.size)
        )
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
                                    "FY 2025-26 · ${audits.size} audits · ${auditTemplates.size} templates · ${auditees.size} auditees",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
                    ModuleTopTabs(
                        tabs = topTabs,
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it }
                    )
                }
            }
        },
        floatingActionButton = {
            if (canCreateAudit && (selectedTab == 0 || selectedTab == 1)) {
                FloatingActionButton(
                    onClick = {
                        when {
                            selectedTab == 1 && universeSubTab == 0 -> {
                                editingTemplate = null
                                showTemplateSheet = true
                            }
                            selectedTab == 1 && universeSubTab == 1 -> {
                                editingAuditee = null
                                showAuditeeSheet = true
                            }
                            else -> {
                                editingAudit = null
                                prefillTemplate = null
                                prefillAuditee = null
                                showPlanAuditSheet = true
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .demoHighlight("planning_fab", RoundedCornerShape(16.dp))
                        .testTag("planning_primary_fab")
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = when {
                            selectedTab == 1 && universeSubTab == 0 -> "Create Audit Template"
                            selectedTab == 1 && universeSubTab == 1 -> "Add Auditee"
                            else -> "Plan New Audit"
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SwipeableTabContent(
                tabCount = topTabs.size,
                selectedIndex = selectedTab,
                onSelectIndex = { selectedTab = it },
                screenKey = "planning"
            ) { pageIndex ->
                when (pageIndex) {
                    // =========================================================
                    // TAB 0: ANNUAL PLAN
                    // =========================================================
                    0 -> {
                        val unitOptions = remember(departments, audits, planDeptFilter) {
                            val deptUnits = departments
                                .filter { planDeptFilter == "All" || it.name == planDeptFilter }
                                .flatMap { parseDepartmentUnits(it) }
                            val auditUnits = audits.map { it.unitName }.filter { it.isNotBlank() }
                            listOf("All") + (deptUnits + auditUnits).distinct().sorted()
                        }

                        val filteredPlan = remember(
                            audits, planQuery, planStatusFilter, planDeptFilter, planUnitFilter, planPriorityFilter, planSort
                        ) {
                            val list = audits.filter { a ->
                                val matchesQ = planQuery.isBlank() ||
                                    a.title.contains(planQuery, true) ||
                                    a.code.contains(planQuery, true) ||
                                    a.departmentName.contains(planQuery, true) ||
                                    a.unitName.contains(planQuery, true) ||
                                    a.leadAuditorName.contains(planQuery, true)
                                val matchesSt = planStatusFilter == "All" || a.status == planStatusFilter
                                val matchesDept = planDeptFilter == "All" || a.departmentName == planDeptFilter
                                val matchesUnit = planUnitFilter == "All" || a.unitName == planUnitFilter
                                val matchesPrio = planPriorityFilter == "All" || a.priority == planPriorityFilter
                                matchesQ && matchesSt && matchesDept && matchesUnit && matchesPrio
                            }
                            when (planSort) {
                                "Progress (High-Low)" -> list.sortedByDescending { it.progress }
                                "Start Date" -> list.sortedBy { it.startDate }
                                "Title (A-Z)" -> list.sortedBy { it.title }
                                else -> list.sortedByDescending { it.riskScore }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                val active = audits.count { it.status == "In Progress" || it.status == "Under Review" }
                                val planned = audits.count { it.status == "Planned" || it.status == "Scheduled" }
                                val completed = audits.count { it.status == "Completed" || it.status == "Closed" }
                                val recurring = audits.count { !it.frequency.equals("One-time", ignoreCase = true) }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PastelStatCard(
                                            label = "In Progress",
                                            value = "$active",
                                            icon = Icons.Rounded.PlayArrow,
                                            tone = PastelTone.Sky,
                                            modifier = Modifier.weight(1f)
                                        )
                                        PastelStatCard(
                                            label = "Scheduled",
                                            value = "$planned",
                                            icon = Icons.Rounded.Schedule,
                                            tone = PastelTone.Lavender,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PastelStatCard(
                                            label = "Recurring",
                                            value = "$recurring",
                                            icon = Icons.Rounded.EventRepeat,
                                            tone = PastelTone.Apricot,
                                            modifier = Modifier.weight(1f)
                                        )
                                        PastelStatCard(
                                            label = "Completed",
                                            value = "$completed",
                                            icon = Icons.Rounded.CheckCircle,
                                            tone = PastelTone.Mint,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            item {
                                ExpandableSearchFilterSortBar(
                                    summaryText = "${filteredPlan.size} of ${audits.size} planned audits",
                                    searchQuery = planQuery,
                                    onSearchChange = { planQuery = it },
                                    searchPlaceholder = "Search audit code, title, office/unit, lead…",
                                    filterGroups = listOf(
                                        FilterGroupSpec(
                                            label = "Lifecycle Status",
                                            options = listOf("All", "Planned", "Scheduled", "In Progress", "Under Review", "Completed"),
                                            selected = planStatusFilter,
                                            onSelect = { planStatusFilter = it }
                                        ),
                                        FilterGroupSpec(
                                            label = "Priority",
                                            options = listOf("All", "Critical", "High", "Medium", "Low"),
                                            selected = planPriorityFilter,
                                            onSelect = { planPriorityFilter = it }
                                        ),
                                        FilterGroupSpec(
                                            label = "Department",
                                            options = deptNames,
                                            selected = planDeptFilter,
                                            onSelect = {
                                                planDeptFilter = it
                                                planUnitFilter = "All"
                                            }
                                        ),
                                        FilterGroupSpec(
                                            label = "Office / Unit",
                                            options = unitOptions,
                                            selected = planUnitFilter,
                                            onSelect = { planUnitFilter = it }
                                        )
                                    ),
                                    sortOptions = listOf("Risk (High-Low)", "Progress (High-Low)", "Start Date", "Title (A-Z)"),
                                    selectedSort = planSort,
                                    defaultSort = "Risk (High-Low)",
                                    onSortSelect = { planSort = it },
                                    onResetAll = {
                                        planQuery = ""
                                        planStatusFilter = "All"
                                        planDeptFilter = "All"
                                        planUnitFilter = "All"
                                        planPriorityFilter = "All"
                                        planSort = "Risk (High-Low)"
                                    },
                                    testTagPrefix = "planning_plan"
                                )
                            }

                            if (filteredPlan.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        icon = Icons.Rounded.CalendarMonth,
                                        title = "No matching audits in Annual Plan",
                                        subtitle = "Reset filters or plan a new audit engagement."
                                    )
                                }
                            } else {
                                items(filteredPlan, key = { it.id }) { audit ->
                                    val recs = noticeReceipts.filter { it.auditId == audit.id }
                                    val readCnt = recs.count { it.readAt != null }
                                    val noticeStatusLabel = when {
                                        audit.intimationSentAt.isBlank() && recs.isEmpty() -> "Notice pending"
                                        recs.isNotEmpty() -> "Notice sent · $readCnt/${recs.size} read"
                                        else -> "Notice sent"
                                    }
                                    val canEditDelete = canCreateAudit && audit.status in listOf("Planned", "Scheduled")

                                    AuditCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("plan_audit_card_${audit.id}"),
                                        shape = RoundedCornerShape(16.dp),
                                        elevation = 6.dp,
                                        onClick = { onOpenAudit(audit.id) }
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
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    CodePill(audit.code)
                                                    StatusBadge(audit.status)
                                                    StatusBadge(audit.priority)
                                                }
                                                if (canEditDelete) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        IconButton(
                                                            onClick = {
                                                                editingAudit = audit
                                                                prefillTemplate = null
                                                                prefillAuditee = null
                                                                showPlanAuditSheet = true
                                                            },
                                                            modifier = Modifier.size(34.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Rounded.Edit,
                                                                contentDescription = "Edit planned audit",
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = { deletingAudit = audit },
                                                            modifier = Modifier.size(34.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Rounded.DeleteOutline,
                                                                contentDescription = "Delete planned audit",
                                                                tint = AuditStatusColors.Danger,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Text(audit.title, style = MaterialTheme.typography.titleMedium)

                                            Text(
                                                buildString {
                                                    append(audit.departmentName)
                                                    if (audit.unitName.isNotBlank()) append(" · ${audit.unitName}")
                                                    append(" · ${audit.type} (${audit.auditMode})")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                // Frequency pill
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                                        Text(
                                                            formatAuditFrequency(audit.frequency, audit.customIntervalLabel),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                }

                                                // Notice receipt status pill
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.Campaign,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(12.dp),
                                                            tint = if (recs.isNotEmpty() && readCnt == recs.size) AuditStatusColors.Success else AuditStatusColors.WarningDark
                                                        )
                                                        Text(
                                                            noticeStatusLabel,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }

                                                // Periodic Return linked badge
                                                if (!audit.periodicReturnId.isNullOrBlank()) {
                                                    StatusBadge("Periodic Return")
                                                }
                                            }

                                            AuditProgressBar(
                                                progressPercent = audit.progress,
                                                color = if (audit.progress >= 80) AuditStatusColors.Success else MaterialTheme.colorScheme.primary
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    "Lead: ${audit.leadAuditorName} · ${audit.startDate} → ${audit.endDate}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    "Risk ${audit.riskScore} · ${audit.progress}%",
                                                    style = MonoCodeStyle,
                                                    color = if (audit.riskScore >= 80) AuditStatusColors.Danger else MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }

                    // =========================================================
                    // TAB 1: AUDIT UNIVERSE & TEMPLATES (AuditUniverse.jsx)
                    // =========================================================
                    1 -> {
                        val recurringTplCount = auditTemplates.count { !it.frequency.equals("One-time", ignoreCase = true) }
                        val withReturnCount = auditTemplates.count { it.requirePeriodicReturn }

                        val filteredTemplates = remember(auditTemplates, uniQuery, uniDeptFilter) {
                            auditTemplates.filter { tpl ->
                                val matchesDept = uniDeptFilter == "All" || tpl.departmentName == uniDeptFilter
                                val matchesQ = uniQuery.isBlank() ||
                                    tpl.name.contains(uniQuery, true) ||
                                    tpl.departmentName.contains(uniQuery, true) ||
                                    tpl.unitName.contains(uniQuery, true) ||
                                    tpl.type.contains(uniQuery, true)
                                matchesDept && matchesQ
                            }
                        }

                        val filteredAuditees = remember(auditees, uniQuery, uniDeptFilter) {
                            auditees.filter { au ->
                                val matchesDept = uniDeptFilter == "All" || au.departmentName == uniDeptFilter
                                val matchesQ = uniQuery.isBlank() ||
                                    au.name.contains(uniQuery, true) ||
                                    au.code.contains(uniQuery, true) ||
                                    au.departmentName.contains(uniQuery, true) ||
                                    au.district.contains(uniQuery, true) ||
                                    au.unitName.contains(uniQuery, true)
                                matchesDept && matchesQ
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 4 Pastel KPI Cards (2 rows x 2 cols, non-scrolling)
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PastelStatCard(
                                            label = "Audit Templates",
                                            value = "${auditTemplates.size}",
                                            icon = Icons.Rounded.ContentCopy,
                                            tone = PastelTone.Lavender,
                                            selected = universeSubTab == 0,
                                            onClick = { universeSubTab = 0 },
                                            modifier = Modifier.weight(1f)
                                        )
                                        PastelStatCard(
                                            label = "Auditees",
                                            value = "${auditees.size}",
                                            icon = Icons.Rounded.AccountBalance,
                                            tone = PastelTone.Sky,
                                            selected = universeSubTab == 1,
                                            onClick = { universeSubTab = 1 },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PastelStatCard(
                                            label = "Recurring Templates",
                                            value = "$recurringTplCount",
                                            icon = Icons.Rounded.EventRepeat,
                                            tone = PastelTone.Apricot,
                                            modifier = Modifier.weight(1f)
                                        )
                                        PastelStatCard(
                                            label = "With Periodic Return",
                                            value = "$withReturnCount",
                                            icon = Icons.Rounded.Assignment,
                                            tone = PastelTone.Mint,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            // Segmented toggle: Audit Templates vs Auditees
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = universeSubTab == 0,
                                        onClick = { universeSubTab = 0 },
                                        label = { Text("Audit Templates (${auditTemplates.size})") },
                                        colors = auditFilterChipColors(),
                                        modifier = Modifier.demoHighlight("universe_templates_toggle", RoundedCornerShape(10.dp))
                                    )
                                    FilterChip(
                                        selected = universeSubTab == 1,
                                        onClick = { universeSubTab = 1 },
                                        label = { Text("Auditees (${auditees.size})") },
                                        colors = auditFilterChipColors(),
                                        modifier = Modifier.demoHighlight("universe_auditees_toggle", RoundedCornerShape(10.dp))
                                    )
                                }
                            }

                            item {
                                ExpandableSearchFilterSortBar(
                                    summaryText = if (universeSubTab == 0) {
                                        "${filteredTemplates.size} reusable audit templates"
                                    } else {
                                        "${filteredAuditees.size} auditees in register"
                                    },
                                    searchQuery = uniQuery,
                                    onSearchChange = { uniQuery = it },
                                    searchPlaceholder = if (universeSubTab == 0) "Search template, unit, type…" else "Search auditee name, code, district…",
                                    filterGroups = listOf(
                                        FilterGroupSpec(
                                            label = "Department",
                                            options = deptNames,
                                            selected = uniDeptFilter,
                                            onSelect = { uniDeptFilter = it }
                                        )
                                    ),
                                    onResetAll = {
                                        uniQuery = ""
                                        uniDeptFilter = "All"
                                    },
                                    testTagPrefix = "planning_universe"
                                )
                            }

                            if (universeSubTab == 0) {
                                if (filteredTemplates.isEmpty()) {
                                    item {
                                        EmptyStateCard(
                                            icon = Icons.Rounded.Layers,
                                            title = "No audit templates found",
                                            subtitle = "Create reusable templates (without dates or budget) to spin up recurring audits in one tap."
                                        )
                                    }
                                } else {
                                    items(filteredTemplates, key = { it.id }) { tpl ->
                                        AuditCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("template_card_${tpl.id}"),
                                            shape = RoundedCornerShape(16.dp),
                                            elevation = 6.dp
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
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        StatusBadge(tpl.type)
                                                        StatusBadge(tpl.priority)
                                                        StatusBadge(formatAuditFrequency(tpl.frequency, tpl.customIntervalLabel))
                                                    }
                                                    if (canCreateAudit) {
                                                        Row {
                                                            IconButton(
                                                                onClick = {
                                                                    editingTemplate = tpl
                                                                    showTemplateSheet = true
                                                                },
                                                                modifier = Modifier.size(34.dp)
                                                            ) {
                                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit template", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                            }
                                                            IconButton(
                                                                onClick = { deletingTemplate = tpl },
                                                                modifier = Modifier.size(34.dp)
                                                            ) {
                                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete template", tint = AuditStatusColors.Danger, modifier = Modifier.size(18.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                                Text(tpl.name, style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    buildString {
                                                        append(tpl.departmentName)
                                                        if (tpl.unitName.isNotBlank()) append(" · ${tpl.unitName}")
                                                        append(" · Method: ${tpl.auditMode}")
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (tpl.objectives.isNotBlank()) {
                                                    Text(
                                                        tpl.objectives,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        if (tpl.requirePeriodicReturn) "Includes ${tpl.returnFrequency} Return · Risk ${tpl.riskScore}"
                                                        else "Lead: ${tpl.leadAuditorName.ifBlank { "Unassigned" }} · Risk ${tpl.riskScore}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (canCreateAudit) {
                                                        Button(
                                                            onClick = {
                                                                editingAudit = null
                                                                prefillAuditee = null
                                                                prefillTemplate = tpl
                                                                showPlanAuditSheet = true
                                                            },
                                                            shape = RoundedCornerShape(10.dp),
                                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                            modifier = Modifier.demoHighlight("plan_from_template_btn", RoundedCornerShape(10.dp))
                                                        ) {
                                                            Text("Plan Audit", style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                if (filteredAuditees.isEmpty()) {
                                    item {
                                        EmptyStateCard(
                                            icon = Icons.Rounded.AccountBalance,
                                            title = "No auditees in register",
                                            subtitle = "Add auditable DDO offices, divisions, or stores to track coverage."
                                        )
                                    }
                                } else {
                                    items(filteredAuditees, key = { it.id }) { au ->
                                        AuditCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auditee_card_${au.id}"),
                                            shape = RoundedCornerShape(16.dp),
                                            elevation = 6.dp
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
                                                        CodePill(au.code)
                                                        StatusBadge(au.riskBand)
                                                        StatusBadge(au.defaultFrequency)
                                                    }
                                                    if (canCreateAudit) {
                                                        Row {
                                                            IconButton(
                                                                onClick = {
                                                                    editingAuditee = au
                                                                    showAuditeeSheet = true
                                                                },
                                                                modifier = Modifier.size(34.dp)
                                                            ) {
                                                                Icon(Icons.Rounded.Edit, contentDescription = "Edit auditee", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                            }
                                                            IconButton(
                                                                onClick = { deletingAuditee = au },
                                                                modifier = Modifier.size(34.dp)
                                                            ) {
                                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete auditee", tint = AuditStatusColors.Danger, modifier = Modifier.size(18.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                                Text(au.name, style = MaterialTheme.typography.titleMedium)
                                                Text(
                                                    buildString {
                                                        append(au.departmentName)
                                                        if (au.unitName.isNotBlank()) append(" · ${au.unitName}")
                                                        append(" · ${au.category} · ${au.district}")
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                AuditProgressBar(
                                                    progressPercent = au.riskScore,
                                                    color = if (au.riskScore >= 85) AuditStatusColors.Danger else if (au.riskScore >= 70) AuditStatusColors.Warning else AuditStatusColors.Info
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        "Contact: ${au.contactName.ifBlank { "Department Liaison" }} · Risk ${au.riskScore}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (canCreateAudit) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                editingAudit = null
                                                                prefillTemplate = null
                                                                prefillAuditee = au
                                                                showPlanAuditSheet = true
                                                            },
                                                            shape = RoundedCornerShape(10.dp),
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Text("Plan Audit", style = MaterialTheme.typography.labelMedium)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }

                    // =========================================================
                    // TAB 2: CALENDAR (Month & Year FY with Dept & Unit filters)
                    // =========================================================
                    2 -> {
                        val calUnitOptions = remember(departments, audits, calDeptFilter) {
                            val deptUnits = departments
                                .filter { calDeptFilter == "All" || it.name == calDeptFilter }
                                .flatMap { parseDepartmentUnits(it) }
                            listOf("All") + (deptUnits + audits.map { it.unitName }.filter { it.isNotBlank() }).distinct().sorted()
                        }
                        val calFilteredAudits = remember(audits, calQuery, calStatusFilter, calDeptFilter, calUnitFilter) {
                            audits.filter { a ->
                                val matchesSt = calStatusFilter == "All" || a.status == calStatusFilter
                                val matchesDept = calDeptFilter == "All" || a.departmentName == calDeptFilter
                                val matchesUnit = calUnitFilter == "All" || a.unitName == calUnitFilter
                                val matchesQ = calQuery.isBlank() ||
                                    a.title.contains(calQuery, true) ||
                                    a.code.contains(calQuery, true) ||
                                    a.departmentName.contains(calQuery, true) ||
                                    a.unitName.contains(calQuery, true)
                                matchesSt && matchesDept && matchesUnit && matchesQ
                            }
                        }

                        val months = listOf("Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec", "Jan", "Feb", "Mar")

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = calendarMode == "Month",
                                        onClick = { calendarMode = "Month" },
                                        label = { Text("Month Schedule") },
                                        colors = auditFilterChipColors()
                                    )
                                    FilterChip(
                                        selected = calendarMode == "Year (FY)",
                                        onClick = { calendarMode = "Year (FY)" },
                                        label = { Text("FY 2025-26 Overview") },
                                        colors = auditFilterChipColors()
                                    )
                                }
                            }
                            item {
                                ExpandableSearchFilterSortBar(
                                    summaryText = "${calFilteredAudits.size} scheduled engagements",
                                    searchQuery = calQuery,
                                    onSearchChange = { calQuery = it },
                                    searchPlaceholder = "Search calendar by code, title, office/unit…",
                                    filterGroups = listOf(
                                        FilterGroupSpec(
                                            label = "Status",
                                            options = listOf("All", "Planned", "Scheduled", "In Progress", "Under Review", "Completed"),
                                            selected = calStatusFilter,
                                            onSelect = { calStatusFilter = it }
                                        ),
                                        FilterGroupSpec(
                                            label = "Department",
                                            options = deptNames,
                                            selected = calDeptFilter,
                                            onSelect = {
                                                calDeptFilter = it
                                                calUnitFilter = "All"
                                            }
                                        ),
                                        FilterGroupSpec(
                                            label = "Office / Unit",
                                            options = calUnitOptions,
                                            selected = calUnitFilter,
                                            onSelect = { calUnitFilter = it }
                                        )
                                    ),
                                    onResetAll = {
                                        calQuery = ""
                                        calStatusFilter = "All"
                                        calDeptFilter = "All"
                                        calUnitFilter = "All"
                                    },
                                    testTagPrefix = "planning_calendar"
                                )
                            }

                            if (calendarMode == "Year (FY)") {
                                item {
                                    AuditCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = 6.dp) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("FY 2025-26 Monthly Audit Distribution", style = MaterialTheme.typography.titleMedium)
                                            months.chunked(4).forEach { rowMonths ->
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    rowMonths.forEach { m ->
                                                        val count = calFilteredAudits.count {
                                                            it.startDate.contains(m, ignoreCase = true) || it.endDate.contains(m, ignoreCase = true)
                                                        }
                                                        Surface(
                                                            modifier = Modifier.weight(1f),
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = if (count > 0) MaterialTheme.colorScheme.primaryContainer
                                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.padding(vertical = 8.dp),
                                                                horizontalAlignment = Alignment.CenterHorizontally
                                                            ) {
                                                                Text(m, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                                Text("$count", style = MonoCodeStyle, color = MaterialTheme.colorScheme.primary)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            items(calFilteredAudits, key = { "cal_${it.id}" }) { audit ->
                                AuditCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    elevation = 5.dp,
                                    onClick = { onOpenAudit(audit.id) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.width(72.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(audit.startDate.take(6), style = MonoCodeStyle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                Text("${audit.estimatedDays}d", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                CodePill(audit.code)
                                                StatusBadge(audit.status)
                                            }
                                            Text(audit.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                buildString {
                                                    append(audit.departmentName)
                                                    if (audit.unitName.isNotBlank()) append(" · ${audit.unitName}")
                                                    append(" · ${formatAuditFrequency(audit.frequency, audit.customIntervalLabel)}")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // =========================================================
                    // TAB 3: RISK ASSESSMENT
                    // =========================================================
                    3 -> {
                        val filteredDepts = remember(departments, riskQuery, riskBandFilter, riskSort, riskRecalcCount) {
                            val list = departments.filter { d ->
                                val score = (d.riskScore + (if (riskRecalcCount % 2 == 1) 1 else 0)).coerceAtMost(99)
                                val band = when {
                                    score >= 85 -> "Critical"
                                    score >= 70 -> "High"
                                    score >= 55 -> "Medium"
                                    else -> "Low"
                                }
                                val matchesQ = riskQuery.isBlank() || d.name.contains(riskQuery, true) || d.code.contains(riskQuery, true)
                                val matchesBand = riskBandFilter == "All" || band == riskBandFilter
                                matchesQ && matchesBand
                            }
                            when (riskSort) {
                                "Budget (High-Low)" -> list.sortedByDescending { it.annualBudgetCrore }
                                "Name (A-Z)" -> list.sortedBy { it.name }
                                else -> list.sortedByDescending { it.riskScore }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                OutlinedButton(
                                    onClick = { riskRecalcCount++ },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (riskRecalcCount == 0) "Recalculate Department Risk Scores"
                                        else "Risk Scores Recalculated (Run #$riskRecalcCount)"
                                    )
                                }
                            }
                            item {
                                ExpandableSearchFilterSortBar(
                                    summaryText = "${filteredDepts.size} of ${departments.size} departments scored",
                                    searchQuery = riskQuery,
                                    onSearchChange = { riskQuery = it },
                                    searchPlaceholder = "Search department or code…",
                                    filterGroups = listOf(
                                        FilterGroupSpec(
                                            label = "Risk Band",
                                            options = listOf("All", "Critical", "High", "Medium", "Low"),
                                            selected = riskBandFilter,
                                            onSelect = { riskBandFilter = it }
                                        )
                                    ),
                                    sortOptions = listOf("Risk Score (High-Low)", "Budget (High-Low)", "Name (A-Z)"),
                                    selectedSort = riskSort,
                                    defaultSort = "Risk Score (High-Low)",
                                    onSortSelect = { riskSort = it },
                                    onResetAll = {
                                        riskQuery = ""
                                        riskBandFilter = "All"
                                        riskSort = "Risk Score (High-Low)"
                                    },
                                    testTagPrefix = "planning_risk"
                                )
                            }
                            items(filteredDepts, key = { it.id }) { dept ->
                                val score = (dept.riskScore + (if (riskRecalcCount % 2 == 1) 1 else 0)).coerceAtMost(99)
                                val band = when {
                                    score >= 85 -> "Critical"
                                    score >= 70 -> "High"
                                    score >= 55 -> "Medium"
                                    else -> "Low"
                                }
                                val deptAudits = audits.count { it.departmentId == dept.id }
                                AuditCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = 6.dp) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                CodePill(dept.code)
                                                Text(dept.name, style = MaterialTheme.typography.titleSmall)
                                            }
                                            StatusBadge(band)
                                        }
                                        AuditProgressBar(
                                            progressPercent = score,
                                            color = if (score >= 85) AuditStatusColors.Danger else if (score >= 70) AuditStatusColors.Warning else AuditStatusColors.Success
                                        )
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Outlay ₹${dept.annualBudgetCrore} Cr · $deptAudits audits", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("$score / 100", style = MonoCodeStyle, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // =========================================================
                    // TAB 4: RESOURCES
                    // =========================================================
                    else -> {
                        val totalBudget = audits.sumOf { it.allocatedBudgetLakh }
                        val totalDays = audits.sumOf { it.estimatedDays }
                        val filteredAuditors = remember(auditors, audits, resQuery, resAvailFilter, resSort) {
                            val list = auditors.filter { u ->
                                val assigned = audits.count { it.leadAuditorId == u.id || it.leadAuditorName == u.name }
                                val avail = if (assigned >= 2) "High Load" else "Available"
                                val matchesQ = resQuery.isBlank() || u.name.contains(resQuery, true) || u.roleLabel.contains(resQuery, true)
                                val matchesAv = resAvailFilter == "All" || avail == resAvailFilter
                                matchesQ && matchesAv
                            }
                            when (resSort) {
                                "Name (A-Z)" -> list.sortedBy { it.name }
                                else -> list.sortedByDescending { u -> audits.count { it.leadAuditorId == u.id || it.leadAuditorName == u.name } }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PastelStatCard(
                                        label = "Auditors",
                                        value = "${auditors.size}",
                                        icon = Icons.Rounded.Person,
                                        tone = PastelTone.Periwinkle,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PastelStatCard(
                                        label = "Man-Days",
                                        value = "${totalDays}d",
                                        icon = Icons.Rounded.CalendarMonth,
                                        tone = PastelTone.Sky,
                                        modifier = Modifier.weight(1f)
                                    )
                                    PastelStatCard(
                                        label = "Budget",
                                        value = "₹${totalBudget.toInt()}L",
                                        icon = Icons.Rounded.AccountBalance,
                                        tone = PastelTone.Mint,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            item {
                                ExpandableSearchFilterSortBar(
                                    summaryText = "${filteredAuditors.size} audit officers",
                                    searchQuery = resQuery,
                                    onSearchChange = { resQuery = it },
                                    searchPlaceholder = "Search auditor name or role…",
                                    filterGroups = listOf(
                                        FilterGroupSpec(
                                            label = "Availability",
                                            options = listOf("All", "Available", "High Load"),
                                            selected = resAvailFilter,
                                            onSelect = { resAvailFilter = it }
                                        )
                                    ),
                                    sortOptions = listOf("Load (High-Low)", "Name (A-Z)"),
                                    selectedSort = resSort,
                                    defaultSort = "Load (High-Low)",
                                    onSortSelect = { resSort = it },
                                    onResetAll = {
                                        resQuery = ""
                                        resAvailFilter = "All"
                                        resSort = "Load (High-Low)"
                                    },
                                    testTagPrefix = "planning_resources"
                                )
                            }
                            items(filteredAuditors, key = { it.id }) { officer ->
                                val assigned = audits.count { it.leadAuditorId == officer.id || it.leadAuditorName == officer.name }
                                val loadPct = (assigned * 35).coerceIn(15, 100)
                                AuditCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = 6.dp) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        UserAvatar(name = officer.name, colorHex = officer.avatarColorHex, sizeDp = 42)
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(officer.name, style = MaterialTheme.typography.titleSmall)
                                                StatusBadge(if (assigned >= 2) "High Load" else "Available")
                                            }
                                            Text("${officer.roleLabel} · ${officer.district}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            AuditProgressBar(
                                                progressPercent = loadPct,
                                                color = if (loadPct >= 80) AuditStatusColors.Warning else AuditStatusColors.Success
                                            )
                                            Text("$assigned active lead assignment(s) · $loadPct% utilisation", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

    // =========================================================
    // SHEETS & DIALOGS
    // =========================================================

    if (showPlanAuditSheet && departments.isNotEmpty() && auditors.isNotEmpty()) {
        PlanAuditSheet(
            departments = departments,
            auditors = auditors,
            templates = auditTemplates,
            existingAudit = editingAudit,
            prefillTemplate = prefillTemplate,
            prefillAuditee = prefillAuditee,
            onDismiss = {
                showPlanAuditSheet = false
                editingAudit = null
                prefillTemplate = null
                prefillAuditee = null
            },
            onSaveNew = { payload ->
                onCreateAudit(payload)
                showPlanAuditSheet = false
                prefillTemplate = null
                prefillAuditee = null
            },
            onSaveEdit = { updated ->
                onUpdateAudit(updated)
                showPlanAuditSheet = false
                editingAudit = null
            }
        )
    }

    deletingAudit?.let { audit ->
        AlertDialog(
            onDismissRequest = { deletingAudit = null },
            title = { Text("Delete Planned Audit?") },
            text = { Text("Remove ${audit.code} — '${audit.title}' from the Annual Audit Plan?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAudit(audit)
                        deletingAudit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Danger)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deletingAudit = null }) { Text("Cancel") } }
        )
    }

    if (showAuditeeSheet && departments.isNotEmpty()) {
        AuditeeEditorSheet(
            departments = departments,
            existing = editingAuditee,
            onDismiss = {
                showAuditeeSheet = false
                editingAuditee = null
            },
            onSave = { item, isNew ->
                onSaveAuditee(item, isNew)
                showAuditeeSheet = false
                editingAuditee = null
            }
        )
    }

    deletingAuditee?.let { au ->
        AlertDialog(
            onDismissRequest = { deletingAuditee = null },
            title = { Text("Remove Auditee?") },
            text = { Text("Delete '${au.name}' (${au.code}) from the Auditee register?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAuditee(au)
                        deletingAuditee = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Danger)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deletingAuditee = null }) { Text("Cancel") } }
        )
    }

    if (showTemplateSheet && departments.isNotEmpty() && auditors.isNotEmpty()) {
        AuditTemplateEditorSheet(
            departments = departments,
            auditors = auditors,
            auditees = auditees,
            existing = editingTemplate,
            onDismiss = {
                showTemplateSheet = false
                editingTemplate = null
            },
            onSave = { item, isNew ->
                onSaveTemplate(item, isNew)
                showTemplateSheet = false
                editingTemplate = null
            }
        )
    }

    deletingTemplate?.let { tpl ->
        AlertDialog(
            onDismissRequest = { deletingTemplate = null },
            title = { Text("Delete Audit Template?") },
            text = { Text("Delete reusable template '${tpl.name}'? Existing audits planned from it will remain untouched.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTemplate(tpl)
                        deletingTemplate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Danger)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deletingTemplate = null }) { Text("Cancel") } }
        )
    }
}

// =========================================================================
// UPGRADED PLAN NEW AUDIT / EDIT AUDIT BOTTOM SHEET (PlanAuditModal)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PlanAuditSheet(
    departments: List<DepartmentEntity>,
    auditors: List<UserEntity>,
    templates: List<AuditTemplateEntity>,
    existingAudit: AuditEntity?,
    prefillTemplate: AuditTemplateEntity?,
    prefillAuditee: AuditeeEntity?,
    onDismiss: () -> Unit,
    onSaveNew: (PlanAuditPayload) -> Unit,
    onSaveEdit: (AuditEntity) -> Unit
) {
    val isEdit = existingAudit != null

    val initialDept = remember(existingAudit, prefillTemplate, prefillAuditee, departments) {
        val targetId = existingAudit?.departmentId ?: prefillTemplate?.departmentId ?: prefillAuditee?.departmentId
        departments.firstOrNull { it.id == targetId } ?: departments.first()
    }
    val initialLead = remember(existingAudit, prefillTemplate, auditors) {
        val targetId = existingAudit?.leadAuditorId ?: prefillTemplate?.leadAuditorId
        auditors.firstOrNull { it.id == targetId } ?: auditors.first()
    }

    var selectedTemplateId by remember { mutableStateOf(existingAudit?.templateId ?: prefillTemplate?.id) }
    var title by remember {
        mutableStateOf(
            existingAudit?.title
                ?: prefillTemplate?.let { "${it.name} — FY 2025-26" }
                ?: prefillAuditee?.let { "${it.name} Annual Audit" }
                ?: ""
        )
    }
    var selectedDept by remember { mutableStateOf(initialDept) }
    var unitName by remember {
        mutableStateOf(existingAudit?.unitName ?: prefillTemplate?.unitName ?: prefillAuditee?.unitName ?: "")
    }
    var type by remember { mutableStateOf(existingAudit?.type ?: prefillTemplate?.type ?: "Financial") }
    var auditMode by remember { mutableStateOf(existingAudit?.auditMode ?: prefillTemplate?.auditMode ?: "Standard") }
    var priority by remember { mutableStateOf(existingAudit?.priority ?: prefillTemplate?.priority ?: prefillAuditee?.riskBand ?: "High") }
    var selectedLead by remember { mutableStateOf(initialLead) }
    var frequency by remember { mutableStateOf(existingAudit?.frequency ?: prefillTemplate?.frequency ?: prefillAuditee?.defaultFrequency ?: "One-time") }
    var customIntervalLabel by remember { mutableStateOf(existingAudit?.customIntervalLabel ?: prefillTemplate?.customIntervalLabel ?: "Every 6 months") }
    var budgetStr by remember { mutableStateOf(existingAudit?.allocatedBudgetLakh?.toString() ?: "6.5") }
    var startDate by remember { mutableStateOf(existingAudit?.startDate ?: "15 Apr 2026") }
    var endDate by remember { mutableStateOf(existingAudit?.endDate ?: "30 May 2026") }
    var daysStr by remember { mutableStateOf(existingAudit?.estimatedDays?.toString() ?: "45") }
    var objectives by remember { mutableStateOf(existingAudit?.objectives ?: prefillTemplate?.objectives ?: "") }
    var scope by remember { mutableStateOf(existingAudit?.scope ?: prefillTemplate?.scope ?: "") }

    // Inline Periodic Return toggle (only on create)
    var requirePeriodicReturn by remember { mutableStateOf(prefillTemplate?.requirePeriodicReturn ?: false) }
    var returnFrequency by remember { mutableStateOf(prefillTemplate?.returnFrequency ?: "Quarterly") }
    var returnDueDate by remember { mutableStateOf("30 Jun 2026") }
    var returnTitle by remember { mutableStateOf(prefillTemplate?.returnTitle ?: "") }
    var returnInstructions by remember { mutableStateOf("Submit reconciliation statement, outstanding paras & recovery progress before due date.") }

    val availableUnits = remember(selectedDept) { parseDepartmentUnits(selectedDept) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isEdit) "Edit Planned Audit · ${existingAudit!!.code}" else "Plan New Audit Engagement",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Optional Load from Audit Template selector
            if (!isEdit && templates.isNotEmpty()) {
                Text("Load from Audit Template (optional)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedTemplateId == null,
                        onClick = { selectedTemplateId = null },
                        label = { Text("Blank") },
                        colors = auditFilterChipColors()
                    )
                    templates.forEach { tpl ->
                        FilterChip(
                            selected = selectedTemplateId == tpl.id,
                            onClick = {
                                selectedTemplateId = tpl.id
                                title = "${tpl.name} — FY 2025-26"
                                departments.firstOrNull { it.id == tpl.departmentId }?.let { selectedDept = it }
                                unitName = tpl.unitName
                                type = tpl.type
                                auditMode = tpl.auditMode
                                priority = tpl.priority
                                auditors.firstOrNull { it.id == tpl.leadAuditorId }?.let { selectedLead = it }
                                frequency = tpl.frequency
                                customIntervalLabel = tpl.customIntervalLabel.ifBlank { "Every 6 months" }
                                objectives = tpl.objectives
                                scope = tpl.scope
                                requirePeriodicReturn = tpl.requirePeriodicReturn
                                returnFrequency = tpl.returnFrequency
                                returnTitle = tpl.returnTitle
                            },
                            label = { Text(tpl.name.take(26)) },
                            colors = auditFilterChipColors()
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Audit Title") },
                placeholder = { Text("e.g., Treasury & PFMS Annual Compliance Audit") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = auditSearchFieldColors()
            )

            Text("Department", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                departments.forEach { dept ->
                    FilterChip(
                        selected = selectedDept.id == dept.id,
                        onClick = {
                            selectedDept = dept
                            unitName = ""
                        },
                        label = { Text(dept.name) },
                        colors = auditFilterChipColors()
                    )
                }
            }

            if (availableUnits.isNotEmpty()) {
                Text("Office / Unit (cascades from Department)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = unitName.isBlank(),
                        onClick = { unitName = "" },
                        label = { Text("Department-wide") },
                        colors = auditFilterChipColors()
                    )
                    availableUnits.forEach { u ->
                        FilterChip(
                            selected = unitName == u,
                            onClick = { unitName = u },
                            label = { Text(u) },
                            colors = auditFilterChipColors()
                        )
                    }
                }
            }

            Text("Audit Type", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_TYPES.forEach { t ->
                    FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) }, colors = auditFilterChipColors())
                }
            }

            Text("Audit Method", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_MODES.forEach { m ->
                    FilterChip(selected = auditMode == m, onClick = { auditMode = m }, label = { Text(m) }, colors = auditFilterChipColors())
                }
            }

            Text("Audit Frequency", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_FREQUENCIES.forEach { f ->
                    FilterChip(selected = frequency == f, onClick = { frequency = f }, label = { Text(f) }, colors = auditFilterChipColors())
                }
            }

            if (frequency == "Custom") {
                OutlinedTextField(
                    value = customIntervalLabel,
                    onValueChange = { customIntervalLabel = it },
                    label = { Text("Custom Recurrence Interval") },
                    placeholder = { Text("e.g., Every 6 months / Every 2 years") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = auditSearchFieldColors()
                )
            }
            if (frequency != "One-time") {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "Recurrence preview: ${formatAuditFrequency(frequency, customIntervalLabel)} cycle · Next scheduled window auto-calculated after $endDate.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Text("Priority & Lead Auditor", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_PRIORITIES.forEach { p ->
                    FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) }, colors = auditFilterChipColors())
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                auditors.forEach { u ->
                    FilterChip(selected = selectedLead.id == u.id, onClick = { selectedLead = u }, label = { Text(u.name) }, colors = auditFilterChipColors())
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Start Date") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = auditSearchFieldColors()
                )
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("End Date") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = auditSearchFieldColors()
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = budgetStr,
                    onValueChange = { budgetStr = it },
                    label = { Text("Budget (₹ Lakh)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = auditSearchFieldColors()
                )
                OutlinedTextField(
                    value = daysStr,
                    onValueChange = { daysStr = it },
                    label = { Text("Est. Days") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = auditSearchFieldColors()
                )
            }

            OutlinedTextField(
                value = objectives,
                onValueChange = { objectives = it },
                label = { Text("Audit Objectives (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = auditSearchFieldColors()
            )
            OutlinedTextField(
                value = scope,
                onValueChange = { scope = it },
                label = { Text("Audit Scope (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = auditSearchFieldColors()
            )

            // Inline Require Periodic Return from Department toggle
            if (!isEdit) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Require Periodic Return from Department", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Automatically creates a linked entry on the Periodic Returns register",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = requirePeriodicReturn, onCheckedChange = { requirePeriodicReturn = it })
                }

                if (requirePeriodicReturn) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Monthly", "Quarterly", "Half-Yearly", "Yearly", "Custom").forEach { rf ->
                            FilterChip(selected = returnFrequency == rf, onClick = { returnFrequency = rf }, label = { Text(rf) }, colors = auditFilterChipColors())
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = returnTitle,
                            onValueChange = { returnTitle = it },
                            label = { Text("Return Title") },
                            placeholder = { Text("e.g., Quarterly Voucher & ATR Return") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = auditSearchFieldColors()
                        )
                        OutlinedTextField(
                            value = returnDueDate,
                            onValueChange = { returnDueDate = it },
                            label = { Text("First Due Date") },
                            modifier = Modifier.width(130.dp),
                            singleLine = true,
                            colors = auditSearchFieldColors()
                        )
                    }
                    OutlinedTextField(
                        value = returnInstructions,
                        onValueChange = { returnInstructions = it },
                        label = { Text("Return Instructions") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = auditSearchFieldColors()
                    )
                }

                // Automatic Audit Intimation Notice Callout
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Automatic Audit Intimation Notice will dispatch immediately to ${selectedDept.name} coordinators with 4 automated reminder milestones (+1d, -7d, -1d, Audit day) and read-receipt tracking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val budget = budgetStr.toDoubleOrNull() ?: 6.0
                        val estDays = daysStr.toIntOrNull() ?: 45
                        if (isEdit && existingAudit != null) {
                            onSaveEdit(
                                existingAudit.copy(
                                    title = title.trim(),
                                    type = type,
                                    departmentId = selectedDept.id,
                                    departmentName = selectedDept.name,
                                    unitName = unitName,
                                    auditMode = auditMode,
                                    frequency = frequency,
                                    customIntervalLabel = if (frequency == "Custom") customIntervalLabel.trim() else "",
                                    priority = priority,
                                    leadAuditorId = selectedLead.id,
                                    leadAuditorName = selectedLead.name,
                                    startDate = startDate.trim(),
                                    endDate = endDate.trim(),
                                    allocatedBudgetLakh = budget,
                                    estimatedDays = estDays,
                                    objectives = objectives.trim().ifBlank { existingAudit.objectives },
                                    scope = scope.trim().ifBlank { existingAudit.scope }
                                )
                            )
                        } else {
                            onSaveNew(
                                PlanAuditPayload(
                                    title = title.trim(),
                                    type = type,
                                    department = selectedDept,
                                    priority = priority,
                                    leadAuditor = selectedLead,
                                    budgetLakh = budget,
                                    unitName = unitName,
                                    auditMode = auditMode,
                                    frequency = frequency,
                                    customIntervalLabel = if (frequency == "Custom") customIntervalLabel.trim() else "",
                                    startDate = startDate.trim(),
                                    endDate = endDate.trim(),
                                    estimatedDays = estDays,
                                    objectives = objectives.trim(),
                                    scope = scope.trim(),
                                    templateId = selectedTemplateId,
                                    requirePeriodicReturn = requirePeriodicReturn,
                                    returnFrequency = returnFrequency,
                                    returnDueDate = returnDueDate.trim(),
                                    returnTitle = returnTitle.trim(),
                                    returnInstructions = returnInstructions.trim()
                                )
                            )
                        }
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isEdit) "Save Changes" else "Plan & Dispatch Notice")
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// =========================================================================
// AUDITEE EDITOR SHEET (Simplified AuditeeEntity CRUD)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AuditeeEditorSheet(
    departments: List<DepartmentEntity>,
    existing: AuditeeEntity?,
    onDismiss: () -> Unit,
    onSave: (AuditeeEntity, Boolean) -> Unit
) {
    val isNew = existing == null
    var code by remember { mutableStateOf(existing?.code ?: "DDO-NEW-${(10..99).random()}") }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var selectedDept by remember { mutableStateOf(departments.firstOrNull { it.id == existing?.departmentId } ?: departments.first()) }
    var unitName by remember { mutableStateOf(existing?.unitName ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: AUDITEE_CATEGORIES.first()) }
    var district by remember { mutableStateOf(existing?.district ?: "Lucknow") }
    var contactName by remember { mutableStateOf(existing?.contactName ?: "") }
    var riskBand by remember { mutableStateOf(existing?.riskBand ?: "High") }
    var defaultFrequency by remember { mutableStateOf(existing?.defaultFrequency ?: "Yearly") }

    val availableUnits = remember(selectedDept) { parseDepartmentUnits(selectedDept) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (isNew) "Add Auditee to Register" else "Edit Auditee · ${existing!!.code}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code") }, modifier = Modifier.width(128.dp), singleLine = true, colors = auditSearchFieldColors())
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Auditee Name") }, modifier = Modifier.weight(1f), singleLine = true, colors = auditSearchFieldColors())
            }

            Text("Department", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                departments.forEach { d ->
                    FilterChip(selected = selectedDept.id == d.id, onClick = { selectedDept = d; unitName = "" }, label = { Text(d.name) }, colors = auditFilterChipColors())
                }
            }

            if (availableUnits.isNotEmpty()) {
                Text("Office / Unit", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    availableUnits.forEach { u ->
                        FilterChip(selected = unitName == u, onClick = { unitName = u }, label = { Text(u) }, colors = auditFilterChipColors())
                    }
                }
            }

            Text("Category", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDITEE_CATEGORIES.forEach { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) }, colors = auditFilterChipColors())
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("District") }, modifier = Modifier.weight(1f), singleLine = true, colors = auditSearchFieldColors())
                OutlinedTextField(value = contactName, onValueChange = { contactName = it }, label = { Text("Liaison Officer") }, modifier = Modifier.weight(1f), singleLine = true, colors = auditSearchFieldColors())
            }

            Text("Risk Band & Default Audit Frequency", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_PRIORITIES.forEach { r ->
                    FilterChip(selected = riskBand == r, onClick = { riskBand = r }, label = { Text(r) }, colors = auditFilterChipColors())
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_FREQUENCIES.forEach { f ->
                    FilterChip(selected = defaultFrequency == f, onClick = { defaultFrequency = f }, label = { Text(f) }, colors = auditFilterChipColors())
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
                Button(
                    onClick = {
                        val score = when (riskBand) {
                            "Critical" -> 90
                            "High" -> 78
                            "Medium" -> 62
                            else -> 45
                        }
                        val entity = AuditeeEntity(
                            id = existing?.id ?: "au_${System.currentTimeMillis()}",
                            code = code.trim(),
                            name = name.trim(),
                            departmentId = selectedDept.id,
                            departmentName = selectedDept.name,
                            unitName = unitName,
                            category = category,
                            district = district.trim(),
                            contactName = contactName.trim(),
                            riskBand = riskBand,
                            riskScore = score,
                            defaultFrequency = defaultFrequency
                        )
                        onSave(entity, isNew)
                    },
                    enabled = name.isNotBlank() && code.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(if (isNew) "Add Auditee" else "Update Auditee") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// =========================================================================
// AUDIT TEMPLATE EDITOR SHEET (Reusable Template — No Dates / Budget)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AuditTemplateEditorSheet(
    departments: List<DepartmentEntity>,
    auditors: List<UserEntity>,
    auditees: List<AuditeeEntity>,
    existing: AuditTemplateEntity?,
    onDismiss: () -> Unit,
    onSave: (AuditTemplateEntity, Boolean) -> Unit
) {
    val isNew = existing == null
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var selectedDept by remember { mutableStateOf(departments.firstOrNull { it.id == existing?.departmentId } ?: departments.first()) }
    var unitName by remember { mutableStateOf(existing?.unitName ?: "") }
    var selectedAuditee by remember { mutableStateOf(auditees.firstOrNull { it.id == existing?.auditeeId }) }
    var type by remember { mutableStateOf(existing?.type ?: "Financial") }
    var auditMode by remember { mutableStateOf(existing?.auditMode ?: "Standard") }
    var priority by remember { mutableStateOf(existing?.priority ?: "High") }
    var selectedLead by remember { mutableStateOf(auditors.firstOrNull { it.id == existing?.leadAuditorId } ?: auditors.first()) }
    var frequency by remember { mutableStateOf(existing?.frequency ?: "Yearly") }
    var customIntervalLabel by remember { mutableStateOf(existing?.customIntervalLabel ?: "Every 6 months") }
    var requireReturn by remember { mutableStateOf(existing?.requirePeriodicReturn ?: false) }
    var returnFrequency by remember { mutableStateOf(existing?.returnFrequency ?: "Quarterly") }
    var returnTitle by remember { mutableStateOf(existing?.returnTitle ?: "") }
    var objectives by remember { mutableStateOf(existing?.objectives ?: "") }
    var scope by remember { mutableStateOf(existing?.scope ?: "") }

    val availableUnits = remember(selectedDept) { parseDepartmentUnits(selectedDept) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (isNew) "Create Reusable Audit Template" else "Edit Audit Template", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Templates store standard scope, recurrence & return defaults — dates and budget are entered each time you plan an audit.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Template Name") },
                placeholder = { Text("e.g., Half-Yearly Treasury PFMS Compliance Pack") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = auditSearchFieldColors()
            )

            Text("Department", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                departments.forEach { d ->
                    FilterChip(selected = selectedDept.id == d.id, onClick = { selectedDept = d; unitName = "" }, label = { Text(d.name) }, colors = auditFilterChipColors())
                }
            }

            if (availableUnits.isNotEmpty()) {
                Text("Office / Unit", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = unitName.isBlank(), onClick = { unitName = "" }, label = { Text("Department-wide") }, colors = auditFilterChipColors())
                    availableUnits.forEach { u ->
                        FilterChip(selected = unitName == u, onClick = { unitName = u }, label = { Text(u) }, colors = auditFilterChipColors())
                    }
                }
            }

            Text("Type, Method & Priority", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_TYPES.forEach { t ->
                    FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) }, colors = auditFilterChipColors())
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_MODES.forEach { m ->
                    FilterChip(selected = auditMode == m, onClick = { auditMode = m }, label = { Text(m) }, colors = auditFilterChipColors())
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_PRIORITIES.forEach { p ->
                    FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) }, colors = auditFilterChipColors())
                }
            }

            Text("Default Frequency", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AUDIT_FREQUENCIES.forEach { f ->
                    FilterChip(selected = frequency == f, onClick = { frequency = f }, label = { Text(f) }, colors = auditFilterChipColors())
                }
            }
            if (frequency == "Custom") {
                OutlinedTextField(
                    value = customIntervalLabel,
                    onValueChange = { customIntervalLabel = it },
                    label = { Text("Custom Interval Label") },
                    placeholder = { Text("e.g., Every 6 months") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = auditSearchFieldColors()
                )
            }

            Text("Default Lead Auditor", style = MaterialTheme.typography.labelLarge)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                auditors.forEach { u ->
                    FilterChip(selected = selectedLead.id == u.id, onClick = { selectedLead = u }, label = { Text(u.name) }, colors = auditFilterChipColors())
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Include Periodic Return by Default", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("Pre-enables linked department return when planning from this template", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = requireReturn, onCheckedChange = { requireReturn = it })
            }
            if (requireReturn) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Monthly", "Quarterly", "Half-Yearly", "Yearly").forEach { rf ->
                        FilterChip(selected = returnFrequency == rf, onClick = { returnFrequency = rf }, label = { Text(rf) }, colors = auditFilterChipColors())
                    }
                }
                OutlinedTextField(
                    value = returnTitle,
                    onValueChange = { returnTitle = it },
                    label = { Text("Default Return Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = auditSearchFieldColors()
                )
            }

            OutlinedTextField(value = objectives, onValueChange = { objectives = it }, label = { Text("Standard Objectives") }, modifier = Modifier.fillMaxWidth(), minLines = 2, colors = auditSearchFieldColors())
            OutlinedTextField(value = scope, onValueChange = { scope = it }, label = { Text("Standard Scope") }, modifier = Modifier.fillMaxWidth(), minLines = 2, colors = auditSearchFieldColors())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
                Button(
                    onClick = {
                        val entity = AuditTemplateEntity(
                            id = existing?.id ?: "tpl_${System.currentTimeMillis()}",
                            name = name.trim(),
                            auditeeId = selectedAuditee?.id,
                            auditeeName = selectedAuditee?.name ?: "",
                            departmentId = selectedDept.id,
                            departmentName = selectedDept.name,
                            unitName = unitName,
                            type = type,
                            auditMode = auditMode,
                            priority = priority,
                            riskScore = selectedDept.riskScore,
                            leadAuditorId = selectedLead.id,
                            leadAuditorName = selectedLead.name,
                            frequency = frequency,
                            customIntervalLabel = if (frequency == "Custom") customIntervalLabel.trim() else "",
                            requirePeriodicReturn = requireReturn,
                            returnFrequency = returnFrequency,
                            returnTitle = returnTitle.trim(),
                            objectives = objectives.trim(),
                            scope = scope.trim()
                        )
                        onSave(entity, isNew)
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(if (isNew) "Save Template" else "Update Template") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
