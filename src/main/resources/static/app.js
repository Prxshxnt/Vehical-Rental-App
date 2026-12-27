const html = htm.bind(React.createElement);
const { useState, useEffect } = React;

async function api(path, method = "GET", body, retry = true) {
  const token = localStorage.getItem("accessToken");
  const res = await fetch("/api" + path, {
    method,
    headers: { "Content-Type": "application/json", ...(token && { Authorization: "Bearer " + token }) },
    body: body && JSON.stringify(body),
  });
  if (res.status === 401 && retry && !path.startsWith("/auth/") && await refresh()) {
    return api(path, method, body, false);
  }
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) throw new Error(data?.message || "Request failed (" + res.status + ")");
  return data;
}

let refreshing = null;
function refresh() {
  refreshing ??= api("/auth/refresh", "POST", { refreshToken: localStorage.getItem("refreshToken") })
    .then((d) => {
      localStorage.setItem("accessToken", d.accessToken);
      localStorage.setItem("refreshToken", d.refreshToken);
      return true;
    })
    .catch(() => { localStorage.clear(); window.location.reload(); return false; })
    .finally(() => { refreshing = null; });
  return refreshing;
}

// reads a form's fields as an object
const values = (e) => { e.preventDefault(); return Object.fromEntries(new FormData(e.target)); };

const money = (n) => "₹" + Number(n).toLocaleString("en-IN");
const icon = (type) => /bike/i.test(type) ? "🏍️" : "🚗";
const today = () => new Date().toLocaleDateString("en-CA");
const go = (p) => { location.hash = p; };

function Auth({ signup, run, onLogin }) {
  const submit = (e) => {
    const v = values(e);
    run(async () => {
      if (signup) await api("/auth/register", "POST", v);
      const d = await api("/auth/login", "POST", v);
      for (const k of ["accessToken", "refreshToken", "role"]) localStorage.setItem(k, d[k]);
      onLogin(d.role);
    });
  };
  const field = (label, props) => html`<div className="form-group"><label className="form-label">${label}</label>
    <input className="form-input" required ...${props} /></div>`;
  return html`<div className="auth-container"><div className="auth-card">
    <h1 className="auth-title">${signup ? "Create account" : "Welcome back"}</h1>
    <p className="auth-sub">${signup ? "Join DriveEase and hit the road" : "Sign in to your DriveEase account"}</p>
    <form onSubmit=${submit} key=${signup ? "up" : "in"}>
      ${signup && field("Full name", { name: "name" })}
      ${field("Email", { name: "email", type: "email" })}
      ${field("Password", { name: "password", type: "password", minLength: signup ? 8 : 1 })}
      <button className="btn btn-primary btn-full btn-lg">${signup ? "Create Account" : "Sign In"}</button>
    </form>
    <hr className="divider" />
    <a className="auth-link" href=${signup ? "#login" : "#signup"}>${signup ? "Already have an account? Sign in" : "New here? Create an account"}</a>
  </div></div>`;
}

function Home({ run }) {
  const [filter, setFilter] = useState({ q: "", type: "" });
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  useEffect(() => { run(async () => setData(await api("/vehicles?" + new URLSearchParams({ ...filter, page })))); }, [filter, page]);
  const change = (next) => { setFilter({ ...filter, ...next }); setPage(0); };
  return html`<div>
    <div className="hero">
      <h1 className="hero-title">Rent any vehicle,<br /><em>anywhere in India</em></h1>
      <p className="hero-sub">Cars and bikes. Clear pricing. Quick booking.</p>
      <input className="form-input" style=${{ maxWidth: 440 }} placeholder="Search by name…" onChange=${(e) => change({ q: e.target.value })} />
    </div>
    <div className="page">
      <div className="filters-bar">${[["All", ""], ["🚗 Cars", "Car"], ["🏍️ Bikes", "Bike"]].map(([label, type]) =>
        html`<button key=${label} className=${"filter-chip " + (filter.type === type ? "active" : "")} onClick=${() => change({ type })}>${label}</button>`)}
      </div>
      ${!data.content.length && html`<div className="empty">No vehicles found</div>`}
      <div className="grid-vehicles">${data.content.map((v) => html`<div className="vehicle-card" key=${v.id} onClick=${() => go("book/" + v.id)}>
        <div className="thumb">${icon(v.type)}</div>
        <div className="vehicle-card-body">
          <div className="row"><span className="vehicle-name">${v.name}</span>
            <span className=${"badge " + (v.available ? "badge-available" : "badge-maintenance")}>${v.available ? "Available" : "Unavailable"}</span></div>
          <div className="vehicle-meta">${v.type}</div>
          <div className="vehicle-price">${money(v.pricePerDay)} <span>/ day</span></div>
        </div>
      </div>`)}</div>
      ${data.totalPages > 1 && html`<div className="filters-bar" style=${{ marginTop: 24 }}>
        <button className="btn btn-ghost" disabled=${page === 0} onClick=${() => setPage(page - 1)}>Previous</button>
        <button className="btn btn-ghost" disabled=${page + 1 >= data.totalPages} onClick=${() => setPage(page + 1)}>Next</button></div>`}
    </div>
  </div>`;
}

