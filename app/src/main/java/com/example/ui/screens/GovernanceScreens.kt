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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommitteeEntity
import com.example.data.PeriodicReturnEntity
import com.example.data.RolePermissionEntity
import com.example.data.UserEntity
import com.example.ui.components.AuditCard
import com.example.ui.components.AuditProgressBar
import com.example.ui.components.CodePill
import com.example.ui.components.FormatUtils
import com.example.ui.components.StatusBadge
import com.example.ui.components.UserAvatar
import com.example.ui.components.auditFilterChipColors
import com.example.ui.components.auditSearchFieldColors
import com.example.ui.components.isDarkSurface
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoMetricStyle

// =========================================================================
// 1. AUDIT COMMITTEES & PROCEEDINGS SCREEN
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommitteesScreen(
    committees: List<CommitteeEntity>,
    canManageCommittees: Boolean,
    onRecordProceedings: (CommitteeEntity, String, String) -> Unit,
    onCreateCommittee: (String, String, String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedCommittee by remember { mutableStateOf<CommitteeEntity?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp, tonalElevation = 0.dp) {
                Column {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Audit Committees", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${committees.size} constituted committees · Quorum & minutes",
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
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                }
            }
        },
        floatingActionButton = {
            if (canManageCommittees) {
                FloatingActionButton(
                    onClick = { showCreateSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("committees_create_fab")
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(committees, key = { it.id }) { com ->
                AuditCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = 6.dp,
                    onClick = { selectedCommittee = com }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(com.kind)
                                StatusBadge(com.meetingPhase, showDot = true)
                                if (com.syncState == "PENDING") StatusBadge("Queued")
                            }
                            if (com.policyReady) {
                                Icon(
                                    Icons.Rounded.Verified,
                                    contentDescription = "Quorum policy ready",
                                    tint = AuditStatusColors.Success,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Text(com.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${com.departmentName} · ${com.orderRef} · ${com.cadence}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(com.nextMeetingDate, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            CodePill("Quorum ${com.quorum}/${com.memberCount}")
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(com.nextMeetingVenue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    "Chair: ${com.chairName} · Secretary: ${com.secretaryName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    com.latestMinutes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedCommittee?.let { com ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var phase by remember { mutableStateOf(com.meetingPhase) }
        var minutes by remember { mutableStateOf(com.latestMinutes) }

        ModalBottomSheet(onDismissRequest = { selectedCommittee = null }, sheetState = sheetState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(com.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Constitution Order: ${com.orderRef} · Quorum ${com.quorum} of ${com.memberCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Meeting Stage", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Scheduled", "Agenda Circulated", "Minutes Confirmed")) { st ->
                        FilterChip(selected = phase == st, onClick = { phase = st }, label = { Text(st) })
                    }
                }
                OutlinedTextField(
                    value = minutes,
                    onValueChange = { minutes = it },
                    label = { Text("Proceedings / Resolutions / Conflict Disclosures") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onRecordProceedings(com, phase, minutes)
                        selectedCommittee = null
                    },
                    enabled = canManageCommittees,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (canManageCommittees) "Record Proceedings & Sync" else "Read-Only Role")
                }
            }
        }
    }

    if (showCreateSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var name by remember { mutableStateOf("") }
        var kind by remember { mutableStateOf("Ordinary") }
        var dept by remember { mutableStateOf("Health & Family Welfare") }
        var chair by remember { mutableStateOf("Director (Department)") }
        var sec by remember { mutableStateOf("Department Coordinator") }

        ModalBottomSheet(onDismissRequest = { showCreateSheet = false }, sheetState = sheetState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Constitute Audit Committee", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Committee Title") }, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Ordinary", "Serious Irregularities", "State Oversight")) { k ->
                        FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k) })
                    }
                }
                OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department / Scope") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = chair, onValueChange = { chair = it }, label = { Text("Chairperson") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sec, onValueChange = { sec = it }, label = { Text("Member Secretary") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateCommittee(name, kind, dept, chair, sec, "Quarterly")
                            showCreateSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Committee")
                }
            }
        }
    }
}

