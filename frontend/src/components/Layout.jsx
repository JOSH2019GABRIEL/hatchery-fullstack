import { Outlet, useLocation } from "react-router-dom";
import Sidebar from "./Sidebar";

const PAGE_META = {
  "/dashboard": { title: "Dashboard", subtitle: "Overview of hatchery performance" },
  "/records": { title: "Incubation Records", subtitle: "Capture and manage every batch set for incubation" },
  "/egg-types": { title: "Egg Types & Prices", subtitle: "Maintain the species/egg types the hatchery handles" },
  "/transactions": { title: "POS Transactions", subtitle: "Money credited to / debited from the hatchery POS" },
  "/reports": { title: "Reports", subtitle: "Generate a professional Excel (.xlsx) report for any date range" },
  "/users": { title: "User Management", subtitle: "Register staff and manage account access" },
};

export default function Layout() {
  const location = useLocation();
  const meta = PAGE_META[location.pathname] || { title: "", subtitle: "" };

  return (
    <div className="app-shell">
      <Sidebar />
      <div className="main-column">
        <div className="topbar">
          <h1 className="topbar-title">{meta.title}</h1>
          <p className="topbar-subtitle">{meta.subtitle}</p>
        </div>
        <div className="content-area">
          <Outlet />
        </div>
      </div>
    </div>
  );
}
