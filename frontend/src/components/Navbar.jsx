import { Link, useNavigate } from "react-router-dom";

export default function Navbar() {
  const navigate = useNavigate();
  const isLoggedIn = !!localStorage.getItem("token");

  const handleLogout = () => {
    localStorage.clear();
    navigate("/signin");
  };

  return (
    <nav className="bg-blue-600 text-white px-6 py-3 flex justify-between items-center shadow-md">
      <h1 className="font-bold text-lg">
        <Link to="/dashboard"> Mental Health Assessment</Link>
      </h1>
      {isLoggedIn && (
        <div className="space-x-4">
          <Link to="/reports" className="hover:underline">
            My Reports
          </Link>
          <button onClick={handleLogout} className="hover:underline">
            Logout
          </button>
        </div>
      )}
    </nav>
  );
}
