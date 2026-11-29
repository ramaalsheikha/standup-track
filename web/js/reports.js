// ── State ─────────────────────────────────────────────────────────────────────
let ALL_REPORTS   = [];   // reports shown in the current active tab
let MY_REPORTS    = [];   // TEAM_MEMBER: own reports
let TEAM_REPORTS  = [];   // TEAM_MEMBER: team's reports
let currentTab    = "my"; // "my" | "team" — used for TEAM_MEMBER tabs

const myRole = String(ST.user?.role || "").toUpperCase();
const myId   = ST.user?.id || ST.user?.userId;

// ── Date helpers ──────────────────────────────────────────────────────────────

function startOfDay(d) {
  const r = new Date(d);
  r.setHours(0, 0, 0, 0);
  return r;
}

function startOfWeek(d) {
  const r = startOfDay(d);
  r.setDate(r.getDate() - r.getDay()); // Sunday as week start
  return r;
}

function startOfMonth(d) {
  return new Date(d.getFullYear(), d.getMonth(), 1);
}

function matchesDateFilter(r, filter) {
  if (!filter || filter === "all") return true;

  // reports use "reportDate" (YYYY-MM-DD) or createdAt/submittedAt
  const rawDate = r.reportDate || r.submittedAt || r.createdAt;
  if (!rawDate) return true;

  // Parse as local date to avoid timezone offset shifting the day
  let reportDate;
  if (typeof rawDate === "string" && /^\d{4}-\d{2}-\d{2}$/.test(rawDate)) {
    // "YYYY-MM-DD" — parse as local midnight
    const [y, mo, d] = rawDate.split("-").map(Number);
    reportDate = new Date(y, mo - 1, d);
  } else {
    reportDate = new Date(rawDate);
  }

  const now = new Date();

  if (filter === "today") {
    return startOfDay(reportDate).getTime() === startOfDay(now).getTime();
  }
  if (filter === "week") {
    return reportDate >= startOfWeek(now);
  }
  if (filter === "month") {
    return reportDate >= startOfMonth(now);
  }
  return true;
}

function applyFilters() {
  const userId   = ($("userFilter")?.value  || "").trim();
  const dateMode = ($("dateFilter")?.value  || "all").trim();

  let result = ALL_REPORTS;

  if (userId) {
    result = result.filter((r) => String(r.userId) === String(userId));
  }
  result = result.filter((r) => matchesDateFilter(r, dateMode));
  renderReports(result);
}

function canEditReport(r) {
  if (myRole === "OWNER") return true;
  if (myRole === "TEAM_LEAD") {
    // Can edit reports from their team members
    const reportOwnerRole = String(r.userRole || r.role || "").toUpperCase();
    return (
      String(r.userId) === String(myId) ||
      reportOwnerRole === "TRAINEE" ||
      reportOwnerRole === "TEAM_MEMBER"
    );
  }
  // TEAM_MEMBER / TRAINEE: only own reports
  return String(r.userId) === String(myId);
}

function canDeleteReport(r) {
  if (myRole === "OWNER" || myRole === "TEAM_LEAD") return true;
  return String(r.userId) === String(myId);
}

function maskPrivate(r) {
  // If private and current user is not owner, mask content
  if (!r.isPrivate) return false;
  return myRole !== "OWNER";
}

function feedbackSection(r) {
  // Comments section — loaded on expand
  const canAddFeedback = myRole === "OWNER" || myRole === "TEAM_LEAD";

  return `
    <div class="feedback-section" id="feedback-section-${r.id}" style="display:none;">
      <div class="feedback-comments" id="comments-list-${r.id}">
        <div class="muted" style="padding: 8px 0; font-size: 13px;">Loading comments...</div>
      </div>
      ${
        canAddFeedback
          ? `
        <div class="feedback-input" style="margin-top: 12px;">
          <textarea id="feedback-text-${r.id}" placeholder="Write feedback..." style="min-height:80px;"></textarea>
          <div class="actions" style="margin-top: 8px;">
            <button class="btn btn-primary" type="button" onclick="submitFeedback('${r.id}')">
              Add Feedback
            </button>
          </div>
        </div>
      `
          : ""
      }
    </div>
  `;
}

