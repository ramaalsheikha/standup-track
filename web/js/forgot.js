$("forgotForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const data = await api("/auth/forgot-password", {
      method: "POST",
      body: JSON.stringify({ email: $("email").value }),
    });
    $("otpKey").value = data?.otpKey || "";
    $("otp").value = data?.otp || "";
    $("resetForm").classList.remove("hidden");
    toast(data?.message || "OTP sent");
  } catch (err) {
    toast(err.message, true);
  }
});
$("resetForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    await api("/auth/reset-password", {
      method: "POST",
      body: JSON.stringify({
        otpKey: $("otpKey").value,
        otp: $("otp").value,
        newPassword: $("newPassword").value,
      }),
    });
    toast("Password updated");
    setTimeout(() => (location.href = "index.html"), 700);
  } catch (err) {
    toast(err.message, true);
  }
});
