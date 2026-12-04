import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export function Header() {
  const { user, signOut } = useAuth();
  const navigate = useNavigate();

  function logout() {
    signOut();
    navigate('/login');
  }

  return (
    <header className="header">
      <Link to="/projects" className="logo"><span>TF</span> TaskFlow</Link>
      <div className="header-right">
        <span>{user?.name}</span>
        <button className="button" type="button" onClick={logout}>Sign out</button>
      </div>
    </header>
  );
}
