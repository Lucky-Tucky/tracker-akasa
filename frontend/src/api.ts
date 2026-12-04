import axios from 'axios';
import type { AuthResponse, Project, ProjectSummary, Task, TaskInput, TaskPage, TaskPriority, TaskStatus } from './types';

const API_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';
export const TOKEN_KEY = 'taskflow.token';
export const USER_KEY = 'taskflow.user';

export const api = axios.create({ baseURL: API_URL });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if ([401, 403].includes(error.response?.status) && localStorage.getItem(TOKEN_KEY)) {
      window.dispatchEvent(new Event('taskflow:sign-out'));
    }
    return Promise.reject(error);
  },
);

export async function login(email: string, password: string) {
  const response = await api.post<AuthResponse>('/auth/login', { email, password });
  return response.data;
}

export async function register(name: string, email: string, password: string) {
  const response = await api.post<AuthResponse>('/auth/register', { name, email, password });
  return response.data;
}

export async function getProjects() {
  const response = await api.get<Project[]>('/projects');
  return response.data;
}

export async function createProject(name: string, description: string) {
  const response = await api.post<Project>('/projects', { name, description });
  return response.data;
}

export async function getTasks(projectId: string, filters: {
  status?: TaskStatus;
  priority?: TaskPriority;
  assigneeId?: string;
  sort: 'dueDate' | 'priority';
  page: number;
}) {
  const response = await api.get<TaskPage>(`/projects/${projectId}/tasks`, {
    params: { ...filters, size: 100 },
  });
  return response.data;
}

export async function getProjectSummary(projectId: string) {
  const response = await api.get<ProjectSummary>(`/projects/${projectId}/summary`);
  return response.data;
}

export async function createTask(projectId: string, task: TaskInput) {
  const response = await api.post<Task>(`/projects/${projectId}/tasks`, task);
  return response.data;
}

export async function updateTask(taskId: string, task: TaskInput) {
  const response = await api.put<Task>(`/tasks/${taskId}`, task);
  return response.data;
}

export async function changeTaskStatus(taskId: string, status: TaskStatus) {
  const response = await api.patch<Task>(`/tasks/${taskId}/status`, { status });
  return response.data;
}

export async function deleteTask(taskId: string) {
  await api.delete(`/tasks/${taskId}`);
}

export function errorMessage(error: unknown) {
  if (axios.isAxiosError(error)) {
    return error.response?.data?.message || error.response?.data?.error || 'Something went wrong. Please try again.';
  }
  return 'Something went wrong. Please try again.';
}
