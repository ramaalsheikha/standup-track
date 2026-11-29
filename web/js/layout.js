requireAuth();
(function initLayout() {
  const user = ST.user || {};
  const avatar = $("headerAvatar"),
    name = $("headerName"),
    role = $("headerRole");
  if (avatar) avatar.textContent = initials(user.name);
  if (name) name.textContent = text(user.name, "Account");
  if (role) role.textContent = roleLabel(user.role);
  document.querySelectorAll("[data-role-show]").forEach((el) => {
    const roles = el.dataset.roleShow
      .split(",")
      .map((x) => x.trim().toUpperCase());
    if (!roles.includes(String(user.role || "").toUpperCase())) el.remove();
  });
  const current = document.body.dataset.page;
  document.querySelectorAll(".main-nav a").forEach((a) => {
    if (a.dataset.page === current) a.classList.add("active");
  });
  const profileBtn = $("profileBtn"),
    dropdown = $("profileDropdown"),
    mobile = $("mobileMenu"),
    nav = $("mainNav");
  profileBtn?.addEventListener("click", () =>
    dropdown?.classList.toggle("open"),
  );
  mobile?.addEventListener("click", () => nav?.classList.toggle("open"));
  document.addEventListener("click", (e) => {
    if (!e.target.closest(".profile-menu")) dropdown?.classList.remove("open");
  });
  $("logoutBtn")?.addEventListener("click", () => ST.logout());
})();
