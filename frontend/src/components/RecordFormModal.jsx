import { useEffect, useState } from "react";
import Modal from "./Modal";
import { extractErrorMessage } from "../api/client";
import { fetchEggTypes } from "../api/eggTypesApi";
import { createRecord, updateRecord } from "../api/recordsApi";

function toFormState(record) {
  if (!record) {
    return {
      customerName: "", eggCode: "", dateOfIncubation: new Date().toISOString().slice(0, 10),
      numberOfEggs: "", engineNumber: "", eggTypeId: "", phoneNumber: "",
      fertile: "", infertile: "", lockdownDate: "", successfullyHatched: "",
      dateHatched: "", deposit: "", modeOfPayment: "Cash", balanceDate: "",
      balance: "", notes: "",
    };
  }
  return {
    customerName: record.customerName || "",
    eggCode: record.eggCode || "",
    dateOfIncubation: record.dateOfIncubation || "",
    numberOfEggs: String(record.numberOfEggs ?? ""),
    engineNumber: record.engineNumber || "",
    eggTypeId: record.eggTypeId ? String(record.eggTypeId) : "",
    phoneNumber: record.phoneNumber || "",
    fertile: record.fertile != null ? String(record.fertile) : "",
    infertile: record.infertile != null ? String(record.infertile) : "",
    lockdownDate: record.lockdownDate || "",
    successfullyHatched: record.successfullyHatched != null ? String(record.successfullyHatched) : "",
    dateHatched: record.dateHatched || "",
    deposit: record.deposit != null ? String(record.deposit) : "",
    modeOfPayment: record.modeOfPayment || "Cash",
    balanceDate: record.balanceDate || "",
    balance: record.balance != null ? String(record.balance) : "",
    notes: record.notes || "",
  };
}

function toNumberOrNull(value) {
  if (value === "" || value === null || value === undefined) return null;
  const n = Number(value);
  return Number.isNaN(n) ? null : n;
}

function toDateOrNull(value) {
  return value ? value : null;
}

