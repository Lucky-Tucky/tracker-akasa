import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';
import { errorMessage, login, register } from '../api';
import { AuthForm } from '../components/AuthForm';

export function AuthPage({ mode }: { mode: 'login' | 'register' }) {
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const isRegister = mode === 'register';

  async function submit(name: string, email: string, password: string) {
    setBusy(true);
    setError('');
    try {
      const result = isRegister ? await register(name, email, password) : await login(email, password);
      signIn(result);
      navigate('/projects', { replace: true });
    } catch (requestError) {
      setError(errorMessage(requestError));
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-intro">
        <Link to="/login" className="logo"><span>TF</span> TaskFlow</Link>
        <div><p className="eyebrow">A SIMPLE SPACE FOR YOUR WORK</p><h1>Make progress<br />one task at a time.</h1><p>Keep your projects and tasks together, and focus on the next step.</p></div>
      </section>
      <section className="auth-content">
        <p className="auth-link">{isRegister ? 'Already have an account?' : 'New to TaskFlow?'} <Link to={isRegister ? '/login' : '/register'}>{isRegister ? 'Sign in' : 'Create account'}</Link></p>
        <div className="auth-box">
          <p className="eyebrow">TASKFLOW</p>
          <h2>{isRegister ? 'Create your account' : 'Welcome back'}</h2>
          <p className="subheading">{isRegister ? 'Start organizing your work.' : 'Sign in to your workspace.'}</p>
          <AuthForm mode={mode} busy={busy} error={error} onSubmit={submit} />
        </div>
      </section>
    </main>
  );
}
