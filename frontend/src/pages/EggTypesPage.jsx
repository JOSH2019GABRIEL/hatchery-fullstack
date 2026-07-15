import { useEffect, useState } from "react";
import Modal from "../components/Modal";
import ConfirmDialog from "../components/ConfirmDialog";
import { extractErrorMessage } from "../api/client";
import { fetchEggTypes, createEggType, updateEggType, deleteEggType } from "../api/eggTypesApi";

const EMPTY_FORM = { name: "", price: "0", active: true };

export default function EggTypesPage() {
  const [eggTypes, setEggTypes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [formError, setFormError] = useState("");
  const [saving, setSaving] = useState(false);

  const [toDelete, setToDelete] = useState(null);
  const [deleteError, setDeleteError] = useState("");

  function load() {
    setLoading(true);
    fetchEggTypes(false)
      .then(setEggTypes)
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }

  useEffect(load, []);

  function openCreate() {
    setEditing(null);
    setForm(EMPTY_FORM);
    setFormError("");
    setShowForm(true);
  }

  function openEdit(eggType) {
    setEditing(eggType);
    setForm({ name: eggType.name, price: String(eggType.price), active: eggType.active });
    setFormError("");
    setShowForm(true);
  }

  async function handleSave(e) {
    e.preventDefault();
    if (!form.name.trim()) {
      setFormError("Please enter an egg type name.");
      return;
    }
    const price = parseFloat(form.price);
    if (Number.isNaN(price) || price < 0) {
      setFormError("Please enter a valid, non-negative price.");
      return;
    }
    setSaving(true);
    setFormError("");
    try {
      const payload = { name: form.name.trim(), price, active: form.active };
      if (editing) {
        await updateEggType(editing.id, payload);
      } else {
        await createEggType(payload);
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
      await deleteEggType(toDelete.id);
      setToDelete(null);
      load();
    } catch (err) {
      setDeleteError(extractErrorMessage(err));
    }
  }

  if (loading) return <div className="page-loading">Loading egg types…</div>;
  if (error) return <div className="page-error">{error}</div>;

  return (
    <div className="card">
      <div className="toolbar">
        <h2 className="section-title" style={{ margin: 0 }}>Egg Types</h2>
        <div className="spacer" />
        <button className="btn btn-primary" onClick={openCreate}>+ Add Egg Type</button>
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Egg Type</th>
              <th>Unit Price (₦)</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {eggTypes.length === 0 && (
              <tr><td colSpan={4}><div className="empty-state">No egg types yet. Click "Add Egg Type" to create one.</div></td></tr>
            )}
            {eggTypes.map((et) => (
              <tr key={et.id}>
                <td>{et.name}</td>
                <td>₦{Number(et.price).toLocaleString(undefined, { minimumFractionDigits: 2 })}</td>
                <td>
                  <span className={`badge ${et.active ? "badge-active" : "badge-inactive"}`}>
                    {et.active ? "Active" : "Inactive"}
                  </span>
                </td>
                <td>
                  <div className="row-actions">
                    <button className="btn btn-secondary" onClick={() => openEdit(et)}>Edit</button>
                    <button className="btn btn-danger" onClick={() => { setDeleteError(""); setToDelete(et); }}>Delete</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showForm && (
        <Modal
          title={editing ? "Edit Egg Type" : "Add Egg Type"}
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
              <label className="field-label">Egg Type Name</label>
              <input type="text" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
            </div>
            <div className="field">
              <label className="field-label">Unit Price (₦)</label>
              <input type="number" step="0.01" min="0" value={form.price}
                     onChange={(e) => setForm({ ...form, price: e.target.value })} />
            </div>
            <label style={{ display: "flex", alignItems: "center", gap: 8, fontSize: 13 }}>
              <input type="checkbox" checked={form.active}
                     onChange={(e) => setForm({ ...form, active: e.target.checked })} />
              Active
            </label>
            {formError && <p className="error-text">{formError}</p>}
          </form>
        </Modal>
      )}

      {toDelete && (
        <ConfirmDialog
          title="Delete Egg Type"
          message={`Delete "${toDelete.name}"? This cannot be undone.${deleteError ? "\n\n" + deleteError : ""}`}
          onConfirm={handleDelete}
          onCancel={() => setToDelete(null)}
        />
      )}
    </div>
  );
}
