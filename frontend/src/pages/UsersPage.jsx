import { useEffect, useState } from "react";
import Modal from "../components/Modal";
import { extractErrorMessage } from "../api/client";
import { fetchUsers, registerUser, updateUserRoleAndStatus, resetUserPassword } from "../api/usersApi";
import { useAuth } from "../context/AuthContext";

const EMPTY_REGISTER_FORM = { username: "", fullName: "", password: "", role: "STAFF" };

function fmtDate(d) {
  return new Date(d).toLocaleDateString(undefined, { day: "2-digit", month: "short", year: "numeric" });
}

export default function UsersPage() {
  const { user: currentUser } = useAuth();
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [showRegister, setShowRegister] = useState(false);
  const [registerForm, setRegisterForm] = useState(EMPTY_REGISTER_FORM);
  const [registerError, setRegisterError] = useState("");
  const [registering, setRegistering] = useState(false);

  const [managing, setManaging] = useState(null);
  const [manageRole, setManageRole] = useState("STAFF");
  const [manageActive, setManageActive] = useState(true);
  const [manageNewPassword, setManageNewPassword] = useState("");
  const [manageError, setManageError] = useState("");
  const [manageSaving, setManageSaving] = useState(false);

  function load() {
    setLoading(true);
    fetchUsers()
      .then(setUsers)
      .catch((err) => setError(extractErrorMessage(err)))
      .finally(() => setLoading(false));
  }

  useEffect(load, []);

  function openRegister() {
    setRegisterForm(EMPTY_REGISTER_FORM);
    setRegisterError("");
    setShowRegister(true);
  }

  async function handleRegister(e) {
    e.preventDefault();
    if (!registerForm.username.trim()) return setRegisterError("Username is required.");
    if (!registerForm.fullName.trim()) return setRegisterError("Full name is required.");
    if (registerForm.password.length < 6) return setRegisterError("Password must be at least 6 characters.");

    setRegistering(true);
    setRegisterError("");
    try {
      await registerUser(registerForm);
      setShowRegister(false);
      load();
    } catch (err) {
      setRegisterError(extractErrorMessage(err));
    } finally {
      setRegistering(false);
    }
  }

  function openManage(u) {
    setManaging(u);
    setManageRole(u.role);
    setManageActive(u.active);
    setManageNewPassword("");
    setManageError("");
  }

  async function handleManageSave() {
    setManageSaving(true);
    setManageError("");
    try {
      await updateUserRoleAndStatus(managing.id, { role: manageRole, active: manageActive });
      if (manageNewPassword.trim()) {
        if (manageNewPassword.length < 6) {
          setManageError("Password must be at least 6 characters.");
          setManageSaving(false);
          return;
        }
        await resetUserPassword(managing.id, manageNewPassword);
      }
      setManaging(null);
      load();
    } catch (err) {
      setManageError(extractErrorMessage(err));
    } finally {
      setManageSaving(false);
    }
  }

  if (loading) return <div className="page-loading">Loading users…</div>;

  return (
    <div className="card">
      <div className="toolbar">
        <h2 className="section-title" style={{ margin: 0 }}>Registered Users</h2>
        <div className="spacer" />
        <button className="btn btn-primary" onClick={openRegister}>+ Register User</button>
      </div>

      {error && <p className="error-text">{error}</p>}

      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>Username</th><th>Full Name</th><th>Registered</th><th>Role</th><th>Status</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {users.length === 0 && (
              <tr><td colSpan={6}><div className="empty-state">No users registered yet.</div></td></tr>
            )}
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.username}</td>
                <td>{u.fullName}</td>
                <td>{fmtDate(u.createdAt)}</td>
                <td><span className={`badge ${u.role === "ADMIN" ? "badge-admin" : "badge-staff"}`}>{u.role === "ADMIN" ? "Admin" : "Staff"}</span></td>
                <td><span className={`badge ${u.active ? "badge-active" : "badge-inactive"}`}>{u.active ? "Active" : "Inactive"}</span></td>
                <td>
                  <button className="btn btn-secondary" onClick={() => openManage(u)}>Manage</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showRegister && (
        <Modal
          title="Register New User"
          onClose={() => setShowRegister(false)}
          width="380px"
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setShowRegister(false)}>Cancel</button>
              <button className="btn btn-primary" onClick={handleRegister} disabled={registering}>
                {registering ? "Registering…" : "Register"}
              </button>
            </>
          }
        >
          <form onSubmit={handleRegister}>
            <div className="field">
              <label className="field-label">Username</label>
              <input type="text" value={registerForm.username}
                     onChange={(e) => setRegisterForm({ ...registerForm, username: e.target.value })} />
            </div>
            <div className="field">
              <label className="field-label">Full Name</label>
              <input type="text" value={registerForm.fullName}
                     onChange={(e) => setRegisterForm({ ...registerForm, fullName: e.target.value })} />
            </div>
            <div className="field">
              <label className="field-label">Password (min 6 characters)</label>
              <input type="password" value={registerForm.password}
                     onChange={(e) => setRegisterForm({ ...registerForm, password: e.target.value })} />
            </div>
            <div className="field">
              <label className="field-label">Role</label>
              <select value={registerForm.role} onChange={(e) => setRegisterForm({ ...registerForm, role: e.target.value })}>
                <option value="STAFF">Staff</option>
                <option value="ADMIN">Admin</option>
              </select>
            </div>
            {registerError && <p className="error-text">{registerError}</p>}
          </form>
        </Modal>
      )}

      {managing && (
        <Modal
          title={`Manage: ${managing.fullName}`}
          onClose={() => setManaging(null)}
          width="380px"
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setManaging(null)}>Cancel</button>
              <button className="btn btn-primary" onClick={handleManageSave} disabled={manageSaving}>
                {manageSaving ? "Saving…" : "Save"}
              </button>
            </>
          }
        >
          <div className="field">
            <label className="field-label">Role</label>
            <select value={manageRole} onChange={(e) => setManageRole(e.target.value)}>
              <option value="STAFF">Staff</option>
              <option value="ADMIN">Admin</option>
            </select>
          </div>
          <label style={{ display: "flex", alignItems: "center", gap: 8, fontSize: 13, marginBottom: 12 }}>
            <input type="checkbox" checked={manageActive} onChange={(e) => setManageActive(e.target.checked)} />
            Active
          </label>
          <div className="field">
            <label className="field-label">Reset Password</label>
            <input type="password" placeholder="Leave blank to keep current password"
                   value={manageNewPassword} onChange={(e) => setManageNewPassword(e.target.value)} />
          </div>
          {managing.id === currentUser?.id && (
            <p className="hint-text">This is your own account. Be careful not to lock yourself out.</p>
          )}
          {manageError && <p className="error-text">{manageError}</p>}
        </Modal>
      )}
    </div>
  );
}
