$("registerForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const data = await api("/auth/register", {
      method: "POST",
      body: JSON.stringify({
        name: $("name").value,
        email: $("email").value,
        organizationName: $("organization").value,
        password: $("password").value,
      }),
    });
    ST.saveSession(data);
    location.href = "dashboard.html";
  } catch (err) {
    toast(err.message, true);
  }
});
