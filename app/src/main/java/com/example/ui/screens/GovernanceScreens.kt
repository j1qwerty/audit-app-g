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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.CommitteeEntity
import com.example.data.DepartmentEntity
import com.example.data.PeriodicReturnEntity
import com.example.data.RolePermissionEntity
import com.example.data.UserEntity
import com.example.ui.components.AuditCard
import com.example.ui.components.AuditProgressBar
import com.example.ui.components.CodePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpandableSearchFilterSortBar
import com.example.ui.components.FilterGroupSpec
import com.example.ui.components.FormatUtils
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
import com.example.ui.components.isDarkSurface
import com.example.ui.components.parseDepartmentUnits
import com.example.ui.demo.WorkflowDemoCatalog
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle

// =========================================================================
// 1. AUDIT COMMITTEES CONSTITUTION REGISTRY (Simplified — No Meetings / Minutes)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CommitteesScreen(
    committees: List<CommitteeEntity>,
    departments: List<DepartmentEntity> = emptyList(),
    canManageCommittees: Boolean,
    onCreateCommittee: (
        name: String,
        kind: String,
        departmentName: String,
        chairName: String,
        secretaryName: String,
        cadence: String,
        orderRef: String,
        quorum: Int,
        memberCount: Int,
        policyRef: String,
        recusalPolicy: String,
        votingPolicy: String,
        membersList: String
    ) -> Unit,
    onUpdateCommittee: (CommitteeEntity) -> Unit,
    onDeleteCommittee: (CommitteeEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var kindFilter by rememberSaveable { mutableStateOf("All") }
    var sortBy by rememberSaveable { mutableStateOf("Name (A-Z)") }

    var viewingCommittee by remember { mutableStateOf<CommitteeEntity?>(null) }
    var editingCommittee by remember { mutableStateOf<CommitteeEntity?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var deletingCommittee by remember { mutableStateOf<CommitteeEntity?>(null) }

    val ordinaryCount = remember(committees) { committees.count { it.kind == "Ordinary" } }
    val seriousCount = remember(committees) { committees.count { it.kind == "Serious Irregularities" } }
    val oversightCount = remember(committees) { committees.count { it.kind == "State Oversight" } }

    val filtered = remember(committees, searchQuery, kindFilter, sortBy) {
        val list = committees.filter { c ->
            val matchesQ = searchQuery.isBlank() ||
                c.name.contains(searchQuery, true) ||
                c.departmentName.contains(searchQuery, true) ||
                c.chairName.contains(searchQuery, true) ||
                c.orderRef.contains(searchQuery, true) ||
                c.policyRef.contains(searchQuery, true)
            val matchesKind = kindFilter == "All" || c.kind == kindFilter
            matchesQ && matchesKind
        }
        when (sortBy) {
            "Members (High-Low)" -> list.sortedByDescending { it.memberCount }
            "Quorum (High-Low)" -> list.sortedByDescending { it.quorum }
            else -> list.sortedBy { it.name }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, tonalElevation = 0.dp) {
                TopAppBar(
                    title = {
                        Column {
                            Text("Audit Committees", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${committees.size} constituted committees · Governance & quorum registry",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("committees_back_btn")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        },
        floatingActionButton = {
            if (canManageCommittees) {
                FloatingActionButton(
                    onClick = {
                        editingCommittee = null
                        showEditorSheet = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .demoHighlight("committees_create_fab", RoundedCornerShape(16.dp))
                        .testTag("committees_create_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Constitute Committee")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 4 Pastel KPI Cards (2 rows x 2 cols, non-scrolling)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PastelStatCard(
                            label = "Total Committees",
                            value = "${committees.size}",
                            icon = Icons.Rounded.Gavel,
                            tone = PastelTone.Lavender,
                            selected = kindFilter == "All",
                            onClick = { kindFilter = "All" },
                            modifier = Modifier.weight(1f)
                        )
                        PastelStatCard(
                            label = "Ordinary II(A)",
                            value = "$ordinaryCount",
                            icon = Icons.Rounded.AccountBalance,
                            tone = PastelTone.Sky,
                            selected = kindFilter == "Ordinary",
                            onClick = { kindFilter = "Ordinary" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PastelStatCard(
                            label = "Serious II(B)",
                            value = "$seriousCount",
                            icon = Icons.Rounded.Shield,
                            tone = PastelTone.Rose,
                            selected = kindFilter == "Serious Irregularities",
                            onClick = { kindFilter = "Serious Irregularities" },
                            modifier = Modifier.weight(1f)
                        )
                        PastelStatCard(
                            label = "State Oversight",
                            value = "$oversightCount",
                            icon = Icons.Rounded.Verified,
                            tone = PastelTone.Mint,
                            selected = kindFilter == "State Oversight",
                            onClick = { kindFilter = "State Oversight" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!canManageCommittees) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Read-only constitution directory · Only Admin, Director, and CAO can create, edit, or delete committees.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                ExpandableSearchFilterSortBar(
                    summaryText = "${filtered.size} of ${committees.size} committee constitutions",
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    searchPlaceholder = "Search committee, chair, order ref, policy…",
                    filterGroups = listOf(
                        FilterGroupSpec(
                            label = "Committee Kind",
                            options = listOf("All", "Ordinary", "Serious Irregularities", "State Oversight"),
                            selected = kindFilter,
                            onSelect = { kindFilter = it }
                        )
                    ),
                    sortOptions = listOf("Name (A-Z)", "Members (High-Low)", "Quorum (High-Low)"),
                    selectedSort = sortBy,
                    defaultSort = "Name (A-Z)",
                    onSortSelect = { sortBy = it },
                    onResetAll = {
                        searchQuery = ""
                        kindFilter = "All"
                        sortBy = "Name (A-Z)"
                    },
                    testTagPrefix = "committees"
                )
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Gavel,
                        title = "No matching committees",
                        subtitle = "Reset filters or constitute a new audit committee."
                    )
                }
            } else {
                items(filtered, key = { "c_${it.id}" }) { com ->
                    AuditCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("committee_card_${com.id}"),
                        shape = RoundedCornerShape(18.dp),
                        elevation = 6.dp,
                        onClick = { viewingCommittee = com }
                    ) {
                        Column(
                            modifier = Modifier.padding(15.dp),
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
                                    StatusBadge(com.kind)
                                    CodePill(com.orderRef)
                                    if (com.syncState == "PENDING") StatusBadge("Queued")
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewingCommittee = com },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Visibility,
                                            contentDescription = "View constitution",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (canManageCommittees) {
                                        IconButton(
                                            onClick = {
                                                editingCommittee = com
                                                showEditorSheet = true
                                            },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .testTag("edit_committee_${com.id}")
                                                .demoHighlight("edit_committee_btn", RoundedCornerShape(8.dp))
                                        ) {
                                            Icon(
                                                Icons.Rounded.Edit,
                                                contentDescription = "Edit committee",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { deletingCommittee = com },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .testTag("delete_committee_${com.id}")
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete committee",
                                                tint = AuditStatusColors.Danger,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(com.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${com.departmentName} · Cadence: ${com.cadence} · Valid ${com.startDate} – ${com.endDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Chair: ${com.chairName} · Sec: ${com.secretaryName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                CodePill("Quorum ${com.quorum}/${com.memberCount}")
                            }
                        }
                    }
                }
            }
        }
    }

    // View Committee Constitution Sheet
    viewingCommittee?.let { com ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(onDismissRequest = { viewingCommittee = null }, sheetState = sheetState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(com.kind)
                    CodePill(com.orderRef)
                }
                Text(com.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(com.departmentName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                CommitteeDetailLine("Policy Reference", com.policyRef)
                CommitteeDetailLine("Cadence", com.cadence)
                CommitteeDetailLine("Quorum / Seats", "${com.quorum} of ${com.memberCount} members")
                CommitteeDetailLine("Validity Period", "${com.startDate} to ${com.endDate}")
                CommitteeDetailLine("Chairperson", com.chairName)
                CommitteeDetailLine("Member Secretary", com.secretaryName)
                if (com.membersList.isNotBlank()) {
                    CommitteeDetailLine("Constituted Seats", com.membersList)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Recusal Policy", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(com.recusalPolicy, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Voting Policy", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(com.votingPolicy, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (canManageCommittees) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                viewingCommittee = null
                                deletingCommittee = com
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Delete") }
                        Button(
                            onClick = {
                                viewingCommittee = null
                                editingCommittee = com
                                showEditorSheet = true
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Edit Constitution") }
                    }
                } else {
                    OutlinedButton(
                        onClick = { viewingCommittee = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Close") }
                }
            }
        }
    }

    // Create / Edit Committee Constitution Sheet
    if (showEditorSheet) {
        val existing = editingCommittee
        val isNew = existing == null
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var name by remember { mutableStateOf(existing?.name ?: "") }
        var kind by remember { mutableStateOf(existing?.kind ?: "Ordinary") }
        var dept by remember { mutableStateOf(existing?.departmentName ?: departments.firstOrNull()?.name ?: "Health & Family Welfare") }
        var orderRef by remember { mutableStateOf(existing?.orderRef ?: "GO-114/IAC/2026") }
        var policyRef by remember { mutableStateOf(existing?.policyRef ?: "GO-114/IA-Constitution/2025") }
        var cadence by remember { mutableStateOf(existing?.cadence ?: "Quarterly") }
        var chair by remember { mutableStateOf(existing?.chairName ?: "Director (Department)") }
        var sec by remember { mutableStateOf(existing?.secretaryName ?: "Chief Audit Officer") }
        var quorumStr by remember { mutableStateOf((existing?.quorum ?: 4).toString()) }
        var membersStr by remember { mutableStateOf((existing?.memberCount ?: 6).toString()) }
        var membersList by remember { mutableStateOf(existing?.membersList ?: "Director, CAO, Finance Nominee, Senior Auditor, Department Liaison") }
        var recusalPolicy by remember { mutableStateOf(existing?.recusalPolicy ?: "Members with prior executive charge recuse from affected paras.") }
        var votingPolicy by remember { mutableStateOf(existing?.votingPolicy ?: "Consensus; Chair holds casting vote on tied dispositions.") }

        ModalBottomSheet(
            onDismissRequest = {
                showEditorSheet = false
                editingCommittee = null
            },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    if (isNew) "Constitute Audit Committee" else "Edit Committee Constitution",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Committee Title") }, modifier = Modifier.fillMaxWidth(), colors = auditSearchFieldColors())
                Text("Committee Kind", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Ordinary", "Serious Irregularities", "State Oversight")) { k ->
                        FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k) }, colors = auditFilterChipColors())
                    }
                }
                OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department / Scope") }, modifier = Modifier.fillMaxWidth(), colors = auditSearchFieldColors())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = orderRef, onValueChange = { orderRef = it }, label = { Text("Governing Order") }, modifier = Modifier.weight(1f), singleLine = true, colors = auditSearchFieldColors())
                    OutlinedTextField(value = cadence, onValueChange = { cadence = it }, label = { Text("Cadence") }, modifier = Modifier.weight(1f), singleLine = true, colors = auditSearchFieldColors())
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = quorumStr, onValueChange = { quorumStr = it }, label = { Text("Quorum") }, modifier = Modifier.weight(1f), singleLine = true, colors = auditSearchFieldColors())
                    OutlinedTextField(value = membersStr, onValueChange = { membersStr = it }, label = { Text("Total Seats") }, modifier = Modifier.weight(1f), singleLine = true, colors = auditSearchFieldColors())
                }
                OutlinedTextField(value = chair, onValueChange = { chair = it }, label = { Text("Chairperson") }, modifier = Modifier.fillMaxWidth(), colors = auditSearchFieldColors())
                OutlinedTextField(value = sec, onValueChange = { sec = it }, label = { Text("Member Secretary") }, modifier = Modifier.fillMaxWidth(), colors = auditSearchFieldColors())
                OutlinedTextField(value = policyRef, onValueChange = { policyRef = it }, label = { Text("Policy Reference") }, modifier = Modifier.fillMaxWidth(), colors = auditSearchFieldColors())
                OutlinedTextField(value = membersList, onValueChange = { membersList = it }, label = { Text("Member Seats") }, modifier = Modifier.fillMaxWidth(), minLines = 2, colors = auditSearchFieldColors())
                OutlinedTextField(value = recusalPolicy, onValueChange = { recusalPolicy = it }, label = { Text("Recusal Policy") }, modifier = Modifier.fillMaxWidth(), minLines = 2, colors = auditSearchFieldColors())
                OutlinedTextField(value = votingPolicy, onValueChange = { votingPolicy = it }, label = { Text("Voting Policy") }, modifier = Modifier.fillMaxWidth(), minLines = 2, colors = auditSearchFieldColors())
                Button(
                    onClick = {
                        val q = quorumStr.toIntOrNull() ?: 4
                        val m = membersStr.toIntOrNull() ?: 6
                        if (isNew) {
                            onCreateCommittee(
                                name.trim(), kind, dept.trim(), chair.trim(), sec.trim(), cadence.trim(),
                                orderRef.trim(), q, m, policyRef.trim(), recusalPolicy.trim(), votingPolicy.trim(), membersList.trim()
                            )
                        } else if (existing != null) {
                            onUpdateCommittee(
                                existing.copy(
                                    name = name.trim(),
                                    kind = kind,
                                    departmentName = dept.trim(),
                                    orderRef = orderRef.trim(),
                                    cadence = cadence.trim(),
                                    quorum = q,
                                    memberCount = m,
                                    chairName = chair.trim(),
                                    secretaryName = sec.trim(),
                                    policyRef = policyRef.trim(),
                                    recusalPolicy = recusalPolicy.trim(),
                                    votingPolicy = votingPolicy.trim(),
                                    membersList = membersList.trim()
                                )
                            )
                        }
                        showEditorSheet = false
                        editingCommittee = null
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isNew) "Save Committee Constitution" else "Update Constitution")
                }
            }
        }
    }

    // Delete Committee Confirmation Dialog
    deletingCommittee?.let { com ->
        AlertDialog(
            onDismissRequest = { deletingCommittee = null },
            title = { Text("Delete Audit Committee?") },
            text = { Text("Remove '${com.name}' (${com.orderRef}) from the Audit Committees registry?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCommittee(com)
                        deletingCommittee = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Danger)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deletingCommittee = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun CommitteeDetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

// =========================================================================
// 2. PERIODIC RETURNS SCREEN (2 Top Tabs: Department Returns | Directorate & State)
//    Upgraded with + Assign Return, Linked Audit pill, Frequency & Office/Unit filters
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReturnsScreen(
    returns: List<PeriodicReturnEntity>,
    departments: List<DepartmentEntity>,
    audits: List<AuditEntity>,
    canApproveReturns: Boolean,
    canAssignReturns: Boolean,
    onAssignReturn: (
        title: String,
        department: DepartmentEntity,
        unitName: String,
        linkedAudit: AuditEntity?,
        frequency: String,
        dueDate: String,
        instructions: String
    ) -> Unit,
    onAdvanceReturn: (PeriodicReturnEntity, String, String) -> Unit,
    onOpenAudit: (String) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val dark = isDarkSurface()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf("All") }
    var deptFilter by rememberSaveable { mutableStateOf("All") }
    var unitFilter by rememberSaveable { mutableStateOf("All") }
    var sortBy by rememberSaveable { mutableStateOf("Outstanding Paras") }
    var activeReturn by remember { mutableStateOf<PeriodicReturnEntity?>(null) }
    var showAssignSheet by remember { mutableStateOf(false) }

    val deptOptions = remember(departments) { listOf("All") + departments.map { it.name }.distinct() }
    val unitOptions = remember(departments, returns, deptFilter) {
        val fromDepts = departments
            .filter { deptFilter == "All" || it.name == deptFilter }
            .flatMap { parseDepartmentUnits(it) }
        val fromReturns = returns.map { it.unitName }.filter { it.isNotBlank() }
        listOf("All") + (fromDepts + fromReturns).distinct().sorted()
    }

    val filtered = remember(returns, searchQuery, statusFilter, deptFilter, unitFilter, sortBy) {
        val list = returns.filter { ret ->
            val matchesSt = statusFilter == "All" || ret.status == statusFilter
            val matchesDept = deptFilter == "All" || ret.departmentName == deptFilter
            val matchesUnit = unitFilter == "All" || ret.unitName == unitFilter
            val matchesQ = searchQuery.isBlank() ||
                ret.departmentName.contains(searchQuery, true) ||
                ret.unitName.contains(searchQuery, true) ||
                ret.title.contains(searchQuery, true) ||
                (ret.auditCode?.contains(searchQuery, true) == true) ||
                ret.periodLabel.contains(searchQuery, true) ||
                ret.ownerName.contains(searchQuery, true)
            matchesSt && matchesDept && matchesUnit && matchesQ
        }
        when (sortBy) {
            "Recovery Balance" -> list.sortedByDescending { it.recoveryBalanceLakh }
            "Department (A-Z)" -> list.sortedBy { it.departmentName }
            else -> list.sortedByDescending { it.outstandingParas }
        }
    }

    val totalIssued = remember(returns) { returns.sumOf { it.issuedParas } }
    val totalDisposed = remember(returns) { returns.sumOf { it.disposedParas } }
    val totalOutstanding = remember(returns) { returns.sumOf { it.outstandingParas } }
    val totalRecoveryLakh = remember(returns) { returns.sumOf { it.recoveryBalanceLakh } }

    val topTabs = remember(returns.size) {
        listOf(
            ModuleTabSpec("dept_returns", "Department Returns", returns.size),
            ModuleTabSpec("state_consolidation", "Directorate & State")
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
                                Text("Periodic Returns", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "$totalOutstanding outstanding paras · ${FormatUtils.formatAmountLakh(totalRecoveryLakh)} recovery",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("returns_back_btn")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    ModuleTopTabs(tabs = topTabs, selectedIndex = selectedTab, onSelect = { selectedTab = it })
                }
            }
        },
        floatingActionButton = {
            if (canAssignReturns && selectedTab == 0 && departments.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showAssignSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .demoHighlight("assign_return_fab", RoundedCornerShape(16.dp))
                        .testTag("assign_return_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Assign Periodic Return")
                }
            }
        }
    ) { innerPadding ->
        SwipeableTabContent(
            tabCount = topTabs.size,
            selectedIndex = selectedTab,
            onSelectIndex = { selectedTab = it },
            screenKey = "returns",
            modifier = Modifier.padding(innerPadding)
        ) { pageIndex ->
            when (pageIndex) {
                // TAB 0: DEPARTMENT RETURNS
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            ExpandableSearchFilterSortBar(
                                summaryText = "${filtered.size} of ${returns.size} returns",
                                searchQuery = searchQuery,
                                onSearchChange = { searchQuery = it },
                                searchPlaceholder = "Search department, unit, audit code, title…",
                                filterGroups = listOf(
                                    FilterGroupSpec(
                                        label = "Status",
                                        options = listOf("All", "Draft", "Submitted", "Returned", "Accepted"),
                                        selected = statusFilter,
                                        onSelect = { statusFilter = it }
                                    ),
                                    FilterGroupSpec(
                                        label = "Department",
                                        options = deptOptions,
                                        selected = deptFilter,
                                        onSelect = {
                                            deptFilter = it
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
                                sortOptions = listOf("Outstanding Paras", "Recovery Balance", "Department (A-Z)"),
                                selectedSort = sortBy,
                                defaultSort = "Outstanding Paras",
                                onSortSelect = { sortBy = it },
                                onResetAll = {
                                    searchQuery = ""
                                    statusFilter = "All"
                                    deptFilter = "All"
                                    unitFilter = "All"
                                    sortBy = "Outstanding Paras"
                                },
                                testTagPrefix = "returns_dept"
                            )
                        }
                        items(filtered, key = { it.id }) { ret ->
                            val disposalPct = if (ret.issuedParas == 0) 100 else ((ret.disposedParas * 100) / ret.issuedParas).coerceIn(0, 100)
                            AuditCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("return_card_${ret.id}"),
                                shape = RoundedCornerShape(18.dp),
                                elevation = 6.dp,
                                onClick = { activeReturn = ret }
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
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
                                            CodePill(ret.periodLabel)
                                            StatusBadge(ret.status, showDot = true)
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(11.dp), tint = MaterialTheme.colorScheme.primary)
                                                    Text(ret.frequency, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                            if (ret.syncState == "PENDING") StatusBadge("Queued")
                                        }
                                        Text(
                                            text = FormatUtils.formatAmountLakh(ret.recoveryBalanceLakh),
                                            style = MonoCodeStyle,
                                            fontWeight = FontWeight.Bold,
                                            color = if (dark) AuditStatusColors.WarningOnDark else AuditStatusColors.WarningDark
                                        )
                                    }

                                    if (ret.title.isNotBlank()) {
                                        Text(ret.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        buildString {
                                            append(ret.departmentName)
                                            if (ret.unitName.isNotBlank()) append(" · ${ret.unitName}")
                                        },
                                        style = if (ret.title.isBlank()) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall,
                                        fontWeight = if (ret.title.isBlank()) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (ret.title.isBlank()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                                    )

                                    // Linked Audit Code pill (tappable to jump directly to Audit Detail)
                                    if (!ret.auditId.isNullOrBlank() && !ret.auditCode.isNullOrBlank()) {
                                        Surface(
                                            onClick = { onOpenAudit(ret.auditId) },
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    "Linked Audit: ${ret.auditCode}",
                                                    style = MonoCodeStyle,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                                Icon(
                                                    Icons.Rounded.OpenInNew,
                                                    contentDescription = "Open linked audit",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        "Owner: ${ret.ownerName} · Due: ${ret.dueDate} · FY ${ret.fiscalYear}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        ReturnStatCell("Issued", "${ret.issuedParas}", MaterialTheme.colorScheme.onSurface)
                                        ReturnStatCell("Disposed", "${ret.disposedParas}", AuditStatusColors.Success)
                                        ReturnStatCell("Outstanding", "${ret.outstandingParas}", AuditStatusColors.Danger)
                                        ReturnStatCell("Disposal %", "$disposalPct%", MaterialTheme.colorScheme.primary)
                                    }
                                    AuditProgressBar(progressPercent = disposalPct, color = AuditStatusColors.Success)
                                    Text(ret.narrative, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // TAB 1: DIRECTORATE & STATE CONSOLIDATION
                else -> {
                    val stateDisposalPct = if (totalIssued == 0) 100 else (totalDisposed * 100 / totalIssued)
                    val byPeriod = remember(returns) { returns.groupBy { it.periodLabel } }
                    val acceptedCount = remember(returns) { returns.count { it.status == "Accepted" } }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            AuditCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                elevation = 6.dp,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Text("State-Level Consolidated Position", style = MaterialTheme.typography.titleMedium)
                                        }
                                        CodePill("$acceptedCount/${returns.size} accepted")
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        ReturnStatCell("Issued", "$totalIssued", MaterialTheme.colorScheme.onSurface)
                                        ReturnStatCell("Disposed", "$totalDisposed", AuditStatusColors.Success)
                                        ReturnStatCell("Outstanding", "$totalOutstanding", AuditStatusColors.Danger)
                                        ReturnStatCell("Disposal %", "$stateDisposalPct%", MaterialTheme.colorScheme.primary)
                                    }
                                    AuditProgressBar(progressPercent = stateDisposalPct, color = MaterialTheme.colorScheme.primary)
                                    Text("Consolidated Recovery Balance: ${FormatUtils.formatAmountLakh(totalRecoveryLakh)}", style = MonoCodeStyle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        byPeriod.forEach { (period, periodList) ->
                            item(key = "cons_$period") {
                                val pIssued = periodList.sumOf { it.issuedParas }
                                val pDisposed = periodList.sumOf { it.disposedParas }
                                val pOut = periodList.sumOf { it.outstandingParas }
                                val pRec = periodList.sumOf { it.recoveryBalanceLakh }
                                val pPct = if (pIssued == 0) 100 else (pDisposed * 100 / pIssued)
                                AuditCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = 6.dp) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                CodePill(period)
                                                Text("${periodList.size} returns", style = MaterialTheme.typography.titleSmall)
                                            }
                                            Text(FormatUtils.formatAmountLakh(pRec), style = MonoCodeStyle, color = AuditStatusColors.WarningDark)
                                        }
                                        AuditProgressBar(progressPercent = pPct, color = AuditStatusColors.Success)
                                        Text("Issued $pIssued · Disposed $pDisposed · Outstanding $pOut ($pPct% settled)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Submit / Accept / Return Workflow Sheet
    activeReturn?.let { ret ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var narrative by remember { mutableStateOf(ret.narrative) }

        ModalBottomSheet(onDismissRequest = { activeReturn = null }, sheetState = sheetState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CodePill(ret.periodLabel)
                    StatusBadge(ret.status)
                    if (!ret.auditCode.isNullOrBlank()) CodePill(ret.auditCode)
                }
                Text(ret.title.ifBlank { ret.departmentName }, style = MaterialTheme.typography.headlineSmall)
                if (ret.unitName.isNotBlank()) {
                    Text("${ret.departmentName} · ${ret.unitName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                OutlinedTextField(
                    value = narrative,
                    onValueChange = { narrative = it },
                    label = { Text("Submission / Review Narrative") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = auditSearchFieldColors()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (ret.status in listOf("Draft", "Returned")) {
                        Button(
                            onClick = {
                                onAdvanceReturn(ret, "Submitted", narrative)
                                activeReturn = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Submit Return")
                        }
                    } else if (ret.status == "Submitted" && canApproveReturns) {
                        OutlinedButton(
                            onClick = {
                                onAdvanceReturn(ret, "Returned", narrative)
                                activeReturn = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Return for Revision")
                        }
                        Button(
                            onClick = {
                                onAdvanceReturn(ret, "Accepted", narrative)
                                activeReturn = null
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Success)
                        ) {
                            Text("Accept Return")
                        }
                    } else {
                        OutlinedButton(onClick = { activeReturn = null }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Text("Close")
                        }
                    }
                }
            }
        }
    }

    // + Assign Periodic Return Bottom Sheet
    if (showAssignSheet && departments.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var title by remember { mutableStateOf("") }
        var selectedDept by remember { mutableStateOf(departments.first()) }
        var unitName by remember { mutableStateOf("") }
        var linkedAudit by remember { mutableStateOf<AuditEntity?>(audits.firstOrNull { it.departmentId == departments.first().id }) }
        var frequency by remember { mutableStateOf("Quarterly") }
        var customFreq by remember { mutableStateOf("Every 6 months") }
        var dueDate by remember { mutableStateOf("30 Jun 2026") }
        var instructions by remember { mutableStateOf("File department voucher reconciliation, para disposal summary & recovery statement.") }

        val deptUnits = remember(selectedDept) { parseDepartmentUnits(selectedDept) }
        val deptAudits = remember(selectedDept, audits) { audits.filter { it.departmentId == selectedDept.id } }

        ModalBottomSheet(onDismissRequest = { showAssignSheet = false }, sheetState = sheetState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Assign Periodic Return", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Return Title") },
                    placeholder = { Text("e.g., Q1 PFMS Voucher & Recovery Return") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = auditSearchFieldColors()
                )
                Text("Department", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    departments.forEach { d ->
                        FilterChip(
                            selected = selectedDept.id == d.id,
                            onClick = {
                                selectedDept = d
                                unitName = ""
                                linkedAudit = audits.firstOrNull { it.departmentId == d.id }
                            },
                            label = { Text(d.name) },
                            colors = auditFilterChipColors()
                        )
                    }
                }
                if (deptUnits.isNotEmpty()) {
                    Text("Office / Unit (optional)", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = unitName.isBlank(), onClick = { unitName = "" }, label = { Text("Department-wide") }, colors = auditFilterChipColors())
                        deptUnits.forEach { u ->
                            FilterChip(selected = unitName == u, onClick = { unitName = u }, label = { Text(u) }, colors = auditFilterChipColors())
                        }
                    }
                }
                if (deptAudits.isNotEmpty()) {
                    Text("Link to Audit (optional)", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = linkedAudit == null, onClick = { linkedAudit = null }, label = { Text("Standalone") }, colors = auditFilterChipColors())
                        deptAudits.forEach { a ->
                            FilterChip(selected = linkedAudit?.id == a.id, onClick = { linkedAudit = a }, label = { Text(a.code) }, colors = auditFilterChipColors())
                        }
                    }
                }
                Text("Frequency", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Monthly", "Quarterly", "Half-Yearly", "Yearly", "Custom").forEach { f ->
                        FilterChip(selected = frequency == f, onClick = { frequency = f }, label = { Text(f) }, colors = auditFilterChipColors())
                    }
                }
                if (frequency == "Custom") {
                    OutlinedTextField(value = customFreq, onValueChange = { customFreq = it }, label = { Text("Custom Interval") }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = auditSearchFieldColors())
                }
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("First Return Due Date") }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = auditSearchFieldColors())
                OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("Instructions for Department") }, modifier = Modifier.fillMaxWidth(), minLines = 2, colors = auditSearchFieldColors())
                Button(
                    onClick = {
                        val effectiveFreq = if (frequency == "Custom") customFreq.trim().ifBlank { "Custom" } else frequency
                        onAssignReturn(title.trim(), selectedDept, unitName, linkedAudit, effectiveFreq, dueDate.trim(), instructions.trim())
                        showAssignSheet = false
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Assign Periodic Return") }
            }
        }
    }
}

@Composable
private fun ReturnStatCell(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MonoMetricStyle.copy(fontSize = 15.sp), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// =========================================================================
// 3. USERS & ROLE PERMISSIONS SCREEN (2 Top Tabs: Users | Roles & Permissions)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersPermissionsScreen(
    users: List<UserEntity>,
    rolePermissions: List<RolePermissionEntity>,
    currentUser: UserEntity,
    onTogglePermission: (RolePermissionEntity, String) -> Unit,
    onSwitchUser: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var userQuery by rememberSaveable { mutableStateOf("") }
    var roleFilter by rememberSaveable { mutableStateOf("All") }
    var userSort by rememberSaveable { mutableStateOf("Name (A-Z)") }
    var selectedRoleKey by rememberSaveable { mutableStateOf(rolePermissions.firstOrNull()?.roleKey ?: "director") }

    val isAdmin = currentUser.role == "admin"

    val allActions = remember {
        listOf(
            "audit.create" to "Create & schedule audits",
            "audit.execute" to "Execute fieldwork checklists",
            "audit.approve" to "Approve & close audits",
            "finding.create" to "Raise audit findings",
            "finding.respond" to "Submit ATR responses",
            "observation.escalate" to "Escalate compliance items",
            "report.approve" to "Approve & finalise reports",
            "team.manage" to "Manage audit teams",
            "committee.manage" to "Manage audit committee constitutions",
            "return.approve" to "Accept / return periodic returns",
            "analytics.review" to "Review PFMS flagged anomalies"
        )
    }

    val topTabs = remember(users.size, rolePermissions.size) {
        listOf(
            ModuleTabSpec("users", "Users", users.size),
            ModuleTabSpec("roles_permissions", "Roles & Permissions", rolePermissions.size)
        )
    }

    val filteredUsers = remember(users, userQuery, roleFilter, userSort) {
        val list = users.filter { u ->
            val matchesRole = roleFilter == "All" || u.roleLabel.contains(roleFilter, true) || u.role.equals(roleFilter, true)
            val matchesQ = userQuery.isBlank() ||
                u.name.contains(userQuery, true) ||
                u.designation.contains(userQuery, true) ||
                u.email.contains(userQuery, true) ||
                u.district.contains(userQuery, true)
            matchesRole && matchesQ
        }
        when (userSort) {
            "Role" -> list.sortedBy { it.roleLabel }
            "District" -> list.sortedBy { it.district }
            else -> list.sortedBy { it.name }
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
                                Text("Users & Role Permissions", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${users.size} officers · ${rolePermissions.size} RBAC roles",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("users_back_btn")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    ModuleTopTabs(tabs = topTabs, selectedIndex = selectedTab, onSelect = { selectedTab = it })
                }
            }
        }
    ) { innerPadding ->
        SwipeableTabContent(
            tabCount = topTabs.size,
            selectedIndex = selectedTab,
            onSelectIndex = { selectedTab = it },
            screenKey = "users",
            modifier = Modifier.padding(innerPadding)
        ) { pageIndex ->
        if (pageIndex == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ExpandableSearchFilterSortBar(
                        summaryText = "${filteredUsers.size} of ${users.size} officers",
                        searchQuery = userQuery,
                        onSearchChange = { userQuery = it },
                        searchPlaceholder = "Search officer name, email, designation, district…",
                        filterGroups = listOf(
                            FilterGroupSpec(
                                label = "Role",
                                options = listOf("All", "admin", "director", "cao", "senior", "junior", "coordinator"),
                                selected = roleFilter,
                                onSelect = { roleFilter = it }
                            )
                        ),
                        sortOptions = listOf("Name (A-Z)", "Role", "District"),
                        selectedSort = userSort,
                        defaultSort = "Name (A-Z)",
                        onSortSelect = { userSort = it },
                        onResetAll = {
                            userQuery = ""
                            roleFilter = "All"
                            userSort = "Name (A-Z)"
                        },
                        testTagPrefix = "users_directory"
                    )
                }
                items(filteredUsers, key = { it.id }) { u ->
                    val isCurrent = u.id == currentUser.id
                    AuditCard(
                        shape = RoundedCornerShape(16.dp),
                        elevation = if (isCurrent) 7.dp else 5.dp,
                        borderColor = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = if (!isCurrent) ({ onSwitchUser(u.id) }) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(name = u.name, colorHex = u.avatarColorHex, sizeDp = 42)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(u.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (isCurrent) StatusBadge("Active")
                                }
                                Text(u.designation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    "${u.email} · ${u.district}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!isCurrent) CodePill("Switch")
                        }
                    }
                }
            }
        } else {
            val activeRole = rolePermissions.find { it.roleKey == selectedRoleKey } ?: rolePermissions.firstOrNull()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isAdmin) {
                    item {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Switch to System Administrator (Arjun Verma) to edit role permissions live.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(rolePermissions, key = { it.roleKey }) { rp ->
                            FilterChip(
                                selected = activeRole?.roleKey == rp.roleKey,
                                onClick = { selectedRoleKey = rp.roleKey },
                                label = { Text(rp.roleLabel) },
                                colors = auditFilterChipColors()
                            )
                        }
                    }
                }
                activeRole?.let { rp ->
                    val granted = rp.actionsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
                    item(key = "card_${rp.roleKey}") {
                        AuditCard(shape = RoundedCornerShape(18.dp), elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Text(rp.roleLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (rp.syncState == "PENDING") StatusBadge("Queued")
                                        CodePill("${granted.size}/${allActions.size}")
                                    }
                                }
                                Text(rp.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                allActions.forEach { (key, label) ->
                                    val enabled = key in granted
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        Switch(
                                            checked = enabled,
                                            enabled = isAdmin && rp.roleKey != "admin",
                                            onCheckedChange = { onTogglePermission(rp, key) }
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

// =========================================================================
// 4. PROJECT GUIDE SCREEN (3 Top Tabs: Pages & Modules | Workflows | Roles)
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectGuideScreen(
    onNavigateModule: (String) -> Unit,
    onLaunchSingleDemo: (String) -> Unit = {},
    onLaunchAllDemos: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var areaFilter by rememberSaveable { mutableStateOf("All") }

    val pagesCatalog = remember {
        listOf(
            GuideModuleItem("Dashboard", "Core", "home", "Executive KPI pastel grid, PFMS alert spotlight, quick actions, and live offline sync card."),
            GuideModuleItem("Work Inbox", "Core", "inbox", "3 tabs: Pending Work queue, Official Correspondence register, and Notifications feed (including Audit Intimation Notices)."),
            GuideModuleItem("Audit Planning", "Planning", "planning", "5 tabs: Annual Plan (recurrence, units, Edit/Delete, notice read status), Audit Universe & Templates (reusable templates + auditees), Calendar, Risk Assessment, and Resources."),
            GuideModuleItem("Audits & Workspace", "Execution", "audits", "6 lifecycle tabs + 10-tab Audit Detail with top Audit Intimation Notice Banner (4 automated reminders + department read receipts) and inline Report Workbench on Reports tab."),
            GuideModuleItem("Findings & Compliance", "Assurance", "findings", "7 tabs: Findings, Objection Register, Open, Escalated, Resolved, All Cases, and Comms Log."),
            GuideModuleItem("Analytics & PFMS", "Assurance", "analytics", "4 tabs: Overview, Official Metrics, 5×5 Risk Matrix, and Flagged Payments triage."),
            GuideModuleItem("Documents, Rules & Reports", "Knowledge", "docs", "4 tabs: Offline-capable Documents Vault, Bilingual Rules & GOs, shared Report Workbench (Full-Screen Preview, Revise Draft, Delete Draft), and Templates."),
            GuideModuleItem("Departments & Units", "Governance", "departments", "3 tabs: Department List, Office Directory, and System Study reviews."),
            GuideModuleItem("Audit Committees", "Governance", "committees", "Audit Committee constitution registry (Ordinary II-A, Serious II-B, State Oversight) with quorum, recusal & voting policies; Admin/Director/CAO edit & delete."),
            GuideModuleItem("Periodic Returns", "Governance", "returns", "2 tabs: Department Returns with + Assign Return, tappable Linked Audit pills & Office/Unit filters, plus Directorate & State consolidation."),
            GuideModuleItem("Settings & Offline", "Admin", "settings", "5 tabs: Offline & Sync (with offline document downloads), General, Notifications, Data & Retention, Developer & Integrations.")
        )
    }

    val roleGuides = remember {
        listOf(
            Triple("System Administrator", "Full Platform Governance", "Manage users, customize live RBAC permission matrix, manage Audit Committee constitutions, inspect activity & login audit trail, configure retention."),
            Triple("Director of Internal Audit", "Statutory Head", "Approve Annual Audit Plans & Audit Committee constitutions, oversee state-level Periodic Return consolidation, approve & issue final DSC-signed reports."),
            Triple("Chief Audit Officer (CAO)", "Review & Quality Control", "Plan audits from reusable templates, verify Audit Intimation Notice read receipts, review audits, manage committees, triage PFMS payment anomalies, escalate overdue ATR items."),
            Triple("Senior Auditor", "Field Team Lead", "Lead field engagements, resend audit notices & reminders, issue Record Requisitions, execute Checklists, log frozen Evidence, raise quantified Findings, draft & revise Reports."),
            Triple("Junior Auditor", "Field Execution Support", "Execute assigned checklist procedures, attach working papers & evidence, post field discussion updates—even offline."),
            Triple("Department Coordinator", "Auditee Liaison", "Acknowledge Audit Intimation Notices (Mark Notice as Read), fulfill Record Requests, submit Department ATR responses to findings, file Periodic Returns.")
        )
    }

    val allWorkflowsCount = WorkflowDemoCatalog.allWorkflows.size
    val topTabs = remember(pagesCatalog.size, allWorkflowsCount, roleGuides.size) {
        listOf(
            ModuleTabSpec("pages", "Pages & Modules", pagesCatalog.size),
            ModuleTabSpec("workflows", "Workflows", allWorkflowsCount),
            ModuleTabSpec("roles", "Roles", roleGuides.size)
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
                                Text("Project Guide & Handbook", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Modules, end-to-end workflows & RBAC roles",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("guide_back_btn")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                    )
                    ModuleTopTabs(tabs = topTabs, selectedIndex = selectedTab, onSelect = { selectedTab = it })
                }
            }
        }
    ) { innerPadding ->
        val allWorkflows = WorkflowDemoCatalog.allWorkflows
        val dark = isDarkSurface()
        SwipeableTabContent(
            tabCount = topTabs.size,
            selectedIndex = selectedTab,
            onSelectIndex = { selectedTab = it },
            screenKey = "guide",
            modifier = Modifier.padding(innerPadding)
        ) { pageIndex ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ExpandableSearchFilterSortBar(
                        summaryText = when (pageIndex) {
                            0 -> "${pagesCatalog.size} AMS modules documented"
                            1 -> "${allWorkflows.size} interactive workflow demos"
                            else -> "${roleGuides.size} governance roles"
                        },
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        searchPlaceholder = "Search pages, workflows, offline sync, roles…",
                        filterGroups = if (pageIndex == 0) listOf(
                            FilterGroupSpec(
                                label = "Area",
                                options = listOf("All", "Core", "Planning", "Execution", "Assurance", "Knowledge", "Governance", "Admin"),
                                selected = areaFilter,
                                onSelect = { areaFilter = it }
                            )
                        ) else emptyList(),
                        onResetAll = {
                            searchQuery = ""
                            areaFilter = "All"
                        },
                        testTagPrefix = "guide"
                    )
                }
                when (pageIndex) {
                    0 -> {
                        val filteredPages = pagesCatalog.filter { p ->
                            val matchesArea = areaFilter == "All" || p.area == areaFilter
                            val matchesQ = searchQuery.isBlank() || p.name.contains(searchQuery, true) || p.summary.contains(searchQuery, true)
                            matchesArea && matchesQ
                        }
                        items(filteredPages, key = { it.name }) { mod ->
                            AuditCard(shape = RoundedCornerShape(16.dp), elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(mod.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        CodePill(mod.area)
                                    }
                                    Text(mod.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    OutlinedButton(onClick = { onNavigateModule(mod.moduleKey) }, shape = RoundedCornerShape(10.dp)) {
                                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Open ${mod.name}")
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        item {
                            Button(
                                onClick = onLaunchAllDemos,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("guide_demo_all_btn")
                            ) {
                                Icon(Icons.Rounded.PlaylistPlay, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Demo All ${allWorkflows.size} Workflows (Live Auto-Play)", fontWeight = FontWeight.Bold)
                            }
                        }
                        val filteredWorkflows = allWorkflows.filter { wf ->
                            searchQuery.isBlank() ||
                                wf.title.contains(searchQuery, true) ||
                                wf.intro.contains(searchQuery, true) ||
                                wf.roles.any { it.contains(searchQuery, true) }
                        }
                        items(filteredWorkflows, key = { it.id }) { wf ->
                            val set = wf.tone.colors
                            val iconBg = if (dark) set.iconBgDark else set.iconBgLight
                            val ink = if (dark) set.inkDark else set.inkLight
                            AuditCard(shape = RoundedCornerShape(18.dp), elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(iconBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = ink, modifier = Modifier.size(20.dp))
                                            }
                                            Text(wf.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                        CodePill("${wf.steps.size} steps")
                                    }
                                    Text(wf.intro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${wf.roles.joinToString(" · ")} · ${wf.duration}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = { onLaunchSingleDemo(wf.id) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("guide_run_demo_${wf.id}")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Demo", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        val filteredRoles = roleGuides.filter {
                            searchQuery.isBlank() || it.first.contains(searchQuery, true) || it.third.contains(searchQuery, true)
                        }
                        items(filteredRoles, key = { it.first }) { (roleName, scope, desc) ->
                            AuditCard(shape = RoundedCornerShape(16.dp), elevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(roleName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        StatusBadge(scope)
                                    }
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class GuideModuleItem(
    val name: String,
    val area: String,
    val moduleKey: String,
    val summary: String
)

