package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.AuditEntity
import com.example.data.AuditNoticeEventEntity
import com.example.data.AuditNoticeReceiptEntity
import com.example.data.DepartmentEntity
import com.example.data.UserEntity
import com.example.ui.theme.AuditStatusColors
import com.example.ui.theme.MonoCodeStyle

/**
 * Shared helper to format audit frequency + custom interval cleanly.
 */
fun formatAuditFrequency(frequency: String, customIntervalLabel: String = ""): String {
    return if (frequency.equals("Custom", ignoreCase = true) && customIntervalLabel.isNotBlank()) {
        customIntervalLabel
    } else {
        frequency.ifBlank { "One-time" }
    }
}

/**
 * Parses comma/semicolon-separated units from [DepartmentEntity.unitsSummary].
 */
fun parseDepartmentUnits(dept: DepartmentEntity?): List<String> {
    if (dept == null || dept.unitsSummary.isBlank()) return emptyList()
    return dept.unitsSummary
        .split(",", ";", "•")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
}

private data class MilestoneSpec(
    val key: String,
    val label: String,
    val subtitle: String
)

private val AUDIT_REMINDER_MILESTONES = listOf(
    MilestoneSpec("created_plus_1d", "+1d created", "Follow-up"),
    MilestoneSpec("start_minus_7d", "-7d start", "1 wk prior"),
    MilestoneSpec("start_minus_1d", "-1d start", "Eve alert"),
    MilestoneSpec("audit_day", "Audit day", "Opening")
)