export default function RecordFormModal({ record, onClose, onSaved }) {
  const isEdit = !!record;
  const [eggTypes, setEggTypes] = useState([]);
  const [form, setForm] = useState(toFormState(record));
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    fetchEggTypes(true).then(setEggTypes).catch(() => setEggTypes([]));
  }, []);

  function update(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  async function handleSave(e) {
    e.preventDefault();
    if (!form.customerName.trim()) return setError("Customer name is required.");
    if (!form.dateOfIncubation) return setError("Date of incubation is required.");
    if (!form.numberOfEggs || Number(form.numberOfEggs) <= 0) return setError("Number of eggs must be a positive whole number.");
    if (!form.eggTypeId) return setError("Please select an egg type.");

    const payload = {
      customerName: form.customerName.trim(),
      eggCode: form.eggCode.trim() || null,
      dateOfIncubation: form.dateOfIncubation,
      numberOfEggs: Number(form.numberOfEggs),
      engineNumber: form.engineNumber.trim() || null,
      eggTypeId: Number(form.eggTypeId),
      phoneNumber: form.phoneNumber.trim() || null,
      fertile: toNumberOrNull(form.fertile),
      infertile: toNumberOrNull(form.infertile),
      lockdownDate: toDateOrNull(form.lockdownDate),
      successfullyHatched: toNumberOrNull(form.successfullyHatched),
      dateHatched: toDateOrNull(form.dateHatched),
      deposit: toNumberOrNull(form.deposit),
      modeOfPayment: form.modeOfPayment.trim() || null,
      balanceDate: toDateOrNull(form.balanceDate),
      balance: toNumberOrNull(form.balance),
      notes: form.notes.trim() || null,
    };

    setSaving(true);
    setError("");
    try {
      if (isEdit) {
        await updateRecord(record.id, payload);
      } else {
        await createRecord(payload);
      }
      onSaved();
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal
      title={isEdit ? "Edit Incubation Record" : "New Incubation Record"}
      onClose={onClose}
      width="700px"
      footer={
        <>
          <button className="btn btn-secondary" onClick={onClose}>Cancel</button>
          <button className="btn btn-primary" onClick={handleSave} disabled={saving}>
            {saving ? "Saving…" : "Save"}
          </button>
        </>
      }
    >
      <form onSubmit={handleSave}>
        <div className="form-grid">
          <div className="field">
            <label className="field-label">Customer Name *</label>
            <input type="text" value={form.customerName} onChange={(e) => update("customerName", e.target.value)} />
          </div>
          <div className="field">
            <label className="field-label">Egg Code</label>
            <input type="text" value={form.eggCode} onChange={(e) => update("eggCode", e.target.value)} />
          </div>

          <div className="field">
            <label className="field-label">Date of Incubation *</label>
            <input type="date" value={form.dateOfIncubation} onChange={(e) => update("dateOfIncubation", e.target.value)} />
          </div>
          <div className="field">
            <label className="field-label">Number of Eggs *</label>
            <input type="number" min="1" value={form.numberOfEggs} onChange={(e) => update("numberOfEggs", e.target.value)} />
          </div>

          <div className="field">
            <label className="field-label">Engine / Incubator Number</label>
            <input type="text" value={form.engineNumber} onChange={(e) => update("engineNumber", e.target.value)} />
          </div>
          <div className="field">
            <label className="field-label">Egg Type *</label>
            <select value={form.eggTypeId} onChange={(e) => update("eggTypeId", e.target.value)}>
              <option value="">Select…</option>
              {eggTypes.map((et) => (
                <option key={et.id} value={et.id}>{et.name}</option>
              ))}
            </select>
          </div>

          <div className="field">
            <label className="field-label">Phone Number</label>
            <input type="tel" value={form.phoneNumber} onChange={(e) => update("phoneNumber", e.target.value)} />
          </div>
          <div className="field">
            <label className="field-label">Lockdown Date</label>
            <input type="date" value={form.lockdownDate} onChange={(e) => update("lockdownDate", e.target.value)} />
          </div>

          <div className="field">
            <label className="field-label">Fertile</label>
            <input type="number" min="0" value={form.fertile} onChange={(e) => update("fertile", e.target.value)} />
          </div>
          <div className="field">
            <label className="field-label">Infertile</label>
            <input type="number" min="0" value={form.infertile} onChange={(e) => update("infertile", e.target.value)} />
          </div>

          <div className="field">
            <label className="field-label">Successfully Hatched</label>
            <input type="number" min="0" value={form.successfullyHatched} onChange={(e) => update("successfullyHatched", e.target.value)} />
          </div>
          <div className="field">
            <label className="field-label">Date Hatched</label>
            <input type="date" value={form.dateHatched} onChange={(e) => update("dateHatched", e.target.value)} />
          </div>

          <div className="field">
            <label className="field-label">Deposit (₦)</label>
            <input type="number" min="0" step="0.01" value={form.deposit} onChange={(e) => update("deposit", e.target.value)} />
          </div>
          <div className="field">
            <label className="field-label">Mode of Payment</label>
            <select value={form.modeOfPayment} onChange={(e) => update("modeOfPayment", e.target.value)}>
              <option>Cash</option>
              <option>POS</option>
              <option>Bank Transfer</option>
              <option>Other</option>
            </select>
          </div>

          <div className="field">
            <label className="field-label">Balance Date</label>
            <input type="date" value={form.balanceDate} onChange={(e) => update("balanceDate", e.target.value)} />
          </div>
          <div className="field">
            <label className="field-label">Balance (₦)</label>
            <input type="number" min="0" step="0.01" value={form.balance} onChange={(e) => update("balance", e.target.value)} />
          </div>

          <div className="field full">
            <label className="field-label">Notes</label>
            <textarea rows={2} value={form.notes} onChange={(e) => update("notes", e.target.value)} />
          </div>
        </div>

        {error && <p className="error-text">{error}</p>}
      </form>
    </Modal>
  );
}
