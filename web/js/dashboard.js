function statCard(label, value, note, icon) {
  return `
    <article class="stat-card">
      <div class="stat-top">
        <span class="stat-label">${label}</span>
        <span class="stat-icon">${icon}</span>
      </div>

      <div class="stat-value">${text(value, 0)}</div>
      <div class="stat-note">${text(note, "")}</div>
    </article>
  `;
}

function memberItem(u, myTeamLeadId) {
  const isMyLead = myTeamLeadId && String(u.id) === String(myTeamLeadId);
  return `
    <div class="list-item">
      <div class="item-title">
        ${text(u.name)}
        <span class="badge ${roleClass(u.role)}">
          ${roleLabel(u.role)}
        </span>
        ${isMyLead ? `<span class="badge my-lead">My Team Lead</span>` : ""}
      </div>

      <div class="muted">${text(u.email)}</div>
    </div>
  `;
}

function activityLevel(hours) {
  if (hours <= 0) return "Not Active";
  if (hours <= 3) return "Low Activity";
  if (hours <= 6) return "Moderately Active";
  return "Highly Active";
}

async function loadDashboard() {
  const user = ST.user || {};
  const role = String(user.role || "").toUpperCase();

  $("welcomeTitle").textContent = `Welcome, ${text(user.name, "there")}`;
  $("welcomeSubtitle").textContent =
    `${text(user.organizationName || user.organization, "Your company")} workspace • You are signed in as ${roleLabel(user.role)}.`;
  $("rolePill").textContent = roleLabel(user.role);
  $("companyChip").textContent = text(user.organizationName || user.organization, "Company");

  let dashboardData = {};

  // ── Stats grid (OWNER / TEAM_LEAD) ──────────────────────────────────────────
  try {
    const d = await api("/analytics/dashboard");
    dashboardData = d;

    const teamLeads   = d.teamLeads    || 0;
    const teamMembers = d.trainees     || d.teamMembers || 0;
    const reportsToday = d.reportsToday || 0;
    const activeTeams  = d.activeTeams  || teamLeads || 0;

    $("quickSummary").textContent =
      `Today: ${reportsToday} reports, ${teamMembers} team members, ${teamLeads} team leads, ${activeTeams} active teams.`;

    if (role === "OWNER" || role === "TEAM_LEAD") {
      $("statsGrid").innerHTML = [
        statCard("Team Leads",    teamLeads,    `+${d.teamLeadsAddedThisMonth || 0} this month`, "🧭"),
        statCard("Team Members",  teamMembers,  `+${d.traineesAddedThisWeek  || 0} this week`,  "👥"),
        statCard("Reports Today", reportsToday, `${Math.round(d.reportCompletionRate || 0)}% completion`, "📝"),
        statCard("Active Teams",  activeTeams,  `${d.activeStreaks || 0} active streaks`, "⚡"),
      ].join("");
    } else {
      // Member: show their own productive hours + streak info
      $("statsGrid").innerHTML = [
        statCard("Reports Today", reportsToday, "Across your team", "📝"),
        statCard("Team Members",  teamMembers,  "In your organization", "👥"),
      ].join("");
    }
  } catch (e) {
    $("statsGrid").innerHTML =
      '<div class="empty">Dashboard analytics endpoint is unavailable.</div>';
  }

  // ── Org Insights (OWNER / TEAM_LEAD) ────────────────────────────────────────
  if (role === "OWNER" || role === "TEAM_LEAD") {
    const orgSection = document.getElementById("orgInsightsSection");
    if (orgSection) orgSection.style.display = "";

    try {
      const ins = await api("/analytics/insights");
      const grid = $("orgInsightsGrid");
      if (grid) {
        grid.innerHTML = [
          statCard("Daily Reports",   ins.dailyReports   || ins.reportsToday   || 0, "Today",          "📋"),
          statCard("Team Growth",     ins.teamGrowth      || ins.newMembersThisMonth || 0, "This month", "📈"),
          statCard("Active Streaks",  ins.activeStreaks   || 0, "Members on streak", "🔥"),
          statCard("Completion Rate", `${Math.round(ins.completionRate || ins.reportCompletionRate || 0)}%`, "Report rate", "✅"),
        ].join("");
      }
    } catch {
      // Insights endpoint may not exist — silently skip
    }
  }

  // ── Member extras (streak + hours) ──────────────────────────────────────────
  if (role === "TEAM_MEMBER" || role === "TRAINEE") {
    const memberSection = document.getElementById("memberExtrasSection");
    if (memberSection) memberSection.style.display = "";

    try {
      const myReports = await api("/reports/my-reports");
      const arr = Array.isArray(myReports) ? myReports : myReports.reports || [];

      // ── Streak: compute from report dates ──────────────────────────
      const toDateStr = (d) => {
        const y = d.getFullYear();
        const m = String(d.getMonth() + 1).padStart(2, "0");
        const day = String(d.getDate()).padStart(2, "0");
        return `${y}-${m}-${day}`;
      };

      const reportDates = new Set(
        arr.map((r) => r.reportDate || (r.submittedAt || r.createdAt || "").slice(0, 10)).filter(Boolean)
      );

      let streakDays = 0;
      const cursor = new Date();
      cursor.setHours(0, 0, 0, 0);
      // If today not submitted yet, start counting from yesterday
      if (!reportDates.has(toDateStr(cursor))) cursor.setDate(cursor.getDate() - 1);
      while (reportDates.has(toDateStr(cursor))) {
        streakDays++;
        cursor.setDate(cursor.getDate() - 1);
      }

      const progress = Math.min(streakDays, 7);
      const pct = Math.round((progress / 7) * 100);

      const badge = $("streakBadge");
      if (badge) badge.textContent = `${streakDays} day${streakDays !== 1 ? "s" : ""}`;

      const streakInfo = $("streakInfo");
      if (streakInfo) {
        streakInfo.innerHTML = `
          <div class="list-item">
            <div class="item-title">${streakDays} day streak</div>
            <div class="muted">${streakDays > 0 ? "Keep it up!" : "Submit your first report to start!"}</div>
            <div style="margin-top:10px;background:#eef3f8;border-radius:8px;height:8px;overflow:hidden;">
              <div id="streakProgressBar" style="width:0%;height:100%;background:#17324d;border-radius:8px;transition:width .5s ease;"></div>
            </div>
            <div class="muted" style="margin-top:4px;font-size:12px;">${progress}/7 days this week</div>
          </div>
        `;
        // Double rAF so transition fires after the element is in the DOM
        requestAnimationFrame(() => requestAnimationFrame(() => {
          const bar = document.getElementById("streakProgressBar");
          if (bar) bar.style.width = `${pct}%`;
        }));
      }

      // ── Productive hours ───────────────────────────────────────────
      const totalHours = arr.reduce((sum, r) => sum + Number(r.productiveHours || 0), 0);
      const avgHours = arr.length ? (totalHours / arr.length).toFixed(1) : 0;
      const level = activityLevel(Number(avgHours));
      const hi = $("hoursInfo");
      if (hi) {
        hi.innerHTML = `
          <div class="list-item">
            <div class="item-title">${totalHours}h total logged</div>
            <div class="muted">Average: ${avgHours}h/report • ${level}</div>
          </div>
        `;
      }
    } catch {
      const si = $("streakInfo");
      if (si) si.innerHTML = '<div class="empty">Streak data unavailable.</div>';
      const hi = $("hoursInfo");
      if (hi) hi.innerHTML = '<div class="empty">Hours data unavailable.</div>';
    }
  }

  // ── Team overview ────────────────────────────────────────────────────────────
  try {
    const users = await api("/users");
    const myUserId = String(user.id || user.userId || "");

    // For TEAM_MEMBER/TRAINEE: find their team lead (teamLeadId or createdBy fallback)
    let myTeamLeadId = null;
    if (role === "TEAM_MEMBER" || role === "TRAINEE") {
      const me = users.find((u) => String(u.id) === myUserId);
      myTeamLeadId =
        me?.teamLeadId ||
        (() => {
          if (!me?.createdBy) return null;
          const creator = users.find((u) => String(u.id) === String(me.createdBy));
          return creator && String(creator.role || "").toUpperCase() === "TEAM_LEAD"
            ? me.createdBy
            : null;
        })();
    }

    $("teamBadge").textContent = `${users.length} shown`;
    $("teamOverview").innerHTML = users.length
      ? users.slice(0, 8).map((u) => memberItem(u, myTeamLeadId)).join("")
      : '<div class="empty">No team members to show.</div>';
  } catch (e) {
    $("teamOverview").innerHTML =
      '<div class="empty">Users endpoint is limited for this role.</div>';
  }

  // ── Activity feed (OWNER / TEAM_LEAD only) ──────────────────────────────────
  if (role === "OWNER" || role === "TEAM_LEAD") {
    const viewAllBtn = $("viewAllActivities");
    if (viewAllBtn) viewAllBtn.style.display = "";

    try {
      const feed = await api("/analytics/activity-feed?limit=8&offset=0");
      const arr = Array.isArray(feed) ? feed : feed.activities || [];

      $("activityList").innerHTML = arr.length
        ? arr.map((a) => `
            <div class="list-item">
              <div class="item-title">
                ${text(a.description || a.activityType)}
              </div>
              <div class="muted">
                ${text(a.userName, "System")}
                • ${text(a.timeAgo || niceDate(a.createdAt))}
                ${a.productiveHours != null ? `• ${a.productiveHours}h` : ""}
              </div>
            </div>
          `).join("")
        : '<div class="empty">No activity yet.</div>';
    } catch (e) {
      $("activityList").innerHTML =
        '<div class="empty">No activity feed available.</div>';
    }
  } else {
    // TEAM_MEMBER / TRAINEE: hide activity panel entirely
    const activityPanel = $("activityPanel");
    if (activityPanel) activityPanel.style.display = "none";
  }
}

$("refreshBtn").addEventListener("click", loadDashboard);

loadDashboard();
