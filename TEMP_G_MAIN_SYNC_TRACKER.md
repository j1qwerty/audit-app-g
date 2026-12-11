# AuditManagement-g-main → Android App Sync Tracker

> **Instructions:** Revisit `/AuditManagement-g-main` files and each Android target file before marking any item `[x]`. Do NOT skip any change. Update status (`[ ]` Pending → `[~]` In Progress → `[x]` Verified Done) one by one, and perform a full line-by-line Final Review before completing the task.

---

## 0. Critical Bug Fix — Workflow Demo Stuck on Login Screen
- [x] **0.1 Fix Live Workflow Demo stuck on `LoginScreen` during `ReloginAs`**
  - **Root cause:** In `/app/src/main/java/com/example/MainActivity.kt`, `ReloginAs` cleared `loginRolePreviewKey = null`, then the step-advance code immediately read stale `latestDemoState` (before Compose recomposition) and restored `loginRolePreviewKey = action.roleKey`, keeping the `LoginScreen` overlay stuck while steps kept advancing underneath.
  - **Fix target:** `/app/src/main/java/com/example/MainActivity.kt`, `/app/src/main/java/com/example/ui/screens/LoginScreen.kt`
  - **Details:** Mutate `demoState` directly (never overwrite with stale `latestDemoState` after mutating), always clear `loginRolePreviewKey = null` on step advance and on entering non-`ReloginAs` steps, visually highlight selected role card & Sign In button during `ReloginAs`, call `viewModel.signIn(targetUser.id)`, and cleanly dismiss the overlay automatically.

---

## 1. Data & Room Persistence Layer Upgrades
- [x] **1.1 Upgrade Room entities & bump database schema version cleanly**
  - **Source refs:** `AuditManagement-g-main/src/lib/auditNoticeRules.js`, `auditTemplateRules.js`, `Planning.jsx`, `Committees.jsx`, `Returns.jsx`, `ReportWorkbench.jsx`
  - **Target:** `/app/src/main/java/com/example/data/Entities.kt`, `AuditDao.kt`, `AuditDatabase.kt`, `SeedData.kt`, `AuditRepository.kt`, `/app/src/main/java/com/example/viewmodel/AuditViewModel.kt`
  - **Details:**
    - Extend `AuditEntity` with `unitName` (Office/Unit), `auditMode` (Standard / Pre-audit / Post-audit / Concurrent / Special), `frequency` (One-time / Monthly / Quarterly / Yearly / Custom), `customIntervalLabel`, `templateId`, `periodicReturnId`, `intimationSentAt`, `intimationSummary`.
    - Add `AuditeeEntity` (simplified auditee registry: code, name, departmentId, departmentName, unitName, category, district, contactName, riskBand, defaultFrequency).
    - Add `AuditTemplateEntity` (reusable audit templates: name, auditeeId, departmentId, departmentName, unitName, type, auditMode, priority, riskScore, leadAuditorId, leadAuditorName, frequency, customIntervalLabel, requirePeriodicReturn, returnFrequency, returnTitle, objectives, scope — explicitly no dates or budget).
    - Add `AuditNoticeEventEntity` (initial intimation, automated milestones `+1d created`, `-7d start`, `-1d start`, `Audit day`, manual Resend Notice, manual Send Reminder with note, actor, timestamp, recipient summary) and `AuditNoticeReceiptEntity` (per-user Department Read Receipts: auditId, userId, userName, departmentId, readAt).
    - Update `CommitteeEntity` with constitution governance fields (`policyRef`, `recusalPolicy`, `votingPolicy`, `startDate`, `endDate`) and remove legacy meeting schedule/proceedings coupling.
    - Extend `PeriodicReturnEntity` with `title`, `auditId`, `auditCode`, `unitName`, `frequency`, `assignedFromPlan`.
    - Extend `ReportEntity` with `unitName`, `revision`, `workflowHistory`, `officialInspection`, `signatureStatus` + support Edit/Revise Draft and Delete Draft/In Review.
    - Add full CRUD & business logic in `AuditDao`, `AuditRepository`, `AuditViewModel`, and realistic seed records in `SeedData` (including seeded Auditees, Audit Templates, initial Audit Intimation Notices + scheduled 4 milestones + unread department receipts so `audit-notices` works immediately!).

