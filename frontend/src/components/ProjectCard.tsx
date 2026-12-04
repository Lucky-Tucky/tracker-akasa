import { Link } from 'react-router-dom';
import type { Project } from '../types';

export function ProjectCard({ project }: { project: Project }) {
  return (
    <Link className="project-card" to={`/projects/${project.id}`}>
      <span className="project-letter">{project.name.charAt(0).toUpperCase()}</span>
      <h2>{project.name}</h2>
      <p>{project.description || 'No description added.'}</p>
      <small>Created {new Date(project.createdAt).toLocaleDateString()}</small>
    </Link>
  );
}
