import { Link, Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { useAuth } from './auth.jsx';
import Login from './pages/Login.jsx';
import Events from './pages/Events.jsx';
import EventDetail from './pages/EventDetail.jsx';
import Checkout from './pages/Checkout.jsx';
import MyBookings from './pages/MyBookings.jsx';
import Admin from './pages/Admin.jsx';

function Protected({ children, admin }) {
  const { session, isAdmin } = useAuth();
  const location = useLocation();
  if (!session) return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  if (admin && !isAdmin) return <Navigate to="/" replace />;
  return children;
}

export default function App() {
  const { session, logout, isAdmin } = useAuth();
  return (
    <>
      <nav className="nav">
        <Link to="/" className="brand">🎟 Ticketing</Link>
        <div className="links">
          {session && <Link to="/my-bookings">My bookings</Link>}
          {isAdmin && <Link to="/admin">Admin</Link>}
          {session ? (
            <button className="link" onClick={logout}>Log out ({session.email})</button>
          ) : (
            <Link to="/login">Log in</Link>
          )}
        </div>
      </nav>
      <main className="container">
        <Routes>
          <Route path="/" element={<Events />} />
          <Route path="/events/:id" element={<EventDetail />} />
          <Route path="/login" element={<Login />} />
          <Route path="/bookings/:id" element={<Protected><Checkout /></Protected>} />
          <Route path="/my-bookings" element={<Protected><MyBookings /></Protected>} />
          <Route path="/admin" element={<Protected admin><Admin /></Protected>} />
          <Route path="*" element={<p>Page not found.</p>} />
        </Routes>
      </main>
    </>
  );
}
