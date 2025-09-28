import React, { useEffect, useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";

const Report = () => {
  const navigate = useNavigate();

  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);

  const token = localStorage.getItem("token");
  const qaList = JSON.parse(localStorage.getItem("qaList") || "[]");
  const { age, gender, totalQuestions } = JSON.parse(
    localStorage.getItem("testDetails") || "{}"
  );

  useEffect(() => {
    const fetchReport = async () => {
      try {
        const response = await axios.post(
          "http://localhost:8080/reports/generate-and-save",
          {
            age,
            gender,
            totalQuestions,
            qaList,
          },
          {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          }
        );

        // Fetch all reports and show latest one
        const reportsRes = await axios.get("http://localhost:8080/reports/all", {
          headers: { Authorization: `Bearer ${token}` },
        });

        const allReports = reportsRes.data;
        setReport(allReports[allReports.length - 1]); // latest
      } catch (error) {
        console.error("Error generating report:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchReport();
    localStorage.removeItem("qaList");
  }, []);

  if (loading) return <p className="text-center mt-10">Generating your report...</p>;
  if (!report) return <p className="text-center mt-10">No report found.</p>;

  return (
    <div className="max-w-3xl mx-auto mt-10 p-6 bg-white rounded-xl shadow-md">
      <h2 className="text-2xl font-bold mb-6 text-center">🧠 Psychological Assessment Report</h2>

      <div className="mb-4">
        <strong>User Details:</strong> Age: {report.userDetails.age}, Gender: {report.userDetails.gender}
      </div>

      <div className="mb-4">
        <strong>Depression Score:</strong> {report.depressionSeverity.score} ({report.depressionSeverity.severityLevel})
      </div>

      <div className="mb-4">
        <strong>Urgency Level:</strong>{" "}
        <span
          className={`px-2 py-1 rounded text-white ${
            report.urgencyLevel.color === "Red"
              ? "bg-red-500"
              : report.urgencyLevel.color === "Yellow"
              ? "bg-yellow-500 text-black"
              : "bg-green-500"
          }`}
        >
          {report.urgencyLevel.color}
        </span>
        <p className="mt-1 text-sm">{report.urgencyLevel.explanation}</p>
      </div>

      <div className="mb-4">
        <strong>Key Insights:</strong>
        <ul className="list-disc list-inside">
          {report.keyInsights.map((insight, i) => (
            <li key={i}>{insight}</li>
          ))}
        </ul>
      </div>

      <div className="mb-4">
        <strong>Category-wise Breakdown:</strong>
        <ul className="list-disc list-inside">
          <li>Emotional: {report.categoryBreakdown.emotionalSymptoms.score}/10 ({report.categoryBreakdown.emotionalSymptoms.severityLevel})</li>
          <li>Physical: {report.categoryBreakdown.physicalSymptoms.score}/10 ({report.categoryBreakdown.physicalSymptoms.severityLevel})</li>
          <li>Cognitive: {report.categoryBreakdown.cognitiveSymptoms.score}/10 ({report.categoryBreakdown.cognitiveSymptoms.severityLevel})</li>
        </ul>
      </div>

      <div className="mb-4">
        <strong>Recommendations:</strong>
        <ul className="list-disc list-inside">
          {report.recommendations.map((rec, i) => (
            <li key={i}>{rec}</li>
          ))}
        </ul>
      </div>

      <div className="mt-6 text-center">
        <button
          onClick={() => navigate("/dashboard")}
          className="bg-blue-600 text-white px-6 py-2 rounded hover:bg-blue-700"
        >
          Back to Dashboard
        </button>
      </div>
    </div>
  );
};

export default Report;