function editBlock(r) {
  return `
    <div class="edit-box" id="edit-box-${r.id}">
      <div class="form-grid">
        <div class="field">
          <label>Productive hours</label>
          <input
            id="edit-hours-${r.id}"
            type="number"
            min="0"
            max="24"
            step="0.5"
            value="${text(r.productiveHours, 0)}"
          />
        </div>

        <div class="field">
          <label>Work location</label>
          <select id="edit-location-${r.id}">
            <option ${r.workLocation === "OFFICE" ? "selected" : ""}>OFFICE</option>
            <option ${r.workLocation === "REMOTE" ? "selected" : ""}>REMOTE</option>
            <option ${r.workLocation === "HYBRID" ? "selected" : ""}>HYBRID</option>
          </select>
        </div>

        <div class="field">
          <label>Schedule type</label>
          <select id="edit-schedule-${r.id}">
            <option ${r.scheduleType === "FULL_TIME" ? "selected" : ""}>FULL_TIME</option>
            <option ${r.scheduleType === "PART_TIME" ? "selected" : ""}>PART_TIME</option>
            <option ${r.scheduleType === "FLEXIBLE" ? "selected" : ""}>FLEXIBLE</option>
          </select>
        </div>

        <div class="field">
          <label>Standup status</label>
          <select id="edit-standup-${r.id}">
            <option ${r.attendedStandup === "Attended" ? "selected" : ""}>Attended</option>
            <option ${r.attendedStandup === "Missed" ? "selected" : ""}>Missed</option>
            <option ${r.attendedStandup === "Late" ? "selected" : ""}>Late</option>
          </select>
        </div>

        <div class="field full">
          <label>What did you do?</label>
          <textarea id="edit-did-${r.id}">${text(r.whatDidIDo || r.did, "")}</textarea>
        </div>

        <div class="field full">
          <label>What will you do next?</label>
          <textarea id="edit-next-${r.id}">${text(r.whatWillIDo || r.next, "")}</textarea>
        </div>

        <div class="field full">
          <label>Blockers / notes</label>
          <textarea id="edit-blockers-${r.id}">${text(r.blockers, "")}</textarea>
        </div>

        <div class="reply-actions field full">
          <button class="btn btn-soft" type="button" onclick="cancelEdit('${r.id}')">
            Cancel
          </button>

          <button class="btn btn-primary" type="button" onclick="saveEdit('${r.id}')">
            Save changes
          </button>
        </div>
      </div>
    </div>
  `;
}

function card(r) {
  const isOwnerReport = String(r.userRole || r.role || "").toUpperCase() === "OWNER";
  const showEdit = canEditReport(r);
  const showDelete = canDeleteReport(r);
  const isPrivateMasked = maskPrivate(r);

  let bodyContent;
  if (r.isAbsent) {
    bodyContent = `<p><b>Absent reason:</b> ${text(r.absentReason, "No reason provided")}</p>`;
  } else if (isPrivateMasked) {
    bodyContent = `<p class="muted"><em>Private report — content not visible to your role.</em></p>`;
  } else {
    bodyContent = `<p><b>Did:</b> ${text(r.whatDidIDo || r.did)}</p><p><b>Next:</b> ${text(r.whatWillIDo || r.next)}</p>`;
  }

  // Feedback toggle — only show for non-TEAM_MEMBER or allow read-only for TEAM_MEMBER
  const canSeeFeedback = true; // everyone can see, TEAM_MEMBER just read-only

  return `
    <article class="report-card list-item">
      <div class="panel-head">
        <div>
          <div class="item-title">
            ${text(r.userName || r.name, "Unknown")}
            ${isOwnerReport ? '<span class="badge owner">Owner message</span>' : ""}
            ${r.isPrivate ? `<span class="badge private-badge">🔒 Private</span>` : ""}
            ${r.isAbsent ? `<span class="badge absent-badge">🚫 Absent</span>` : ""}
          </div>

          <div class="muted">
            ${text(r.reportDate || niceDate(r.createdAt))}
            • ${text(r.workLocation, "")}
            • ${text(r.scheduleType, "")}
          </div>
        </div>

        <strong>${text(r.productiveHours, 0)}h</strong>
      </div>

      ${bodyContent}

      ${r.blockers && !isPrivateMasked ? `<p><b>Blockers:</b> ${text(r.blockers)}</p>` : ""}

      <div class="actions">
        <button class="btn btn-soft comments-toggle" type="button"
          onclick="toggleFeedback('${r.id}')">
          💬 Feedback
        </button>

        ${
          showEdit
            ? `
            <button class="btn btn-soft" type="button"
              onclick="editReport('${r.id}')">
              Edit
            </button>
          `
            : ""
        }

        ${
          showDelete
            ? `
            <button class="btn btn-danger" type="button"
              onclick="deleteReport('${r.id}')">
              Delete
            </button>
          `
            : ""
        }
      </div>

      ${feedbackSection(r)}
      ${editBlock(r)}
    </article>
  `;
}

