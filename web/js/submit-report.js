$("reportDate").value = today();

const role = String(ST.user?.role || "").toUpperCase();

// OWNER cannot submit reports — redirect immediately
if (role === "OWNER") {
  location.replace("dashboard.html");
}

if (role === "TEAM_MEMBER") {
  $("privateLabel").textContent = "Only Owner & Team Lead can view this report";
}

if (role === "TEAM_LEAD") {
  $("privateLabel").textContent = "Only Owner can view this report";
}

/* =========================
   ABSENT + PRIVATE LOGIC
========================= */

const absentToggle = $("isAbsent");
const privateToggle = $("isPrivate");

function toggleAbsentMode() {
  const absent = absentToggle.checked;

  $("productiveHours").required = !absent;
  $("whatDidIDo").required = !absent;
  $("whatWillIDo").required = !absent;

  const hideFields = [
    $("productiveHours").closest(".field"),
    $("whatDidIDo").closest(".field"),
    $("whatWillIDo").closest(".field"),
    $("blockers").closest(".field"),
  ];

  hideFields.forEach((f) => {
    f.style.display = absent ? "none" : "";
  });

  $("absentReasonField").style.display = absent ? "" : "none";
}

absentToggle.addEventListener("change", toggleAbsentMode);

toggleAbsentMode();

/* =========================
   MISSED / LATE REASON
========================= */

const standupSelect = $("attendedStandup");

function toggleMissedReason() {
  const val = standupSelect.value;
  const show = val === "Missed" || val === "Late";
  $("missedReasonField").style.display = show ? "" : "none";
}

standupSelect.addEventListener("change", toggleMissedReason);
toggleMissedReason();

/* =========================
   SUBMIT REPORT
========================= */

$("reportForm").addEventListener("submit", async (e) => {
  e.preventDefault();

  const isAbsent = absentToggle.checked;

  const body = {
    reportDate: $("reportDate").value,

    whatDidIDo: isAbsent ? "Absent today" : $("whatDidIDo").value,

    whatWillIDo: isAbsent ? "Absent today" : $("whatWillIDo").value,

    blockers: isAbsent ? null : $("blockers").value || null,

    productiveHours: isAbsent ? 0 : Number($("productiveHours").value),

    scheduleType: $("scheduleType").value,

    workLocation: $("workLocation").value,

    attendedStandup: $("attendedStandup").value,

    missedReason: (["Missed", "Late"].includes($("attendedStandup").value) && !isAbsent)
      ? ($("missedReason").value.trim() || null)
      : null,

    isAbsent,

    absentReason: isAbsent ? $("absentReason").value : null,

    isPrivate: privateToggle.checked,
  };

  // Validate missed/late reason
  if (["Missed", "Late"].includes($("attendedStandup").value) && !isAbsent) {
    if (!$("missedReason").value.trim()) {
      $("missedReason").focus();
      toast("Please provide a reason for missing or being late to standup", true);
      return;
    }
  }

  try {
    await api("/reports", {
      method: "POST",
      body: JSON.stringify(body),
    });

    toast("Report submitted");

    setTimeout(() => (location.href = "reports.html"), 600);
  } catch (err) {
    toast(err.message, true);
  }
});
