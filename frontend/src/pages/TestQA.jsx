
import React, { useEffect, useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";

const TestQA = () => {
  const navigate = useNavigate();

  const [currentQuestion, setCurrentQuestion] = useState(null);
  const [selectedAnswer, setSelectedAnswer] = useState(null);
  const [qaList, setQaList] = useState(
    JSON.parse(localStorage.getItem("qaList")) || []
  );
  const [loading, setLoading] = useState(false);

  const token = localStorage.getItem("token");
  const { age, gender, totalQuestions } = JSON.parse(
    localStorage.getItem("testDetails") || "{}"
  );

  const fetchQuestion = async (qaListToSend = qaList) => {
    setLoading(true);
    try {
      const response = await axios.post(
        "http://localhost:8080/hello/question",
        {
          age,
          gender,
          totalQuestions,
          qaList: qaListToSend,
        },
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );
      setCurrentQuestion(response.data);
    } catch (error) {
      console.error("Failed to fetch question:", error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    // Block access if user is not authenticated
    if (!token || !token.includes('.') || token.split('.').length !== 3) {
      alert("You must be logged in to access this page.");
      navigate("/signin");
      return;
    }

    if (!age || !gender || !totalQuestions) {
      navigate("/start");
      return;
    }

    fetchQuestion();
  }, []);

  const handleNext = () => {
    if (!selectedAnswer) return;

    const newQA = {
      q: currentQuestion.question,
      a: selectedAnswer,
    };

    const updatedList = [...qaList, newQA];
    setQaList(updatedList);
    localStorage.setItem("qaList", JSON.stringify(updatedList));
    setSelectedAnswer(null);

    if (updatedList.length >= totalQuestions) {
      navigate("/report");
    } else {
      fetchQuestion(updatedList); // pass the updated list
    }
  };

  if (loading || !currentQuestion) {
    return <p className="text-center mt-10">Loading...</p>;
  }

  return (
    <div className="max-w-xl mx-auto mt-10 p-6 border rounded-xl shadow-md bg-white">
      <h2 className="text-xl font-semibold mb-4">Mental Health Assessment</h2>

      <p className="mb-6">{currentQuestion.question}</p>

      <div className="space-y-2 mb-6">
        {currentQuestion.options.map((option, index) => (
          <label
            key={index}
            className={`block border p-3 rounded-lg cursor-pointer ${
              selectedAnswer === option
                ? "bg-blue-100 border-blue-500"
                : "hover:bg-gray-50"
            }`}
          >
            <input
              type="radio"
              value={option}
              checked={selectedAnswer === option}
              onChange={() => setSelectedAnswer(option)}
              className="mr-2"
            />
            {option}
          </label>
        ))}
      </div>

      <button
        onClick={handleNext}
        disabled={!selectedAnswer}
        className="w-full bg-blue-600 text-white py-2 px-4 rounded hover:bg-blue-700 disabled:opacity-50"
      >
        {qaList.length + 1 === totalQuestions ? "Finish" : "Next"}
      </button>
    </div>
  );
};

export default TestQA;
