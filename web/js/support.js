$("supportForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    await api("/support/message", {
      method: "POST",
      body: JSON.stringify({
        title: $("supportTitle").value,
        message: $("supportMessage").value,
      }),
    });
    e.target.reset();
    toast("Support message sent");
  } catch (err) {
    toast(err.message, true);
  }
});
