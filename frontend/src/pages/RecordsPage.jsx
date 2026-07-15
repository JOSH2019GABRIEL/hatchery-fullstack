import { useEffect, useState } from "react";
import RecordFormModal from "../components/RecordFormModal";
import ConfirmDialog from "../components/ConfirmDialog";
import { extractErrorMessage } from "../api/client";
import { fetchRecords, deleteRecord } from "../api/recordsApi";

function firstOfMonth(date) {
  return new Date(date.getFullYear(), date.getMonth(), 1).toISOString().slice(0, 10);
}
function today() {
  return new Date().toISOString().slice(0, 10);
}
function fmtDate(d) {
  if (!d) return "-";
  return new Date(d + "T00:00:00").toLocaleDateString(undefined, { day: "2-digit", month: "short", year: "numeric" });
}
function fmtMoney(v) {
  return v == null ? "-" : "₦" + Number(v).toLocaleString(undefined, { minimumFractionDigits: 2 });
}

export default function RecordsPage() {
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [from, setFrom] = useState(firstOfMonth(new Date()));
  const [to, setTo] = useState(today());

  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState(null);
  const [toDelete, setToDelete] = useState(null);
  const [deleteError, setDeleteError] = useState("");

  function load(range) {
    setLoading(true);
    setError("");
    const query = range || { from, to };
    fetchRecords(query)
      .then(setRecords)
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

  async function handleDelete() {
    setDeleteError("");
    try {
      await deleteRecord(toDelete.id);
      setToDelete(null);
      load();
    } catch (err) {
      setDeleteError(extractErrorMessage(err));
    }
  }

  return (
    <div className="card">
      <div className="toolbar">
        <h2 className="section-title" style={{ margin: 0 }}>Incubation Records</h2>
        <div className="spacer" />
        <button className="btn btn-primary" onClick={() => { setEditing(null); setShowForm(true); }}>
          + New Record
        </button>
      </div>

      <div className="filter-bar">
        <span className="field-label" style={{ margin: 0 }}>From:</span>
        <input type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
        <span className="field-label" style={{ margin: 0 }}>To:</span>
        <input type="date" value={to} onChange={(e) => setTo(e.target.value)} />
        <button className="btn btn-secondary" onClick={handleFilter}>Filter</button>
        <button className="btn btn-secondary" onClick={handleShowAll}>Show All</button>
        <div className="spacer" />
        <span className="hint-text">{records.length} record(s) found</span>
      </div>

      {error && <p className="error-text">{error}</p>}

      {loading ? (
        <div className="page-loading">Loading records…</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>SN</th><th>Name</th><th>Date Incubated</th><th>Eggs</th><th>Egg Type</th>
                <th>Phone</th><th>Hatched</th><th>Hatch Rate</th><th>Deposit</th><th>Balance</th><th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {records.length === 0 && (
                <tr><td colSpan={11}><div className="empty-state">No incubation records for this period.</div></td></tr>
              )}
              {records.map((r) => (
                <tr key={r.id}>
                  <td>{r.sn}</td>
                  <td>{r.customerName}</td>
                  <td>{fmtDate(r.dateOfIncubation)}</td>
                  <td>{r.numberOfEggs}</td>
                  <td>{r.eggTypeName || "-"}</td>
                  <td>{r.phoneNumber || "-"}</td>
                  <td>{r.successfullyHatched ?? "-"}</td>
                  <td>{r.hatchRatePercent != null ? `${r.hatchRatePercent.toFixed(1)}%` : "-"}</td>
                  <td>{fmtMoney(r.deposit)}</td>
                  <td>{fmtMoney(r.balance)}</td>
                  <td>
                    <div className="row-actions">
                      <button className="btn btn-secondary" onClick={() => { setEditing(r); setShowForm(true); }}>Edit</button>
                      <button className="btn btn-danger" onClick={() => { setDeleteError(""); setToDelete(r); }}>Delete</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {showForm && (
        <RecordFormModal
          record={editing}
          onClose={() => setShowForm(false)}
          onSaved={() => { setShowForm(false); load(); }}
        />
      )}

      {toDelete && (
        <ConfirmDialog
          title="Delete Record"
          message={`Delete the record for "${toDelete.customerName}"?${deleteError ? "\n\n" + deleteError : ""}`}
          onConfirm={handleDelete}
          onCancel={() => setToDelete(null)}
        />
      )}
    </div>
  );
}
