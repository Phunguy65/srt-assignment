"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { App, Button, Card, Flex, Form, Input, Typography } from "antd";
import { ApiError } from "@/lib/api";
import type { RegisterRequest } from "@/lib/types";
import { useAuth } from "../components/AuthProvider";

export default function RegisterPage() {
  const { user, initializing, register } = useAuth();
  const router = useRouter();
  const { message } = App.useApp();
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!initializing && user !== null) {
      router.replace("/");
    }
  }, [initializing, user, router]);

  async function handleSubmit(values: RegisterRequest) {
    setSubmitting(true);
    try {
      await register(values);
      router.replace("/");
    } catch (error) {
      const description =
        error instanceof ApiError
          ? error.status === 409
            ? "That email or username is already taken."
            : error.message
          : "Unable to register. Please try again.";
      message.error(description);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Flex align="center" justify="center" style={{ minHeight: "100vh", padding: 16 }}>
      <Card style={{ width: "100%", maxWidth: 440 }}>
        <Typography.Title level={3} style={{ marginTop: 0 }}>
          Create account
        </Typography.Title>
        <Form layout="vertical" onFinish={handleSubmit} disabled={submitting}>
          <Form.Item
            label="Email"
            name="email"
            rules={[
              { required: true, message: "Enter your email" },
              { type: "email", message: "Enter a valid email address" },
              { max: 254, message: "Email must not exceed 254 characters" },
            ]}
          >
            <Input autoComplete="email" placeholder="you@example.com" />
          </Form.Item>
          <Form.Item
            label="Username"
            name="username"
            rules={[
              { required: true, message: "Enter a username" },
              { max: 50, message: "Username must not exceed 50 characters" },
            ]}
          >
            <Input autoComplete="username" placeholder="your-handle" />
          </Form.Item>
          <Form.Item
            label="Display name"
            name="displayName"
            rules={[
              { required: true, message: "Enter a display name" },
              { max: 100, message: "Display name must not exceed 100 characters" },
            ]}
          >
            <Input placeholder="How should we address you?" />
          </Form.Item>
          <Form.Item
            label="Password"
            name="password"
            rules={[
              { required: true, message: "Enter a password" },
              { min: 8, message: "Password must be at least 8 characters" },
            ]}
          >
            <Input.Password autoComplete="new-password" placeholder="At least 8 characters" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" block loading={submitting}>
              Register
            </Button>
          </Form.Item>
        </Form>
        <Typography.Text>
          Already have an account? <Link href="/login">Log in</Link>
        </Typography.Text>
      </Card>
    </Flex>
  );
}
