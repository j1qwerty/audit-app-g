package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AuditCommentEntity
import com.example.data.AuditEntity
import com.example.data.ChecklistItemEntity
import com.example.data.EvidenceEntity
import com.example.data.FindingEntity
import com.example.data.WorkpaperEntity
import com.example.ui.components.AuditCard
import com.example.ui.components.AuditProgressBar
import com.example.ui.components.CodePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormatUtils
import com.example.ui.components.StatusBadge
import com.example.ui.components.auditSearchFieldColors
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditDetailScreen(
    audit: AuditEntity,
    checklist: List<ChecklistItemEntity>,
    findings: List<FindingEntity>,
    workpapers: List<WorkpaperEntity>,
    evidence: List<EvidenceEntity>,
    comments: List<AuditCommentEntity>,
    canExecute: Boolean,
    canApprove: Boolean,
    onBack: () -> Unit,
    onToggleChecklist: (ChecklistItemEntity) -> Unit,
    onUpdateAuditStatus: (String) -> Unit,
    onCreateFinding: (title: String, category: String, severity: String, amountLakh: Double, desc: String) -> Unit,
    onAddWorkpaper: (refCode: String, title: String, remarks: String) -> Unit,
    onAddEvidence: (name: String, desc: String) -> Unit,
    onAddComment: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var showNewFindingSheet by remember { mutableStateOf(false) }
    var showNewWorkpaperSheet by remember { mutableStateOf(false) }
    var showNewEvidenceSheet by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }

    val tabs = listOf(
        "Overview",
        "Checklist (${checklist.count { it.status == "Completed" }}/${checklist.size})",
        "Findings (${findings.size})",
        "Papers (${workpapers.size + evidence.size})",
        "Notes (${comments.size})"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header strip
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("audit_detail_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to audits")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CodePill(audit.code)
                            StatusBadge(label = audit.status, showDot = true)
                            if (audit.syncState == "PENDING") {
                                StatusBadge(label = "Queued")
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = audit.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    AuditProgressBar(progressPercent = audit.progress, modifier = Modifier.weight(1f))
                    Text(
                        text = "${audit.progress}%",
                        style = MonoCodeStyle,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp,
            tonalElevation = 0.dp
        ) {
            Column {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            }
        }

        when (selectedTab) {
            0 -> OverviewTab(
                audit = audit,
                canApprove = canApprove,
                canExecute = canExecute,
                onUpdateStatus = onUpdateAuditStatus
            )
            1 -> ChecklistTab(
                items = checklist,
                canExecute = canExecute,
                onToggle = onToggleChecklist
            )
            2 -> AuditFindingsTab(
                findings = findings,
                canRaise = canExecute,
                onRaiseClick = { showNewFindingSheet = true }
            )
            3 -> PapersAndEvidenceTab(
                workpapers = workpapers,
                evidence = evidence,
                canAdd = canExecute,
                onAddWorkpaperClick = { showNewWorkpaperSheet = true },
                onAddEvidenceClick = { showNewEvidenceSheet = true }
            )
            4 -> DiscussionTab(
                comments = comments,
                draft = commentDraft,
                onDraftChange = { commentDraft = it },
                onSend = {
                    if (commentDraft.isNotBlank()) {
                        onAddComment(commentDraft)
                        commentDraft = ""
                    }
                }
            )
        }
    }

    if (showNewFindingSheet) {
        RaiseFindingSheet(
            auditCode = audit.code,
            onDismiss = { showNewFindingSheet = false },
            onSave = { title, cat, sev, amt, desc ->
                onCreateFinding(title, cat, sev, amt, desc)
                showNewFindingSheet = false
            }
        )
    }

    if (showNewWorkpaperSheet) {
        AddWorkpaperSheet(
            nextRef = "WP-G-0${workpapers.size + 1}",
            onDismiss = { showNewWorkpaperSheet = false },
            onSave = { ref, title, remarks ->
                onAddWorkpaper(ref, title, remarks)
                showNewWorkpaperSheet = false
            }
        )
    }

    if (showNewEvidenceSheet) {
        AddEvidenceSheet(
            onDismiss = { showNewEvidenceSheet = false },
            onSave = { name, desc ->
                onAddEvidence(name, desc)
                showNewEvidenceSheet = false
            }
        )
    }
}