// =========================================================================
// 2. PERIODIC RETURNS & PARA MOVEMENT SCREEN
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnsScreen(
    returns: List<PeriodicReturnEntity>,
    canApproveReturns: Boolean,
    onAdvanceReturn: (PeriodicReturnEntity, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val dark = isDarkSurface()
    var statusFilter by remember { mutableStateOf("All") }
    var activeReturn by remember { mutableStateOf<PeriodicReturnEntity?>(null) }

    val filtered = remember(returns, statusFilter) {
        if (statusFilter == "All") returns else returns.filter { it.status == statusFilter }
    }
    val totalOutstandingParas = remember(returns) { returns.sumOf { it.outstandingParas } }
    val totalRecoveryLakh = remember(returns) { returns.sumOf { it.recoveryBalanceLakh } }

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
                                    "$totalOutstandingParas outstanding paras · ${FormatUtils.formatAmountLakh(totalRecoveryLakh)} recovery",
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
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("All", "Draft", "Submitted", "Returned", "Accepted")) { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st) },
                            colors = auditFilterChipColors()
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { ret ->
                val disposalPct = if (ret.issuedParas == 0) 100 else ((ret.disposedParas * 100) / ret.issuedParas).coerceIn(0, 100)
                AuditCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = 6.dp,
                    onClick = { activeReturn = ret }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                CodePill(ret.periodLabel)
                                StatusBadge(ret.status, showDot = true)
                                if (ret.syncState == "PENDING") StatusBadge("Queued")
                            }
                            Text(
                                text = FormatUtils.formatAmountLakh(ret.recoveryBalanceLakh),
                                style = MonoCodeStyle,
                                fontWeight = FontWeight.Bold,
                                color = if (dark) AuditStatusColors.WarningOnDark else AuditStatusColors.WarningDark
                            )
                        }

                        Text(ret.departmentName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Owner: ${ret.ownerName} · Due: ${ret.dueDate} · FY ${ret.fiscalYear}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ReturnStatCell("Issued", "${ret.issuedParas}", MaterialTheme.colorScheme.onSurface)
                            ReturnStatCell("Disposed", "${ret.disposedParas}", AuditStatusColors.Success)
                            ReturnStatCell("Outstanding", "${ret.outstandingParas}", AuditStatusColors.Danger)
                            ReturnStatCell("Disposal %", "$disposalPct%", MaterialTheme.colorScheme.primary)
                        }

                        AuditProgressBar(progressPercent = disposalPct, color = AuditStatusColors.Success)

                        Text(
                            ret.narrative,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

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
                }
                Text(ret.departmentName, style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = narrative,
                    onValueChange = { narrative = it },
                    label = { Text("Submission / Review Narrative") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                        OutlinedButton(
                            onClick = { activeReturn = null },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Close")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReturnStatCell(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MonoMetricStyle.copy(fontSize = 15.sp), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// =========================================================================
// 3. USERS DIRECTORY & EDITABLE ROLE PERMISSION MATRIX SCREEN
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

    var selectedTab by remember { mutableIntStateOf(0) }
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
            "committee.manage" to "Manage committees & minutes",
            "return.approve" to "Accept / return periodic returns",
            "analytics.review" to "Review PFMS flagged anomalies"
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
                listOf("Officers (${users.size})", "Role Matrix").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                        colors = segColors,
                        modifier = Modifier.testTag("users_tab_$idx")
                    ) {
                        Text(label)
                    }
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(users, key = { it.id }) { u ->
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
                                if (!isCurrent) {
                                    CodePill("Switch")
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isAdmin) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Switch to System Administrator (Arjun Verma) to edit role permissions live.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    items(rolePermissions, key = { it.roleKey }) { rp ->
                        val granted = remember(rp.actionsCsv) {
                            rp.actionsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
                        }
                        AuditCard(
                            shape = RoundedCornerShape(18.dp),
                            elevation = 6.dp,
                            modifier = Modifier.fillMaxWidth()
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
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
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

// =========================================================================
// 4. PROJECT GUIDE & WORKFLOW PLAYBOOKS SCREEN
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectGuideScreen(
    onNavigateModule: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }

    val playbooks = remember {
        listOf(
            GuidePlaybook(
                step = "01",
                title = "Offline-First Fieldwork & Sync",
                moduleKey = "settings",
                actionLabel = "Open Offline Settings",
                summary = "Every audit, finding, compliance item, committee record, and return is stored locally in Room SQLite. Toggle Work Offline Mode in Settings to inspect or update records with zero network; edits queue in the Sync Outbox and sync automatically on reconnect."
            ),
            GuidePlaybook(
                step = "02",
                title = "Download Documents for Offline Reading",
                moduleKey = "docs",
                actionLabel = "Open Documents Vault",
                summary = "Turn on 'Make Documents Available Offline' in Settings or tap the download icon on any Guideline, Policy, Circular, or Report. Downloaded files are stored locally on device and remain readable offline; uncached files display an offline prompt."
            ),
            GuidePlaybook(
                step = "03",
                title = "Annual Audit Planning & Workload",
                moduleKey = "planning",
                actionLabel = "Open Audit Planning",
                summary = "Review Q1–Q4 FY 2026-27 horizontal quarterly cards, prioritise departments by risk score, balance Senior/Junior officer days, and schedule new Financial, Performance, Compliance, IT, or Forensic audits."
            ),
            GuidePlaybook(
                step = "04",
                title = "Field Execution, Checklists & Workpapers",
                moduleKey = "audits",
                actionLabel = "Open Audits",
                summary = "Open any audit to execute its checklist (automatically recalculating progress %), file new working papers (WP-A to WP-G), log field evidence, raise findings with financial impact, and post team notes."
            ),
            GuidePlaybook(
                step = "05",
                title = "Analytics, 5×5 Risk Matrix & PFMS Triage",
                moduleKey = "analytics",
                actionLabel = "Open Analytics",
                summary = "Explore the interactive 5×5 Likelihood × Impact Risk Heatmap and triage flagged PFMS/RTGS/NEFT payment anomalies by Accepting alerts or Rejecting false positives with audit remarks."
            ),
            GuidePlaybook(
                step = "06",
                title = "Committees, Periodic Returns & RBAC",
                moduleKey = "committees",
                actionLabel = "Open Committees",
                summary = "Track Ordinary, Serious Irregularities (SIC), and State Oversight audit committee proceedings, submit or accept Q2/Q3 periodic returns, and customize role permissions as System Administrator."
            )
        )
    }

    val filtered = remember(playbooks, searchQuery) {
        if (searchQuery.isBlank()) playbooks
        else playbooks.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.summary.contains(searchQuery, ignoreCase = true)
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
                                Text("Project Guide & Playbooks", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Mobile AMS workflows & offline reference",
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
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search workflows, offline sync, PFMS…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = auditSearchFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filtered, key = { it.step }) { item ->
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    item.step,
                                    style = MonoCodeStyle.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            item.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { onNavigateModule(item.moduleKey) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(item.actionLabel)
                        }
                    }
                }
            }
        }
    }
}

private data class GuidePlaybook(
    val step: String,
    val title: String,
    val moduleKey: String,
    val actionLabel: String,
    val summary: String
)
