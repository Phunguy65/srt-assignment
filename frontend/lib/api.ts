import type {
  ChangePasswordRequest,
  CreateTodoRequest,
  ErrorResponse,
  ListTodosParams,
  LoginRequest,
  PageResponse,
  RegisterRequest,
  Todo,
  TokenResponse,
  UpdateProfileRequest,
  UpdateTodoRequest,
  User,
} from "./types";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

const TODOS_PATH = "/api/todos";
const AUTH_PATH = "/api/auth";
const USERS_ME_PATH = "/api/users/me";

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

/**
 * Raised when a protected request returns 401 and the refresh attempt fails,
 * signalling that the session has expired and the app must return to login.
 */
export class AuthExpiredError extends ApiError {
  constructor(payload: ErrorResponse | null) {
    super(401, "Your session has expired. Please sign in again.", payload);
    this.name = "AuthExpiredError";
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

let accessToken: string | null = null;

type AuthExpiredHandler = () => void;

let onAuthExpired: AuthExpiredHandler | null = null;

/**
 * Registers a subscriber invoked when a protected request fails to refresh a
 * 401, letting the app clear its authenticated session and redirect to login.
 * Returns an unsubscribe function.
 */
export function setOnAuthExpired(handler: AuthExpiredHandler | null): () => void {
  onAuthExpired = handler;
  return () => {
    if (onAuthExpired === handler) {
      onAuthExpired = null;
    }
  };
}

/** Stores the access token in memory only, keeping it out of persistent browser storage. */
export function setAccessToken(token: string | null): void {
  accessToken = token;
}

export function getAccessToken(): string | null {
  return accessToken;
}

async function rawFetch(path: string, init: RequestInit): Promise<Response> {
  const headers = new Headers(init.headers);
  headers.set("Content-Type", "application/json");
  if (accessToken) {
    headers.set("Authorization", `Bearer ${accessToken}`);
  }
  return fetch(`${API_BASE_URL}${path}`, {
    ...init,
    headers,
    credentials: "include",
    cache: "no-store",
  });
}

async function refreshAccessToken(): Promise<boolean> {
  try {
    const response = await rawFetch(`${AUTH_PATH}/refresh`, { method: "POST" });
    if (!response.ok) {
      accessToken = null;
      return false;
    }
    const body = (await response.json()) as TokenResponse;
    accessToken = body.accessToken;
    return true;
  } catch {
    accessToken = null;
    return false;
  }
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  let response: Response;
  try {
    response = await rawFetch(path, init);
  } catch {
    throw new ApiError(0, "Unable to reach the server. Check your connection and try again.", null);
  }

  if (response.status === 401 && !path.startsWith(AUTH_PATH)) {
    const refreshed = await refreshAccessToken();
    if (refreshed) {
      try {
        response = await rawFetch(path, init);
      } catch {
        throw new ApiError(
          0,
          "Unable to reach the server. Check your connection and try again.",
          null
        );
      }
    } else {
      const expired = await parseError(response);
      onAuthExpired?.();
      throw new AuthExpiredError(expired.payload);
    }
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

export const authApi = {
  register(body: RegisterRequest): Promise<User> {
    return request<User>(`${AUTH_PATH}/register`, {
      method: "POST",
      body: JSON.stringify(body),
    });
  },

  async login(body: LoginRequest): Promise<TokenResponse> {
    const token = await request<TokenResponse>(`${AUTH_PATH}/login`, {
      method: "POST",
      body: JSON.stringify(body),
    });
    accessToken = token.accessToken;
    return token;
  },

  async logout(): Promise<void> {
    try {
      await request<void>(`${AUTH_PATH}/logout`, { method: "POST" });
    } finally {
      accessToken = null;
    }
  },

  refresh(): Promise<boolean> {
    return refreshAccessToken();
  },

  getProfile(): Promise<User> {
    return request<User>(USERS_ME_PATH);
  },

  updateProfile(body: UpdateProfileRequest): Promise<User> {
    return request<User>(USERS_ME_PATH, {
      method: "PUT",
      body: JSON.stringify(body),
    });
  },

  changePassword(body: ChangePasswordRequest): Promise<void> {
    return request<void>(`${USERS_ME_PATH}/password`, {
      method: "PUT",
      body: JSON.stringify(body),
    });
  },
};