function Book({ id, role, run }) {
  const [v, setV] = useState(null);
  const [start, setStart] = useState(today());
  const [end, setEnd] = useState(today());
  useEffect(() => { run(async () => setV(await api("/vehicles/" + id))); }, [id]);
  if (!v) return html`<div className="loading"><div className="spinner" /></div>`;
  const days = Math.max(0, (new Date(end) - new Date(start)) / 86400000 + 1) || 0;
  const submit = (e) => {
    e.preventDefault();
    if (!role) return go("login");
    run(async () => { await api("/bookings", "POST", { vehicleId: v.id, startDate: start, endDate: end }); go("mine"); });
  };
  const date = (label, value, set, min) => html`<div className="form-group"><label className="form-label">${label}</label>
    <input className="form-input" type="date" required value=${value} min=${min} onChange=${(e) => set(e.target.value)} /></div>`;
  return html`<div className="page" style=${{ maxWidth: 900 }}>
    <h1 className="section-title">${icon(v.type)} ${v.name}</h1><p className="section-sub">${v.type} · ${money(v.pricePerDay)} per day</p>
    <div className="split">
      <form className="card card-body" onSubmit=${submit}>
        ${date("Start date", start, (s) => { setStart(s); if (s > end) setEnd(s); }, today())}
        ${date("End date", end, setEnd, start)}
        <button className="btn btn-primary btn-full btn-lg" disabled=${!v.available || !days}>${role ? "Confirm Booking →" : "Login to Book"}</button>
      </form>
      <div className="card card-body"><h3>Price breakdown</h3>
        <div className="row"><span>${money(v.pricePerDay)} × ${days} day(s)</span></div><hr className="divider" />
        <div className="stat-value" style=${{ color: "var(--accent)" }}>${money(v.pricePerDay * days)}</div>
      </div>
    </div>
  </div>`;
}

function Bookings({ all, run }) {
  const [list, setList] = useState([]);
  const [names, setNames] = useState({});
  const [tab, setTab] = useState("ALL");
  const load = async () => {
    const data = await api(all ? "/bookings" : "/bookings/my");
    const found = await Promise.all([...new Set(data.map((b) => b.vehicleId))].map((id) => api("/vehicles/" + id)));
    setNames(Object.fromEntries(found.map((v) => [v.id, v.name]))); setList(data);
  };
  useEffect(() => { run(load); }, [all]);
  const act = (fn, ok) => run(async () => { await fn(); await load(); }, ok);
  const pay = (b) => run(async () => {
    const order = await api("/bookings/" + b.id + "/order", "POST");
    new Razorpay({ key: order.key, order_id: order.orderId, name: "DriveEase",
      handler: (r) => act(() => api("/bookings/" + b.id + "/verify", "POST",
        { paymentId: r.razorpay_payment_id, signature: r.razorpay_signature }), "Payment successful") }).open();
  });
  const shown = list.filter((b) => tab === "ALL" || b.status === tab);
  return html`<div className="page">
    <h1 className="section-title">${all ? "All Bookings" : "My Bookings"}</h1><p className="section-sub">Track rentals in one place</p>
    <div className="filters-bar">${["ALL", "PENDING", "CONFIRMED", "CANCELLED"].map((s) =>
      html`<button key=${s} className=${"filter-chip " + (tab === s ? "active" : "")} onClick=${() => setTab(s)}>${s}</button>`)}</div>
    ${!shown.length && html`<div className="empty">No bookings found</div>`}
    ${shown.map((b) => html`<div className="card card-body row" key=${b.id} style=${{ marginBottom: 16 }}>
      <div><b>${names[b.vehicleId]}</b> <span className=${"badge badge-" + b.status.toLowerCase()}>${b.status}</span>
        <div className="vehicle-meta">📅 ${b.startDate} → ${b.endDate}</div></div>
      <div className="row"><span className="vehicle-price">${money(b.totalCost)}</span>
        ${!all && b.status === "PENDING" && html`<button className="btn btn-primary" onClick=${() => pay(b)}>Pay Now</button>`}
        ${!all && b.status !== "CANCELLED" && html`<button className="btn btn-danger" onClick=${() => act(() => api("/bookings/" + b.id, "DELETE"), "Booking cancelled")}>Cancel</button>`}
      </div></div>`)}
  </div>`;
}

