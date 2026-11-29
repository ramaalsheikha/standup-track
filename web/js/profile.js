function detail(label, value) {
  return `<div class="list-item"><div class="item-title">${label}</div><div class="muted">${text(value)}</div></div>`;
}

const profileRole = String(ST.user?.role || "").toUpperCase();

async function loadProfile() {
  try {
    const p = await tryApi(["/profile"]);
    $("profileName").value = p.name || ST.user?.name || "";
    $("profileEmail").value = p.email || ST.user?.email || "";
    $("profileRole").textContent = roleLabel(p.role || ST.user?.role);
    $("profileRole").className = `badge ${roleClass(p.role || ST.user?.role)}`;
    $("profileQuickName").textContent = p.name || ST.user?.name || "Account";
    $("profileQuickInfo").textContent =
      `${text(p.organizationName || ST.user?.organizationName, "Company")} • ${roleLabel(p.role || ST.user?.role)}`;

    // Show company name field for OWNER
    if (profileRole === "OWNER") {
      const orgField = $("orgNameField");
      if (orgField) orgField.style.display = "";
      const orgInput = $("profileOrgName");
      if (orgInput) orgInput.value = p.organizationName || ST.user?.organizationName || "";
    }

    const details = [
      detail("Name", p.name),
      detail("Email", p.email),
      detail("Role", roleLabel(p.role)),
      detail("Company", p.organizationName || p.organization),
    ];

    // Team lead info for TEAM_MEMBER / TRAINEE
    if (profileRole === "TEAM_MEMBER" || profileRole === "TRAINEE") {
      try {
        const users = await api("/users");
        const myId = String(ST.user?.id || ST.user?.userId || "");
        const me = users.find((u) => String(u.id) === myId);
        // Use teamLeadId; fall back to createdBy if creator is a TEAM_LEAD
        const leadId =
          me?.teamLeadId ||
          (() => {
            if (!me?.createdBy) return null;
            const creator = users.find((u) => String(u.id) === String(me.createdBy));
            return creator && String(creator.role || "").toUpperCase() === "TEAM_LEAD"
              ? me.createdBy
              : null;
          })();
        if (leadId) {
          const lead = users.find((u) => String(u.id) === String(leadId));
          if (lead) {
            details.push(detail("Team Lead", `${lead.name} (${lead.email})`));
          } else {
            details.push(detail("Team Lead", "Not assigned"));
          }
        } else {
          details.push(detail("Team Lead", "Not assigned"));
        }
      } catch {
        // /users may be restricted — skip silently
      }
    }

    $("profileDetails").innerHTML = details.join("");
  } catch (e) {
    toast(e.message, true);
  }
}

$("profileForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const body = {
    name: $("profileName").value,
    email: $("profileEmail").value,
  };

  // Include org name update for OWNER
  if (profileRole === "OWNER") {
    const orgName = $("profileOrgName")?.value?.trim();
    if (orgName) body.organizationName = orgName;
  }

  try {
    const updated = await api("/profile", {
      method: "PUT",
      body: JSON.stringify(body),
    });
    ST.setUser({ ...ST.user, ...updated, ...body });
    toast("Profile updated");
    loadProfile();
  } catch (err) {
    toast(err.message, true);
  }
});

loadProfile();
