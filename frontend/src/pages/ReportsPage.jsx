import { useState } from "react";
import { downloadExcelReport } from "../api/reportsApi";
import { fetchRecords } from "../api/recordsApi";
import { fetchTransactions } from "../api/transactionsApi";
import { extractErrorMessage } from "../api/client";

function toIso(date) {
  return date.toISOString().slice(0, 10);
}

export default function ReportsPage() {
  const today = new Date();
  const [from, setFrom] = useState(toIso(new Date(today.getFullYear(), today.getMonth(), 1)));
  const [to, setTo] = useState(toIso(today));
  const [preview, setPreview] = useState("");
  const [error, setError] = useState("");
  const [generating, setGenerating] = useState(false);

  function setRange(fromDate, toDate) {
    setFrom(toIso(fromDate));
    setTo(toIso(toDate));
    setPreview("");
  }

  async function handlePreview() {
    setError("");
    if (!from || !to || from > to) return setError("Please choose a valid date range.");
    try {
      const [records, txns] = await Promise.all([
        fetchRecords({ from, to }),
        fetchTransactions({ from, to }),
      ]);
      setPreview(`${records.length} incubation record(s) and ${txns.length} transaction(s) found between ${from} and ${to}.`);
    } catch (err) {
      setError(extractErrorMessage(err));
    }
  }

  async function handleGenerate() {
    setError("");
    if (!from || !to) return setError("Please choose both a start and end date.");
    if (from > to) return setError("The start date must be before the end date.");
    setGenerating(true);
    try {
      await downloadExcelReport(from, to);
    } catch (err) {
      setError(extractErrorMessage(err, "Could not generate the report."));
    } finally {
      setGenerating(false);
    }
  }

  return (
    <div className="card" style={{ maxWidth: 640 }}>
      <h2 className="section-title">Generate Excel Report</h2>
      <p className="hint-text" style={{ marginBottom: 16 }}>
        Choose a date range to export a professional multi-sheet Excel (.xlsx) workbook containing
        a summary, the full list of incubation records, an egg-type breakdown, and the POS
        transaction ledger for that period.
      </p>

      <div className="form-grid" style={{ marginBottom: 0 }}>
        <div className="field">
          <label className="field-label">From Date</label>
          <input type="date" value={from} onChange={(e) => { setFrom(e.target.value); setPreview(""); }} />
        </div>
        <div className="field">
          <label className="field-label">To Date</label>
          <input type="date" value={to} onChange={(e) => { setTo(e.target.value); setPreview(""); }} />
        </div>
      </div>

      <div className="quick-ranges">
        <button className="btn btn-secondary" onClick={() => setRange(new Date(today.getFullYear(), today.getMonth(), 1), today)}>
          This Month
        </button>
        <button className="btn btn-secondary" onClick={() => {
          const firstOfThisMonth = new Date(today.getFullYear(), today.getMonth(), 1);
          const lastMonthEnd = new Date(firstOfThisMonth - 1);
          setRange(new Date(lastMonthEnd.getFullYear(), lastMonthEnd.getMonth(), 1), lastMonthEnd);
        }}>
          Last Month
        </button>
        <button className="btn btn-secondary" onClick={() => {
          const sevenDaysAgo = new Date(today);
          sevenDaysAgo.setDate(today.getDate() - 6);
          setRange(sevenDaysAgo, today);
        }}>
          Last 7 Days
        </button>
        <button className="btn btn-secondary" onClick={() => setRange(new Date(today.getFullYear(), 0, 1), today)}>
          Year to Date
        </button>
      </div>

      {preview && <p className="hint-text">{preview}</p>}
      {error && <p className="error-text">{error}</p>}

      <div style={{ display: "flex", gap: 10, marginTop: 16 }}>
        <button className="btn btn-secondary" onClick={handlePreview}>Preview Counts</button>
        <button className="btn btn-accent" onClick={handleGenerate} disabled={generating}>
          {generating ? "Generating…" : "Generate & Save Report"}
        </button>
      </div>
    </div>
  );
}
