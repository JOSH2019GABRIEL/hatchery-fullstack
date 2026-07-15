export default function StatCard({ label, value, accent = false }) {
  return (
    <div className="stat-card">
      <div className={`stat-card-value${accent ? " accent" : ""}`}>{value}</div>
      <div className="stat-card-label">{label}</div>
    </div>
  );
}
