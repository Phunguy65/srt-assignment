"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { App, Button, Card, Flex, Form, Input, Typography } from "antd";
import { ApiError } from "@/lib/api";
import type { LoginRequest } from "@/lib/types";
import { useAuth } from "../components/AuthProvider";

export default function LoginPage() {
  const { user, initializing, login } = useAuth();
  const router = useRouter();
  const { message } = App.useApp();
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!initializing && user !== null) {
      router.replace("/");
    }
  }, [initializing, user, router]);

  async function handleSubmit(values: LoginRequest) {
    setSubmitting(true);
    try {
      await login(values);
      router.replace("/");
    } catch (error) {
      const description =
        error instanceof ApiError
          ? error.status === 401
            ? "Invalid credentials. Check your email/username and password."
            : error.message
          : "Unable to log in. Please try again.";
      message.error(description);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Flex align="center" justify="center" style={{ minHeight: "100vh", padding: 16 }}>
      <Card style={{ width: "100%", maxWidth: 400 }}>
        <Typography.Title level={3} style={{ marginTop: 0 }}>
          Log in
        </Typography.Title>
        <Form layout="vertical" onFinish={handleSubmit} disabled={submitting}>
          <Form.Item
            label="Email or username"
            name="identifier"
            rules={[{ required: true, message: "Enter your email or username" }]}
          >
            <Input autoComplete="username" placeholder="you@example.com" />
          </Form.Item>
          <Form.Item
            label="Password"
            name="password"
            rules={[{ required: true, message: "Enter your password" }]}
          >
            <Input.Password autoComplete="current-password" placeholder="Your password" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" block loading={submitting}>
              Log in
            </Button>
          </Form.Item>
        </Form>
        <Typography.Text>
          Need an account? <Link href="/register">Register</Link>
        </Typography.Text>
      </Card>
    </Flex>
  );
}
