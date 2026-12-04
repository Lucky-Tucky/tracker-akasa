import { useState, type FormEvent } from 'react';

interface AuthFormProps {
  mode: 'login' | 'register';
  error: string;
  busy: boolean;
  onSubmit: (name: string, email: string, password: string) => void;
}

export function AuthForm({ mode, error, busy, onSubmit }: AuthFormProps) {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [validationError, setValidationError] = useState('');

  function submit(event: FormEvent) {
    event.preventDefault();
    setValidationError('');

    if (mode === 'register' && !name.trim()) {
      setValidationError('Please enter your name.');
      return;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
      setValidationError('Please enter a valid email address.');
      return;
    }
    if (password.length < 8 || (mode === 'register' && password.length > 72)) {
      setValidationError('Password must be between 8 and 72 characters.');
      return;
    }
    onSubmit(name.trim(), email.trim(), password);
  }

  return (
    <form className="form" onSubmit={submit} noValidate>
      {mode === 'register' && <label>Name<input value={name} onChange={(event) => setName(event.target.value)} autoComplete="name" /></label>}
      <label>Email<input type="email" value={email} onChange={(event) => setEmail(event.target.value)} autoComplete="email" /></label>
      <label>Password<input type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete={mode === 'register' ? 'new-password' : 'current-password'} /></label>
      {(validationError || error) && <p className="error" role="alert">{validationError || error}</p>}
      <button className="button primary full-width" type="submit" disabled={busy}>
        {busy ? 'Please wait…' : mode === 'register' ? 'Create account' : 'Sign in'}
      </button>
    </form>
  );
}
