import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export function ProtectedRoutes() {
  const { user } = useAuth();
  const token = localStorage.getItem('taskflow.token');
  return user && token ? <Outlet /> : <Navigate to="/login" replace />;
}

export function PublicRoutes() {
  const { user } = useAuth();
  const token = localStorage.getItem('taskflow.token');
  return user && token ? <Navigate to="/projects" replace /> : <Outlet />;
}
