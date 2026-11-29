const API_BASE = (
  localStorage.getItem("standup_api_base") || "http://127.0.0.1:8080/api"
).replace(/\/$/, "");
const ST = {
  get token() {
    return localStorage.getItem("standup_token");
  },
  get user() {
    try {
      return JSON.parse(localStorage.getItem("standup_user") || "null");
    } catch {
      return null;
    }
  },
  setUser(user) {
    localStorage.setItem("standup_user", JSON.stringify(user));
  },
  saveSession(data) {
    if (data?.token) localStorage.setItem("standup_token", data.token);
    localStorage.setItem("standup_user", JSON.stringify(data));
  },
  logout() {
    localStorage.removeItem("standup_token");
    localStorage.removeItem("standup_user");
    location.href = "index.html";
  },
};
function $(id) {
  return document.getElementById(id);
}
function text(v, fallback = "—") {
  return v === undefined || v === null || v === "" ? fallback : v;
}
function roleLabel(role) {
  const value = String(role || "TRAINEE").toUpperCase();

  if (value === "TRAINEE" || value === "TEAM_MEMBER") {
    return "Team Member";
  }

  if (value === "TEAM_LEAD") {
    return "Team Lead";
  }

  if (value === "OWNER") {
    return "Owner";
  }

  return value.replace("_", " ");
}
function roleClass(role) {
  const r = String(role || "").toUpperCase();
  return r === "OWNER" ? "owner" : r === "TEAM_LEAD" ? "lead" : "trainee";
}
function initials(name) {
  return (
    String(name || "User")
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((x) => x[0])
      .join("")
      .toUpperCase() || "ST"
  );
}
function today() {
  return new Date().toISOString().slice(0, 10);
}
function niceDate(d) {
  if (!d) return "—";
  try {
    return new Date(d).toLocaleString();
  } catch {
    return d;
  }
}
function toast(msg, bad = false) {
  let el = $("toast");
  if (!el) {
    el = document.createElement("div");
    el.id = "toast";
    el.className = "toast";
    document.body.appendChild(el);
  }
  el.textContent = msg;
  el.style.background = bad ? "#dc2626" : "#101827";
  el.classList.remove("hidden");
  setTimeout(() => el.classList.add("hidden"), 3200);
}
async function api(path, options = {}) {
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {}),
  };
  if (ST.token) headers.Authorization = `Bearer ${ST.token}`;
  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const raw = await res.text();
  let data = null;
  try {
    data = raw ? JSON.parse(raw) : null;
  } catch {
    data = raw;
  }
  if (!res.ok)
    throw new Error(
      data?.error || data?.message || raw || `Request failed ${res.status}`,
    );
  return data;
}
async function tryApi(paths, options = {}) {
  let last;
  for (const path of paths) {
    try {
      return await api(path, options);
    } catch (e) {
      last = e;
    }
  }
  throw last || new Error("Request failed");
}
function requireAuth() {
  if (!ST.token || !ST.user) location.href = "index.html";
}
function canManageUsers(role) {
  return ["OWNER", "TEAM_LEAD"].includes(String(role || "").toUpperCase());
}
function canAddRole(currentRole, newRole) {
  currentRole = String(currentRole || "").toUpperCase();
  newRole = String(newRole || "").toUpperCase();
  if (currentRole === "OWNER") return true;
  if (currentRole === "TEAM_LEAD") {
    return ["TRAINEE", "TEAM_LEAD"].includes(newRole);
  }
  return false;
}
function localReplies() {
  try {
    return JSON.parse(localStorage.getItem("standup_report_replies") || "{}");
  } catch {
    return {};
  }
}
function saveLocalReply(reportId, reply) {
  const all = localReplies();
  all[reportId] = [...(all[reportId] || []), reply];
  localStorage.setItem("standup_report_replies", JSON.stringify(all));
}
function getReportReplies(report) {
  return (
    report.replies ||
    report.comments ||
    report.responses ||
    localReplies()[report.id] ||
    []
  );
}
function isOwner() { return String(ST.user?.role || '').toUpperCase() === 'OWNER'; }
function isTeamLead() { return String(ST.user?.role || '').toUpperCase() === 'TEAM_LEAD'; }
function isTeamMember() {
  const r = String(ST.user?.role || '').toUpperCase();
  return r === 'TEAM_MEMBER' || r === 'TRAINEE';
}
function canManageReports() { return isOwner() || isTeamLead(); }
