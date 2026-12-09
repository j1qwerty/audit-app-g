package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActivityLogEntity
import com.example.data.AuditEntity
import com.example.data.DepartmentEntity
import com.example.data.FindingEntity
import com.example.data.LoginEventEntity
import com.example.data.MessageEntity
import com.example.data.NoticeEntity
import com.example.ui.components.AuditCard
import com.example.ui.components.AuditProgressBar
import com.example.ui.components.CodePill
import com.example.ui.components.FormatUtils
import com.example.ui.components.StatusBadge
import com.example.ui.components.auditSearchFieldColors
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle

@Composable
private fun SubScreenHeader(title: String, subtitle: String, onBack: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartmentsSubScreen(
    departments: List<DepartmentEntity>,
    audits: List<AuditEntity>,
    findings: List<FindingEntity>,
    onOpenAudit: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedDept by remember { mutableStateOf<DepartmentEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader("Departments & System Study", "${departments.size} UP departments · tap any card to inspect", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(departments, key = { it.id }) { dept ->
                val riskColor = when {
                    dept.riskScore >= 80 -> AuditStatusColors.Danger
                    dept.riskScore >= 65 -> AuditStatusColors.Warning
                    else -> AuditStatusColors.Info
                }
                val deptAuditsCount = audits.count { it.departmentId == dept.id }
                val deptOpenFindings = findings.count { it.departmentId == dept.id && it.status !in listOf("Resolved", "Closed") }
                AuditCard(
                    shape = RoundedCornerShape(16.dp),
                    elevation = 6.dp,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { selectedDept = dept }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CodePill(dept.code)
                                Text(dept.name, style = MaterialTheme.typography.titleSmall)
                            }
                            Text("Risk ${dept.riskScore}", style = MonoCodeStyle, color = riskColor)
                        }
                        AuditProgressBar(progressPercent = dept.riskScore, color = riskColor)
                        Text(
                            text = "${dept.headName} (${dept.headDesignation})",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = dept.unitsSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Budget: ₹${dept.annualBudgetCrore.toInt()} Cr · Staff: ${dept.employeeCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "$deptAuditsCount audits · $deptOpenFindings open",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    selectedDept?.let { dept ->
        val linkedAudits = audits.filter { it.departmentId == dept.id }
        val linkedFindings = findings.filter { it.departmentId == dept.id }
        val exposure = linkedFindings.filter { it.status !in listOf("Resolved", "Closed") }.sumOf { it.amountLakh }
        ModalBottomSheet(onDismissRequest = { selectedDept = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CodePill(dept.code)
                    StatusBadge("Risk ${dept.riskScore}/100")
                }
                Text(dept.name, style = MaterialTheme.typography.headlineSmall)
                Text("${dept.headName} · ${dept.headDesignation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("System Study & Administrative Units", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(dept.unitsSummary, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Annual Budget: ₹${dept.annualBudgetCrore.toInt()} Cr · Workforce: ${dept.employeeCount} · Open Exposure: ${FormatUtils.formatAmountLakh(exposure)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text("Linked Audits (${linkedAudits.size})", style = MaterialTheme.typography.titleSmall)
                linkedAudits.forEach { audit ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedDept = null
                                onOpenAudit(audit.id)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CodePill(audit.code)
                                    StatusBadge(audit.status)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(audit.title, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                            Text("${audit.progress}%", style = MonoCodeStyle, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoticesSubScreen(
    notices: List<NoticeEntity>,
    onMarkRead: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader("Official Notices", "Tap an unread notice to mark acknowledged", onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(notices, key = { it.id }) { notice ->
                AuditCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = 6.dp,
                    containerColor = if (!notice.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
                    borderColor = if (!notice.isRead) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
                    onClick = { if (!notice.isRead) onMarkRead(notice.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                CodePill(notice.referenceNo)
                                StatusBadge(label = notice.category)
                            }
                            if (!notice.isRead) {
                                StatusBadge(label = "Unread", showDot = true)
                            }
                        }
                        Text(notice.title, style = MaterialTheme.typography.titleSmall)
                        Text(notice.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = "Issued by ${notice.issuedBy} · ${notice.issuedAt} · Audience: ${notice.targetRoles}",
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
fun MessagesSubScreen(
    messages: List<MessageEntity>,
    onSendMessage: (threadId: String, subject: String, recipients: String, body: String) -> Unit,
    onBack: () -> Unit
) {
    val grouped = remember(messages) { messages.groupBy { it.threadId } }
    var activeThreadId by remember { mutableStateOf<String?>(null) }
    var draft by remember { mutableStateOf("") }

    BackHandler {
        if (activeThreadId != null) activeThreadId = null else onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (activeThreadId == null) {
            SubScreenHeader("Team Messages", "${grouped.size} active threads · offline replies supported", onBack)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(grouped.entries.toList(), key = { it.key }) { (threadId, threadMsgs) ->
                    val latest = threadMsgs.last()
                    AuditCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = 6.dp,
                        onClick = { activeThreadId = threadId }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(latest.subject, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text(latest.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "${latest.senderName}: ${latest.body}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Text("${threadMsgs.size} message(s)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else {
            val threadMsgs = grouped[activeThreadId].orEmpty()
            val headerMsg = threadMsgs.firstOrNull()
            SubScreenHeader(
                title = headerMsg?.subject ?: "Conversation",
                subtitle = headerMsg?.recipientsSummary ?: "",
                onBack = { activeThreadId = null }
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(threadMsgs, key = { it.id }) { msg ->
                    AuditCard(
                        shape = RoundedCornerShape(14.dp),
                        elevation = 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (msg.syncState == "PENDING") StatusBadge(label = "Queued")
                                    Text(msg.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(msg.body, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp, tonalElevation = 0.dp) {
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
                            onValueChange = { draft = it },
                            placeholder = { Text("Reply to thread…") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = auditSearchFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank() && headerMsg != null) {
                                onSendMessage(headerMsg.threadId, headerMsg.subject, headerMsg.recipientsSummary, draft)
                                draft = ""
                            }
                        },
                        enabled = draft.isNotBlank()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            }
        }
    }
}

@Composable
fun ActivityLogSubScreen(
    logs: List<ActivityLogEntity>,
    loginEvents: List<LoginEventEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader("Activity & Login Audit Trail", "${logs.size} events · ${loginEvents.size} sign-in sessions", onBack)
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
            SegmentedButton(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                colors = segColors
            ) {
                Text("Activity (${logs.size})")
            }
            SegmentedButton(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                colors = segColors
            ) {
                Text("Login History (${loginEvents.size})")
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(logs, key = { it.id }) { log ->
                    AuditCard(
                        shape = RoundedCornerShape(14.dp),
                        elevation = 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(log.action, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    StatusBadge(label = log.entityType)
                                }
                                Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${log.userName} · ${log.timestamp}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(loginEvents, key = { it.id }) { ev ->
                    AuditCard(
                        shape = RoundedCornerShape(14.dp),
                        elevation = 5.dp,
                        borderColor = if (ev.status == "Failed") AuditStatusColors.Danger.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.Devices, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ev.userName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    StatusBadge(label = ev.status, showDot = true)
                                }
                                Text(
                                    "${ev.roleLabel} · ${ev.via}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "${ev.device} (${ev.os}) · IP ${ev.ip} · ${ev.timestamp}",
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
}
