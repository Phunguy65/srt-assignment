export type TodoStatus = "TODO" | "DONE";

export type Priority = "LOW" | "MEDIUM" | "HIGH";

export type SortDirection = "asc" | "desc";

export interface Todo {
  id: string;
  title: string;
  description: string | null;
  status: TodoStatus;
  priority: Priority;
  dueDate: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface CreateTodoRequest {
  title: string;
  description?: string | null;
  priority?: Priority | null;
  dueDate?: string | null;
}

export interface UpdateTodoRequest {
  title: string;
  description?: string | null;
  status: TodoStatus;
  priority: Priority;
  dueDate?: string | null;
}

export interface ListTodosParams {
  status?: TodoStatus;
  priority?: Priority;
  search?: string;
  page?: number;
  size?: number;
  sortField?: string;
  sortDirection?: SortDirection;
}

export interface FieldError {
  field: string;
  message: string;
}

export interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  fieldErrors: FieldError[] | null;
}
