import type { Priority, TodoStatus } from "./types";

export const PRIORITY_OPTIONS: { value: Priority; label: string }[] = [
  { value: "LOW", label: "Low" },
  { value: "MEDIUM", label: "Medium" },
  { value: "HIGH", label: "High" },
];

export const STATUS_OPTIONS: { value: TodoStatus; label: string }[] = [
  { value: "TODO", label: "To Do" },
  { value: "DONE", label: "Done" },
];

export const PRIORITY_COLORS: Record<Priority, string> = {
  LOW: "blue",
  MEDIUM: "gold",
  HIGH: "red",
};

export const PRIORITY_LABELS: Record<Priority, string> = {
  LOW: "Low",
  MEDIUM: "Medium",
  HIGH: "High",
};

export const STATUS_LABELS: Record<TodoStatus, string> = {
  TODO: "To Do",
  DONE: "Done",
};

export const DEFAULT_PAGE_SIZE = 10;
