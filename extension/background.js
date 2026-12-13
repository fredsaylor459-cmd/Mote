// Stickover quick-open: keyboard shortcuts -> active tab's overlay.
chrome.commands.onCommand.addListener(async (command) => {
  const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
  if (!tab?.id) return;
  chrome.tabs.sendMessage(tab.id, { type: "stickover", command }).catch(() => {});
});
