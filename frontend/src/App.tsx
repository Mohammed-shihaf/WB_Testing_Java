import { FormEvent, useEffect, useMemo, useState } from "react";
import "./App.css";

type Product = {
  id: string;
  sku: string;
  name: string;
  description: string | null;
  priceCents: number;
  stockQty: number;
};

type Health = { status: string };

export default function App() {
  const [health, setHealth] = useState<Health | null>(null);
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [email, setEmail] = useState("demo@test.com");
  const [fullName, setFullName] = useState("Demo Customer");
  const [sku, setSku] = useState("SKU-001");
  const [qty, setQty] = useState(1);
  const [submitMsg, setSubmitMsg] = useState<string | null>(null);
  const [submitErr, setSubmitErr] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    let cancelled = false;
    async function load() {
      setLoading(true);
      setError(null);
      try {
        const [hRes, pRes] = await Promise.all([
          fetch("/api/health"),
          fetch("/api/products"),
        ]);
        if (!hRes.ok) throw new Error("health request failed");
        if (!pRes.ok) throw new Error("products request failed");
        const hJson = (await hRes.json()) as Health;
        const pJson = (await pRes.json()) as Product[];
        if (!cancelled) {
          setHealth(hJson);
          setProducts(pJson);
        }
      } catch (e) {
        if (!cancelled) setError(e instanceof Error ? e.message : "load failed");
      } finally {
        if (!cancelled) setLoading(false);
      }
    }
    load();
    return () => {
      cancelled = true;
    };
  }, []);

  const formatter = useMemo(
    () =>
      new Intl.NumberFormat(undefined, {
        style: "currency",
        currency: "USD",
      }),
    [],
  );

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setSubmitMsg(null);
    setSubmitErr(null);
    try {
      const res = await fetch("/api/orders", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          customerEmail: email,
          customerFullName: fullName || null,
          lines: [{ sku, qty }],
        }),
      });
      const body = await res.json().catch(() => ({}));
      if (!res.ok) {
        throw new Error((body as { error?: string }).error ?? `HTTP ${res.status}`);
      }
      setSubmitMsg(`Order ${(body as { id: string }).id} — total ${formatter.format(((body as { totalCents: number }).totalCents ?? 0) / 100)} (${(body as { status: string }).status})`);
      const pRes = await fetch("/api/products");
      if (pRes.ok) setProducts((await pRes.json()) as Product[]);
    } catch (err) {
      setSubmitErr(err instanceof Error ? err.message : "order failed");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="page">
      <header className="hero">
        <span className="badge">Whitebox platform</span>
        <h1>Orders & inventory demo</h1>
        <p>
          React UI · Spring Boot API · PostgreSQL + Flyway · Docker Compose
          {health && (
            <>
              {" "}
              · API <strong>{health.status}</strong>
            </>
          )}
        </p>
      </header>

      {error && (
        <div className="panel msg err">
          Could not reach API ({error}). For local dev run PostgreSQL, backend on :8080, then{" "}
          <code>npm run dev</code> (proxies <code>/api</code>).
        </div>
      )}

      <section className="panel">
        <h2>Catalog</h2>
        {loading ? (
          <p className="muted">Loading products…</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>SKU</th>
                <th>Name</th>
                <th>Price</th>
                <th>Stock</th>
              </tr>
            </thead>
            <tbody>
              {products.map((p) => (
                <tr key={p.id}>
                  <td>{p.sku}</td>
                  <td>{p.name}</td>
                  <td>{formatter.format(p.priceCents / 100)}</td>
                  <td>{p.stockQty}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section className="panel">
        <h2>Place order</h2>
        <form className="grid" onSubmit={onSubmit}>
          <div className="row">
            <label style={{ flex: "1 1 220px" }}>
              Customer email
              <input value={email} onChange={(e) => setEmail(e.target.value)} required type="email" />
            </label>
            <label style={{ flex: "1 1 220px" }}>
              Full name
              <input value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="Optional" />
            </label>
          </div>
          <div className="row">
            <label style={{ flex: "1 1 140px" }}>
              SKU
              <select value={sku} onChange={(e) => setSku(e.target.value)}>
                {products.map((p) => (
                  <option key={p.id} value={p.sku}>
                    {p.sku}
                  </option>
                ))}
              </select>
            </label>
            <label style={{ flex: "0 1 100px" }}>
              Qty
              <input
                type="number"
                min={1}
                value={qty}
                onChange={(e) => setQty(Number.parseInt(e.target.value, 10) || 1)}
              />
            </label>
          </div>
          <button className="primary" type="submit" disabled={busy}>
            {busy ? "Submitting…" : "Submit order"}
          </button>
        </form>
        {submitMsg && <p className="msg ok">{submitMsg}</p>}
        {submitErr && <p className="msg err">{submitErr}</p>}
      </section>
    </div>
  );
}
