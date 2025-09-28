import { useState } from "react";
import { useNavigate } from "react-router-dom";

export default function TestStarter() {
  const [age, setAge] = useState("");
  const [gender, setGender] = useState("");
  const [customQuestions, setCustomQuestions] = useState("");
  const navigate = useNavigate();

  const startTest = (totalQuestions) => {
    if (!age || !gender) {
      alert("Please enter age and gender");
      return;
    }

    const details = {
      age: parseInt(age),
      gender,
      totalQuestions,
    };

    localStorage.setItem("testDetails", JSON.stringify(details));
    localStorage.setItem("qaList", "[]"); // clear previous QA
    navigate("/qa");
  };

  return (
    <div className="min-h-screen flex flex-col items-center justify-center bg-gray-50 px-4">
      <div className="max-w-lg w-full bg-white rounded-2xl shadow-lg p-8">
        <h1 className="text-3xl font-bold text-center text-blue-700 mb-6">
          Mental Health Assessment
        </h1>

        <p className="text-gray-600 mb-6 text-center">
          Choose a mode to begin your personalized assessment. More questions = deeper insights.
        </p>

        <div className="space-y-4">
          <div>
            <label className="block font-medium text-gray-700">Age</label>
            <input
              type="number"
              className="w-full mt-1 border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
              placeholder="Enter your age"
              value={age}
              onChange={(e) => setAge(e.target.value)}
            />
          </div>

          <div>
            <label className="block font-medium text-gray-700">Gender</label>
            <select
              className="w-full mt-1 border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
              value={gender}
              onChange={(e) => setGender(e.target.value)}
            >
              <option value="">Select</option>
              <option value="Male">Male</option>
              <option value="Female">Female</option>
              <option value="Other">Other</option>
            </select>
          </div>

          <div>
            <label className="block font-medium text-gray-700">
              Custom Questions (Optional)
            </label>
            <input
              type="number"
              className="w-full mt-1 border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
              placeholder="Enter number of questions"
              value={customQuestions}
              onChange={(e) => setCustomQuestions(e.target.value)}
            />
          </div>
        </div>

        <div className="flex flex-col sm:flex-row justify-between gap-4 mt-6">
          <button
            onClick={() => startTest(5)}
            className="w-full bg-blue-600 hover:bg-blue-700 text-white py-2 rounded-lg shadow transition"
          >
            Quick Test (5 Qs)
          </button>
          <button
            onClick={() => startTest(15)}
            className="w-full bg-purple-600 hover:bg-purple-700 text-white py-2 rounded-lg shadow transition"
          >
            In-depth Test (15 Qs)
          </button>
          <button
            onClick={() => startTest(parseInt(customQuestions))}
            className="w-full bg-gray-700 hover:bg-gray-800 text-white py-2 rounded-lg shadow transition"
            disabled={!customQuestions}
          >
            Custom Test
          </button>
        </div>
      </div>
    </div>
  );
}
