package com.example.ui.demo

import com.example.ui.components.PastelTone

sealed interface DemoStepAction {
    /** Visually shows Login screen, highlights the role card & submit button, then signs in as that role. */
    data class ReloginAs(val roleKey: String, val officerName: String) : DemoStepAction

    /** Navigates to a module or bottom tab and optionally switches to a specific tab index. */
    data class Navigate(
        val moduleKey: String,
        val screenKey: String? = null,
        val tabIndex: Int? = null,
        val tabKey: String? = null,
        val openFirstAudit: Boolean = false,
        val openAuditId: String? = null,
        val openAuditIndex: Int = 0
    ) : DemoStepAction

    /** Switches tab on the current screen while highlighting the tab chip first. */
    data class SwitchTab(
        val screenKey: String,
        val tabIndex: Int,
        val tabKey: String
    ) : DemoStepAction

    /** Highlights a specific section or button key via LocalDemoHighlightTarget. */
    data class Highlight(val targetKey: String) : DemoStepAction

    /** Opens or closes the top-bar Notification Drawer. */
    data class ToggleNotificationDrawer(val open: Boolean) : DemoStepAction

    /** Highlights a target control and executes a real ViewModel mutation in live demo mode. */
    data class PerformMutation(
        val mutationKey: String,
        val targetKey: String? = null
    ) : DemoStepAction
}

data class DemoStep(
    val action: DemoStepAction,
    val message: String,
    val actorRole: String = "System",
    val durationMs: Long = 1800L
)

data class WorkflowDemoDefinition(
    val id: String,
    val title: String,
    val intro: String,
    val duration: String,
    val roles: List<String>,
    val tone: PastelTone,
    val steps: List<DemoStep>
)

/**
 * All 18 end-to-end Workflow Demos matching AuditManagement-g-main/src/lib/demoSteps.js
 * in exact DEMO_ORDER.
 */
object WorkflowDemoCatalog {