---

## 2. Remove Meetings App-Wide & Simplify Audit Committees
- [x] **2.1 Simplify `CommitteesScreen` (Remove Meetings & Proceedings tabs)**
  - **Source ref:** `AuditManagement-g-main/src/pages/Committees.jsx`
  - **Target:** `/app/src/main/java/com/example/ui/screens/GovernanceScreens.kt`
  - **Details:**
    - Remove the 3-tab structure (`Committees` | `Meetings` | `Proceedings`); replace with a clean single Audit Committee Constitutions registry (with 4 pastel KPI cards: Total Committees, Ordinary Part II(A), Serious Irregularities II(B), State Oversight).
    - Remove all meeting dates, venues, meeting phase filters, and proceedings/minutes editors.
    - Add **View Constitution** bottom sheet showing governing order, policy ref, cadence, quorum, recusal/voting policies, validity period, chair, secretary, and member seats.
    - Add **icon-only Edit & Delete** buttons on each committee card (with Delete confirmation dialog) strictly enabled for **Admin, Director, and CAO**; other roles see read-only access cleanly.
    - Add Create / Edit Committee Constitution bottom sheet.

- [x] **2.2 Remove Meeting Notes / References from Audit Detail, Guide & Permissions**
  - **Source refs:** `AuditManagement-g-main/src/pages/AuditDetail.jsx`, `SIMPLIFICATION_PLAN.md`, `guideContent.js`
  - **Target:** `/app/src/main/java/com/example/ui/screens/AuditDetailScreen.kt`, `GovernanceScreens.kt`
  - **Details:**
    - Remove the "Entrance & Exit Meeting Notes" card from `AuditDetailScreen` → Overview tab.
    - Remove meeting-related copy from `ProjectGuideScreen` and RBAC permission labels (`committee.manage` → "Manage audit committee constitutions").

---

## 3. Audit Planning Simplification & Templates / Recurrence / Periodic Return Upgrade
- [x] **3.1 Simplify `PlanningScreen` from 7 tabs to 5 tabs**
  - **Source ref:** `AuditManagement-g-main/src/pages/Planning.jsx`
  - **Target:** `/app/src/main/java/com/example/ui/screens/PlanningScreen.kt`
  - **Details:**
    - Remove `Programme Approval` and `Risk & Manuals` tabs completely.
    - Keep exact 5 swipeable tabs:
      1. `Annual Plan` (shows Office/Unit, Audit Method, Frequency badge, Periodic Return pill if linked, Audit Intimation Notice read status `Sent · X/Y read`, Department & Office/Unit filter, plus Edit & Delete actions for Planned/Scheduled audits).
      2. `Audit Universe & Templates` (replaces old Audit Universe tab; 4 pastel KPI cards: Audit Templates, Auditees, Recurring Templates, With Periodic Returns; segmented toggle between **Audit Templates** and **Auditees**; full Create/Edit/Delete for both simplified Auditees and reusable Audit Templates; one-click **`Plan Audit`** button on any Template or Auditee that opens Plan New Audit pre-filled!).
      3. `Calendar` (Month & FY Year views with Search, Department, Office/Unit, Type & Status filters).
      4. `Risk Assessment` (Department risk scores + Recalculate Scores button).
      5. `Resources` (Officer workload + coverage/budget/duration stats).

