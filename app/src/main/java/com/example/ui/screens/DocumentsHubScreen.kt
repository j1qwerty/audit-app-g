package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AuditEntity
import com.example.data.DepartmentEntity
import com.example.data.DocumentEntity
import com.example.data.ReportEntity
import com.example.data.RuleReferenceEntity
import com.example.ui.components.AuditCard
import com.example.ui.components.CodePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FormatUtils
import com.example.ui.components.StatusBadge
import com.example.ui.components.auditFilterChipColors
import com.example.ui.components.auditSearchFieldColors
import com.example.ui.components.isDarkSurface
import com.example.ui.theme.AuditStatusColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsHubScreen(
    documents: List<DocumentEntity>,
    rules: List<RuleReferenceEntity>,
    reports: List<ReportEntity>,
    audits: List<AuditEntity>,
    departments: List<DepartmentEntity>,
    isOffline: Boolean,
    downloadingDocIds: Set<String>,
    canApproveReports: Boolean,
    onOpenDocument: (DocumentEntity) -> Unit,
    onDownloadDocument: (DocumentEntity) -> Unit,
    onRemoveOfflineDocument: (DocumentEntity) -> Unit,
    onAddDocument: (String, String, String, DepartmentEntity?, String, String, String, Boolean) -> Unit,
    onAdvanceReport: (ReportEntity) -> Unit,
    onGenerateReport: (AuditEntity, String, String) -> Unit,
    onOpenOfflineSettings: () -> Unit
) {
    var segment by remember { mutableIntStateOf(0) } // 0=Docs, 1=Rules, 2=Reports
    var query by remember { mutableStateOf("") }
    var categoryFilter by remember { mutableStateOf("All") }
    var showUploadSheet by remember { mutableStateOf(false) }
    var showGenerateReportSheet by remember { mutableStateOf(false) }
    val dark = isDarkSurface()

    val offlineCount = remember(documents) { documents.count { it.isDownloadedOffline } }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val segColors = SegmentedButtonDefaults.colors(
                        inactiveContainerColor = MaterialTheme.colorScheme.surface,
                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    SegmentedButton(
                        selected = segment == 0,
                        onClick = { segment = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        colors = segColors,
                        modifier = Modifier.testTag("segment_docs")
                    ) {
                        Text("Docs (${documents.size})", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = segment == 1,
                        onClick = { segment = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        colors = segColors,
                        modifier = Modifier.testTag("segment_rules")
                    ) {
                        Text("Rules (${rules.size})", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = segment == 2,
                        onClick = { segment = 2 },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        colors = segColors,
                        modifier = Modifier.testTag("segment_reports")
                    ) {
                        Text("Reports (${reports.size})", maxLines = 1)
                    }
                }

                if (segment == 0) {
                    // Offline availability bar
                    AuditCard(
                        shape = RoundedCornerShape(14.dp),
                        elevation = 4.dp,
                        containerColor = if (offlineCount > 0) {
                            if (dark) AuditStatusColors.SuccessSoftDark else AuditStatusColors.SuccessSoft
                        } else MaterialTheme.colorScheme.primaryContainer,
                        borderColor = if (offlineCount > 0) AuditStatusColors.Success.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                val accent = if (offlineCount > 0) {
                                    if (dark) AuditStatusColors.SuccessOnDark else AuditStatusColors.SuccessDark
                                } else MaterialTheme.colorScheme.primary
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "$offlineCount of ${documents.size} docs available offline",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (offlineCount > 0) accent else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            TextButton(
                                onClick = onOpenOfflineSettings,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("docs_manage_offline_btn")
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Settings", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search documents, tags, owner…") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = auditSearchFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Offline Ready", "Guideline", "Policy", "Report", "Template", "Circular").forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = cat },
                                label = { Text(cat) },
                                colors = auditFilterChipColors()
                            )
                        }
                    }
                }
            }

            when (segment) {
                0 -> {
                    val filtered = remember(documents, query, categoryFilter) {
                        documents.filter { d ->
                            val matchesCat = when (categoryFilter) {
                                "All" -> true
                                "Offline Ready" -> d.isDownloadedOffline
                                else -> d.category == categoryFilter
                            }
                            matchesCat && (query.isBlank() ||
                                d.name.contains(query, ignoreCase = true) ||
                                d.tags.contains(query, ignoreCase = true) ||
                                d.ownerName.contains(query, ignoreCase = true) ||
                                d.departmentName.contains(query, ignoreCase = true))
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (filtered.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.CloudOff,
                                    title = if (categoryFilter == "Offline Ready") "No offline documents downloaded yet" else "No matching documents",
                                    subtitle = if (categoryFilter == "Offline Ready")
                                        "Enable offline downloads in Settings or tap the download icon on any document while online."
                                    else "Try another search query or filter.",
                                    actionLabel = if (categoryFilter == "Offline Ready") "Open Offline Settings" else "Show All",
                                    onActionClick = {
                                        if (categoryFilter == "Offline Ready") onOpenOfflineSettings()
                                        else {
                                            categoryFilter = "All"
                                            query = ""
                                        }
                                    }
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { doc ->
                                DocumentRowCard(
                                    doc = doc,
                                    isOffline = isOffline,
                                    isDownloading = doc.id in downloadingDocIds,
                                    onOpen = { onOpenDocument(doc) },
                                    onDownload = { onDownloadDocument(doc) },
                                    onRemove = { onRemoveOfflineDocument(doc) }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(rules, key = { it.id }) { rule ->
                            AuditCard(
                                shape = RoundedCornerShape(16.dp),
                                elevation = 6.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        StatusBadge(label = rule.status, showDot = true)
                                        StatusBadge(label = rule.category)
                                        StatusBadge(label = "v${rule.version}")
                                    }
                                    Text(rule.number, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(rule.title, style = MaterialTheme.typography.titleSmall)
                                    Text(rule.titleHi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(rule.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "${rule.issuer} · Effective: ${rule.effectiveFrom} → ${rule.effectiveTo}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(reports, key = { it.id }) { report ->
                            AuditCard(
                                shape = RoundedCornerShape(16.dp),
                                elevation = 6.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusBadge(label = report.status, showDot = true)
                                        StatusBadge(label = "v${report.version}")
                                        if (report.syncState == "PENDING") StatusBadge(label = "Queued")
                                    }
                                    Text(report.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${report.departmentName} · ${report.templateName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(report.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "Prepared by ${report.generatedByName} (${report.generatedAt})" +
                                            if (report.approvedBy != null) " · Approved by ${report.approvedBy}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (canApproveReports && report.status != "Final") {
                                        val nextLabel = when (report.status) {
                                            "Draft" -> "Submit for Review"
                                            "In Review" -> "Approve Report"
                                            else -> "Issue Final Report"
                                        }
                                        Button(
                                            onClick = { onAdvanceReport(report) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Text(nextLabel, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (segment == 0 || segment == 2) {
            FloatingActionButton(
                onClick = { if (segment == 0) showUploadSheet = true else showGenerateReportSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag(if (segment == 0) "upload_doc_fab" else "generate_report_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = if (segment == 0) "Add document" else "Generate report")
            }
        }
    }

    if (showUploadSheet) {
        AddDocumentSheet(
            departments = departments,
            onDismiss = { showUploadSheet = false },
            onSave = { name, cat, kind, dept, desc, tags, body, saveOff ->
                onAddDocument(name, cat, kind, dept, desc, tags, body, saveOff)
                showUploadSheet = false
            }
        )
    }

    if (showGenerateReportSheet && audits.isNotEmpty()) {
        GenerateReportSheet(
            audits = audits,
            onDismiss = { showGenerateReportSheet = false },
            onGenerate = { audit, template, summary ->
                onGenerateReport(audit, template, summary)
                showGenerateReportSheet = false
            }
        )
    }
}

@Composable
private fun DocumentRowCard(
    doc: DocumentEntity,
    isOffline: Boolean,
    isDownloading: Boolean,
    onOpen: () -> Unit,
    onDownload: () -> Unit,
    onRemove: () -> Unit
) {
    val kindTag = when (doc.fileKind) {
        "pdf" -> "PDF"
        "excel" -> "CSV"
        "word" -> "DOC"
        "image" -> "IMG"
        else -> "TXT"
    }

    AuditCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doc_card_${doc.id}"),
        shape = RoundedCornerShape(16.dp),
        elevation = 6.dp,
        borderColor = if (doc.isDownloadedOffline) AuditStatusColors.Success.copy(alpha = 0.42f)
        else MaterialTheme.colorScheme.outline,
        onClick = onOpen
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when (doc.fileKind) {
                            "pdf" -> AuditStatusColors.RoseSoft
                            "excel" -> AuditStatusColors.SuccessSoft
                            "word" -> AuditStatusColors.InfoSoft
                            else -> AuditStatusColors.PurpleSoft
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = kindTag,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = when (doc.fileKind) {
                        "pdf" -> AuditStatusColors.Rose
                        "excel" -> AuditStatusColors.SuccessDark
                        "word" -> AuditStatusColors.Info
                        else -> AuditStatusColors.Purple
                    }
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = doc.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CodePill("v${doc.versionCount}")
                    Text(
                        text = "${doc.category} · ${FormatUtils.formatBytes(doc.sizeBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (doc.isDownloadedOffline) {
                        StatusBadge(label = "Offline Ready", showDot = true)
                    } else if (isOffline) {
                        StatusBadge(label = "Online Only")
                    } else {
                        Text(
                            text = "${doc.departmentName} · ${doc.ownerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right download/offline action button
            when {
                isDownloading -> CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.5.dp
                )
                doc.isDownloadedOffline -> IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_offline_${doc.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove offline copy",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> IconButton(
                    onClick = onDownload,
                    enabled = !isOffline,
                    modifier = Modifier.testTag("download_offline_${doc.id}")
                ) {
                    Icon(
                        imageVector = if (isOffline) Icons.Rounded.CloudOff else Icons.Rounded.DownloadForOffline,
                        contentDescription = "Download for offline access",
                        tint = if (isOffline) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddDocumentSheet(
    departments: List<DepartmentEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, DepartmentEntity?, String, String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Guideline") }
    var fileKind by remember { mutableStateOf("pdf") }
    var selectedDept by remember { mutableStateOf<DepartmentEntity?>(null) }
    var description by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var saveOffline by remember { mutableStateOf(true) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Add Repository Document", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Document Title") },
                placeholder = { Text("e.g., Field Verification SOP 2026") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Guideline", "Policy", "Report", "Template", "Circular").forEach { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("pdf" to "PDF", "excel" to "CSV", "word" to "Word", "text" to "Text").forEach { (k, lbl) ->
                    FilterChip(selected = fileKind == k, onClick = { fileKind = k }, label = { Text(lbl) })
                }
            }
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Short Summary") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Document Content / Notes") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Save copy for offline access", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = saveOffline, onCheckedChange = { saveOffline = it })
            }
            Button(
                onClick = { onSave(name, category, fileKind, selectedDept, description, category.lowercase(), content, saveOffline) },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Document")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GenerateReportSheet(
    audits: List<AuditEntity>,
    onDismiss: () -> Unit,
    onGenerate: (AuditEntity, String, String) -> Unit
) {
    var selectedAuditIdx by remember { mutableIntStateOf(0) }
    var template by remember { mutableStateOf("Detailed Audit Report") }
    var summary by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Generate Draft Audit Report", style = MaterialTheme.typography.headlineSmall)
            Text("Select Audit", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                audits.take(10).forEachIndexed { idx, audit ->
                    FilterChip(
                        selected = selectedAuditIdx == idx,
                        onClick = { selectedAuditIdx = idx },
                        label = { Text(audit.code) }
                    )
                }
            }
            Text("Report Template", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Detailed Audit Report", "Executive Summary", "Compliance ATR Pack", "Forensic Brief").forEach { t ->
                    FilterChip(selected = template == t, onClick = { template = t }, label = { Text(t) })
                }
            }
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Executive Summary (optional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = {
                    val audit = audits[selectedAuditIdx.coerceIn(0, audits.lastIndex)]
                    onGenerate(audit, template, summary)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Generate Draft Report")
            }
        }
    }
}