/**
 * Audit Intimation Notice Banner mounted directly at the top of AuditDetailScreen → Overview.
 * Mirrors AuditManagement-g-main/src/components/AuditNoticeBanner.jsx:
 * - Notice status pill (Not sent / Sent / Read by X/Y dept users / All X dept users read)
 * - Frequency pill
 * - 4 automated reminder milestones strip (+1d created, -7d start, -1d start, Audit day)
 * - Auditor actions: Resend Notice, Send Reminder (with custom note modal), History & Receipts drawer
 * - Department Coordinator action: prominent Mark Notice as Read CTA (or Read confirmation badge)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuditNoticeBanner(
    audit: AuditEntity,
    currentUser: UserEntity,
    events: List<AuditNoticeEventEntity>,
    receipts: List<AuditNoticeReceiptEntity>,
    onResendNotice: () -> Unit,
    onSendReminder: (String) -> Unit,
    onMarkNoticeRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dark = isDarkSurface()
    val isCoordinator = currentUser.role == "coordinator"
    val myReceipt = receipts.firstOrNull { it.userId == currentUser.id }
    val hasRead = myReceipt?.readAt != null

    val readCount = receipts.count { it.readAt != null }
    val totalReceipts = receipts.size
    val initialEvent = events.firstOrNull { it.kind == "Initial" }
    val lastReminderEvent = events.firstOrNull { it.kind == "ManualReminder" || it.kind == "AutoReminder" }
    val hasSent = audit.intimationSentAt.isNotBlank() || events.isNotEmpty()

    val statusText = when {
        !hasSent -> "Not sent"
        totalReceipts > 0 && readCount == totalReceipts -> "All $totalReceipts dept user(s) read"
        totalReceipts > 0 && readCount > 0 -> "Read by $readCount/$totalReceipts dept users"
        else -> "Sent · Awaiting read receipt"
    }
    val statusAccent = when {
        !hasSent -> AuditStatusColors.Warning
        totalReceipts > 0 && readCount == totalReceipts -> AuditStatusColors.Success
        readCount > 0 -> AuditStatusColors.Info
        else -> AuditStatusColors.Warning
    }
    val bannerTint = when {
        !hasSent -> if (dark) AuditStatusColors.WarningSoftDark else AuditStatusColors.WarningSoft
        totalReceipts > 0 && readCount == totalReceipts ->
            if (dark) AuditStatusColors.SuccessSoftDark else AuditStatusColors.SuccessSoft
        else -> if (dark) AuditStatusColors.InfoSoftDark else AuditStatusColors.InfoSoft
    }

    var historyExpanded by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var reminderNote by remember { mutableStateOf("") }

    AuditCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("audit_notice_banner")
            .demoHighlight("audit_notice_banner", RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        elevation = 6.dp,
        borderColor = statusAccent.copy(alpha = if (dark) 0.48f else 0.35f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top tinted header band
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bannerTint.copy(alpha = if (dark) 0.65f else 0.7f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(statusAccent.copy(alpha = if (dark) 0.25f else 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = "Audit intimation notice",
                            tint = statusAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Audit Intimation Notice",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (audit.unitName.isNotBlank()) {
                                "${audit.departmentName} · ${audit.unitName}"
                            } else {
                                "${audit.departmentName} · Department-wide"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Notice read/sent status badge
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = statusAccent.copy(alpha = if (dark) 0.25f else 0.14f),
                        border = BorderStroke(0.8.dp, statusAccent.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(statusAccent)
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (dark) statusAccent else statusAccent
                            )
                        }
                    }

                    // Audit frequency badge
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = formatAuditFrequency(audit.frequency, audit.customIntervalLabel),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Body content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val summary = audit.intimationSummary.ifBlank {
                    "Formal intimation issued for ${audit.code} (${audit.startDate} – ${audit.endDate}). Please keep financial records, vouchers, and registers ready."
                }
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Timestamps row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Initial Dispatch",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = audit.intimationSentAt.ifBlank { initialEvent?.timestamp ?: "Pending" },
                            style = MonoCodeStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Last Reminder",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = lastReminderEvent?.timestamp ?: "Scheduled",
                            style = MonoCodeStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 4 Automated Reminder Milestones Strip
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Automated Reminder Milestones",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AUDIT_REMINDER_MILESTONES.forEach { milestone ->
                            val matchedEvent = events.firstOrNull { it.milestoneKey == milestone.key }
                            val sent = matchedEvent != null
                            val chipBg = if (sent) {
                                if (dark) AuditStatusColors.SuccessSoftDark else AuditStatusColors.SuccessSoft
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            }
                            val chipFg = if (sent) {
                                if (dark) AuditStatusColors.SuccessOnDark else AuditStatusColors.SuccessDark
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = chipBg,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (sent) chipFg.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = if (sent) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = chipFg,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = milestone.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = chipFg,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (sent) "Sent" else "Scheduled",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = chipFg.copy(alpha = 0.85f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Role-specific Action Row
                if (isCoordinator) {
                    if (hasRead) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (dark) AuditStatusColors.SuccessSoftDark else AuditStatusColors.SuccessSoft,
                            border = BorderStroke(1.dp, AuditStatusColors.Success.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MarkEmailRead,
                                    contentDescription = "Notice read",
                                    tint = AuditStatusColors.Success,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Notice Acknowledged",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (dark) AuditStatusColors.SuccessOnDark else AuditStatusColors.SuccessDark
                                    )
                                    Text(
                                        text = "Read receipt recorded · ${myReceipt?.readAt ?: "Just now"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = onMarkNoticeRead,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notice_mark_read_btn")
                                .demoHighlight("notice_mark_read_btn", RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuditStatusColors.Success)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MarkEmailRead,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Mark Notice as Read", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onResendNotice,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notice_resend_btn")
                                .demoHighlight("notice_resend_btn", RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Resend Notice", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { showReminderDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("notice_remind_btn")
                                .demoHighlight("notice_remind_btn", RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text("Send Reminder", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                // Expandable History & Department Read Receipts drawer
                Surface(
                    onClick = { historyExpanded = !historyExpanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notice_history_toggle")
                        .demoHighlight("notice_history_toggle", RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "History & Receipts (${events.size} events · $readCount/$totalReceipts read)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = if (historyExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (historyExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = historyExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Department Read Receipts
                        Text(
                            text = "Department Read Receipts",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (receipts.isEmpty()) {
                            Text(
                                text = "No department coordinators mapped yet for this department.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            receipts.forEach { receipt ->
                                val isRecRead = receipt.readAt != null
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = receipt.userName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = receipt.roleLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusBadge(
                                        label = if (isRecRead) "Read · ${receipt.readAt}" else "Unread",
                                        showDot = true
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                        // Notice & Reminder Event Timeline
                        Text(
                            text = "Notice & Reminder History",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (events.isEmpty()) {
                            Text(
                                text = "No dispatch events recorded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            events.forEach { ev ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = ev.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = ev.timestamp,
                                            style = MonoCodeStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (ev.note.isNotBlank()) {
                                        Text(
                                            text = ev.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "${ev.actorName} · To: ${ev.recipientsSummary}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReminderDialog) {
        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            title = { Text("Send Audit Intimation Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Dispatch a reminder alert for ${audit.code} to ${audit.departmentName} coordinators.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = reminderNote,
                        onValueChange = { reminderNote = it },
                        label = { Text("Reminder Note (optional)") },
                        placeholder = { Text("e.g., Please keep PFMS & voucher registers ready before opening day") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = auditSearchFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSendReminder(reminderNote.trim())
                        reminderNote = ""
                        showReminderDialog = false
                    }
                ) {
                    Text("Send Reminder")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReminderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