- [x] **3.2 Upgrade Plan New Audit / Edit Audit Bottom Sheet**
  - **Source ref:** `AuditManagement-g-main/src/pages/Planning.jsx` (`PlanAuditModal`)
  - **Target:** `/app/src/main/java/com/example/ui/screens/PlanningScreen.kt`
  - **Details:**
    - Optional **Load from Audit Template** selector at the top (auto-fills Department, Office/Unit, Type, Method, Priority, Risk Score, Lead Auditor, Frequency, Periodic Return config, Objectives & Scope — leaving Dates & Budget editable).
    - **Department** + cascading **Office / Unit** selector (from department's units).
    - **Audit Method** selector (`Standard`, `Pre-audit`, `Post-audit`, `Concurrent`, `Special`).
    - **Audit Frequency** selector (`One-time`, `Monthly`, `Quarterly`, `Yearly`, `Custom` every N Months/Years with live next-cycle date preview).
    - Inline **Require Periodic Return from Department** switch (Frequency, First Return Due Date, Return Title, Instructions) — saving automatically creates a linked `PeriodicReturnEntity` on the Periodic Returns screen!
    - Automatic **Audit Intimation Notice** callout explaining immediate dispatch + 4 automated reminder milestones (`+1d`, `-7d`, `-1d`, `Audit day`).

---

## 4. Audit Intimation Notices, 4 Automated Reminders & Department Read Receipts
- [x] **4.1 Build `AuditNoticeBanner.kt` & Mount at Top of `AuditDetailScreen` → Overview**
  - **Source refs:** `AuditManagement-g-main/src/components/AuditNoticeBanner.jsx`, `src/lib/auditNoticeRules.js`
  - **Target:** `/app/src/main/java/com/example/ui/components/AuditNoticeBanner.kt`, `/app/src/main/java/com/example/ui/screens/AuditDetailScreen.kt`
  - **Details:**
    - Mount directly at top of `AuditDetailScreen` → Overview tab.
    - Status badge (`Not sent` / `Sent` / `Read by X/Y dept users` / `All X dept users read`) + Frequency badge.
    - Initial dispatch timestamp + last reminder timestamp + notice summary.
    - **4 Automated Reminder Milestones Strip**: `+1d created`, `-7d start`, `-1d start`, `Audit day` with computed date and `Sent` / `Scheduled` / `Skipped` badge.
    - **Auditor controls** (`Admin`, `Director`, `CAO`, `Senior`, `Junior`): **Resend Notice** button, **Send Reminder** button (opens modal with optional custom note), expandable **History & Receipts (N)** showing chronological Notice & Reminder History + per-user **Department Read Receipts** (`Read · timestamp` / `Unread`).
    - **Department Coordinator control**: prominent **Mark Notice as Read** button (records timestamped read receipt immediately visible to auditors, or shows "Notice Read" confirmation badge once acknowledged).
    - Surface Audit Intimation Notice alerts in `Notices` & top-bar `NotificationDrawerSheet`.

---

## 5. Shared Report Workbench & Full Inline Parity (Audit Detail → Reports & Docs → Reports)
- [x] **5.1 Build Shared `ReportWorkbench.kt` with Expanded + Full-Screen Preview, Revise Draft & Delete**
  - **Source refs:** `AuditManagement-g-main/src/components/ReportWorkbench.jsx`, `AuditPaperwork.jsx`, `pages/Reports.jsx`
  - **Target:** `/app/src/main/java/com/example/ui/components/ReportWorkbench.kt`, `/app/src/main/java/com/example/ui/screens/AuditDetailScreen.kt`, `/app/src/main/java/com/example/ui/screens/DocumentsHubScreen.kt`
  - **Details:**
    - Replace `Paperwork` tab in `AuditDetailScreen` with full **`Reports`** tab (combining inline `ReportWorkbench` for all reports linked to that audit + bilingual completion/requisition paperwork letters below).
    - Embed the exact same shared `ReportWorkbench` inside `DocumentsHubScreen` → **Reports** tab so both locations share 100% feature parity.
    - Features inside `ReportWorkbench`:
      - 4-stage workflow stepper (`Draft` → `In Review` → `Approved` → `Issued/Final`).
      - **Generate Draft Report** modal (selectable Audit / locked when inside Audit Detail, Office/Unit, Template, Title, Summary, Official Inspection toggle).
      - **Preview Report** card with rich formatted sections (Cover, Audit Reference, Findings Summary, Compliance Posture, Recommendations) + **Full-Screen Preview** dialog toggle!
      - **Edit / Revise Draft** modal (updates title, summary, template, increments revision & logs history — Draft only).
      - **Advance Stage / Return for Correction** with remarks dialog (recorded in workflow history).
      - **Delete Draft / In Review Report** with confirmation dialog (blocked on Approved/Final).
      - **Export / Share** action (Android share intent / formatted summary preview for PDF/DOCX/XLSX).
      - **Office / Unit** pill & filter on Reports list.

---

## 6. Periodic Returns Upgrade
- [x] **6.1 Upgrade `ReturnsScreen` with `+ Assign Return`, Linked Audit Pill & Office/Unit Filter**
  - **Source ref:** `AuditManagement-g-main/src/pages/Returns.jsx`
  - **Target:** `/app/src/main/java/com/example/ui/screens/GovernanceScreens.kt`
  - **Details:**
    - Add **`+ Assign Return`** FAB/button and bottom sheet directly on Periodic Returns (optional Linked Audit, Department, Office/Unit, Frequency including Custom, First Due Date, Return Title, Instructions).
    - Show **Linked Audit code pill** (tappable to navigate straight to `AuditDetailScreen`), Frequency badge, Office/Unit label, Due Date, and seamless Submit / Accept / Return for Revision workflow.
    - Add Department & Office/Unit filters to Periodic Returns expandable filter bar.

---

## 7. Office / Unit Visibility & Filters Across Registries
- [x] **7.1 Show Office / Unit badges & filter support across Audits, Findings, Compliance & Documents**
  - **Source refs:** `AuditManagement-g-main/src/pages/Audits.jsx`, `Findings.jsx`, `Compliance.jsx`, `Documents.jsx`, `Departments.jsx`
  - **Target:** `/app/src/main/java/com/example/ui/screens/AuditsScreen.kt`, `AuditDetailScreen.kt`, `DocumentsHubScreen.kt`
  - **Details:**
    - Display `Office / Unit` and `Frequency` / `Audit Method` cleanly on Audit cards & `AuditDetailScreen` Particulars card.
    - Support Office / Unit filtering in `PlanningScreen`, `AuditsScreen`, `ReturnsScreen`, and `DocumentsHubScreen` → Reports.

---

## 8. All 18 Live Workflow Demos & Updated Project Guide
- [x] **8.1 Upgrade `WorkflowDemoCatalog` & `MainActivity.kt` to ALL 18 Workflows**
  - **Source ref:** `AuditManagement-g-main/src/lib/demoSteps.js` (`DEMO_ORDER` — 18 workflows)
  - **Target:** `/app/src/main/java/com/example/ui/demo/WorkflowDemoEngine.kt`, `/app/src/main/java/com/example/MainActivity.kt`, `/app/src/main/java/com/example/ui/screens/GovernanceScreens.kt` (`ProjectGuideScreen`)
  - **Details:**
    - Update `DEMO_ORDER` to exact 18 workflows:
      1. `plan-audit` (updated: unit + auditee + template with Custom frequency + Plan Audit pre-fill + Periodic Return + Calendar/Risk/Resources)
      2. `audit-notices` (**NEW**: Audit Intimation Notices, 4 automated reminders, Resend Notice, Send Reminder, Department Coordinator Mark Notice as Read, CAO verifies Read receipt!)
      3. `committees-returns` (**NEW**: Audit Committees create/edit/view constitution + Periodic Returns Assign Return → Submit → Accept!)
      4. `execute-audit`
      5. `finding-compliance`
      6. `para-followup`
      7. `reminders-escalations`
      8. `coordinator`
      9. `review-approve`
      10. `reports` (updated: full-screen preview + inline `Audit Detail → Reports` parity)
      11. `flagged-payments`
      12. `transaction-import`
      13. `teams-departments`
      14. `users-permissions`
      15. `documents-messages`
      16. `discussion`
      17. `v03-retention`
      18. `v03-reviewed-source`
    - Wire every new live demo mutation (`create_demo_template_and_audit`, `resend_demo_notice`, `send_demo_notice_reminder`, `mark_demo_notice_read`, `edit_demo_committee`, `assign_demo_return`, `submit_demo_return`, `accept_demo_return`, `revise_demo_report`) in `MainActivity.kt`.
    - Update `ProjectGuideScreen` Pages & Modules descriptions to match the updated 5-tab Planning, simplified Committees, Audit Intimation Notices, shared Report Workbench, and 18 Live Workflows.

---

## 9. Final Review, Compilation & APK Verification
- [x] **9.1 Final Review of EVERY item in this tracker against actual code**
- [x] **9.2 Run `compile_applet` (zero errors)**
- [x] **9.3 Run unit tests & verify `/apk/audit-neon.apk` is freshly updated**
