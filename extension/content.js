// Stickover overlay: sticky notes floating over every website.
// Notes persist in chrome.storage.local, keyed per page origin + a global board.
(function () {
  if (window.__stickover) return;
  window.__stickover = true;

  const layer = document.createElement("div");
  layer.id = "stickover-layer";
  document.documentElement.appendChild(layer);

  const addBtn = document.createElement("button");
  addBtn.id = "so-add";
  addBtn.textContent = "+ Note";
  addBtn.title = "Add a Stickover note to this page";
  layer.appendChild(addBtn);


  // +Note button: draggable, remembers position, defaults bottom-left clear of send arrows.
  chrome.storage.local.get("soAddPos2", (d) => {
    if (d.soAddPos2) { addBtn.style.left = d.soAddPos2.x + "px"; addBtn.style.top = d.soAddPos2.y + "px"; addBtn.style.bottom = "auto"; }
  });
  let dragMoved = false;
  addBtn.addEventListener("mousedown", (e) => {
    dragMoved = false;
    const dx = e.clientX - addBtn.offsetLeft, dy = e.clientY - addBtn.offsetTop;
    const move = (ev) => {
      dragMoved = true;
      addBtn.style.left = (ev.clientX - dx) + "px";
      addBtn.style.top = (ev.clientY - dy) + "px";
      addBtn.style.bottom = "auto";
    };
    const up = () => {
      removeEventListener("mousemove", move); removeEventListener("mouseup", up);
      if (dragMoved) chrome.storage.local.set({ soAddPos2: { x: addBtn.offsetLeft, y: addBtn.offsetTop } });
    };
    addEventListener("mousemove", move); addEventListener("mouseup", up);
  });
  addBtn.addEventListener("click", (e) => { if (dragMoved) { e.stopImmediatePropagation(); dragMoved = false; } }, true);

  const storeKey = "stickover:" + location.origin;
  let notes = [];

  function save() {
    chrome.storage.local.set({ [storeKey]: notes });
  }

  function emailContext() {
    // On Gmail/Outlook, grab the visible subject line if there is one.
    const subject =
      document.querySelector("h2.hP")?.textContent?.trim() ||
      document.querySelector('[role="heading"]')?.textContent?.trim() ||
      "";
    return { url: location.href, title: document.title, subject };
  }

  function render(note) {
    const el = document.createElement("div");
    el.className = "so-note";
    el.style.left = note.x + "px";
    el.style.top = note.y + "px";
    el.innerHTML = `
      <div class="so-head"><span>📌 Stickover</span><button data-act="del" title="Delete">✕</button></div>
      <textarea class="so-body" placeholder="Type your note…"></textarea>
      <div class="so-links"></div>
      <div class="so-foot">
        <button data-act="email">Link email</button>
        <button data-act="ai">Ask AI</button>
      </div>`;
    const body = el.querySelector(".so-body");
    const links = el.querySelector(".so-links");
    body.value = note.text || "";
    drawLinks();

    function drawLinks() {
      links.innerHTML = (note.links || [])
        .map((l) => `<a href="${l.url}" target="_blank" rel="noopener">✉️ ${l.subject || l.title || l.url}</a>`)
        .join("<br>");
    }

    body.addEventListener("input", () => { note.text = body.value; save(); });

    el.addEventListener("click", async (e) => {
      const act = e.target.dataset?.act;
      if (act === "del") {
        notes = notes.filter((n) => n.id !== note.id);
        el.remove(); save();
      } else if (act === "email") {
        note.links = note.links || [];
        note.links.push(emailContext());
        drawLinks(); save();
      } else if (act === "ai") {
        const { aiEndpoint } = await chrome.storage.local.get("aiEndpoint");
        const endpoint = aiEndpoint || "https://mote-eta-weld.vercel.app/api/ask";
        e.target.textContent = "Thinking…";
        try {
          const r = await fetch(endpoint, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ input: note.text || document.title }),
          });
          const data = await r.json();
          note.text = (note.text ? note.text + "\n\n🤖 " : "🤖 ") + (data.result || data.error || "No answer");
          body.value = note.text; save();
        } catch (err) {
          note.text = (note.text||"") + "\n\n🤖 AI didn't answer — try again in a minute."; body.value = note.text; save();
        } finally {
          e.target.textContent = "Ask AI";
        }
      }
    });

    // Drag by header
    const head = el.querySelector(".so-head");
    head.addEventListener("mousedown", (e) => {
      if (e.target.tagName === "BUTTON") return;
      const dx = e.clientX - el.offsetLeft, dy = e.clientY - el.offsetTop;
      const move = (ev) => {
        note.x = ev.clientX - dx; note.y = ev.clientY - dy;
        el.style.left = note.x + "px"; el.style.top = note.y + "px";
      };
      const up = () => { save(); removeEventListener("mousemove", move); removeEventListener("mouseup", up); };
      addEventListener("mousemove", move); addEventListener("mouseup", up);
    });

    layer.appendChild(el);
  }

  addBtn.addEventListener("click", () => {
    const note = { id: Date.now(), x: 40 + notes.length * 24, y: 40 + notes.length * 24, text: "", links: [] };
    notes.push(note); render(note); save(); setTimeout(()=>layer.querySelector(".so-note:last-of-type .so-body")?.focus(),50);
  });

  chrome.storage.local.get(storeKey, (data) => {
    notes = data[storeKey] || [];
    notes.forEach(render);
  });
})();

// Quick-open panel + shortcuts (appended): Ctrl+Shift+S panel, Ctrl+Shift+N new note, Ctrl+Shift+H hide/show.
(function () {
  let panel = null;
  function closePanel() { panel?.remove(); panel = null; }
  async function openPanel() {
    if (panel) return closePanel();
    const all = await chrome.storage.local.get(null);
    const items = Object.entries(all)
      .filter(([k]) => k.startsWith("stickover:"))
      .flatMap(([k, v]) => (v || []).map((n) => ({ site: k.slice(10), ...n })))
      .sort((a, b) => b.id - a.id);
    panel = document.createElement("div");
    panel.id = "so-panel";
    panel.innerHTML = `<h4>📌 Stickover — quick open</h4>
      <input placeholder="Search notes…" id="so-search"><div id="so-list"></div>`;
    document.getElementById("stickover-layer").appendChild(panel);
    const list = panel.querySelector("#so-list");
    const draw = (q = "") => {
      list.innerHTML = items
        .filter((n) => (n.text || "").toLowerCase().includes(q.toLowerCase()))
        .map((n) => `<div class="so-item" data-site="${n.site}">${(n.text || "(empty note)").slice(0, 140)}
          <small>${n.site}${n.links?.length ? " · ✉️ " + n.links.length + " linked" : ""}</small></div>`)
        .join("") || "<small>No notes yet. Ctrl+Shift+N adds one.</small>";
      list.querySelectorAll(".so-item").forEach((el) =>
        el.addEventListener("click", () => window.open(el.dataset.site, "_blank")));
    };
    draw();
    panel.querySelector("#so-search").addEventListener("input", (e) => draw(e.target.value));
    panel.querySelector("#so-search").focus();
  }
  chrome.runtime.onMessage.addListener((msg) => {
    if (msg?.type !== "stickover") return;
    if (msg.command === "quick-open") openPanel();
    if (msg.command === "new-note") document.getElementById("so-add")?.click();
    if (msg.command === "toggle-notes") {
      const layer = document.getElementById("stickover-layer");
      layer.style.display = layer.style.display === "none" ? "" : "none";
    }
  });
  document.addEventListener("keydown", (e) => { if (e.key === "Escape") closePanel(); });
})();
