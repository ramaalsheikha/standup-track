$("loginForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const data = await api("/auth/login", {
      method: "POST",
      body: JSON.stringify({
        email: $("email").value,
        password: $("password").value,
      }),
    });
    ST.saveSession(data);
    location.href = "dashboard.html";
  } catch (err) {
    toast(err.message, true);
  }
});
