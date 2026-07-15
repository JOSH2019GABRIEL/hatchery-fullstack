import apiClient from "./client";

export function fetchUsers() {
  return apiClient.get("/users").then((res) => res.data);
}

export function registerUser(payload) {
  return apiClient.post("/users", payload).then((res) => res.data);
}

export function updateUserRoleAndStatus(id, payload) {
  return apiClient.patch(`/users/${id}`, payload).then((res) => res.data);
}

export function resetUserPassword(id, newPassword) {
  return apiClient.post(`/users/${id}/reset-password`, { newPassword });
}
