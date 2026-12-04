import { useEffect, useState, type DragEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  changeTaskStatus,
  createTask,
  deleteTask,
  errorMessage,
  getProjectSummary,
  getProjects,
  getTasks,
  updateTask,
} from '../api';
import { Header } from '../components/Header';
import { TaskCard } from '../components/TaskCard';
import { TaskForm } from '../components/TaskForm';
import type {
  Project,
  ProjectSummary,
  Task,
  TaskInput,
  TaskPriority,
  TaskStatus,
} from '../types';

const columns: { status: TaskStatus; title: string }[] = [
  { status: 'TODO', title: 'To do' },
  { status: 'IN_PROGRESS', title: 'In progress' },
  { status: 'DONE', title: 'Done' },
];

export function ProjectBoardPage() {
  const { projectId = '' } = useParams();
  const navigate = useNavigate();

  const [project, setProject] = useState<Project | null>(null);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [summary, setSummary] = useState<ProjectSummary | null>(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalTasks, setTotalTasks] = useState(0);

  const [priority, setPriority] = useState<TaskPriority | ''>('');
  const [sort, setSort] = useState<'dueDate' | 'priority'>('dueDate');
  const [reload, setReload] = useState(0);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [movingTaskId, setMovingTaskId] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [editingTask, setEditingTask] = useState<Task | null>(null);
  const [taskToDelete, setTaskToDelete] = useState<Task | null>(null);
  const [deleting, setDeleting] = useState(false);
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState('');

  useEffect(() => {
    let cancelled = false;

    async function loadPage() {
      setLoading(true);
      setError('');

      try {
        const [projects, taskPage, projectSummary] = await Promise.all([
          getProjects(),
          getTasks(projectId, {
            priority: priority || undefined,
            sort,
            page,
          }),
          getProjectSummary(projectId),
        ]);

        if (cancelled) return;

        const selectedProject = projects.find((item) => item.id === projectId);
        if (!selectedProject) {
          navigate('/projects', { replace: true });
          return;
        }

        setProject(selectedProject);
        setTasks(taskPage.content);
        setTotalPages(taskPage.totalPages);
        setTotalTasks(taskPage.totalElements);
        setSummary(projectSummary);
      } catch (requestError) {
        if (!cancelled) setError(errorMessage(requestError));
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    void loadPage();
    return () => { cancelled = true; };
  }, [projectId, priority, sort, page, reload, navigate]);

  function reloadPage() {
    setReload((value) => value + 1);
  }

  async function refreshBoardData() {
    const [taskPage, projectSummary] = await Promise.all([
      getTasks(projectId, {
        priority: priority || undefined,
        sort,
        page,
      }),
      getProjectSummary(projectId),
    ]);

    setTasks(taskPage.content);
    setTotalPages(taskPage.totalPages);
    setTotalTasks(taskPage.totalElements);
    setSummary(projectSummary);
  }

  function openNewTask() {
    setEditingTask(null);
    setFormError('');
    setShowForm(true);
  }

  async function saveTask(task: TaskInput) {
    setSaving(true);
    setFormError('');

    try {
      if (editingTask) {
        await updateTask(editingTask.id, task);
      } else {
        await createTask(projectId, task);
      }

      setShowForm(false);
      setEditingTask(null);
      await refreshBoardData();
    } catch (requestError) {
      setFormError(errorMessage(requestError));
    } finally {
      setSaving(false);
    }
  }

  async function updateStatus(task: Task, newStatus: TaskStatus) {
    if (task.status === newStatus) return;

    setMovingTaskId(task.id);
    setError('');

    try {
      const updatedTask = await changeTaskStatus(task.id, newStatus);
      setTasks((currentTasks) =>
        currentTasks.map((currentTask) => currentTask.id === updatedTask.id ? updatedTask : currentTask),
      );
      await refreshBoardData();
    } catch (requestError) {
      setError(errorMessage(requestError));
    } finally {
      setMovingTaskId('');
    }
  }

  function allowDrop(event: DragEvent<HTMLElement>) {
    event.preventDefault();
    event.dataTransfer.dropEffect = 'move';
  }

  function dropTask(event: DragEvent<HTMLElement>, newStatus: TaskStatus) {
    event.preventDefault();
    const taskId = event.dataTransfer.getData('text/plain');
    const task = tasks.find((item) => item.id === taskId);

    if (task) void updateStatus(task, newStatus);
  }

  async function confirmDelete() {
    if (!taskToDelete) return;

    setDeleting(true);
    setError('');
    try {
      await deleteTask(taskToDelete.id);
      setTaskToDelete(null);

      if (tasks.length === 1 && page > 0) {
        setPage(page - 1);
      } else {
        await refreshBoardData();
      }
    } catch (requestError) {
      setError(errorMessage(requestError));
    } finally {
      setDeleting(false);
    }
  }

  function clearFilters() {
    setPriority('');
    setPage(0);
  }

  const hasFilters = Boolean(priority);

  return (
    <>
      <Header />
      <main className="page board-page">
        <p className="breadcrumb">
          <Link to="/projects">Projects</Link> / {project?.name || 'Project'}
        </p>

        {error && (
          <div className="error-state" role="alert">
            {error}
            <button className="button" onClick={reloadPage} type="button">Retry</button>
          </div>
        )}

        {loading && (
          <div className="board-skeleton" aria-label="Loading project board" aria-busy="true">
            <div className="skeleton-heading">
              <div>
                <span className="skeleton-line skeleton-eyebrow" />
                <span className="skeleton-line skeleton-title" />
                <span className="skeleton-line skeleton-description" />
              </div>
              <span className="skeleton-block skeleton-create-button" />
            </div>
            <div className="skeleton-summary">
              <span className="skeleton-line skeleton-summary-item" />
              <span className="skeleton-line skeleton-summary-item" />
            </div>
            <div className="skeleton-toolbar">
              <span className="skeleton-line skeleton-board-title" />
              <span className="skeleton-block skeleton-filter" />
              <span className="skeleton-block skeleton-filter" />
              <span className="skeleton-block skeleton-filter" />
            </div>
            <div className="skeleton-columns" aria-hidden="true">
              {columns.map((column) => (
                <div className="skeleton-column" key={column.status}>
                  <span className="skeleton-line skeleton-column-title" />
                  {[0, 1].map((item) => (
                    <div className="skeleton-card" key={item}>
                      <span className="skeleton-line skeleton-card-label" />
                      <span className="skeleton-line skeleton-card-title" />
                      <span className="skeleton-line skeleton-card-description" />
                      <span className="skeleton-line skeleton-card-footer" />
                    </div>
                  ))}
                </div>
              ))}
            </div>
          </div>
        )}

        {!loading && project && (
          <>
            <div className="board-title-row">
              <div>
                <p className="eyebrow">PROJECT BOARD</p>
                <h1>{project.name}</h1>
                {project.description && <p>{project.description}</p>}
              </div>
              <button className="button primary" onClick={openNewTask} type="button">
                + Create task
              </button>
            </div>

            <div className="board-summary">
              <span>{totalTasks} tasks</span>
              <span>{summary?.overdue ?? 0} overdue</span>
              {movingTaskId && <span role="status">Updating task…</span>}
            </div>

            <section className="board-section">
              <div className="board-toolbar">
                <h2>Board</h2>
                <div className="filters">
                  <label>
                    Priority
                    <select
                      value={priority}
                      onChange={(event) => {
                        setPriority(event.target.value as TaskPriority | '');
                        setPage(0);
                      }}
                    >
                      <option value="">All</option>
                      <option value="HIGH">High</option>
                      <option value="MEDIUM">Medium</option>
                      <option value="LOW">Low</option>
                    </select>
                  </label>
                  <label>
                    Sort
                    <select
                      value={sort}
                      onChange={(event) => setSort(event.target.value as 'dueDate' | 'priority')}
                    >
                      <option value="dueDate">Due date</option>
                      <option value="priority">Priority</option>
                    </select>
                  </label>
                  {hasFilters && (
                    <button className="text-button" type="button" onClick={clearFilters}>
                      Clear
                    </button>
                  )}
                </div>
              </div>

              <p className="drag-help">Drag a task card to another column to change its status.</p>

              <div className="kanban-board">
                {columns.map((column) => {
                  const columnTasks = tasks.filter((task) => task.status === column.status);

                  return (
                    <section
                      className={`kanban-column column-${column.status.toLowerCase().replace('_', '-')}`}
                      key={column.status}
                      onDragOver={allowDrop}
                      onDrop={(event) => dropTask(event, column.status)}
                      aria-label={`${column.title} tasks`}
                    >
                      <div className="column-heading">
                        <h3>{column.title}</h3>
                        <span>{columnTasks.length}</span>
                      </div>

                      <div className="column-tasks">
                        {columnTasks.length === 0 ? (
                          <p className="column-empty">Drop a task here</p>
                        ) : (
                          columnTasks.map((task) => (
                            <TaskCard
                              key={task.id}
                              task={task}
                              busy={movingTaskId === task.id}
                              onStatusChange={updateStatus}
                              onEdit={(selectedTask) => {
                                setEditingTask(selectedTask);
                                setFormError('');
                                setShowForm(true);
                              }}
                              onDelete={setTaskToDelete}
                            />
                          ))
                        )}
                      </div>
                    </section>
                  );
                })}
              </div>

              {totalPages > 1 && (
                <div className="pagination">
                  <span>Page {page + 1} of {totalPages}</span>
                  <div>
                    <button
                      className="button"
                      disabled={page === 0}
                      onClick={() => setPage(page - 1)}
                      type="button"
                    >
                      Previous
                    </button>
                    <button
                      className="button"
                      disabled={page + 1 >= totalPages}
                      onClick={() => setPage(page + 1)}
                      type="button"
                    >
                      Next
                    </button>
                  </div>
                </div>
              )}
            </section>
          </>
        )}
      </main>

      {showForm && (
        <TaskForm
          task={editingTask}
          busy={saving}
          error={formError}
          onClose={() => setShowForm(false)}
          onSave={saveTask}
        />
      )}

      {taskToDelete && (
        <div
          className="modal-background"
          onClick={(event) => {
            if (event.target === event.currentTarget) setTaskToDelete(null);
          }}
        >
          <section
            className="modal confirm-modal"
            role="alertdialog"
            aria-modal="true"
            aria-labelledby="delete-title"
            aria-describedby="delete-message"
          >
            <h2 id="delete-title">Delete this task?</h2>
            <p id="delete-message">
              “{taskToDelete.title}” will be permanently deleted. This can’t be undone.
            </p>
            {error && <p className="error" role="alert">{error}</p>}
            <div className="form-buttons">
              <button className="button" type="button" onClick={() => setTaskToDelete(null)}>
                Cancel
              </button>
              <button
                className="button delete-button"
                type="button"
                disabled={deleting}
                onClick={() => void confirmDelete()}
              >
                {deleting ? 'Deleting…' : 'Delete task'}
              </button>
            </div>
          </section>
        </div>
      )}
    </>
  );
}
