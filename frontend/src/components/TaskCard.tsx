import type { DragEvent } from 'react';
import type { Task, TaskStatus } from '../types';

interface TaskCardProps {
  task: Task;
  busy: boolean;
  onStatusChange: (task: Task, status: TaskStatus) => void;
  onEdit: (task: Task) => void;
  onDelete: (task: Task) => void;
}

export function TaskCard({ task, busy, onStatusChange, onEdit, onDelete }: TaskCardProps) {
  function startDragging(event: DragEvent<HTMLElement>) {
    event.dataTransfer.setData('text/plain', task.id);
    event.dataTransfer.effectAllowed = 'move';
  }

  return (
    <article
      className={`task-card ${task.overdue ? 'overdue' : ''}`}
      draggable
      onDragStart={startDragging}
    >
      <div className="task-top">
        <span className={`priority ${task.priority.toLowerCase()}`}>
          {task.priority}
        </span>
        <span className="drag-handle" title="Drag this task to another column" aria-hidden="true">
          ⠿
        </span>
        <div className="task-actions">
          <button
            className="small-button"
            type="button"
            onClick={() => onEdit(task)}
            aria-label={`Edit ${task.title}`}
          >
            Edit
          </button>
          <button
            className="small-button"
            type="button"
            onClick={() => onDelete(task)}
            aria-label={`Delete ${task.title}`}
          >
            Delete
          </button>
        </div>
      </div>

      <h3>{task.title}</h3>
      <p>{task.description || 'No description.'}</p>

      <div className="task-details">
        <span className={task.overdue ? 'overdue-text' : ''}>
          {task.dueDate
            ? `${task.overdue ? 'Overdue · ' : ''}${new Date(`${task.dueDate}T00:00:00`).toLocaleDateString()}`
            : 'No due date'}
        </span>
      </div>

      <label className="status-control">
        Status
        <select
          value={task.status}
          disabled={busy}
          onChange={(event) => onStatusChange(task, event.target.value as TaskStatus)}
        >
          <option value="TODO">To do</option>
          <option value="IN_PROGRESS">In progress</option>
          <option value="DONE">Done</option>
        </select>
      </label>
    </article>
  );
}
