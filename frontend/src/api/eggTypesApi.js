import apiClient from "./client";

export function fetchEggTypes(activeOnly = false) {
  return apiClient.get("/egg-types", { params: { activeOnly } }).then((res) => res.data);
}

export function createEggType(payload) {
  return apiClient.post("/egg-types", payload).then((res) => res.data);
}

export function updateEggType(id, payload) {
  return apiClient.put(`/egg-types/${id}`, payload).then((res) => res.data);
}

export function deleteEggType(id) {
  return apiClient.delete(`/egg-types/${id}`);
}
