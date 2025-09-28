import React, { useEffect, useState } from "react";
import axios from "axios";

export default function ReportsPage() {
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const token = localStorage.getItem("token");

  useEffect(() => {
    const fetchReports = async () => {
      try {
        const res = await axios.get("http://localhost:8080/reports/all", {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });
        setReports(res.data.reverse()); // Show latest first
      } catch (err) {
        console.error("Failed to fetch reports:", err);
      } finally {
        setLoading(false);
      }
    };

    fetchReports();
  }, []);

  const deleteReport = async (id) => {
    const confirm = window.confirm("Are you sure you want to delete this report?");
    if (!confirm) return;

    try {
      await axios.delete(`http://localhost:8080/reports/${id}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      // Remove deleted report from list
      setReports((prev) => prev.filter((r) => r.id !== id));
    } catch (err) {
      console.error("Failed to delete report:", err);
      alert("Error deleting report.");
    }
  };

  if (loading) return <p className="text-center mt-10">Loading your reports...</p>;
  if (reports.length === 0) return <p className="text-center mt-10">No reports found.</p>;

  return (
    <div className="max-w-4xl mx-auto mt-10 p-4">
      <h2 className="text-2xl font-bold mb-6 text-center">📚 Your Report History</h2>

      {reports.map((r, index) => {
        const report = r.report;

        return (
          <div
            key={r.id}
            className="mb-6 border rounded-xl shadow-md p-5 bg-white hover:bg-gray-50 transition"
          >
            <p className="text-sm text-gray-500 mb-2">
              Report #{reports.length - index} | <strong>Age:</strong> {report.userDetails.age} |{" "}
              <strong>Gender:</strong> {report.userDetails.gender}
            </p>

            <p className="mb-1">
              <strong>🧠 Depression Score:</strong> {report.depressionSeverity.score} (
              {report.depressionSeverity.severityLevel})
            </p>

            <p className="mb-1">
              <strong>🚦 Urgency:</strong>{" "}
              <span className={`text-${report.urgencyLevel.color.toLowerCase()}-600 font-semibold`}>
                {report.urgencyLevel.color}
              </span>{" "}
              - {report.urgencyLevel.explanation}
            </p>

            <p className="text-gray-500 mt-2 text-sm italic">
              {new Date(report.timestamp || Date.now()).toLocaleString()}
            </p>

            <button
              onClick={() => deleteReport(r.id)}
              className="mt-4 px-4 py-2 bg-red-500 text-white rounded hover:bg-red-600"
            >
              Delete Report
            </button>
          </div>
        );
      })}
    </div>
  );
}
