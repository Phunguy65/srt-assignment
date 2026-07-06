import type {
  CreateTodoRequest,
  ErrorResponse,
  ListTodosParams,
  PageResponse,
  Todo,
  UpdateTodoRequest,
} from "./types";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

const TODOS_PATH = "/api/todos";

/**
 * Error carrying the structured payload returned by the backend so callers can
 * surface validation field errors and status-specific messages.
 */
export class ApiError extends Error {
  readonly status: number;
  readonly payload: ErrorResponse | null;

  constructor(status: number, message: string, payload: ErrorResponse | null) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.payload = payload;
  }
}

async function parseError(response: Response): Promise<ApiError> {
  let payload: ErrorResponse | null = null;
  try {
    payload = (await response.json()) as ErrorResponse;
  } catch {
    payload = null;
  }
  const message = payload?.message ?? `Request failed with status ${response.status}`;
  return new ApiError(response.status, message, payload);
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...init,
      headers: {
        "Content-Type": "application/json",
        ...init?.headers,
      },
      cache: "no-store",
    });
  } catch {
    throw new ApiError(0, "Unable to reach the server. Check your connection and try again.", null);
  }

  if (!response.ok) {
    throw await parseError(response);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}

function buildListQuery(params: ListTodosParams): string {
  const query = new URLSearchParams();
  if (params.status) {
    query.set("status", params.status);
  }
  if (params.priority) {
    query.set("priority", params.priority);
  }
  if (params.search) {
    query.set("search", params.search);
  }
  if (params.page !== undefined) {
    query.set("page", String(params.page));
  }
  if (params.size !== undefined) {
    query.set("size", String(params.size));
  }
  if (params.sortField) {
    const direction = params.sortDirection ?? "desc";
    query.set("sort", `${params.sortField},${direction}`);
  }
  const serialized = query.toString();
  return serialized ? `?${serialized}` : "";
}

export const todoApi = {
  list(params: ListTodosParams = {}): Promise<PageResponse<Todo>> {
    return request<PageResponse<Todo>>(`${TODOS_PATH}${buildListQuery(params)}`);
  },

  get(id: string): Promise<Todo> {
    return request<Todo>(`${TODOS_PATH}/${id}`);
  },

  create(body: CreateTodoRequest): Promise<Todo> {
    return request<Todo>(TODOS_PATH, {
      method: "POST",
      body: JSON.stringify(body),
    });
  },

  update(id: string, body: UpdateTodoRequest): Promise<Todo> {
    return request<Todo>(`${TODOS_PATH}/${id}`, {
      method: "PUT",
      body: JSON.stringify(body),
    });
  },

  toggleStatus(id: string): Promise<Todo> {
    return request<Todo>(`${TODOS_PATH}/${id}/status`, {
      method: "PATCH",
    });
  },

  remove(id: string): Promise<void> {
    return request<void>(`${TODOS_PATH}/${id}`, {
      method: "DELETE",
    });
  },
};
