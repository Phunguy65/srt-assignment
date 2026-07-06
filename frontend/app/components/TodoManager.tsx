"use client";

import { useEffect, useState } from "react";
import {
  App,
  Alert,
  Button,
  Card,
  Empty,
  Flex,
  Input,
  Popconfirm,
  Select,
  Space,
  Switch,
  Table,
  Tag,
  Typography,
} from "antd";
import { DeleteOutlined, EditOutlined, PlusOutlined, ReloadOutlined } from "@ant-design/icons";
import type { SortOrder } from "antd/es/table/interface";
import type { ColumnsType } from "antd/es/table";
import { ApiError, AuthExpiredError, todoApi } from "@/lib/api";
import {
  DEFAULT_PAGE_SIZE,
  PRIORITY_COLORS,
  PRIORITY_LABELS,
  PRIORITY_OPTIONS,
  STATUS_LABELS,
  STATUS_OPTIONS,
} from "@/lib/constants";
import type {
  CreateTodoRequest,
  Priority,
  SortDirection,
  Todo,
  TodoStatus,
  UpdateTodoRequest,
} from "@/lib/types";
import TodoFormModal from "./TodoFormModal";

interface TableState {
  page: number;
  size: number;
  sortField: string;
  sortDirection: SortDirection;
}

const INITIAL_TABLE_STATE: TableState = {
  page: 0,
  size: DEFAULT_PAGE_SIZE,
  sortField: "createdAt",
  sortDirection: "desc",
};

function toSortOrder(state: TableState, field: string): SortOrder | undefined {
  if (state.sortField !== field) {
    return undefined;
  }
  return state.sortDirection === "asc" ? "ascend" : "descend";
}

