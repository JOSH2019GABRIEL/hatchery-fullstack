import apiClient from "./client";

export function fetchRecords({ from, to, all = false } = {}) {
  const params = all ? { all: true } : { from, to };
  return apiClient.get("/records", { params }).then((res) => res.data);
}

export function createRecord(payload) {
  return apiClient.post("/records", payload).then((res) => res.data);
}

export function updateRecord(id, payload) {
  return apiClient.put(`/records/${id}`, payload).then((res) => res.data);
}

export function deleteRecord(id) {
  return apiClient.delete(`/records/${id}`);
}
