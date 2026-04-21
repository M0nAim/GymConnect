import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="min-h-screen flex">
      <aside className="w-64 bg-gray-800 text-white">
        <div className="p-4">
          <h1 className="text-2xl font-bold">GymConnect</h1>
        </div>
        <nav className="mt-4">
          <Link to="/dashboard" className="block px-4 py-2 hover:bg-gray-700">Dashboard</Link>
          <Link to="/members" className="block px-4 py-2 hover:bg-gray-700">Members</Link>
          <Link to="/subscriptions" className="block px-4 py-2 hover:bg-gray-700">Subscriptions</Link>
          <Link to="/programs" className="block px-4 py-2 hover:bg-gray-700">Programs</Link>
          <Link to="/statistics" className="block px-4 py-2 hover:bg-gray-700">Statistics</Link>
        </nav>
        <div className="absolute bottom-0 w-64 p-4">
          <button onClick={handleLogout} className="w-full bg-red-500 py-2 rounded hover:bg-red-600">
            Logout
          </button>
        </div>
      </aside>
      <main className="flex-1 bg-gray-100">
        {children}
      </main>
    </div>
  );
}