export default function TodoManager() {
  const { message } = App.useApp();

  const [todos, setTodos] = useState<Todo[]>([]);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [statusFilter, setStatusFilter] = useState<TodoStatus | undefined>();
  const [priorityFilter, setPriorityFilter] = useState<Priority | undefined>();
  const [search, setSearch] = useState("");

  const [tableState, setTableState] = useState<TableState>(INITIAL_TABLE_STATE);

  const [modalOpen, setModalOpen] = useState(false);
  const [modalMode, setModalMode] = useState<"create" | "edit">("create");
  const [editingTodo, setEditingTodo] = useState<Todo | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [togglingId, setTogglingId] = useState<string | null>(null);
  const [deletingId, setDeletingId] = useState<string | null>(null);

  const [reloadToken, setReloadToken] = useState(0);

  useEffect(() => {
    let active = true;

    void (async () => {
      try {
        const result = await todoApi.list({
          status: statusFilter,
          priority: priorityFilter,
          search: search.trim() || undefined,
          page: tableState.page,
          size: tableState.size,
          sortField: tableState.sortField,
          sortDirection: tableState.sortDirection,
        });
        if (!active) {
          return;
        }
        setTodos(result.content);
        setTotalElements(result.totalElements);
        setError(null);
      } catch (cause) {
        if (!active) {
          return;
        }
        if (cause instanceof AuthExpiredError) {
          return;
        }
        setError(
          cause instanceof ApiError ? cause.message : "Failed to load todos. Please try again."
        );
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    })();

    return () => {
      active = false;
    };
  }, [
    statusFilter,
    priorityFilter,
    search,
    tableState.page,
    tableState.size,
    tableState.sortField,
    tableState.sortDirection,
    reloadToken,
  ]);

  const refetch = () => {
    setLoading(true);
    setReloadToken((token) => token + 1);
  };

  const resetToFirstPage = () => {
    setLoading(true);
    setTableState((prev) => ({ ...prev, page: 0 }));
  };

  const handleStatusFilter = (value: TodoStatus | undefined) => {
    setStatusFilter(value);
    resetToFirstPage();
  };

  const handlePriorityFilter = (value: Priority | undefined) => {
    setPriorityFilter(value);
    resetToFirstPage();
  };

  const handleSearch = (value: string) => {
    setSearch(value);
    resetToFirstPage();
  };

  const openCreateModal = () => {
    setModalMode("create");
    setEditingTodo(null);
    setModalOpen(true);
  };

  const openEditModal = (todo: Todo) => {
    setModalMode("edit");
    setEditingTodo(todo);
    setModalOpen(true);
  };

  const handleCreate = async (payload: CreateTodoRequest) => {
    setSubmitting(true);
    try {
      await todoApi.create(payload);
      message.success("Todo created");
      setModalOpen(false);
      refetch();
    } catch (cause) {
      message.error(cause instanceof ApiError ? cause.message : "Failed to create todo");
    } finally {
      setSubmitting(false);
    }
  };

  const handleUpdate = async (id: string, payload: UpdateTodoRequest) => {
    setSubmitting(true);
    try {
      await todoApi.update(id, payload);
      message.success("Todo updated");
      setModalOpen(false);
      refetch();
    } catch (cause) {
      message.error(cause instanceof ApiError ? cause.message : "Failed to update todo");
    } finally {
      setSubmitting(false);
    }
  };

  const handleToggle = async (todo: Todo) => {
    const nextStatus: TodoStatus = todo.status === "DONE" ? "TODO" : "DONE";
    setTogglingId(todo.id);
    setTodos((prev) =>
      prev.map((item) => (item.id === todo.id ? { ...item, status: nextStatus } : item))
    );
    try {
      const updated = await todoApi.toggleStatus(todo.id);
      setTodos((prev) => prev.map((item) => (item.id === updated.id ? updated : item)));
      message.success("Status updated");
    } catch (cause) {
      setTodos((prev) => prev.map((item) => (item.id === todo.id ? todo : item)));
      message.error(cause instanceof ApiError ? cause.message : "Failed to update status");
    } finally {
      setTogglingId(null);
    }
  };

  const handleDelete = async (id: string) => {
    setDeletingId(id);
    try {
      await todoApi.remove(id);
      message.success("Todo deleted");
      refetch();
    } catch (cause) {
      message.error(cause instanceof ApiError ? cause.message : "Failed to delete todo");
    } finally {
      setDeletingId(null);
    }
  };

  const columns: ColumnsType<Todo> = [
    {
      title: "Title",
      dataIndex: "title",
      key: "title",
      sorter: true,
      sortOrder: toSortOrder(tableState, "title"),
      ellipsis: true,
    },
    {
      title: "Status",
      dataIndex: "status",
      key: "status",
      width: 140,
      render: (_, todo) => (
        <Switch
          checked={todo.status === "DONE"}
          loading={togglingId === todo.id}
          checkedChildren={STATUS_LABELS.DONE}
          unCheckedChildren={STATUS_LABELS.TODO}
          onChange={() => handleToggle(todo)}
        />
      ),
    },
    {
      title: "Priority",
      dataIndex: "priority",
      key: "priority",
      width: 120,
      sorter: true,
      sortOrder: toSortOrder(tableState, "priority"),
      render: (priority: Priority) => (
        <Tag color={PRIORITY_COLORS[priority]}>{PRIORITY_LABELS[priority]}</Tag>
      ),
    },
    {
      title: "Due date",
      dataIndex: "dueDate",
      key: "dueDate",
      width: 140,
      sorter: true,
      sortOrder: toSortOrder(tableState, "dueDate"),
      render: (dueDate: string | null) => dueDate ?? "—",
    },
    {
      title: "Created",
      dataIndex: "createdAt",
      key: "createdAt",
      width: 180,
      sorter: true,
      sortOrder: toSortOrder(tableState, "createdAt"),
      render: (createdAt: string) => new Date(createdAt).toLocaleString(),
    },
    {
      title: "Actions",
      key: "actions",
      width: 120,
      fixed: "right",
      render: (_, todo) => (
        <Space>
          <Button
            type="text"
            icon={<EditOutlined />}
            aria-label="Edit todo"
            onClick={() => openEditModal(todo)}
          />
          <Popconfirm
            title="Delete this todo?"
            okText="Delete"
            cancelText="Cancel"
            okButtonProps={{ danger: true, loading: deletingId === todo.id }}
            onConfirm={() => handleDelete(todo.id)}
          >
            <Button type="text" danger icon={<DeleteOutlined />} aria-label="Delete todo" />
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <Flex vertical gap="middle" style={{ maxWidth: 1100, margin: "0 auto" }}>
      <Flex justify="space-between" align="center" wrap gap="small">
        <Typography.Title level={3} style={{ margin: 0 }}>
          Todo List
        </Typography.Title>
        <Button type="primary" icon={<PlusOutlined />} onClick={openCreateModal}>
          Add
        </Button>
      </Flex>

      <Card size="small">
        <Flex gap="small" wrap>
          <Input.Search
            allowClear
            placeholder="Search by title"
            defaultValue={search}
            onSearch={handleSearch}
            style={{ minWidth: 220, flex: "1 1 220px" }}
          />
          <Select<TodoStatus>
            allowClear
            placeholder="All statuses"
            value={statusFilter}
            options={STATUS_OPTIONS}
            onChange={handleStatusFilter}
            style={{ minWidth: 160 }}
          />
          <Select<Priority>
            allowClear
            placeholder="All priorities"
            value={priorityFilter}
            options={PRIORITY_OPTIONS}
            onChange={handlePriorityFilter}
            style={{ minWidth: 160 }}
          />
        </Flex>
      </Card>

      {error ? (
        <Alert
          type="error"
          showIcon
          message="Could not load todos"
          description={error}
          action={
            <Button size="small" icon={<ReloadOutlined />} onClick={refetch}>
              Retry
            </Button>
          }
        />
      ) : (
        <Table<Todo>
          rowKey="id"
          columns={columns}
          dataSource={todos}
          loading={loading}
          scroll={{ x: "max-content" }}
          locale={{
            emptyText: <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="No todos found" />,
          }}
          pagination={{
            current: tableState.page + 1,
            pageSize: tableState.size,
            total: totalElements,
            showSizeChanger: true,
            showTotal: (total) => `${total} todos`,
          }}
          onChange={(pagination, _filters, sorter) => {
            const activeSorter = Array.isArray(sorter) ? sorter[0] : sorter;
            const sortField =
              activeSorter?.order && activeSorter.field
                ? String(activeSorter.field)
                : INITIAL_TABLE_STATE.sortField;
            const sortDirection: SortDirection = activeSorter?.order === "ascend" ? "asc" : "desc";
            setTableState({
              page: (pagination.current ?? 1) - 1,
              size: pagination.pageSize ?? DEFAULT_PAGE_SIZE,
              sortField,
              sortDirection,
            });
          }}
        />
      )}

      <TodoFormModal
        open={modalOpen}
        mode={modalMode}
        initialTodo={editingTodo}
        submitting={submitting}
        onCancel={() => setModalOpen(false)}
        onCreate={handleCreate}
        onUpdate={handleUpdate}
      />
    </Flex>
  );
}
