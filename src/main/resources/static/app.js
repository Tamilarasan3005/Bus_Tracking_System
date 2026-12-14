const admin = document.body.dataset.page === "admin";
const $ = id => document.getElementById(id);

function el(tag, text, className) {
  const node = document.createElement(tag);
  node.textContent = text ?? "";
  if (className) node.className = className;
  return node;
}

async function api(url, options) {
  const response = await fetch(url, options);
  if (!response.ok) throw response.status;
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

async function act(url, method) {
  try {
    await api(url, { method });
    await load();
  } catch {
    $("message").textContent = "Action failed. Check that the server is running.";
  }
}

function card(bus) {
  const box = el("article");
  box.append(el("h2", bus.number), el("p", `${bus.route}. Updated ${bus.updatedAt}`));
  const list = el("ol");
  bus.stops.forEach((stop, i) => {
    const state = i < bus.currentStop ? "passed" : i === bus.currentStop ? "here" : "";
    list.append(el("li", i === bus.currentStop ? `${stop} (bus is here)` : stop, state));
  });
  box.append(list);
  if (admin) {
    const actions = el("div", "", "actions");
    const next = el("button", "Move to next stop");
    const remove = el("button", "Remove bus", "remove");
    next.onclick = () => act(`/api/buses/${bus.id}/next`, "POST");
    remove.onclick = () => act(`/api/buses/${bus.id}`, "DELETE");
    actions.append(next, remove);
    box.append(actions);
  }
  return box;
}

async function load() {
  const query = admin ? "" : $("search").value;
  try {
    const buses = await api(`/api/buses?q=${encodeURIComponent(query)}`);
    $("buses").replaceChildren(...buses.map(card));
    $("message").textContent = buses.length ? "" : "No buses found.";
  } catch {
    $("message").textContent = "Cannot load buses. Check that the server is running.";
  }
}

if (admin) {
  api("/api/routes").then(routes => routes.forEach(r => $("route").add(new Option(r.name, r.id))));
  $("add").onsubmit = async event => {
    event.preventDefault();
    try {
      await api("/api/buses", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ number: $("number").value, routeId: Number($("route").value) })
      });
      event.target.reset();
      await load();
    } catch (status) {
      $("message").textContent = status === 409 ? "That bus number already exists." : "Could not add the bus.";
    }
  };
} else {
  $("search").oninput = load;
  setInterval(load, 5000);
}
load();
