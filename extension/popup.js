const input = document.getElementById("endpoint");
chrome.storage.local.get("aiEndpoint", (d) => { input.value = d.aiEndpoint || ""; });
document.getElementById("save").addEventListener("click", () => {
  chrome.storage.local.set({ aiEndpoint: input.value.trim() }, () => {
    document.getElementById("save").textContent = "Saved ✓";
    setTimeout(() => (document.getElementById("save").textContent = "Save"), 1500);
  });
});
