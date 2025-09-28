import { Link } from 'react-router-dom';

export default function Dashboard() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100">
      <div className="bg-white p-6 rounded shadow text-center space-y-4">
        <h1 className="text-2xl font-bold">Dashboard</h1>
        <p>You are logged in!</p>
        <Link to="/start" className="inline-block bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">
          Start New Test
        </Link>
      </div>
    </div>
  );
}
