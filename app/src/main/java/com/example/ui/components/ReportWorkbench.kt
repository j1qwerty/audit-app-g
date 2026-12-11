package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AuditEntity
import com.example.data.DepartmentEntity
import com.example.data.FindingEntity
import com.example.data.ReportEntity
import com.example.data.UserEntity
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle

private val REPORT_TEMPLATES = listOf(
    "Standard Internal Audit Report",
    "Executive Summary Report",
    "Special Inspection Report (Part II-B)",
    "Compliance & ATR Status Report"
)

private val REPORT_STAGES = listOf("Draft", "In Review", "Approved", "Final")

/**
 * Shared Report Workbench used identically inside BOTH:
 * 1) AuditDetailScreen → Reports tab (fixedAudit != null, embedded = true)
 * 2) DocumentsHubScreen → Reports tab (fixedAudit == null, full filter bar)
 *
 * Mirrors AuditManagement-g-main/src/components/ReportWorkbench.jsx:
 * - Generate Draft Report sheet (audit, office/unit, template, title, summary, official inspection)
 * - 4-stage workflow stepper (Draft -> In Review -> Approved -> Issued/Final)
 * - Preview Report expandable formatted layout + Full-Screen Preview modal
 * - Edit / Revise Draft modal (Draft only, increments revision & logs history)
 * - Advance / Return for Correction with remarks dialog
 * - Delete Draft / In Review with confirmation (blocked on Approved / Final)
 * - Export / Share formatted report via Android share sheet
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportWorkbench(
    reports: List<ReportEntity>,
    audits: List<AuditEntity>,
    findings: List<FindingEntity>,
    departments: List<DepartmentEntity>,
    currentUser: UserEntity,
    fixedAudit: AuditEntity? = null,
    embeddedInScroll: Boolean = false,
    onGenerateReport: (
        audit: AuditEntity,
        templateName: String,
        summary: String,
        customTitle: String,
        unitName: String,
        officialInspection: Boolean
    ) -> Unit,
    onReviseReport: (
        report: ReportEntity,
        newTitle: String,
        newTemplateName: String,
        newSummary: String,
        revisionReason: String
    ) -> Unit,
    onAdvanceReport: (report: ReportEntity, targetStatus: String?, remarks: String) -> Unit,
    onDeleteReport: (ReportEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val canGenerate = currentUser.role in listOf("admin", "director", "cao", "senior", "junior")
    val canApprove = currentUser.role in listOf("admin", "director", "cao")
    val canDeleteRole = currentUser.role in listOf("admin", "director", "cao", "senior")

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var departmentFilter by remember { mutableStateOf("All") }
    var unitFilter by remember { mutableStateOf("All") }

    var showGenerateSheet by remember { mutableStateOf(false) }
    var fullScreenReport by remember { mutableStateOf<ReportEntity?>(null) }
    var revisingReport by remember { mutableStateOf<ReportEntity?>(null) }
    var deletingReport by remember { mutableStateOf<ReportEntity?>(null) }
    var transitionPrompt by remember { mutableStateOf<Pair<ReportEntity, String>?>(null) }
    var transitionRemarks by remember { mutableStateOf("") }

    val baseReports = remember(reports, fixedAudit) {
        if (fixedAudit != null) reports.filter { it.auditId == fixedAudit.id } else reports
    }

    val deptOptions = remember(departments) {
        listOf("All") + departments.map { it.name }.distinct().sorted()
    }
    val unitOptions = remember(baseReports, departments, departmentFilter) {
        val unitsFromDepts = departments
            .filter { departmentFilter == "All" || it.name == departmentFilter }
            .flatMap { parseDepartmentUnits(it) }
        val unitsFromReports = baseReports.map { it.unitName }.filter { it.isNotBlank() }
        listOf("All") + (unitsFromDepts + unitsFromReports).distinct().sorted()
    }

    val filteredReports = remember(baseReports, searchQuery, statusFilter, departmentFilter, unitFilter, fixedAudit) {
        if (fixedAudit != null) {
            baseReports
        } else {
            baseReports.filter { rep ->
                val matchesSearch = searchQuery.isBlank() ||
                    rep.title.contains(searchQuery, ignoreCase = true) ||
                    rep.departmentName.contains(searchQuery, ignoreCase = true) ||
                    rep.unitName.contains(searchQuery, ignoreCase = true) ||
                    rep.templateName.contains(searchQuery, ignoreCase = true)
                val matchesStatus = statusFilter == "All" || rep.status == statusFilter
                val matchesDept = departmentFilter == "All" || rep.departmentName == departmentFilter
                val matchesUnit = unitFilter == "All" || rep.unitName == unitFilter
                matchesSearch && matchesStatus && matchesDept && matchesUnit
            }
        }
    }

    val headerBlock: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (fixedAudit != null) "Audit Reports (${baseReports.size})" else "Report Workbench",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (fixedAudit != null) {
                            "Draft, preview, revise, approve & issue reports inline for ${fixedAudit.code}"
                        } else {
                            "${filteredReports.size} of ${baseReports.size} reports · Draft → Review → Approve → Issue"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (canGenerate && (fixedAudit != null || audits.isNotEmpty())) {
                    Button(
                        onClick = { showGenerateSheet = true },
                        modifier = Modifier
                            .testTag("generate_report_btn")
                            .demoHighlight("generate_report_btn", RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Generate", maxLines = 1)
                    }
                }
            }

            if (fixedAudit == null) {
                ExpandableSearchFilterSortBar(
                    summaryText = "${filteredReports.size} of ${baseReports.size} reports",
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    searchPlaceholder = "Search report title, unit, department…",
                    filterGroups = listOf(
                        FilterGroupSpec(
                            label = "Stage",
                            options = listOf("All") + REPORT_STAGES,
                            selected = statusFilter,
                            onSelect = { statusFilter = it }
                        ),
                        FilterGroupSpec(
                            label = "Department",
                            options = deptOptions,
                            selected = departmentFilter,
                            onSelect = {
                                departmentFilter = it
                                unitFilter = "All"
                            }
                        ),
                        FilterGroupSpec(
                            label = "Office / Unit",
                            options = unitOptions,
                            selected = unitFilter,
                            onSelect = { unitFilter = it }
                        )
                    ),
                    onResetAll = {
                        searchQuery = ""
                        statusFilter = "All"
                        departmentFilter = "All"
                        unitFilter = "All"
                    },
                    testTagPrefix = "reports_toolbar"
                )
            }
        }
    }

    val renderReportCard: @Composable (ReportEntity) -> Unit = { report ->
        val linkedAudit = audits.firstOrNull { it.id == report.auditId }
        val linkedFindings = findings.filter { it.auditId == report.auditId }
        ReportWorkbenchCard(
            report = report,
            linkedAudit = linkedAudit,
            linkedFindings = linkedFindings,
            canEditDraft = canGenerate && report.status == "Draft",
            canSubmitReview = canGenerate && report.status == "Draft",
            canReturnDraft = canApprove && report.status == "In Review",
            canApprove = canApprove && report.status == "In Review",
            canIssueFinal = canApprove && report.status == "Approved",
            canDelete = canDeleteRole && report.status in listOf("Draft", "In Review"),
            onOpenFullScreen = { fullScreenReport = report },
            onReviseDraft = { revisingReport = report },
            onRequestTransition = { target ->
                transitionRemarks = ""
                transitionPrompt = report to target
            },
            onDeleteClick = { deletingReport = report },
            onShareClick = {
                val shareBody = buildFormattedReportText(report, linkedAudit, linkedFindings)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "${report.title} (${report.status})")
                    putExtra(Intent.EXTRA_TEXT, shareBody)
                }
                context.startActivity(Intent.createChooser(intent, "Export / Share Audit Report"))
            }
        )
    }

    if (embeddedInScroll) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            headerBlock()
            if (filteredReports.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Description,
                    title = "No reports generated yet",
                    subtitle = if (fixedAudit != null) {
                        "Generate a Draft Audit Report directly for ${fixedAudit.code} with full preview & sign-off."
                    } else {
                        "Adjust your filters or generate a new Draft Audit Report."
                    },
                    actionLabel = if (canGenerate) "+ Generate Draft Report" else null,
                    onActionClick = if (canGenerate) ({ showGenerateSheet = true }) else null
                )
            } else {
                filteredReports.forEach { report ->
                    renderReportCard(report)
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { headerBlock() }
            if (filteredReports.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Description,
                        title = "No matching reports",
                        subtitle = "Adjust filters or generate a new draft audit report.",
                        actionLabel = if (canGenerate) "+ Generate Report" else null,
                        onActionClick = if (canGenerate) ({ showGenerateSheet = true }) else null
                    )
                }
            } else {
                items(filteredReports, key = { it.id }) { report ->
                    renderReportCard(report)
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    // Generate Report Sheet
    if (showGenerateSheet) {
        GenerateReportSheet(
            audits = audits,
            departments = departments,
            fixedAudit = fixedAudit,
            onDismiss = { showGenerateSheet = false },
            onSubmit = { audit, template, summary, customTitle, unitName, officialInspection ->
                onGenerateReport(audit, template, summary, customTitle, unitName, officialInspection)
                showGenerateSheet = false
            }
        )
    }

    // Revise Draft Report Sheet
    revisingReport?.let { rep ->
        ReviseReportSheet(
            report = rep,
            onDismiss = { revisingReport = null },
            onSave = { title, template, summary, reason ->
                onReviseReport(rep, title, template, summary, reason)
                revisingReport = null
            }
        )
    }

    // Workflow Stage Transition Remarks Dialog
    transitionPrompt?.let { (rep, targetStatus) ->
        val actionTitle = when (targetStatus) {
            "In Review" -> "Submit for Review"
            "Draft" -> "Return for Correction"
            "Approved" -> "Approve Report"
            "Final" -> "Issue Final Signed Report"
            else -> "Move to $targetStatus"
        }
        AlertDialog(
            onDismissRequest = { transitionPrompt = null },
            title = { Text(actionTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${rep.title} (${rep.status} → $targetStatus)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = transitionRemarks,
                        onValueChange = { transitionRemarks = it },
                        label = { Text("Workflow Remarks") },
                        placeholder = {
                            Text(
                                if (targetStatus == "Draft") "Specify corrections required…"
                                else "Add review / approval remarks (optional)"
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = auditSearchFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAdvanceReport(rep, targetStatus, transitionRemarks.trim())
                        transitionPrompt = null
                    }
                ) {
                    Text(actionTitle)
                }
            },
            dismissButton = {
                TextButton(onClick = { transitionPrompt = null }) { Text("Cancel") }
            }
        )
    }

    // Delete Confirmation Dialog
    deletingReport?.let { rep ->
        AlertDialog(
            onDismissRequest = { deletingReport = null },
            title = { Text("Delete ${rep.status} Report?") },
            text = {
                Text(
                    "Remove '${rep.title}' permanently? Only Draft and In Review reports can be deleted; Approved and Final issued reports are protected."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteReport(rep)
                        deletingReport = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Danger)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingReport = null }) { Text("Cancel") }
            }
        )
    }

    // Full-Screen Report Preview Modal
    fullScreenReport?.let { rep ->
        val linkedAudit = audits.firstOrNull { it.id == rep.auditId }
        val linkedFindings = findings.filter { it.auditId == rep.auditId }
        FullScreenReportPreviewDialog(
            report = rep,
            linkedAudit = linkedAudit,
            linkedFindings = linkedFindings,
            onDismiss = { fullScreenReport = null },
            onShare = {
                val shareBody = buildFormattedReportText(rep, linkedAudit, linkedFindings)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "${rep.title} (${rep.status})")
                    putExtra(Intent.EXTRA_TEXT, shareBody)
                }
                context.startActivity(Intent.createChooser(intent, "Export / Share Audit Report"))
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReportWorkbenchCard(
    report: ReportEntity,
    linkedAudit: AuditEntity?,
    linkedFindings: List<FindingEntity>,
    canEditDraft: Boolean,
    canSubmitReview: Boolean,
    canReturnDraft: Boolean,
    canApprove: Boolean,
    canIssueFinal: Boolean,
    canDelete: Boolean,
    onOpenFullScreen: () -> Unit,
    onReviseDraft: () -> Unit,
    onRequestTransition: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val dark = isDarkSurface()
    var previewExpanded by remember { mutableStateOf(false) }
    var historyExpanded by remember { mutableStateOf(false) }

    val stageIndex = REPORT_STAGES.indexOf(report.status).coerceAtLeast(0)
    val historyLines = remember(report.workflowHistory) {
        report.workflowHistory.lines().map { it.trim() }.filter { it.isNotBlank() }
    }

    AuditCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("report_card_${report.id}")
            .demoHighlight("report_card_${report.id}", RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        elevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top title & status + delete icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StatusBadge(label = report.status, showDot = true)
                        if (linkedAudit != null) {
                            CodePill(code = linkedAudit.code)
                        }
                        if (report.officialInspection) {
                            StatusBadge(label = "Official Inspection")
                        }
                    }
                    Text(
                        text = report.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = buildString {
                            append(report.departmentName)
                            if (report.unitName.isNotBlank()) append(" · ${report.unitName}")
                            append(" · ${report.templateName}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Export or share report",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("delete_report_${report.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete draft report",
                                tint = AuditStatusColors.Danger,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // 4-Stage Workflow Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                REPORT_STAGES.forEachIndexed { idx, stage ->
                    val reached = idx <= stageIndex
                    val isCurrent = idx == stageIndex
                    val bg = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        reached -> if (dark) AuditStatusColors.SuccessSoftDark else AuditStatusColors.SuccessSoft
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                    val fg = when {
                        isCurrent -> Color.White
                        reached -> if (dark) AuditStatusColors.SuccessOnDark else AuditStatusColors.SuccessDark
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = bg
                    ) {
                        Text(
                            text = "${idx + 1}. ${if (stage == "Final") "Issued" else stage}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Summary text
            Text(
                text = report.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Metadata & DSC Signature strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Generated",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${report.generatedByName} · ${report.generatedAt}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Version / Signature",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (report.signatureStatus.contains("Signed", ignoreCase = true)) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = "DSC Verified",
                                    tint = AuditStatusColors.Success,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = "v${report.version}.r${report.revision} · ${report.signatureStatus}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Action Buttons: Preview, Full-Screen, Revise Draft, Stage Transitions
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { previewExpanded = !previewExpanded },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (previewExpanded) "Hide Preview" else "Preview")
                }

                OutlinedButton(
                    onClick = onOpenFullScreen,
                    modifier = Modifier
                        .testTag("fullscreen_report_${report.id}")
                        .demoHighlight("fullscreen_report_btn", RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Fullscreen, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Full-Screen")
                }

                if (canEditDraft) {
                    OutlinedButton(
                        onClick = onReviseDraft,
                        modifier = Modifier
                            .testTag("revise_report_${report.id}")
                            .demoHighlight("revise_report_btn", RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit Draft")
                    }
                }

                if (canSubmitReview) {
                    Button(
                        onClick = { onRequestTransition("In Review") },
                        modifier = Modifier.demoHighlight("advance_report_btn", RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Send for Review")
                    }
                }

                if (canReturnDraft) {
                    OutlinedButton(
                        onClick = { onRequestTransition("Draft") },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Undo, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Return")
                    }
                }

                if (canApprove) {
                    Button(
                        onClick = { onRequestTransition("Approved") },
                        modifier = Modifier.demoHighlight("advance_report_btn", RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Success),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Approve")
                    }
                }

                if (canIssueFinal) {
                    Button(
                        onClick = { onRequestTransition("Final") },
                        modifier = Modifier.demoHighlight("advance_report_btn", RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Issue Final")
                    }
                }
            }

            // Inline Expandable Formatted Preview
            AnimatedVisibility(visible = previewExpanded) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    ReportFormattedPreviewBody(
                        report = report,
                        linkedAudit = linkedAudit,
                        linkedFindings = linkedFindings,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Expandable Workflow History
            if (historyLines.isNotEmpty()) {
                Surface(
                    onClick = { historyExpanded = !historyExpanded },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Workflow History (${historyLines.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (historyExpanded) "Hide" else "Show",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                AnimatedVisibility(visible = historyExpanded) {
                    Column(
                        modifier = Modifier.padding(start = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        historyLines.forEach { line ->
                            Text(
                                text = "• $line",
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

@Composable
private fun ReportFormattedPreviewBody(
    report: ReportEntity,
    linkedAudit: AuditEntity?,
    linkedFindings: List<FindingEntity>,
    modifier: Modifier = Modifier
) {
    val totalExposure = linkedFindings.sumOf { it.amountLakh }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "GOVERNMENT INTERNAL AUDIT DIRECTORATE",
            style = MonoCodeStyle,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = report.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "${report.templateName} · ${report.departmentName}" +
                if (report.unitName.isNotBlank()) " (${report.unitName})" else "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        if (linkedAudit != null) {
            Text(
                text = "1. Audit Engagement Reference",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${linkedAudit.code} · ${linkedAudit.type} (${linkedAudit.auditMode}) · FY ${linkedAudit.fiscalYear}\n" +
                    "Schedule: ${linkedAudit.startDate} to ${linkedAudit.endDate} · Lead: ${linkedAudit.leadAuditorName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = "2. Executive Summary",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = report.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "3. Audit Findings Snapshot (${linkedFindings.size} paras · ${FormatUtils.formatAmountLakh(totalExposure)})",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        if (linkedFindings.isEmpty()) {
            Text(
                text = "No open financial or compliance paras recorded for this audit.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            linkedFindings.take(5).forEachIndexed { idx, f ->
                Text(
                    text = "${idx + 1}. [${f.severity}] ${f.title} — ${f.status} (${FormatUtils.formatAmountLakh(f.amountLakh)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Text(
            text = "4. Sign-Off & Authentication",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Prepared by: ${report.generatedByName} (${report.generatedAt})\n" +
                "Approval: ${report.approvedBy ?: "Pending review sign-off"}\n" +
                "Digital Signature: ${report.signatureStatus} · Version v${report.version}.r${report.revision}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullScreenReportPreviewDialog(
    report: ReportEntity,
    linkedAudit: AuditEntity?,
    linkedFindings: List<FindingEntity>,
    onDismiss: () -> Unit,
    onShare: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Full-Screen Report Preview",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${report.status} · v${report.version}.r${report.revision}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close preview")
                        }
                    },
                    actions = {
                        IconButton(onClick = onShare) {
                            Icon(Icons.Rounded.Share, contentDescription = "Export or share report")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AuditCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = 6.dp
                ) {
                    ReportFormattedPreviewBody(
                        report = report,
                        linkedAudit = linkedAudit,
                        linkedFindings = linkedFindings,
                        modifier = Modifier.padding(18.dp)
                    )
                }
                Button(
                    onClick = onShare,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export / Share Formatted Report")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GenerateReportSheet(
    audits: List<AuditEntity>,
    departments: List<DepartmentEntity>,
    fixedAudit: AuditEntity?,
    onDismiss: () -> Unit,
    onSubmit: (AuditEntity, String, String, String, String, Boolean) -> Unit
) {
    var selectedAudit by remember { mutableStateOf(fixedAudit ?: audits.firstOrNull()) }
    var selectedTemplate by remember { mutableStateOf(REPORT_TEMPLATES.first()) }
    var customTitle by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableStateOf(fixedAudit?.unitName ?: selectedAudit?.unitName ?: "") }
    var summary by remember {
        mutableStateOf(
            "Comprehensive audit review covering financial controls, voucher compliance, and corrective action recommendations."
        )
    }
    var officialInspection by remember { mutableStateOf(false) }

    val availableUnits = remember(selectedAudit, departments) {
        val dept = departments.firstOrNull { it.id == selectedAudit?.departmentId }
        parseDepartmentUnits(dept)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Generate Draft Audit Report",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (fixedAudit == null) {
                Text("Select Audit Engagement", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    audits.forEach { a ->
                        FilterChip(
                            selected = selectedAudit?.id == a.id,
                            onClick = {
                                selectedAudit = a
                                selectedUnit = a.unitName
                            },
                            label = { Text("${a.code} · ${a.departmentName.take(14)}") },
                            colors = auditFilterChipColors()
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "Locked to ${fixedAudit.code} · ${fixedAudit.title}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (availableUnits.isNotEmpty()) {
                Text("Office / Unit (optional)", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedUnit.isBlank(),
                        onClick = { selectedUnit = "" },
                        label = { Text("Department-wide") },
                        colors = auditFilterChipColors()
                    )
                    availableUnits.forEach { unit ->
                        FilterChip(
                            selected = selectedUnit == unit,
                            onClick = { selectedUnit = unit },
                            label = { Text(unit) },
                            colors = auditFilterChipColors()
                        )
                    }
                }
            }

            Text("Report Template", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                REPORT_TEMPLATES.forEach { tpl ->
                    FilterChip(
                        selected = selectedTemplate == tpl,
                        onClick = { selectedTemplate = tpl },
                        label = { Text(tpl) },
                        colors = auditFilterChipColors()
                    )
                }
            }

            OutlinedTextField(
                value = customTitle,
                onValueChange = { customTitle = it },
                label = { Text("Custom Report Title (optional)") },
                placeholder = { Text("Defaults to Audit Title — Report") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = auditSearchFieldColors()
            )

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Executive Summary") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                colors = auditSearchFieldColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Official Inspection Report",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Mark for formal DSC sign-off & statutory Part II circulation",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = officialInspection, onCheckedChange = { officialInspection = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Cancel") }
                Button(
                    onClick = {
                        val target = selectedAudit ?: return@Button
                        onSubmit(target, selectedTemplate, summary.trim(), customTitle.trim(), selectedUnit, officialInspection)
                    },
                    enabled = selectedAudit != null && summary.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Generate Draft") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ReviseReportSheet(
    report: ReportEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(report.title) }
    var template by remember { mutableStateOf(report.templateName) }
    var summary by remember { mutableStateOf(report.summary) }
    var reason by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Edit / Revise Draft Report (rev ${report.revision + 1})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Report Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = auditSearchFieldColors()
            )

            Text("Report Template", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                REPORT_TEMPLATES.forEach { tpl ->
                    FilterChip(
                        selected = template == tpl,
                        onClick = { template = tpl },
                        label = { Text(tpl) },
                        colors = auditFilterChipColors()
                    )
                }
            }

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Executive Summary") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                colors = auditSearchFieldColors()
            )

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Revision Note") },
                placeholder = { Text("e.g., Incorporated department voucher reconciliation figures") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = auditSearchFieldColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Cancel") }
                Button(
                    onClick = { onSave(title.trim(), template, summary.trim(), reason.trim()) },
                    enabled = title.isNotBlank() && summary.isNotBlank(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Save Revision") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun buildFormattedReportText(
    report: ReportEntity,
    audit: AuditEntity?,
    findings: List<FindingEntity>
): String = buildString {
    appendLine("GOVERNMENT INTERNAL AUDIT DIRECTORATE")
    appendLine("==========================================")
    appendLine("Report: ${report.title}")
    appendLine("Template: ${report.templateName}")
    appendLine("Status: ${report.status} (v${report.version}.r${report.revision})")
    appendLine("Department: ${report.departmentName}" + if (report.unitName.isNotBlank()) " · ${report.unitName}" else "")
    if (audit != null) {
        appendLine("Audit Code: ${audit.code} (${audit.type} · ${audit.auditMode})")
        appendLine("Schedule: ${audit.startDate} – ${audit.endDate}")
    }
    appendLine()
    appendLine("EXECUTIVE SUMMARY")
    appendLine(report.summary)
    appendLine()
    appendLine("FINDINGS (${findings.size})")
    findings.forEachIndexed { idx, f ->
        appendLine("${idx + 1}. [${f.severity}] ${f.title} (${f.status}, ${FormatUtils.formatAmountLakh(f.amountLakh)})")
    }
    appendLine()
    appendLine("Signature: ${report.signatureStatus} · Approved by: ${report.approvedBy ?: "Pending"}")
}
