import { fireEvent, render, screen } from '@testing-library/react';
import { AuthForm } from './AuthForm';

test('shows a message for an invalid email', () => {
  const onSubmit = jest.fn();
  render(<AuthForm mode="login" error="" busy={false} onSubmit={onSubmit} />);

  fireEvent.change(screen.getByLabelText(/email/i), { target: { value: 'wrong-email' } });
  fireEvent.change(screen.getByLabelText(/password/i), { target: { value: 'password123' } });
  fireEvent.click(screen.getByRole('button', { name: /sign in/i }));

  expect(screen.getByRole('alert')).toHaveTextContent(/valid email/i);
  expect(onSubmit).not.toHaveBeenCalled();
});
