import { useEffect, useState, type FormEvent } from 'react';
import { createProject, errorMessage, getProjects } from '../api';
import { Header } from '../components/Header';
import { ProjectCard } from '../components/ProjectCard';
import type { Project } from '../types';

export function ProjectsPage() {
  const [projects, setProjects] = useState<Project[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [reload, setReload] = useState(0);
  const [showForm, setShowForm] = useState(false);
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [formError, setFormError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    async function loadProjects() {
      setLoading(true);
      setError('');

      try {
        const projectsFromApi = await getProjects();
        setProjects(projectsFromApi);
      } catch (requestError) {
        setError(errorMessage(requestError));
      } finally {
        setLoading(false);
      }
    }

    void loadProjects();
  }, [reload]);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setFormError('');

    if (!name.trim()) {
      setFormError('Project name is required.');
      return;
    }

    if (name.trim().length > 80 || description.trim().length > 500) {
      setFormError('Project name or description is too long.');
      return;
    }

    setSaving(true);

    try {
      await createProject(name.trim(), description.trim());
      setName('');
      setDescription('');
      setShowForm(false);
      setReload((value) => value + 1);
    } catch (requestError) {
      setFormError(errorMessage(requestError));
    } finally {
      setSaving(false);
    }
  }

  function openForm() {
    setFormError('');
    setShowForm(true);
  }

  return (
    <>
      <Header />
      <main className="page">
        <div className="page-heading">
          <div>
            <p className="eyebrow">YOUR WORKSPACE</p>
            <h1>Projects</h1>
            <p>Pick a project or create a new one.</p>
          </div>
          <button className="button primary" type="button" onClick={openForm}>
            + New project
          </button>
        </div>

        {loading && <p className="state-message">Loading projects…</p>}

        {!loading && error && (
          <div className="state-message error-state" role="alert">
            {error}
            <button
              className="button"
              type="button"
              onClick={() => setReload((value) => value + 1)}
            >
              Try again
            </button>
          </div>
        )}

        {!loading && !error && projects.length === 0 && (
          <div className="empty-state">
            <h2>No projects yet</h2>
            <p>Create a project to start organizing tasks.</p>
            <button className="button primary" type="button" onClick={openForm}>
              Create project
            </button>
          </div>
        )}

        {!loading && !error && projects.length > 0 && (
          <div className="project-list">
            {projects.map((project) => (
              <ProjectCard key={project.id} project={project} />
            ))}
          </div>
        )}
      </main>

      {showForm && (
        <div
          className="modal-background"
          onClick={(event) => {
            if (event.target === event.currentTarget) setShowForm(false);
          }}
        >
          <section
            className="modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="project-form-title"
          >
            <div className="modal-title">
              <h2 id="project-form-title">New project</h2>
              <button
                className="small-button"
                type="button"
                onClick={() => setShowForm(false)}
              >
                Close
              </button>
            </div>

            <form className="form" onSubmit={submit}>
              <label>
                Project name
                <input
                  autoFocus
                  maxLength={80}
                  value={name}
                  onChange={(event) => setName(event.target.value)}
                />
              </label>
              <label>
                Description
                <textarea
                  maxLength={500}
                  rows={3}
                  value={description}
                  onChange={(event) => setDescription(event.target.value)}
                />
              </label>

              {formError && <p className="error" role="alert">{formError}</p>}

              <div className="form-buttons">
                <button className="button" type="button" onClick={() => setShowForm(false)}>
                  Cancel
                </button>
                <button className="button primary" disabled={saving} type="submit">
                  {saving ? 'Creating…' : 'Create project'}
                </button>
              </div>
            </form>
          </section>
        </div>
      )}
    </>
  );
}