    val allWorkflows: List<WorkflowDemoDefinition> = listOf(
        // 1. plan-audit
        WorkflowDemoDefinition(
            id = "plan-audit",
            title = "Plan an audit with templates, recurrence & returns",
            intro = "Register an auditee and reusable audit template (Custom frequency), plan an engagement with an inline Periodic Return, and verify it across Annual Plan, Calendar, Risk Assessment & Resources.",
            duration = "5 min",
            roles = listOf("Admin", "CAO"),
            tone = PastelTone.Sky,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("admin", "Arjun Verma (Admin)"), "Sign in as System Administrator to verify Department Offices & Units", "Admin", 2000),
                DemoStep(DemoStepAction.Navigate("departments", "departments", 1, "office_directory"), "Open Departments → Office Directory to inspect Health & Family Welfare units", "Admin"),
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Switch to Chief Audit Officer to configure Audit Templates & Annual Plan", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("planning", "planning", 1, "universe_templates"), "Open Audit Planning → Universe & Templates tab", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("create_demo_template_and_audit", "tab:universe_templates"), "Add Auditee, save Custom-frequency Template & plan Audit with Periodic Return", "CAO", 2400),
                DemoStep(DemoStepAction.SwitchTab("planning", 0, "annual_plan"), "Inspect planned engagement with Office/Unit, Frequency & Intimation status on Annual Plan", "CAO"),
                DemoStep(DemoStepAction.SwitchTab("planning", 2, "calendar"), "Verify scheduled engagement appears on the FY Audit Calendar", "CAO"),
                DemoStep(DemoStepAction.SwitchTab("planning", 3, "risk_assessment"), "Check Department Risk Assessment matrix and score updates", "CAO"),
                DemoStep(DemoStepAction.SwitchTab("planning", 4, "resources"), "Verify officer workload distribution in Resources tab", "CAO")
            )
        ),

        // 2. audit-notices (NEW in AuditManagement-g-main)
        WorkflowDemoDefinition(
            id = "audit-notices",
            title = "Audit intimation notices, reminders & read receipts",
            intro = "Inspect the automatic Audit Intimation Notice and 4 reminder milestones, resend notice & send a custom reminder as CAO, mark read as Department Coordinator, and verify the read receipt.",
            duration = "4 min",
            roles = listOf("CAO", "Coordinator"),
            tone = PastelTone.Lavender,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to review Audit Intimation Notice status", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 0, "overview", openAuditId = "a2"), "Open IT Audit of e-Hospital → Overview with Audit Intimation Notice banner", "CAO"),
                DemoStep(DemoStepAction.Highlight("audit_notice_banner"), "Inspect automatic Intimation Notice status & 4 scheduled reminder milestones", "CAO", 1900),
                DemoStep(DemoStepAction.PerformMutation("resend_demo_notice", "notice_resend_btn"), "Resend official Audit Intimation Notice to Department Coordinator", "CAO", 2100),
                DemoStep(DemoStepAction.PerformMutation("send_demo_notice_reminder", "notice_remind_btn"), "Send custom reminder: keep e-Hospital logs & HMIS registers ready", "CAO", 2200),
                DemoStep(DemoStepAction.Highlight("notice_history_toggle"), "Review Notice History & Unread Department Read Receipts", "CAO", 1800),
                DemoStep(DemoStepAction.ReloginAs("coordinator", "Sunita Devi (Coordinator)"), "Switch to Department Coordinator (Sunita Devi) to acknowledge notice", "Coordinator", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 0, "overview", openAuditId = "a2"), "Open IT Audit of e-Hospital → Audit Intimation Notice banner", "Coordinator"),
                DemoStep(DemoStepAction.PerformMutation("mark_demo_notice_read", "notice_mark_read_btn"), "Tap 'Mark Notice as Read' — timestamped receipt recorded", "Coordinator", 2200),
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Switch back to CAO to verify live Department Read Receipt", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 0, "overview", openAuditId = "a2"), "Verify 'Read' receipt badge now updated on Audit Intimation Notice", "CAO", 2100)
            )
        ),

        // 3. execute-audit
        WorkflowDemoDefinition(
            id = "execute-audit",
            title = "Execute an audit — checklist, evidence and tabs",
            intro = "Work through the audit workspace: track fieldwork checklist status, upload evidence with provenance descriptions, add working papers, and watch progress update live.",
            duration = "6 min",
            roles = listOf("Senior Auditor"),
            tone = PastelTone.Mint,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("senior", "Priya Yadav (Senior)"), "Sign in as Senior Audit Officer to execute field audit", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.Navigate("audits", "audits", 1, "in_progress"), "Open Audits → In Progress engagements", "Senior Auditor"),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 0, "overview", openAuditId = "a1"), "Open Financial Audit workspace → Overview", "Senior Auditor"),
                DemoStep(DemoStepAction.SwitchTab("audit_detail", 2, "checklist"), "Switch to Fieldwork Checklist tab", "Senior Auditor"),
                DemoStep(DemoStepAction.PerformMutation("toggle_first_checklist", "tab:checklist"), "Verify & mark voucher verification checklist item Completed", "Senior Auditor", 2100),
                DemoStep(DemoStepAction.SwitchTab("audit_detail", 3, "evidence"), "Open Evidence Store tab", "Senior Auditor"),
                DemoStep(DemoStepAction.PerformMutation("upload_demo_evidence", "tab:evidence"), "Upload 'demo-evidence-vouchers.txt' with provenance description", "Senior Auditor", 2100),
                DemoStep(DemoStepAction.SwitchTab("audit_detail", 6, "workpapers"), "Add working paper reference in Work Papers tab", "Senior Auditor"),
                DemoStep(DemoStepAction.PerformMutation("add_demo_workpaper", "tab:workpapers"), "Save supporting working paper WP-DEMO", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.SwitchTab("audit_detail", 0, "overview"), "Return to Overview — observe updated fieldwork progress", "Senior Auditor")
            )
        ),

        // 4. finding-compliance
        WorkflowDemoDefinition(
            id = "finding-compliance",
            title = "Raise a finding and track compliance",
            intro = "Raise a finding on an audit, let the department respond, move it through review — then track the linked compliance observation.",
            duration = "7 min",
            roles = listOf("Senior Auditor", "Coordinator"),
            tone = PastelTone.Rose,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("senior", "Priya Yadav (Senior)"), "Sign in as Senior Auditor to raise an audit finding", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 4, "findings", openAuditId = "a1"), "Open Audit Workspace → Findings tab", "Senior Auditor"),
                DemoStep(DemoStepAction.PerformMutation("raise_demo_finding", "tab:findings"), "Raise 'Demo finding: missing verification register' (₹25 Lakh)", "Senior Auditor", 2200),
                DemoStep(DemoStepAction.ReloginAs("coordinator", "Sunita Devi (Coordinator)"), "Switch to Department Coordinator to respond to the audit para", "Coordinator", 2000),
                DemoStep(DemoStepAction.Navigate("findings", "findings", 0, "findings"), "Open Findings & Compliance → Findings register", "Coordinator"),
                DemoStep(DemoStepAction.PerformMutation("submit_demo_finding_response", "tab:findings"), "Submit Department Response: verification register requested", "Coordinator", 2100),
                DemoStep(DemoStepAction.ReloginAs("senior", "Priya Yadav (Senior)"), "Switch back to Senior Auditor to verify departmental reply", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.Navigate("findings", "findings", 2, "open"), "Open Compliance → Open follow-up cases linked to findings", "Senior Auditor")
            )
        ),

        // 5. para-followup
        WorkflowDemoDefinition(
            id = "para-followup",
            title = "Record recovery and verify compliance",
            intro = "Record actual recovery separately from the finding amount, obtain a departmental response and independently assess compliance.",
            duration = "5–8 min",
            roles = listOf("Senior Auditor", "Coordinator", "CAO"),
            tone = PastelTone.Apricot,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("senior", "Priya Yadav (Senior)"), "Sign in as Senior Auditor to inspect para recovery position", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.Navigate("findings", "findings", 1, "objection_register"), "Open Findings → Objection Register to inspect Part II(A)/II(B) balances", "Senior Auditor"),
                DemoStep(DemoStepAction.ReloginAs("coordinator", "Sunita Devi (Coordinator)"), "Switch to Department Coordinator to furnish compliance ATR", "Coordinator", 2000),
                DemoStep(DemoStepAction.Navigate("findings", "findings", 2, "open"), "Open Compliance → Open cases and review pending ATR", "Coordinator"),
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Switch to CAO for independent compliance verification", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("findings", "findings", 2, "open"), "Open Compliance → Open cases", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("resolve_demo_observation", "tab:open"), "Verify compliance and record independent resolution", "CAO", 2100),
                DemoStep(DemoStepAction.SwitchTab("findings", 4, "resolved"), "Verify case moved into Compliance → Resolved register", "CAO")
            )
        ),

        // 6. reminders-escalations
        WorkflowDemoDefinition(
            id = "reminders-escalations",
            title = "Reminders, escalations and the communication log",
            intro = "The full follow-up loop: send a reminder with a mandatory remark to selected recipients, escalate with a level, and watch everything land in notifications.",
            duration = "8 min",
            roles = listOf("CAO", "Senior Auditor", "Admin"),
            tone = PastelTone.Rose,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to issue compliance reminders & escalations", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("findings", "findings", 2, "open"), "Open Compliance → Open follow-up cases", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("send_demo_reminder", "tab:open"), "Send formal reminder with remark to Coordinator & Audit Team", "CAO", 2100),
                DemoStep(DemoStepAction.SwitchTab("findings", 6, "comms_log"), "Verify reminder logged in Communication Log", "CAO"),
                DemoStep(DemoStepAction.ReloginAs("senior", "Priya Yadav (Senior)"), "Switch to Senior Auditor to check live notification alert", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.ToggleNotificationDrawer(true), "Open Notification Drawer from Top Bar bell icon", "Senior Auditor", 2300),
                DemoStep(DemoStepAction.ToggleNotificationDrawer(false), "Close Notification Drawer", "Senior Auditor", 1000),
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Switch back to CAO to escalate overdue compliance item", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("findings", "findings", 2, "open"), "Open Compliance → Open cases", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("send_demo_escalation", "tab:escalated"), "Escalate pending observation to next governance level", "CAO", 2100),
                DemoStep(DemoStepAction.SwitchTab("findings", 3, "escalated"), "Confirm observation appears in Escalated tab", "CAO"),
                DemoStep(DemoStepAction.ReloginAs("admin", "Arjun Verma (Admin)"), "Switch to Admin to review full governance audit trail", "Admin", 2000),
                DemoStep(DemoStepAction.Navigate("activity", "activity", 1, "reminders_escalations"), "Open Activity Log → Reminders & Escalations trail", "Admin")
            )
        ),

        // 7. coordinator
        WorkflowDemoDefinition(
            id = "coordinator",
            title = "Department coordinator workflow",
            intro = "See the platform from the department side: respond to findings, read received reminders, and track your department’s observations.",
            duration = "4 min",
            roles = listOf("Coordinator"),
            tone = PastelTone.Sky,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("coordinator", "Sunita Devi (Coordinator)"), "Sign in as Department Coordinator (Sunita Devi)", "Coordinator", 2000),
                DemoStep(DemoStepAction.Highlight("dashboard_kpi_grid"), "Inspect department-scoped KPI pulse on Home Dashboard", "Coordinator"),
                DemoStep(DemoStepAction.ToggleNotificationDrawer(true), "Open Notification Drawer to check incoming audit reminders", "Coordinator", 2300),
                DemoStep(DemoStepAction.ToggleNotificationDrawer(false), "Close Notification Drawer", "Coordinator", 1000),
                DemoStep(DemoStepAction.Navigate("findings", "findings", 0, "findings"), "Open Findings register and review paras awaiting reply", "Coordinator"),
                DemoStep(DemoStepAction.PerformMutation("submit_demo_finding_response", "tab:findings"), "Submit Department ATR response with evidence reference", "Coordinator", 2100),
                DemoStep(DemoStepAction.SwitchTab("findings", 2, "open"), "Track open compliance observations for your department", "Coordinator"),
                DemoStep(DemoStepAction.SwitchTab("findings", 6, "comms_log"), "Review Communication Log for full correspondence history", "Coordinator")
            )
        ),

        // 8. review-approve
        WorkflowDemoDefinition(
            id = "review-approve",
            title = "Review and approve an audit",
            intro = "Review supporting work papers, submit for quality assurance, approve, and inspect the inline Reports & Official Paperwork workspace.",
            duration = "6 min",
            roles = listOf("CAO", "Senior Auditor", "Director"),
            tone = PastelTone.Periwinkle,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to perform QA review on an active audit", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 7, "review", openAuditId = "a1"), "Open Audit Workspace → Review & Sign-Off tab", "CAO"),
                DemoStep(DemoStepAction.ReloginAs("senior", "Priya Yadav (Senior)"), "Switch to Senior Auditor to add supporting workpaper & resubmit", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 6, "workpapers", openAuditId = "a1"), "Open Work Papers tab and add supporting QA working paper", "Senior Auditor"),
                DemoStep(DemoStepAction.PerformMutation("add_demo_workpaper", "tab:workpapers"), "Save supporting working paper for QA verification", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.SwitchTab("audit_detail", 7, "review"), "Submit audit for CAO quality review", "Senior Auditor"),
                DemoStep(DemoStepAction.ReloginAs("director", "Dr. Meena Sharma (Director)"), "Switch to Director of Audit to inspect Reports & Bilingual Closure Letter", "Director", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 8, "reports", openAuditId = "a1"), "Open Audit Workspace → Reports tab to verify issued reports & completion letter", "Director", 2200)
            )
        ),

        // 9. reports (Updated with Revise Draft + Full-Screen Preview + Audit Detail Reports Parity)
        WorkflowDemoDefinition(
            id = "reports",
            title = "Generate, revise, preview & issue a report",
            intro = "Create and revise a draft report with full-screen preview, advance through independent reviewer & director sign-off, and inspect the exact same Report Workbench inside Audit Detail → Reports.",
            duration = "5 min",
            roles = listOf("CAO", "Admin", "Director"),
            tone = PastelTone.Lavender,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to configure report templates & generate draft", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("docs", "docs", 3, "templates"), "Open Documents & Rules → Report Templates tab", "CAO"),
                DemoStep(DemoStepAction.SwitchTab("docs", 2, "reports"), "Switch to shared Report Workbench (Reports tab)", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("generate_demo_report", "generate_report_btn"), "Generate 'Demo Detailed Audit Report' draft for Health & Family Welfare", "CAO", 2200),
                DemoStep(DemoStepAction.PerformMutation("revise_demo_report", "revise_report_btn"), "Revise Draft (v2) with updated verification summary", "CAO", 2100),
                DemoStep(DemoStepAction.Highlight("fullscreen_report_btn"), "Inspect Full-Screen Preview & Export/Share options on Report Workbench", "CAO", 1900),
                DemoStep(DemoStepAction.ReloginAs("admin", "Arjun Verma (Admin)"), "Switch to Admin for independent report review & approval", "Admin", 2000),
                DemoStep(DemoStepAction.Navigate("docs", "docs", 2, "reports"), "Open Reports tab and approve the reviewed draft", "Admin"),
                DemoStep(DemoStepAction.PerformMutation("advance_demo_report", "advance_report_btn"), "Advance report workflow state toward Approved / Final", "Admin", 2100),
                DemoStep(DemoStepAction.ReloginAs("director", "Dr. Meena Sharma (Director)"), "Switch to Director to confirm final issued snapshot & Audit Detail parity", "Director", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 8, "reports", openAuditId = "a1"), "Open Audit Detail → Reports tab showing identical inline Report Workbench", "Director", 2200)
            )
        ),

        // 10. flagged-payments
        WorkflowDemoDefinition(
            id = "flagged-payments",
            title = "Review flagged payments (analytics)",
            intro = "Work the anomaly screening queue: inspect why a payment was flagged, confirm or clear it with remarks, and explore the risk matrix.",
            duration = "4 min",
            roles = listOf("CAO"),
            tone = PastelTone.Apricot,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to review PFMS treasury anomalies", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("analytics", "analytics", 3, "flagged_payments"), "Open Analytics & PFMS → Flagged Payments queue", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("review_demo_pfms", "tab:flagged_payments"), "Confirm high-risk PFMS anomaly with verification remarks", "CAO", 2200),
                DemoStep(DemoStepAction.SwitchTab("analytics", 0, "overview"), "Review executive charts in Analytics → Overview", "CAO"),
                DemoStep(DemoStepAction.SwitchTab("analytics", 1, "official_metrics"), "Inspect Statutory Directorate Scorecard in Official Metrics", "CAO"),
                DemoStep(DemoStepAction.SwitchTab("analytics", 2, "risk_matrix"), "Explore interactive 5×5 Impact × Likelihood Risk Matrix", "CAO")
            )
        ),

        // 11. transaction-import
        WorkflowDemoDefinition(
            id = "transaction-import",
            title = "Import and screen local transactions",
            intro = "Validate a JSON payment feed before using the local anomaly screening module.",
            duration = "5–8 min",
            roles = listOf("Admin"),
            tone = PastelTone.Sky,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("admin", "Arjun Verma (Admin)"), "Sign in as Admin to verify PFMS connector & data feed", "Admin", 2000),
                DemoStep(DemoStepAction.Navigate("settings", "settings", 4, "developer"), "Open Settings → Developer & Integrations tab", "Admin"),
                DemoStep(DemoStepAction.Highlight("tab:developer"), "Inspect PFMS & e-Kuber Feed and offline diagnostics", "Admin", 1900),
                DemoStep(DemoStepAction.Navigate("analytics", "analytics", 3, "flagged_payments"), "Open Analytics → Flagged Payments to screen imported entries", "Admin", 2000)
            )
        ),

        // 12. teams-departments
        WorkflowDemoDefinition(
            id = "teams-departments",
            title = "Manage teams and departments",
            intro = "Build a reusable audit team, manage status, and maintain the department universe with profiles and units.",
            duration = "4 min",
            roles = listOf("CAO", "Admin"),
            tone = PastelTone.Mint,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to assemble specialist field audit teams", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("teams"), "Open Audit Teams registry", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("create_demo_team", null), "Create 'Demo Financial Audit Team' led by Priya Yadav", "CAO", 2200),
                DemoStep(DemoStepAction.ReloginAs("admin", "Arjun Verma (Admin)"), "Switch to Admin to manage Departments & Offices universe", "Admin", 2000),
                DemoStep(DemoStepAction.Navigate("departments", "departments", 0, "dept_list"), "Open Departments → Department List", "Admin"),
                DemoStep(DemoStepAction.SwitchTab("departments", 1, "office_directory"), "Inspect registered DDO units in Office Directory", "Admin")
            )
        ),

        // 13. users-permissions
        WorkflowDemoDefinition(
            id = "users-permissions",
            title = "Users, permissions and the activity trail",
            intro = "Administer accounts, tune what each role may do, and audit everything via the activity and login trails.",
            duration = "6 min",
            roles = listOf("Admin"),
            tone = PastelTone.Periwinkle,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("admin", "Arjun Verma (Admin)"), "Sign in as System Administrator", "Admin", 2000),
                DemoStep(DemoStepAction.Navigate("users", "users", 0, "users"), "Open Users & Roles → Officer Directory", "Admin"),
                DemoStep(DemoStepAction.SwitchTab("users", 1, "roles_permissions"), "Switch to Roles & Permissions live RBAC matrix", "Admin"),
                DemoStep(DemoStepAction.PerformMutation("toggle_demo_permission", "tab:roles_permissions"), "Toggle & restore Junior Audit Officer permission live", "Admin", 2100),
                DemoStep(DemoStepAction.Navigate("activity", "activity", 0, "activity_trail"), "Open Activity Log → Activity Trail", "Admin"),
                DemoStep(DemoStepAction.SwitchTab("activity", 1, "reminders_escalations"), "Inspect Reminders & Escalations log", "Admin"),
                DemoStep(DemoStepAction.SwitchTab("activity", 2, "login_history"), "Inspect Login History & Session security trail", "Admin")
            )
        ),

        // 14. documents-messages
        WorkflowDemoDefinition(
            id = "documents-messages",
            title = "Documents and messaging",
            intro = "Cache documents for offline access, manage repository records, and run direct + group conversations via Team Chat.",
            duration = "5 min",
            roles = listOf("CAO", "Admin"),
            tone = PastelTone.Lavender,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to access Document Repository & Chat", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("docs", "docs", 0, "documents"), "Open Documents, Rules & Reports → Documents tab", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("download_demo_doc", "tab:documents"), "Download key audit manual for offline availability", "CAO", 2100),
                DemoStep(DemoStepAction.Highlight("topbar_chat"), "Open Team Chat using the Top Bar Chat icon", "CAO", 1600),
                DemoStep(DemoStepAction.Navigate("messages", "messages", 3, "groups"), "Open Messages → Groups tab", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("send_demo_chat", "new_chat_fab"), "Start 'Demo Audit Coordination' group chat & send message", "CAO", 2200)
            )
        ),

        // 15. discussion
        WorkflowDemoDefinition(
            id = "discussion",
            title = "Team discussion inside an audit",
            intro = "Keep the conversation with the work: post to the audit team chat and watch every workspace action feed the action history.",
            duration = "2 min",
            roles = listOf("Senior Auditor"),
            tone = PastelTone.Mint,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("senior", "Priya Yadav (Senior)"), "Sign in as Senior Audit Officer", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 9, "discussion", openAuditId = "a1"), "Open Audit Workspace → Discussion tab", "Senior Auditor"),
                DemoStep(DemoStepAction.PerformMutation("add_demo_discussion", "tab:discussion"), "Post field verification note: 'Demo: supporting vouchers verified.'", "Senior Auditor", 2200),
                DemoStep(DemoStepAction.SwitchTab("audit_detail", 0, "overview"), "Return to Overview to verify activity timeline", "Senior Auditor")
            )
        ),

        // 16. committees-returns (NEW in AuditManagement-g-main)
        WorkflowDemoDefinition(
            id = "committees-returns",
            title = "Audit committee constitutions & periodic returns",
            intro = "Review and update Audit Committee constitutions (Admin/Director/CAO), then assign a Periodic Return linked to an audit, submit as Coordinator, and accept as Director.",
            duration = "5 min",
            roles = listOf("CAO", "Coordinator", "Director"),
            tone = PastelTone.Periwinkle,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to manage Audit Committee Constitutions", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("committees"), "Open Audit Committees constitution registry (meetings simplified away)", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("edit_demo_committee", "committee_edit_btn"), "Update committee constitution order ref to DEMO-COMM-2026", "CAO", 2200),
                DemoStep(DemoStepAction.Navigate("returns", "returns", 0, "dept_returns"), "Open Periodic Returns → Department Returns tab", "CAO"),
                DemoStep(DemoStepAction.PerformMutation("assign_demo_return", "assign_return_fab"), "Assign 'Demo Quarterly Compliance Return' for Directorate of Medical Health", "CAO", 2200),
                DemoStep(DemoStepAction.ReloginAs("coordinator", "Sunita Devi (Coordinator)"), "Switch to Department Coordinator to submit the assigned return", "Coordinator", 2000),
                DemoStep(DemoStepAction.Navigate("returns", "returns", 0, "dept_returns"), "Open Periodic Returns and locate assigned quarterly return", "Coordinator"),
                DemoStep(DemoStepAction.PerformMutation("submit_demo_return", "tab:dept_returns"), "Submit Periodic Return with quarterly para compliance summary", "Coordinator", 2200),
                DemoStep(DemoStepAction.ReloginAs("director", "Dr. Meena Sharma (Director)"), "Switch to Director of Audit to verify & accept return", "Director", 2000),
                DemoStep(DemoStepAction.Navigate("returns", "returns", 0, "dept_returns"), "Open Periodic Returns and verify submission", "Director"),
                DemoStep(DemoStepAction.PerformMutation("accept_demo_return", "tab:dept_returns"), "Accept Periodic Return — consolidated into Directorate & State figures", "Director", 2200),
                DemoStep(DemoStepAction.SwitchTab("returns", 1, "state_consolidation"), "Inspect consolidated State Return summary tab", "Director")
            )
        ),

        // 17. v03-retention
        WorkflowDemoDefinition(
            id = "v03-retention",
            title = "V-0.3 reference data and retention",
            intro = "Review automatically initialized workspace data and inspect statutory retention designations without altering issued reports.",
            duration = "3 min",
            roles = listOf("Admin"),
            tone = PastelTone.Apricot,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("admin", "Arjun Verma (Admin)"), "Sign in as Admin to inspect statutory retention register", "Admin", 2000),
                DemoStep(DemoStepAction.Navigate("settings", "settings", 4, "developer"), "Open Settings → Developer & Integrations diagnostics", "Admin"),
                DemoStep(DemoStepAction.SwitchTab("settings", 3, "data_retention"), "Open Settings → Data & Retention statutory archival register", "Admin", 2300),
                DemoStep(DemoStepAction.SwitchTab("settings", 0, "offline_sync"), "Inspect Offline & Sync Outbox health and local cache", "Admin", 1900)
            )
        ),

        // 18. v03-reviewed-source
        WorkflowDemoDefinition(
            id = "v03-reviewed-source",
            title = "Reviewed rule source and checklist reference",
            intro = "Inspect verified Government Orders and rule references, verify approval status, and cross-link to fieldwork checklists.",
            duration = "5 min",
            roles = listOf("CAO", "Director", "Senior Auditor"),
            tone = PastelTone.Sky,
            steps = listOf(
                DemoStep(DemoStepAction.ReloginAs("cao", "Rajesh Kumar Singh (CAO)"), "Sign in as CAO to inspect statutory Rules & GOs", "CAO", 2000),
                DemoStep(DemoStepAction.Navigate("docs", "docs", 1, "rules"), "Open Documents & Rules → Rules & GOs register", "CAO"),
                DemoStep(DemoStepAction.ReloginAs("director", "Dr. Meena Sharma (Director)"), "Switch to Director to verify current approved GO revisions", "Director", 2000),
                DemoStep(DemoStepAction.Navigate("docs", "docs", 1, "rules"), "Confirm verified Government Orders marked Current", "Director"),
                DemoStep(DemoStepAction.ReloginAs("senior", "Priya Yadav (Senior)"), "Switch to Senior Auditor to link rule reference in fieldwork", "Senior Auditor", 2000),
                DemoStep(DemoStepAction.Navigate("audit_detail", "audit_detail", 2, "checklist", openAuditId = "a1"), "Open Audit Workspace → Checklist linked to GO-114 vouchers", "Senior Auditor", 2100)
            )
        )
    )

    fun byId(id: String): WorkflowDemoDefinition? = allWorkflows.find { it.id == id }
}

data class ActiveDemoState(
    val queue: List<WorkflowDemoDefinition> = emptyList(),
    val currentFlowIndex: Int = 0,
    val currentStepIndex: Int = 0,
    val isPaused: Boolean = false,
    val speed: Float = 1f,
    val isComplete: Boolean = false,
    val statusMessage: String = "",
    val actorRole: String = "System",
    val highlightTarget: String? = null,
    val tabCommand: Pair<String, Int>? = null,
    val loginRolePreviewKey: String? = null,
    val preDemoUserId: String? = null,
    val stepNonce: Int = 0
) {
    val isActive: Boolean get() = queue.isNotEmpty()
    val currentFlow: WorkflowDemoDefinition? get() = queue.getOrNull(currentFlowIndex)
    val currentStep: DemoStep? get() = currentFlow?.steps?.getOrNull(currentStepIndex)
    val totalStepsInFlow: Int get() = currentFlow?.steps?.size ?: 0
    val completedFlowsCount: Int get() = if (isComplete) queue.size else currentFlowIndex
}
