import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import * as api from '../api';
import { ProjectBoardPage } from './ProjectBoardPage';

jest.mock('../api', () => ({
  getProjects: jest.fn(),
  getTasks: jest.fn(),
  getProjectSummary: jest.fn(),
  changeTaskStatus: jest.fn(),
  createTask: jest.fn(),
  deleteTask: jest.fn(),
  updateTask: jest.fn(),
  errorMessage: jest.fn(() => 'Something went wrong.'),
}));

jest.mock('../components/Header', () => ({ Header: () => <header>TaskFlow</header> }));

const task = {
  id: 'task-1',
  title: 'Move this task',
  description: null,
  status: 'TODO' as const,
  priority: 'MEDIUM' as const,
  dueDate: null,
  assignee: null,
  projectId: 'project-1',
  createdAt: '2025-05-01',
  updatedAt: '2025-05-01',
  overdue: false,
};

beforeEach(() => {
  jest.clearAllMocks();
  jest.mocked(api.getProjects).mockResolvedValue([
    { id: 'project-1', name: 'Website', description: null, owner: { name: 'Sam', email: 'sam@example.com' }, createdAt: '2025-05-01' },
  ]);
  jest.mocked(api.getTasks).mockResolvedValue({ content: [task], totalElements: 1, totalPages: 1 });
  jest.mocked(api.getProjectSummary).mockResolvedValue({ todo: 1, inProgress: 0, done: 0, overdue: 0 });
  jest.mocked(api.changeTaskStatus).mockResolvedValue(task);
});

function renderBoard() {
  return render(
    <MemoryRouter initialEntries={['/projects/project-1']}>
      <Routes>
        <Route path="/projects/:projectId" element={<ProjectBoardPage />} />
      </Routes>
    </MemoryRouter>,
  );
}

test('shows a board skeleton while the project data is loading', () => {
  jest.mocked(api.getProjects).mockReturnValue(new Promise(() => {}));
  renderBoard();

  expect(screen.getByLabelText('Loading project board')).toHaveAttribute('aria-busy', 'true');
});

test('moves a task to a new status when dropped in another column without reloading the project', async () => {
  jest.mocked(api.getTasks)
    .mockResolvedValueOnce({ content: [task], totalElements: 1, totalPages: 1 })
    .mockResolvedValueOnce({ content: [{ ...task, status: 'DONE' }], totalElements: 1, totalPages: 1 });
  renderBoard();

  const title = await screen.findByRole('heading', { name: 'Move this task' });
  const card = title.closest('article');
  expect(card).not.toBeNull();
  const dataTransfer = {
    setData: jest.fn(),
    getData: jest.fn(() => 'task-1'),
    effectAllowed: '',
    dropEffect: '',
  };

  fireEvent.dragStart(card as HTMLElement, { dataTransfer });
  fireEvent.dragOver(screen.getByRole('region', { name: 'Done tasks' }), { dataTransfer });
  fireEvent.drop(screen.getByRole('region', { name: 'Done tasks' }), { dataTransfer });

  await waitFor(() => {
    expect(screen.getByRole('region', { name: 'Done tasks' })).toHaveTextContent('Move this task');
  });
  expect(api.changeTaskStatus).toHaveBeenCalledWith('task-1', 'DONE');
  expect(api.getTasks).toHaveBeenCalledTimes(2);
  expect(api.getProjects).toHaveBeenCalledTimes(1);
});

test('asks before deleting a task', async () => {
  renderBoard();

  await screen.findByRole('heading', { name: 'Move this task' });
  fireEvent.click(screen.getByRole('button', { name: /delete move this task/i }));

  expect(screen.getByRole('alertdialog')).toHaveTextContent(/permanently deleted/i);
  expect(api.deleteTask).not.toHaveBeenCalled();
});
