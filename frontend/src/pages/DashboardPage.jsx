import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import StatCard from "../components/StatCard";
import { fetchDashboardSummary } from "../api/reportsApi";
import { extractErrorMessage } from "../api/client";

function firstOfMonth(date) {
  return new Date(date.getFullYear(), date.getMonth(), 1);
}

function toIsoDate(date) {
  return date.toISOString().slice(0, 10);
}

function formatNaira(value) {
  return "\u20A6" + Number(value || 0).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

export default function DashboardPage() {
  const navigate = useNavigate();
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  const today = new Date();
  const monthStart = firstOfMonth(today);
  const monthLabel = today.toLocaleString(undefined, { month: "long", year: "numeric" });

  useEffect(() => {
    setLoading(true);
    fetchDashboardSummary(toIsoDate(monthStart), toIsoDate(today))
      .then(setSummary)
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  if (loading) return <div className="page-loading">Loading dashboard…</div>;
  if (error) return <div className="page-error">{error}</div>;

  return (
    <div>
      <h2 className="section-title">This Month ({monthLabel})</h2>
      <div className="stat-grid" style={{ marginBottom: 24 }}>
        <StatCard label="Records Logged" value={summary.totalRecords} />
        <StatCard label="Eggs Set" value={summary.totalEggs} />
        <StatCard label="Successfully Hatched" value={summary.totalHatched} />
        <StatCard label="Hatch Rate" value={`${summary.hatchRatePercent.toFixed(1)}%`} accent />
        <StatCard label="Deposits Collected" value={formatNaira(summary.totalDeposits)} />
        <StatCard label="Net Cash (POS)" value={formatNaira(summary.netCash)} accent />
      </div>

      <div className="card">
        <h2 className="section-title">Quick Actions</h2>
        <div style={{ display: "flex", gap: 12, flexWrap: "wrap" }}>
          <button className="btn btn-primary" onClick={() => navigate("/records")}>
            + New Incubation Record
          </button>
          <button className="btn btn-primary" onClick={() => navigate("/transactions")}>
            + Log POS Transaction
          </button>
          <button className="btn btn-accent" onClick={() => navigate("/reports")}>
            Generate Report
          </button>
        </div>
      </div>
    </div>
  );
}
