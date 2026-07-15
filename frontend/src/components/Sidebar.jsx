import { NavLink } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const NAV_ITEMS = [
  { to: "/dashboard", label: "📊  Dashboard" },
  { to: "/records", label: "🥚  Incubation Records" },
  { to: "/egg-types", label: "🐣  Egg Types & Prices" },
  { to: "/transactions", label: "💰  POS Transactions" },
  { to: "/reports", label: "📈  Reports (Excel)" },
];

export default function Sidebar() {
  const { user, isAdmin, logout } = useAuth();

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <p className="sidebar-brand-title">YUSBARIX</p>
        <p className="sidebar-brand-subtitle">HATCHERING EGGS MANAGER</p>
      </div>

      <nav className="nav">
        {NAV_ITEMS.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            className={({ isActive }) => `nav-button${isActive ? " active" : ""}`}
          >
            {item.label}
          </NavLink>
        ))}
        {isAdmin && (
          <NavLink to="/users" className={({ isActive }) => `nav-button${isActive ? " active" : ""}`}>
            👥  User Management
          </NavLink>
        )}
      </nav>

      <div className="sidebar-footer">
        <p className="sidebar-user-name">{user?.fullName}</p>
        <p className="sidebar-user-role">{user?.role === "ADMIN" ? "Admin" : "Staff"} account</p>
        <button className="logout-link" onClick={logout}>Log out</button>
      </div>
    </aside>
  );
}
