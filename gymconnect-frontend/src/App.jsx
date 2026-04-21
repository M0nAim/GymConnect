import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Members from './pages/Members';
import Subscriptions from './pages/Subscriptions';
import Programs from './pages/Programs';
import Statistics from './pages/Statistics';
import MemberDashboard from './pages/MemberDashboard';

function PrivateRoute({ children, roles }) {
  const { user, loading } = useAuth();
  
  if (loading) {
    return <div>Loading...</div>;
  }
  
  if (!user) {
    return <Navigate to="/login" />;
  }
  
  if (roles && !roles.includes(user.role)) {
    return <Navigate to="/" />;
  }
  
  return children;
}

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/" element={
            <PrivateRoute roles={['ADMIN']}>
              <Dashboard />
            </PrivateRoute>
          } />
          <Route path="/dashboard" element={
            <PrivateRoute roles={['ADMIN']}>
              <Dashboard />
            </PrivateRoute>
          } />
          <Route path="/members" element={
            <PrivateRoute roles={['ADMIN']}>
              <Members />
            </PrivateRoute>
          } />
          <Route path="/subscriptions" element={
            <PrivateRoute roles={['ADMIN']}>
              <Subscriptions />
            </PrivateRoute>
          } />
          <Route path="/programs" element={
            <PrivateRoute roles={['ADMIN']}>
              <Programs />
            </PrivateRoute>
          } />
          <Route path="/statistics" element={
            <PrivateRoute roles={['ADMIN']}>
              <Statistics />
            </PrivateRoute>
          } />
          <Route path="/member" element={
            <PrivateRoute roles={['MEMBER']}>
              <MemberDashboard />
            </PrivateRoute>
          } />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;