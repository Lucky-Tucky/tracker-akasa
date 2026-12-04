import { fireEvent, render, screen } from '@testing-library/react';
import { TaskCard } from './TaskCard';
import type { Task } from '../types';

const task: Task = {
  id: 'task-1',
  title: 'Write project notes',
  description: 'Add a short update.',
  status: 'TODO',
  priority: 'HIGH',
  dueDate: '2025-05-10',
  assignee: null,
  projectId: 'project-1',
  createdAt: '2025-05-01',
  updatedAt: '2025-05-01',
  overdue: true,
};

test('shows when a task is overdue', () => {
  render(<TaskCard task={task} busy={false} onStatusChange={jest.fn()} onEdit={jest.fn()} onDelete={jest.fn()} />);
  expect(screen.getByText(/overdue/i)).toBeInTheDocument();
});

test('puts its ID in the drag event', () => {
  const setData = jest.fn();
  render(<TaskCard task={task} busy={false} onStatusChange={jest.fn()} onEdit={jest.fn()} onDelete={jest.fn()} />);

  fireEvent.dragStart(screen.getByRole('article'), { dataTransfer: { setData, effectAllowed: '' } });

  expect(setData).toHaveBeenCalledWith('text/plain', task.id);
});

test('calls the status handler when the user changes status', () => {
  const onStatusChange = jest.fn();
  render(<TaskCard task={task} busy={false} onStatusChange={onStatusChange} onEdit={jest.fn()} onDelete={jest.fn()} />);
  fireEvent.change(screen.getByLabelText(/status/i), { target: { value: 'DONE' } });
  expect(onStatusChange).toHaveBeenCalledWith(task, 'DONE');
});