@Composable
private fun OverviewTab(
    audit: AuditEntity,
    canApprove: Boolean,
    canExecute: Boolean,
    onUpdateStatus: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AuditCard(
                shape = RoundedCornerShape(16.dp),
                elevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Audit Particulars", style = MaterialTheme.typography.titleMedium)
                    KeyValueRow("Department", audit.departmentName)
                    KeyValueRow("Audit Type", audit.type)
                    KeyValueRow("Priority", audit.priority)
                    KeyValueRow("Lead Auditor", audit.leadAuditorName)
                    KeyValueRow("Team", audit.teamSummary)
                    KeyValueRow("Schedule", "${audit.startDate} → ${audit.endDate}")
                    KeyValueRow("Budget", "₹${audit.allocatedBudgetLakh} Lakh")
                    KeyValueRow("Risk Score", "${audit.riskScore} / 100")
                }
            }
        }
        item {
            AuditCard(
                shape = RoundedCornerShape(16.dp),
                elevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Objectives", style = MaterialTheme.typography.titleSmall)
                    Text(audit.objectives, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text("Audit Scope", style = MaterialTheme.typography.titleSmall)
                    Text(audit.scope, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            val nextAction = when {
                audit.status in listOf("Planned", "Scheduled") && canExecute -> "Start Fieldwork" to "In Progress"
                audit.status == "In Progress" && canExecute -> "Submit for CAO Review" to "Under Review"
                audit.status == "Under Review" && canApprove -> "Approve Audit" to "Completed"
                audit.status == "Completed" && canApprove -> "Finalise & Close" to "Closed"
                else -> null
            }
            if (nextAction != null) {
                Button(
                    onClick = { onUpdateStatus(nextAction.second) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("audit_workflow_action_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(nextAction.first)
                }
            }
        }
    }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ChecklistTab(
    items: List<ChecklistItemEntity>,
    canExecute: Boolean,
    onToggle: (ChecklistItemEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = if (canExecute) "Tap any item to cycle status (Pending → In Progress → Completed → N/A). Works offline."
                else "Read-only view for your current role.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(items, key = { it.id }) { item ->
            val (icon, tint) = when (item.status) {
                "Completed" -> Icons.Rounded.CheckCircle to AuditStatusColors.Success
                "In Progress" -> Icons.Rounded.PendingActions to AuditStatusColors.Warning
                "N/A" -> Icons.Rounded.RemoveCircleOutline to MaterialTheme.colorScheme.onSurfaceVariant
                else -> Icons.Rounded.RadioButtonUnchecked to MaterialTheme.colorScheme.outline
            }
            AuditCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checklist_item_${item.id}"),
                shape = RoundedCornerShape(14.dp),
                elevation = 5.dp,
                onClick = if (canExecute) ({ onToggle(item) }) else null
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(icon, contentDescription = item.status, tint = tint, modifier = Modifier.size(22.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            StatusBadge(label = item.status)
                            if (item.syncState == "PENDING") StatusBadge(label = "Queued")
                        }
                        Text(item.item, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        if (!item.completedBy.isNullOrBlank()) {
                            Text(
                                text = "Verified by ${item.completedBy} · ${item.completedAt.orEmpty()}",
                                style = MaterialTheme.typography.labelSmall,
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
private fun AuditFindingsTab(
    findings: List<FindingEntity>,
    canRaise: Boolean,
    onRaiseClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (canRaise) {
            item {
                Button(
                    onClick = onRaiseClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("raise_finding_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Raise New Audit Finding")
                }
            }
        }
        if (findings.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.CheckCircle,
                    title = "No findings recorded yet",
                    subtitle = "Raise findings during fieldwork—they save locally even offline."
                )
            }
        } else {
            items(findings, key = { it.id }) { finding ->
                AuditCard(
                    shape = RoundedCornerShape(14.dp),
                    elevation = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(label = finding.severity)
                            StatusBadge(label = finding.status)
                            if (finding.syncState == "PENDING") StatusBadge(label = "Queued")
                        }
                        Text(finding.title, style = MaterialTheme.typography.titleSmall)
                        Text(finding.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${finding.category} · Impact: ${FormatUtils.formatAmountLakh(finding.amountLakh)}",
                            style = MonoCodeStyle,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PapersAndEvidenceTab(
    workpapers: List<WorkpaperEntity>,
    evidence: List<EvidenceEntity>,
    canAdd: Boolean,
    onAddWorkpaperClick: () -> Unit,
    onAddEvidenceClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (canAdd) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAddWorkpaperClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_workpaper_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Workpaper")
                    }
                    Button(
                        onClick = onAddEvidenceClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_evidence_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Evidence")
                    }
                }
            }
        }
        item { Text("Working Papers (${workpapers.size})", style = MaterialTheme.typography.titleMedium) }
        items(workpapers, key = { it.id }) { wp ->
            AuditCard(
                shape = RoundedCornerShape(14.dp),
                elevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CodePill(wp.refCode)
                            StatusBadge(label = wp.status)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(wp.title, style = MaterialTheme.typography.titleSmall)
                        Text("By ${wp.preparedBy} · ${wp.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Field Evidence (${evidence.size})", style = MaterialTheme.typography.titleMedium)
        }
        items(evidence, key = { it.id }) { ev ->
            AuditCard(
                shape = RoundedCornerShape(14.dp),
                elevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = AuditStatusColors.Info)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ev.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (ev.isCachedOffline) {
                                Icon(Icons.Rounded.OfflinePin, contentDescription = "Cached offline", tint = AuditStatusColors.Success, modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(ev.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "${ev.uploadedBy} · ${ev.uploadedAt} · ${FormatUtils.formatBytes(ev.sizeBytes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscussionTab(
    comments: List<AuditCommentEntity>,
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (comments.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.Send,
                        title = "No field notes yet",
                        subtitle = "Post an update for the audit team—notes queue offline automatically."
                    )
                }
            } else {
                items(comments, key = { it.id }) { cm ->
                    AuditCard(
                        shape = RoundedCornerShape(14.dp),
                        elevation = 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cm.userName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (cm.syncState == "PENDING") StatusBadge(label = "Queued")
                                    Text(cm.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(cm.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        placeholder = { Text("Add audit note…") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = auditSearchFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onSend,
                        enabled = draft.isNotBlank(),
                        modifier = Modifier.testTag("send_audit_note_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send note",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RaiseFindingSheet(
    auditCode: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Compliance") }
    var severity by remember { mutableStateOf("High") }
    var amount by remember { mutableStateOf("0") }
    var description by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Raise Finding · $auditCode", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Finding Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Text("Severity", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Critical", "High", "Medium", "Low").forEach { sev ->
                    FilterChip(selected = severity == sev, onClick = { severity = sev }, label = { Text(sev) })
                }
            }
            Text("Category", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Financial Irregularity", "Procurement", "Compliance", "Performance", "IT Security", "Fraud").forEach { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                }
            }
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Financial Impact (₹ Lakh, 0 if non-monetary)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Evidentiary Summary & Rule Violated") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { onSave(title, category, severity, amount.toDoubleOrNull() ?: 0.0, description) },
                enabled = title.isNotBlank() && description.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Finding")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddWorkpaperSheet(
    nextRef: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var refCode by remember { mutableStateOf(nextRef) }
    var title by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Add Working Paper", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = refCode,
                onValueChange = { refCode = it },
                label = { Text("Reference Code") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Working Paper Title") },
                placeholder = { Text("e.g., Field Voucher Testing Sheet") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                label = { Text("Verification Notes") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { onSave(refCode, title, remarks) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Working Paper")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEvidenceSheet(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Log Field Evidence", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Evidence Artifact Name") },
                placeholder = { Text("e.g., Scanned Measurement Book p.14-22") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Source & Verification Provenance") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { onSave(name, desc) },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Cache Evidence Offline")
            }
        }
    }
}
