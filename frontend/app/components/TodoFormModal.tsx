"use client";

import { useEffect } from "react";
import { DatePicker, Form, Input, Modal, Select } from "antd";
import dayjs, { type Dayjs } from "dayjs";
import { PRIORITY_OPTIONS, STATUS_OPTIONS } from "@/lib/constants";
import type { CreateTodoRequest, Priority, Todo, TodoStatus, UpdateTodoRequest } from "@/lib/types";

interface TodoFormValues {
  title: string;
  description?: string;
  priority: Priority;
  status: TodoStatus;
  dueDate?: Dayjs | null;
}

interface TodoFormModalProps {
  open: boolean;
  mode: "create" | "edit";
  initialTodo: Todo | null;
  submitting: boolean;
  onCancel: () => void;
  onCreate: (payload: CreateTodoRequest) => Promise<void>;
  onUpdate: (id: string, payload: UpdateTodoRequest) => Promise<void>;
}

export default function TodoFormModal({
  open,
  mode,
  initialTodo,
  submitting,
  onCancel,
  onCreate,
  onUpdate,
}: TodoFormModalProps) {
  const [form] = Form.useForm<TodoFormValues>();

  useEffect(() => {
    if (!open) {
      return;
    }
    if (mode === "edit" && initialTodo) {
      form.setFieldsValue({
        title: initialTodo.title,
        description: initialTodo.description ?? undefined,
        priority: initialTodo.priority,
        status: initialTodo.status,
        dueDate: initialTodo.dueDate ? dayjs(initialTodo.dueDate) : null,
      });
    } else {
      form.resetFields();
      form.setFieldsValue({ priority: "MEDIUM", status: "TODO" });
    }
  }, [open, mode, initialTodo, form]);

  const handleOk = async () => {
    const values = await form.validateFields();
    const dueDate = values.dueDate ? values.dueDate.format("YYYY-MM-DD") : null;

    if (mode === "edit" && initialTodo) {
      await onUpdate(initialTodo.id, {
        title: values.title,
        description: values.description ?? null,
        status: values.status,
        priority: values.priority,
        dueDate,
      });
      return;
    }

    await onCreate({
      title: values.title,
      description: values.description ?? null,
      priority: values.priority,
      dueDate,
    });
  };

  return (
    <Modal
      open={open}
      title={mode === "edit" ? "Edit Todo" : "Add Todo"}
      okText={mode === "edit" ? "Save" : "Create"}
      confirmLoading={submitting}
      onOk={handleOk}
      onCancel={onCancel}
      destroyOnHidden
      maskClosable={!submitting}
    >
      <Form form={form} layout="vertical" disabled={submitting}>
        <Form.Item
          name="title"
          label="Title"
          rules={[
            { required: true, message: "Title is required" },
            {
              max: 200,
              message: "Title must not exceed 200 characters",
            },
          ]}
        >
          <Input placeholder="What needs to be done?" maxLength={200} />
        </Form.Item>

        <Form.Item
          name="description"
          label="Description"
          rules={[
            {
              max: 2000,
              message: "Description must not exceed 2000 characters",
            },
          ]}
        >
          <Input.TextArea
            placeholder="Optional details"
            autoSize={{ minRows: 2, maxRows: 6 }}
            maxLength={2000}
            showCount
          />
        </Form.Item>

        <Form.Item
          name="priority"
          label="Priority"
          rules={[{ required: true, message: "Priority is required" }]}
        >
          <Select options={PRIORITY_OPTIONS} />
        </Form.Item>

        {mode === "edit" && (
          <Form.Item
            name="status"
            label="Status"
            rules={[{ required: true, message: "Status is required" }]}
          >
            <Select options={STATUS_OPTIONS} />
          </Form.Item>
        )}

        <Form.Item name="dueDate" label="Due date">
          <DatePicker style={{ width: "100%" }} format="YYYY-MM-DD" />
        </Form.Item>
      </Form>
    </Modal>
  );
}
