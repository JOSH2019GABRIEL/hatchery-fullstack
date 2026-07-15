import { useEffect, useState } from "react";
import Modal from "../components/Modal";
import ConfirmDialog from "../components/ConfirmDialog";
import { extractErrorMessage } from "../api/client";
import { fetchTransactions, createTransaction, updateTransaction, deleteTransaction } from "../api/transactionsApi";

function firstOfMonth(date) {
  return new Date(date.getFullYear(), date.getMonth(), 1).toISOString().slice(0, 10);
}
function today() {
  return new Date().toISOString().slice(0, 10);
}
function fmtDate(d) {
  return new Date(d + "T00:00:00").toLocaleDateString(undefined, { day: "2-digit", month: "short", year: "numeric" });
}
function fmtMoney(v) {
  return "₦" + Number(v).toLocaleString(undefined, { minimumFractionDigits: 2 });
}

const EMPTY_FORM = { name: "", amount: "", date: today(), remarks: "" };

export default function TransactionsPage() {
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [from, setFrom] = useState(firstOfMonth(new Date()));
  const [to, setTo] = useState(today());

  const [showForm, setShowForm] = useState(false);
  const [formType, setFormType] = useState("CREDIT");
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState("");
  const [saving, setSaving] = useState(false);

  const [toDelete, setToDelete] = useState(null);
  const [deleteError, setDeleteError] = useState("");

  function load(range) {
    setLoading(true);
    setError("");
    fetchTransactions(range || { from, to })
      .then(setTransactions)
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }

  useEffect(() => { load(); }, []); // eslint-disable-line react-hooks/exhaustive-deps

  function handleFilter() {
    if (!from || !to) return setError("Please choose both a start and end date.");
    if (from > to) return setError("The start date must be before the end date.");
    load({ from, to });
  }

  function handleShowAll() {
    load({ all: true });
  }

  function openCreate(type) {
    setFormType(type);
    setEditing(null);
    setForm(EMPTY_FORM);
    setFormError("");
    setShowForm(true);
  }

  function openEdit(t) {
    setFormType(t.type);
    setEditing(t);
    setForm({ name: t.name, amount: String(t.amount), date: t.date, remarks: t.remarks || "" });
    setFormError("");
    setShowForm(true);
  }

  async function handleSave(e) {
    e.preventDefault();
    if (!form.name.trim()) return setFormError("Please enter a name or source.");
    const amount = parseFloat(form.amount);
    if (Number.isNaN(amount) || amount <= 0) return setFormError("Please enter a valid amount greater than zero.");
    if (!form.date) return setFormError("Please choose a date.");

    setSaving(true);
    setFormError("");
    try {
      const payload = { type: formType, name: form.name.trim(), amount, date: form.date, remarks: form.remarks };
      if (editing) {
        await updateTransaction(editing.id, payload);
      } else {
        await createTransaction(payload);
      }
      setShowForm(false);
      load();
    } catch (err) {
      setFormError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete() {
    setDeleteError("");
    try {
      await deleteTransaction(toDelete.id);
      setToDelete(null);
      load();
    } catch (err) {
      setDeleteError(extractErrorMessage(err));
    }
  }

  const credit = transactions.filter((t) => t.type === "CREDIT").reduce((s, t) => s + Number(t.amount), 0);
  const debit = transactions.filter((t) => t.type === "DEBIT").reduce((s, t) => s + Number(t.amount), 0);

  return (
    <div className="card">
      <div className="toolbar">
        <h2 className="section-title" style={{ margin: 0 }}>POS Transactions</h2>
        <div className="spacer" />
        <button className="btn btn-primary" onClick={() => openCreate("CREDIT")}>+ Money In</button>
        <button className="btn btn-accent" onClick={() => openCreate("DEBIT")}>+ Money Out</button>
      </div>

      <div className="filter-bar">
        <span className="field-label" style={{ margin: 0 }}>From:</span>
        <input type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
        <span className="field-label" style={{ margin: 0 }}>To:</span>
        <input type="date" value={to} onChange={(e) => setTo(e.target.value)} />
        <button className="btn btn-secondary" onClick={handleFilter}>Filter</button>
        <button className="btn btn-secondary" onClick={handleShowAll}>Show All</button>
        <div className="spacer" />
        <span className="section-title" style={{ margin: 0 }}>Net: {fmtMoney(credit - debit)}</span>
      </div>

      {error && <p className="error-text">{error}</p>}

      {loading ? (
        <div className="page-loading">Loading transactions…</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Date</th><th>Type</th><th>Name / Source</th><th>Amount</th><th>Remarks</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {transactions.length === 0 && (
                <tr><td colSpan={6}><div className="empty-state">No transactions for this period.</div></td></tr>
              )}
              {transactions.map((t) => (
                <tr key={t.id}>
                  <td>{fmtDate(t.date)}</td>
                  <td>{t.type === "CREDIT" ? "Money In" : "Money Out"}</td>
                  <td>{t.name}</td>
                  <td>{fmtMoney(t.amount)}</td>
                  <td>{t.remarks || ""}</td>
                  <td>
                    <div className="row-actions">
                      <button className="btn btn-secondary" onClick={() => openEdit(t)}>Edit</button>
                      <button className="btn btn-danger" onClick={() => { setDeleteError(""); setToDelete(t); }}>Delete</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showForm && (
        <Modal
          title={`${editing ? "Edit" : "New"} ${formType === "CREDIT" ? "Money In" : "Money Out"}`}
          onClose={() => setShowForm(false)}
          width="420px"
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setShowForm(false)}>Cancel</button>
              <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
                {saving ? "Saving…" : "Save"}
              </button>
            </>
          }
        >
          <form onSubmit={handleSave}>
            <div className="field">
              <label className="field-label">Name / Source</label>
              <input type="text" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
            </div>
            <div className="field">
              <label className="field-label">Amount (₦)</label>
              <input type="number" min="0" step="0.01" value={form.amount}
                     onChange={(e) => setForm({ ...form, amount: e.target.value })} />
            </div>
            <div className="field">
              <label className="field-label">Date</label>
              <input type="date" value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} />
            </div>
            <div className="field">
              <label className="field-label">Remarks</label>
              <textarea rows={2} value={form.remarks} onChange={(e) => setForm({ ...form, remarks: e.target.value })} />
            </div>
            {formError && <p className="error-text">{formError}</p>}
          </form>
        </Modal>
      )}

      {toDelete && (
        <ConfirmDialog
          title="Delete Transaction"
          message={`Delete this transaction for "${toDelete.name}"?${deleteError ? "\n\n" + deleteError : ""}`}
          onConfirm={handleDelete}
          onCancel={() => setToDelete(null)}
        />
      )}
    </div>
  );
}
