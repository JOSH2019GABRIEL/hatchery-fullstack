import apiClient from "./client";

export function fetchDashboardSummary(from, to) {
  return apiClient.get("/dashboard/summary", { params: { from, to } }).then((res) => res.data);
}

export async function downloadExcelReport(from, to) {
  const response = await apiClient.get("/reports/excel", {
    params: { from, to },
    responseType: "blob",
  });

  const disposition = response.headers["content-disposition"] || "";
  const match = disposition.match(/filename="?([^"]+)"?/);
  const filename = match ? match[1] : `Hatchery_Report_${from}_to_${to}.xlsx`;

  const url = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement("a");
  link.href = url;
  link.setAttribute("download", filename);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);

  return filename;
}