function renderReports(reports) {
  $("reportsList").innerHTML = reports.length
    ? reports.map(card).join("")
    : '<div class="empty">No reports yet.</div>';
}

function populateUserFilter(reports) {
  const filter = $("userFilter");

  if (!filter) return;

  const users = [
    ...new Map(
      reports.map((r) => [
        r.userId,
        {
          id: r.userId,
          name: r.userName || r.name || "Unknown",
        },
      ]),
    ).values(),
  ];

  filter.innerHTML = `
    <option value="">All visible users</option>
    ${users
      .map(
        (u) => `
          <option value="${u.id}">
            ${u.name}
          </option>
        `,
      )
      .join("")}
  `;
}

// ── Tab switching (TEAM_LEAD only) ────────────────────────────────────────────
function switchTab(tab) {
  currentTab = tab;

  // Update active button styling
  $("tabMyReports").classList.toggle("tab-active",   tab === "my");
  $("tabTeamReports").classList.toggle("tab-active", tab === "team");

  // Update panel title
  const title = $("reportsListTitle");
  if (title) title.textContent = tab === "my" ? "My Reports" : "Team Reports";

  // Swap source array & re-apply filters
  ALL_REPORTS = tab === "my" ? MY_REPORTS : TEAM_REPORTS;
  populateUserFilter(ALL_REPORTS);
  applyFilters();
}

async function loadReports() {
  if (myRole === "OWNER" || myRole === "TEAM_LEAD") {
    $("reportsSubtitle").textContent = "You can view and manage all reports in your organization.";
  } else {
    $("reportsSubtitle").textContent = "View your own reports and your team's reports.";
  }

  try {
    if (myRole === "OWNER" || myRole === "TEAM_LEAD") {
      // All org reports — no tabs
      const data = await api("/reports");
      ALL_REPORTS = Array.isArray(data) ? data : data.reports || [];
      populateUserFilter(ALL_REPORTS);
      applyFilters();
    } else {
      // TEAM_MEMBER / TRAINEE — tabs: My Reports + My Team
      const tabBar = $("reportsTabs");
      if (tabBar) tabBar.classList.remove("hidden");

      const [myData, teamData] = await Promise.all([
        api("/reports/my-reports").catch(() => []),
        api("/reports/my-team").catch(() => []),
      ]);

      MY_REPORTS   = Array.isArray(myData)   ? myData   : myData.reports   || [];
      TEAM_REPORTS = Array.isArray(teamData) ? teamData : teamData.reports || [];

      switchTab(currentTab);
    }
  } catch (e) {
    toast(e.message, true);
    $("reportsList").innerHTML = '<div class="empty">Could not load reports.</div>';
  }
}

// ---- Feedback / Comments ----

async function toggleFeedback(id) {
  const section = document.getElementById(`feedback-section-${id}`);

  if (!section) return;

  if (section.style.display === "none" || section.style.display === "") {
    section.style.display = "block";
    await loadComments(id);
  } else {
    section.style.display = "none";
  }
}

