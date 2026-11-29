const myRole = String(ST.user?.role || "").toUpperCase();
const myUserId = ST.user?.id || ST.user?.userId;

let ALL_USERS = [];

if (myRole === "TEAM_LEAD") {
  document
    .querySelectorAll("[data-owner-only], option[value='OWNER']")
    .forEach((o) => o.remove());

  // Also remove OWNER option from edit role dropdown
  document.querySelectorAll("#editUserRole option[data-owner-only], #editUserRole option[value='OWNER']")
    .forEach((o) => o.remove());

  $("permissionBadge").textContent = "Can add team leads & team members";
} else {
  $("permissionBadge").textContent = "Full owner access";
}

function togglePw(inputId, btn) {
  const input = $(inputId);
  if (!input) return;
  if (input.type === "password") {
    input.type = "text";
    btn.textContent = "Hide";
  } else {
    input.type = "password";
    btn.textContent = "Show";
  }
}
window.togglePw = togglePw;

function canDeleteUser(u) {
  const role = String(u.role || "").toUpperCase();

  if (myRole === "OWNER") {
    return role !== "OWNER";
  }

  if (myRole === "TEAM_LEAD") {
    // TEAM_LEAD can delete any TEAM_MEMBER / TEAM_LEAD / TRAINEE — not OWNER
    return role !== "OWNER";
  }

  return false;
}

function userCard(u) {
  const added = u.addedByName || u.createdByName;
  const addedRole = u.addedByRole || u.createdByRole;
  const role = String(u.role || "").toUpperCase();

  const canDelete = canDeleteUser(u);
  const canEdit = myRole === "OWNER" || myRole === "TEAM_LEAD";
  const canResetPwd = myRole === "OWNER" || myRole === "TEAM_LEAD";

  return `
    <article class="user-card list-item" id="user-card-${u.id}">
      <div class="panel-head">
        <div>
          <div class="item-title">
            ${text(u.name)}
            <span class="badge ${roleClass(u.role)}">
              ${roleLabel(u.role)}
            </span>
          </div>

          <div class="muted">${text(u.email)}</div>

          ${
            added
              ? `
                <div class="muted">
                  Added by ${added}
                  ${addedRole ? `(${roleLabel(addedRole)})` : ""}
                </div>
              `
              : ""
          }

          ${
            role === "TRAINEE"
              ? `
                <div class="muted">
                  Team Member account
                </div>
              `
              : ""
          }
        </div>

        <div class="actions">
          ${
            canEdit
              ? `
                <button
                  class="btn btn-soft"
                  onclick="openEditUser('${u.id}', '${encodeURIComponent(u.name || '')}', '${encodeURIComponent(u.email || '')}', '${encodeURIComponent(u.role || '')}', '${u.teamLeadId || ''}')"
                >
                  Edit
                </button>
              `
              : ""
          }
          ${
            canResetPwd
              ? `
                <button
                  class="btn btn-soft"
                  onclick="openResetPassword('${u.id}')"
                >
                  Reset Password
                </button>
              `
              : ""
          }
          ${
            canDelete
              ? `
                <button
                  class="btn btn-danger"
                  onclick="deleteUser('${u.id}')"
                >
                  Delete
                </button>
              `
              : ""
          }
        </div>
      </div>
    </article>
  `;
}

function setupTeamLeaderPicker() {
  const roleSelect = $("newUserRole");
  const existing = document.getElementById("teamLeaderField");

  if (existing) {
    existing.remove();
  }

  if (!roleSelect) return;

  const selectedRole = roleSelect.value;

  // Show team lead picker for OWNER assigning TRAINEE, or for TEAM_LEAD creating TRAINEE
  if (selectedRole !== "TRAINEE" && selectedRole !== "TEAM_MEMBER") return;

  const teamLeads = ALL_USERS.filter(
    (u) => String(u.role || "").toUpperCase() === "TEAM_LEAD",
  );

  if (teamLeads.length === 0) return;

  const field = document.createElement("div");
  field.className = "field";
  field.id = "teamLeaderField";

  field.innerHTML = `
    <label>Assign to Team Lead</label>

    <select id="assignedTeamLead">
      <option value="">No team lead selected</option>
      ${teamLeads
        .map(
          (u) => `
            <option value="${u.id}">
              ${text(u.name)} - ${text(u.email)}
            </option>
          `,
        )
        .join("")}
    </select>
  `;

  roleSelect.closest(".field").after(field);
}

async function loadUsers() {
  try {
    const users = await api("/users");

    ALL_USERS = users;

    $("usersList").innerHTML = users.length
      ? users.map(userCard).join("")
      : '<div class="empty">No users found.</div>';

    setupTeamLeaderPicker();
  } catch (e) {
    toast(e.message, true);
  }
}

$("newUserRole")?.addEventListener("change", setupTeamLeaderPicker);

