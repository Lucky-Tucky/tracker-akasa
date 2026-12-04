import { useState, type FormEvent } from 'react';
import type { Task, TaskInput, TaskPriority, TaskStatus } from '../types';

interface TaskFormProps {
  task: Task | null;
  busy: boolean;
  error: string;
  onClose: () => void;
  onSave: (task: TaskInput) => void;
}

export function TaskForm({ task, busy, error, onClose, onSave }: TaskFormProps) {
  const [title, setTitle] = useState(task?.title || '');
  const [description, setDescription] = useState(task?.description || '');
  const [status, setStatus] = useState<TaskStatus>(task?.status || 'TODO');
  const [priority, setPriority] = useState<TaskPriority>(task?.priority || 'MEDIUM');
  const [dueDate, setDueDate] = useState(task?.dueDate || '');
  const [validationError, setValidationError] = useState('');

  function submit(event: FormEvent) {
    event.preventDefault();
    setValidationError('');
    if (!title.trim()) {
      setValidationError('Task title is required.');
      return;
    }
    onSave({
      title: title.trim(),
      description: description.trim(),
      status,
      priority,
      dueDate: dueDate || null,
      assigneeId: task?.assignee?.id || null,
    });
  }

  return (
    <div className="modal-background" onClick={(event) => { if (event.target === event.currentTarget) onClose(); }}>
      <section className="modal" role="dialog" aria-modal="true" aria-labelledby="task-form-title">
        <div className="modal-title">
          <h2 id="task-form-title">{task ? 'Edit task' : 'New task'}</h2>
          <button className="small-button" type="button" onClick={onClose} aria-label="Close">Close</button>
        </div>
        <form className="form" onSubmit={submit}>
          <label>Title<input autoFocus value={title} onChange={(event) => setTitle(event.target.value)} maxLength={120} /></label>
          <label>Description<textarea value={description} onChange={(event) => setDescription(event.target.value)} rows={3} maxLength={2000} /></label>
          <div className="form-row">
            <label>Status<select value={status} onChange={(event) => setStatus(event.target.value as TaskStatus)}><option value="TODO">To do</option><option value="IN_PROGRESS">In progress</option><option value="DONE">Done</option></select></label>
            <label>Priority<select value={priority} onChange={(event) => setPriority(event.target.value as TaskPriority)}><option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option></select></label>
          </div>
          <label>Due date<input type="date" min={task ? undefined : new Date().toISOString().slice(0, 10)} value={dueDate} onChange={(event) => setDueDate(event.target.value)} /></label>
          {(validationError || error) && <p className="error" role="alert">{validationError || error}</p>}
          <div className="form-buttons"><button className="button" type="button" onClick={onClose}>Cancel</button><button className="button primary" disabled={busy} type="submit">{busy ? 'Saving…' : 'Save task'}</button></div>
        </form>
      </section>
    </div>
  );
}