async function loadComments(reportId) {
  const container = document.getElementById(`comments-list-${reportId}`);

  if (!container) return;

  try {
    const comments = await api(`/reports/${reportId}/comments`);

    const arr = Array.isArray(comments) ? comments : comments.comments || [];

    if (!arr.length) {
      container.innerHTML = '<div class="muted" style="font-size:13px;padding:8px 0;">No feedback yet.</div>';
      return;
    }

    container.innerHTML = arr
      .map((c) => {
        const name = text(c.userName || c.authorName || c.commenterName || c.name, "Manager");
        const role = c.userRole || c.authorRole || c.commenterRole || c.role;

        return `
          <div class="chat-message">
            <div class="chat-bubble">
              <div class="chat-head">
                <strong>${name}</strong>
                ${role ? `<span class="badge ${roleClass(role)}">${roleLabel(role)}</span>` : ""}
              </div>
              <p>${text(c.content || c.message || c.reply)}</p>
              <span class="chat-time">${text(niceDate(c.createdAt || c.date), "")}</span>
            </div>
          </div>
        `;
      })
      .join("");
  } catch (e) {
    container.innerHTML = `<div class="muted" style="font-size:13px;padding:8px 0;">Could not load comments.</div>`;
  }
}

async function submitFeedback(reportId) {
  const textarea = document.getElementById(`feedback-text-${reportId}`);

  if (!textarea) return;

  const content = textarea.value.trim();

  if (!content) {
    toast("Write some feedback first", true);
    return;
  }

  try {
    await api(`/reports/${reportId}/comments`, {
      method: "POST",
      body: JSON.stringify({ content, message: content }),
    });

    toast("Feedback added");
    textarea.value = "";
    await loadComments(reportId);
  } catch (e) {
    toast(e.message, true);
  }
}

function editReport(id) {
  const box = document.getElementById(`edit-box-${id}`);

  box.classList.add("show");
}

function cancelEdit(id) {
  const box = document.getElementById(`edit-box-${id}`);

  box.classList.remove("show");
}

async function saveEdit(id) {
  const report = ALL_REPORTS.find((r) => String(r.id) === String(id));

  const payload = {
    productiveHours: Number($(`edit-hours-${id}`).value),
    workLocation: $(`edit-location-${id}`).value,
    scheduleType: $(`edit-schedule-${id}`).value,
    attendedStandup: $(`edit-standup-${id}`).value,
    whatDidIDo: $(`edit-did-${id}`).value.trim(),
    whatWillIDo: $(`edit-next-${id}`).value.trim(),
    blockers: $(`edit-blockers-${id}`).value.trim(),
  };

  // Preserve absent/private fields
  if (report) {
    payload.isAbsent = report.isAbsent || false;
    payload.isPrivate = report.isPrivate || false;
    payload.absentReason = report.absentReason || null;
  }

  if (!payload.whatDidIDo || !payload.whatWillIDo) {
    toast("Please fill the report fields", true);
    return;
  }

  try {
    await tryApi([`/reports/${id}`, `/reports/${id}/update`], {
      method: "PUT",
      body: JSON.stringify(payload),
    });

    toast("Report updated");
    loadReports();
  } catch (e) {
    toast(e.message, true);
  }
}

async function deleteReport(id) {
  if (!confirm("Delete this report?")) return;

  try {
    await api(`/reports/${id}`, {
      method: "DELETE",
    });

    toast("Report deleted");
    loadReports();
  } catch (e) {
    toast(e.message, true);
  }
}

window.toggleFeedback = toggleFeedback;
window.submitFeedback = submitFeedback;
window.editReport     = editReport;
window.cancelEdit     = cancelEdit;
window.saveEdit       = saveEdit;
window.deleteReport   = deleteReport;
window.switchTab      = switchTab;

$("refreshReports").addEventListener("click", loadReports);

// Both filters share the same handler
$("dateFilter")?.addEventListener("change", applyFilters);
$("userFilter")?.addEventListener("change", applyFilters);

loadReports();
