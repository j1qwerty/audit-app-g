package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FindingEntity
import com.example.data.ObservationEntity
import com.example.ui.components.AuditCard
import com.example.ui.components.CodePill
import com.example.ui.components.FormatUtils
import com.example.ui.components.StatusBadge
import com.example.ui.components.auditFilterChipColors
import com.example.ui.components.auditSearchFieldColors
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindingsComplianceScreen(
    findings: List<FindingEntity>,
    observations: List<ObservationEntity>,
    canEscalate: Boolean,
    onRespondToFinding: (FindingEntity, String, String) -> Unit,
    onReminderOrEscalate: (ObservationEntity, Boolean, String) -> Unit,
    onResolveObservation: (ObservationEntity, String) -> Unit
) {
    var segment by remember { mutableIntStateOf(0) } // 0 = Findings, 1 = Compliance
    var query by remember { mutableStateOf("") }
    var severityFilter by remember { mutableStateOf("All") }
    var selectedFinding by remember { mutableStateOf<FindingEntity?>(null) }
    var actionObservation by remember { mutableStateOf<Pair<ObservationEntity, Boolean>?>(null) }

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
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    colors = segColors,
                    modifier = Modifier.testTag("segment_findings")
                ) {
                    Text("Findings (${findings.size})")
                }
                SegmentedButton(
                    selected = segment == 1,
                    onClick = { segment = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    colors = segColors,
                    modifier = Modifier.testTag("segment_compliance")
                ) {
                    Text("Compliance (${observations.size})")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (segment == 0) "Search findings, department, rule…" else "Search observations, rules…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = auditSearchFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            if (segment == 0) {
                val openExposure = remember(findings) {
                    findings.filter { it.status !in listOf("Resolved", "Closed") }.sumOf { it.amountLakh }
                }
                val openCount = remember(findings) { findings.count { it.status !in listOf("Resolved", "Closed") } }
                val disposedCount = remember(findings) { findings.count { it.status in listOf("Resolved", "Closed") } }

                AuditCard(
                    shape = RoundedCornerShape(14.dp),
                    elevation = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Objection Register Exposure", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(FormatUtils.formatAmountLakh(openExposure), style = MonoCodeStyle, fontWeight = FontWeight.Bold, color = AuditStatusColors.Danger)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("$openCount", style = MonoCodeStyle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("Open", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("$disposedCount", style = MonoCodeStyle, fontWeight = FontWeight.Bold, color = AuditStatusColors.Success)
                                Text("Disposed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Critical", "High", "Medium", "Low", "Overdue", "Monetary").forEach { sev ->
                        FilterChip(
                            selected = severityFilter == sev,
                            onClick = { severityFilter = sev },
                            label = { Text(sev) },
                            colors = auditFilterChipColors()
                        )
                    }
                }
            }
        }

        if (segment == 0) {
            val filtered = remember(findings, query, severityFilter) {
                findings.filter { f ->
                    val matchesSev = when (severityFilter) {
                        "All" -> true
                        "Overdue" -> f.dueDate.contains("Overdue", ignoreCase = true)
                        "Monetary" -> f.amountLakh > 0.0
                        else -> f.severity == severityFilter
                    }
                    matchesSev &&
                        (query.isBlank() ||
                            f.title.contains(query, ignoreCase = true) ||
                            f.departmentName.contains(query, ignoreCase = true) ||
                            f.auditCode.contains(query, ignoreCase = true))
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { finding ->
                    AuditCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = 6.dp,
                        onClick = { selectedFinding = finding }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CodePill(finding.auditCode)
                                    StatusBadge(label = finding.severity)
                                    StatusBadge(label = finding.status)
                                    if (finding.syncState == "PENDING") StatusBadge(label = "Queued")
                                }
                            }
                            Text(
                                text = finding.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = finding.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${finding.departmentName} · Due ${finding.dueDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (finding.amountLakh > 0) {
                                    Text(
                                        text = FormatUtils.formatAmountLakh(finding.amountLakh),
                                        style = MonoCodeStyle,
                                        color = AuditStatusColors.DangerDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val filteredObs = remember(observations, query) {
                observations.filter { o ->
                    query.isBlank() ||
                        o.title.contains(query, ignoreCase = true) ||
                        o.departmentName.contains(query, ignoreCase = true) ||
                        o.requirement.contains(query, ignoreCase = true)
                }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredObs, key = { it.id }) { obs ->
                    AuditCard(
                        shape = RoundedCornerShape(16.dp),
                        elevation = 6.dp,
                        borderColor = if (obs.status == "Escalated") AuditStatusColors.Danger.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(label = obs.status, showDot = true)
                                StatusBadge(label = obs.complianceStatus)
                                if (obs.escalationLevel > 0) {
                                    StatusBadge(label = "L${obs.escalationLevel}")
                                }
                                if (obs.syncState == "PENDING") StatusBadge(label = "Queued")
                            }
                            Text(obs.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${obs.departmentName} · ${obs.requirement}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Due: ${obs.dueDate} · Reminders sent: ${obs.remindersSent}" +
                                    if (obs.escalatedTo != null) " · Escalated to ${obs.escalatedTo}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (obs.escalationRemarks.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = obs.escalationRemarks,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            if (obs.status != "Resolved" && canEscalate) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { actionObservation = obs to false },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Remind", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = { actionObservation = obs to true },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AuditStatusColors.Danger),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.PriorityHigh, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Escalate", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Button(
                                        onClick = { onResolveObservation(obs, "Compliance verified on mobile review.") },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Resolve", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedFinding?.let { finding ->
        FindingResponseSheet(
            finding = finding,
            onDismiss = { selectedFinding = null },
            onSubmit = { reply, nextStatus ->
                onRespondToFinding(finding, reply, nextStatus)
                selectedFinding = null
            }
        )
    }

    actionObservation?.let { (obs, isEscalation) ->
        ObservationActionSheet(
            observation = obs,
            isEscalation = isEscalation,
            onDismiss = { actionObservation = null },
            onConfirm = { remarks ->
                onReminderOrEscalate(obs, isEscalation, remarks)
                actionObservation = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FindingResponseSheet(
    finding: FindingEntity,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var reply by remember { mutableStateOf("") }
    var targetStatus by remember { mutableStateOf(if (finding.status == "Open") "Action Planned" else "Under Review") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CodePill(finding.auditCode)
                StatusBadge(label = finding.severity)
                StatusBadge(label = finding.status)
            }
            Text(finding.title, style = MaterialTheme.typography.titleLarge)
            Text(finding.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (finding.responsesSummary.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Recorded Responses", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(finding.responsesSummary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Text("Update Status", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Action Planned", "Under Review", "Resolved", "Closed").forEach { st ->
                    FilterChip(selected = targetStatus == st, onClick = { targetStatus = st }, label = { Text(st) })
                }
            }
            OutlinedTextField(
                value = reply,
                onValueChange = { reply = it },
                label = { Text("Department ATR / Review Remarks") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { onSubmit(reply, targetStatus) },
                enabled = reply.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Submit Update")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObservationActionSheet(
    observation: ObservationEntity,
    isEscalation: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var remarks by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isEscalation) "Escalate Observation (Level ${(observation.escalationLevel + 1).coerceAtMost(4)})" else "Send Compliance Reminder",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(observation.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                label = { Text("Mandatory Remarks") },
                placeholder = { Text("State reason, deadline, or required action…") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = { onConfirm(remarks) },
                enabled = remarks.isNotBlank(),
                colors = if (isEscalation) ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Danger) else ButtonDefaults.buttonColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (isEscalation) "Confirm Escalation" else "Record Reminder")
            }
        }
    }
}