$("createUserForm").addEventListener("submit", async (e) => {
  e.preventDefault();

  const role = $("newUserRole").value;

  if (!canAddRole(myRole, role)) {
    toast("You are not allowed to add this role.", true);
    return;
  }

  const body = {
    name: $("newUserName").value,
    email: $("newUserEmail").value,
    password: $("newUserPassword").value,
    role,
  };

  const assignedTeamLead = $("assignedTeamLead")?.value;
  if (assignedTeamLead) {
    body.addedBy = assignedTeamLead;
    body.teamLeadId = assignedTeamLead;
    body.assignedTo = assignedTeamLead;
  }

  try {
    await api("/users", {
      method: "POST",
      body: JSON.stringify(body),
    });

    e.target.reset();

    toast("User added");

    await loadUsers();
  } catch (err) {
    toast(err.message, true);
  }
});

async function deleteUser(id) {
  if (!confirm("Delete this user?")) return;

  try {
    await api(`/users/${id}`, {
      method: "DELETE",
    });

    toast("User deleted");

    loadUsers();
  } catch (e) {
    toast(e.message, true);
  }
}

// ---- Edit User (OWNER only) ----

function populateEditTeamLeadPicker(selectedId) {
  const select = $("editUserTeamLeadSelect");
  if (!select) return;
  const leads = ALL_USERS.filter((u) => String(u.role || "").toUpperCase() === "TEAM_LEAD");
  select.innerHTML =
    `<option value="">No team lead</option>` +
    leads
      .map(
        (u) =>
          `<option value="${u.id}" ${String(u.id) === String(selectedId) ? "selected" : ""}>${text(u.name)} — ${text(u.email)}</option>`,
      )
      .join("");
}

function openEditUser(id, encodedName, encodedEmail, encodedRole, teamLeadId) {
  const name = decodeURIComponent(encodedName);
  const email = decodeURIComponent(encodedEmail);
  const role = decodeURIComponent(encodedRole || "TRAINEE");

  $("editUserId").value = id;
  $("editUserName").value = name;
  $("editUserEmail").value = email;
  const roleSelect = $("editUserRole");
  if (roleSelect) roleSelect.value = role;

  const isTeamLevel = role === "TRAINEE" || role === "TEAM_MEMBER";
  const teamLeadField = $("editTeamLeadField");
  if (teamLeadField) {
    teamLeadField.style.display = isTeamLevel ? "" : "none";
    if (isTeamLevel) populateEditTeamLeadPicker(teamLeadId || "");
  }

  $("editUserModal").classList.add("open");
}

function closeEditUser() {
  $("editUserModal").classList.remove("open");
}

$("editUserRole")?.addEventListener("change", (e) => {
  const isTeamLevel = e.target.value === "TRAINEE" || e.target.value === "TEAM_MEMBER";
  const field = $("editTeamLeadField");
  if (field) {
    field.style.display = isTeamLevel ? "" : "none";
    if (isTeamLevel) populateEditTeamLeadPicker("");
  }
});

$("editUserForm")?.addEventListener("submit", async (e) => {
  e.preventDefault();

  const id = $("editUserId").value;
  const newRole = $("editUserRole")?.value;
  const body = {
    name: $("editUserName").value.trim(),
    email: $("editUserEmail").value.trim(),
  };

  try {
    await api(`/users/${id}`, {
      method: "PUT",
      body: JSON.stringify(body),
    });

    if (newRole) {
      await api(`/users/${id}/role`, {
        method: "PUT",
        body: JSON.stringify({ role: newRole }),
      }).catch(() => {});
    }

    if (newRole === "TRAINEE" || newRole === "TEAM_MEMBER") {
      const teamLeadId = $("editUserTeamLeadSelect")?.value || null;
      await api(`/users/${id}/team-lead`, {
        method: "PUT",
        body: JSON.stringify({ teamLeadId: teamLeadId || null }),
      }).catch(() => {});
    }

    toast("User updated");
    closeEditUser();
    await loadUsers();
  } catch (err) {
    toast(err.message, true);
  }
});

$("cancelEditUser")?.addEventListener("click", closeEditUser);

// ---- Reset Password (OWNER and TEAM_LEAD) ----

function openResetPassword(id) {
  $("resetPasswordUserId").value = id;
  $("resetPasswordInput").value = "";
  $("resetPasswordModal").classList.add("open");
}

function closeResetPassword() {
  $("resetPasswordModal").classList.remove("open");
}

$("resetPasswordForm")?.addEventListener("submit", async (e) => {
  e.preventDefault();

  const id = $("resetPasswordUserId").value;
  const newPassword = $("resetPasswordInput").value.trim();

  if (!newPassword || newPassword.length < 6) {
    toast("Password must be at least 6 characters", true);
    return;
  }

  try {
    await api(`/users/${id}/reset-password`, {
      method: "POST",
      body: JSON.stringify({ newPassword }),
    });

    toast("Password reset successfully");
    closeResetPassword();
  } catch (err) {
    toast(err.message, true);
  }
});

$("cancelResetPassword")?.addEventListener("click", closeResetPassword);

// Close modals on overlay click
document.querySelectorAll(".modal-overlay").forEach((overlay) => {
  overlay.addEventListener("click", (e) => {
    if (e.target === overlay) {
      overlay.classList.remove("open");
    }
  });
});

window.deleteUser = deleteUser;
window.openEditUser = openEditUser;
window.openResetPassword = openResetPassword;

$("refreshUsers").addEventListener("click", loadUsers);

loadUsers();