function Admin({ run }) {
  const [list, setList] = useState([]);
  const [edit, setEdit] = useState(null);
  const load = async () => {
    let all = [], page = 0, data;
    do { data = await api("/vehicles?page=" + page++); all = all.concat(data.content); } while (page < data.totalPages);
    setList(all);
  };
  useEffect(() => { run(load); }, []);
  const save = (e) => {
    const form = e.target, v = values(e);
    v.available = v.available === "on";
    run(async () => {
      await api("/vehicles" + (edit ? "/" + edit.id : ""), edit ? "PUT" : "POST", v);
      form.reset(); setEdit(null); await load();
    }, "Vehicle saved");
  };
  const remove = (v) => confirm("Delete " + v.name + "?") && run(async () => { await api("/vehicles/" + v.id, "DELETE"); await load(); }, "Vehicle deleted");
  const stats = [["Vehicles", list.length], ["Available", list.filter((v) => v.available).length], ["Unavailable", list.filter((v) => !v.available).length]];
  return html`<div className="page">
    <h1 className="section-title">Admin Dashboard</h1><p className="section-sub"><a className="auth-link" href="#all">View all bookings →</a></p>
    <div className="grid-3">${stats.map(([label, n]) => html`<div className="stat-card" key=${label}><div className="stat-value">${n}</div><div className="stat-label">${label}</div></div>`)}</div>
    <form className="card card-body filters-bar" style=${{ marginTop: 24 }} onSubmit=${save} key=${edit?.id || "new"}>
      ${[["name", "Name"], ["type", "Type (Car, Bike)"], ["pricePerDay", "Price per day"]].map(([name, label]) =>
        html`<input key=${name} className="form-input" style=${{ maxWidth: 240 }} name=${name} placeholder=${label} required
          type=${name === "pricePerDay" ? "number" : "text"} min="1" defaultValue=${edit?.[name]} />`)}
      <label><input type="checkbox" name="available" defaultChecked=${edit?.available ?? true} /> Available</label>
      <button className="btn btn-primary">${edit ? "Update" : "Add Vehicle"}</button>
    </form>
    <div className="table-wrap"><table><thead><tr><th>Name</th><th>Type</th><th>Price</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>${list.map((v) => html`<tr key=${v.id}><td>${v.name}</td><td>${v.type}</td><td>${money(v.pricePerDay)}</td>
        <td>${v.available ? "Available" : "Unavailable"}</td><td>
        <button className="btn btn-ghost" onClick=${() => setEdit(v)}>Edit</button>${" "}
        <button className="btn btn-danger" onClick=${() => remove(v)}>Delete</button></td></tr>`)}</tbody></table></div>
  </div>`;
}

function App() {
  const read = () => location.hash.slice(1) || "home";
  const [route, setRoute] = useState(read);
  const [role, setRole] = useState(localStorage.getItem("role"));
  const [msg, setMsg] = useState("");
  useEffect(() => {
    const onHash = () => { setMsg(""); setRoute(read()); };
    addEventListener("hashchange", onHash);
    return () => removeEventListener("hashchange", onHash);
  }, []);
  const run = async (fn, ok = "") => { try { await fn(); setMsg(ok); } catch (e) { setMsg(e.message); } };
  let [page, id] = route.split("/");
  if (!role && ["mine", "admin", "all"].includes(page)) page = "login";
  if (role !== "ADMIN" && ["admin", "all"].includes(page)) page = "home";
  const logout = async () => {
    await api("/auth/logout", "POST", { refreshToken: localStorage.getItem("refreshToken") }).catch(() => {});
    localStorage.clear(); setRole(null); go("home");
  };
  const link = (p, label) => html`<a className=${"nav-link " + (page === p ? "active" : "")} href=${"#" + p}>${label}</a>`;
  return html`<div>
    <nav className="navbar"><a className="navbar-brand" href="#home">Drive<span>Ease</span></a>
      <div className="navbar-links">${link("home", "Home")}
        ${role && link("mine", "My Bookings")}${role === "ADMIN" && link("admin", "Admin")}
        ${role ? html`<button className="nav-link nav-btn" onClick=${logout}>Logout</button>`
          : html`${link("login", "Login")}${link("signup", "Sign Up")}`}
      </div></nav>
    ${msg && html`<div className="page-narrow"><div className="card card-body">${msg}</div></div>`}
    ${page === "book" ? html`<${Book} key=${id} id=${id} role=${role} run=${run} />`
      : page === "mine" || page === "all" ? html`<${Bookings} key=${page} all=${page === "all"} run=${run} />`
      : page === "admin" ? html`<${Admin} run=${run} />`
      : page === "login" || page === "signup" ? html`<${Auth} signup=${page === "signup"} run=${run} onLogin=${(r) => { setRole(r); go(r === "ADMIN" ? "admin" : "home"); }} />`
      : html`<${Home} run=${run} />`}
  </div>`;
}

ReactDOM.createRoot(document.getElementById("root")).render(html`<${App} />`);
