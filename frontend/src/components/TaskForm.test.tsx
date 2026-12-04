import { fireEvent, render, screen } from '@testing-library/react';
import { TaskForm } from './TaskForm';
import type { Task } from '../types';

const task: Task = {
  id: 'task-1',
  title: 'Keep assignment hidden',
  description: null,
  status: 'TODO',
  priority: 'MEDIUM',
  dueDate: null,
  assignee: { id: 'user-1', name: 'Sam', email: 'sam@example.com' },
  projectId: 'project-1',
  createdAt: '2025-05-01',
  updatedAt: '2025-05-01',
  overdue: false,
};

test('hides assignee controls and preserves the existing assignment when saving', () => {
  const onSave = jest.fn();
  render(<TaskForm task={task} busy={false} error="" onClose={jest.fn()} onSave={onSave} />);

  expect(screen.queryByText(/assignee/i)).not.toBeInTheDocument();
  expect(screen.queryByDisplayValue('Sam')).not.toBeInTheDocument();
  fireEvent.click(screen.getByRole('button', { name: 'Save task' }));

  expect(onSave).toHaveBeenCalledWith(expect.objectContaining({ assigneeId: 'user-1' }));
});
