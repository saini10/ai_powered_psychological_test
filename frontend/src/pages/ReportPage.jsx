
import { useEffect, useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';

export default function ReportPage() {
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();
  const token = localStorage.getItem('token');

  useEffect(() => {
    
    if (!token || !token.includes('.') || token.split('.').length !== 3) {
      alert("You must be logged in to view reports.");
      navigate("/signin");
      return;
    }

    const selected = localStorage.getItem("selectedReport");

    if (selected) {
      try {
        setReport(JSON.parse(selected));
      } catch (err) {
        console.error("Invalid selected report:", err);
        navigate("/dashboard");
      } finally {
        setLoading(false);
      }
    } else {
      const fetchReport = async () => {
        try {
          const { age, gender, totalQuestions } = JSON.parse(localStorage.getItem('testDetails') || '{}');
          const qaList = JSON.parse(localStorage.getItem('qaList') || '[]');
          const payload = { age, gender, totalQuestions, qaList };

          const res = await axios.post('http://localhost:8080/hello/structured-report', payload, {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          });

          setReport(res.data);

          await axios.post('http://localhost:8080/reports/generate-and-save', payload, {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          });
        } catch (err) {
          console.error("Failed to fetch or generate report:", err);
          alert("Error generating report");
          navigate("/dashboard");
        } finally {
          setLoading(false);
        }
      };

      fetchReport();
    }

    return () => {
      localStorage.removeItem("selectedReport");
    };
  }, []);

  if (loading) return <p className="text-center mt-10">Loading report...</p>;
  if (!report) return <p className="text-center text-red-600 mt-10">No report available.</p>;

  return (
    <div className="max-w-3xl mx-auto p-6 mt-10 bg-white shadow-md rounded">
      <h1 className="text-2xl font-bold mb-4">🧠 Psychological Assessment Report</h1>

      <div className="mb-4">
        <p><strong>Age:</strong> {report.userDetails.age}</p>
        <p><strong>Gender:</strong> {report.userDetails.gender}</p>
      </div>

      <hr className="my-4" />

      <div className="mb-4">
        <p><strong>Depression Score:</strong> {report.depressionSeverity.score}</p>
        <p><strong>Severity Level:</strong> {report.depressionSeverity.severityLevel}</p>
      </div>

      <hr className="my-4" />

      <div className="mb-4">
        <h2 className="font-semibold">Key Insights</h2>
        <ul className="list-disc pl-5">
          {report.keyInsights.map((insight, idx) => (
            <li key={idx}>{insight}</li>
          ))}
        </ul>
      </div>

      <div className="mb-4">
        <h2 className="font-semibold">Category Breakdown</h2>
        <ul className="list-disc pl-5">
          <li>Emotional: {report.categoryBreakdown.emotionalSymptoms.score} ({report.categoryBreakdown.emotionalSymptoms.severityLevel})</li>
          <li>Physical: {report.categoryBreakdown.physicalSymptoms.score} ({report.categoryBreakdown.physicalSymptoms.severityLevel})</li>
          <li>Cognitive: {report.categoryBreakdown.cognitiveSymptoms.score} ({report.categoryBreakdown.cognitiveSymptoms.severityLevel})</li>
        </ul>
      </div>

      <div className="mb-4">
        <h2 className="font-semibold">Recommendations</h2>
        <ul className="list-disc pl-5">
          {report.recommendations.map((rec, idx) => (
            <li key={idx}>{rec}</li>
          ))}
        </ul>
      </div>

      <div>
        <h2 className="font-semibold">Urgency</h2>
        <p className={`font-bold text-${report.urgencyLevel.color.toLowerCase()}-600`}>
          {report.urgencyLevel.color}
        </p>
        <p>{report.urgencyLevel.explanation}</p>
      </div>
    </div>
  );
}
