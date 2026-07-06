"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { App, Button, Card, Flex, Form, Input, Space, Typography } from "antd";
import { ApiError, authApi } from "@/lib/api";
import type { ChangePasswordRequest, UpdateProfileRequest } from "@/lib/types";
import RequireAuth from "../components/RequireAuth";
import AppHeader from "../components/AppHeader";
import { useAuth } from "../components/AuthProvider";

function ProfileContent() {
  const { user, setUser } = useAuth();
  const router = useRouter();
  const { message } = App.useApp();
  const [savingProfile, setSavingProfile] = useState(false);
  const [changingPassword, setChangingPassword] = useState(false);
  const [passwordForm] = Form.useForm<ChangePasswordRequest>();

  async function handleUpdateProfile(values: UpdateProfileRequest) {
    setSavingProfile(true);
    try {
      const updated = await authApi.updateProfile(values);
      setUser(updated);
      message.success("Profile updated.");
    } catch (error) {
      message.error(error instanceof ApiError ? error.message : "Unable to update profile.");
    } finally {
      setSavingProfile(false);
    }
  }

  async function handleChangePassword(values: ChangePasswordRequest) {
    setChangingPassword(true);
    try {
      await authApi.changePassword(values);
      passwordForm.resetFields();
      message.success("Password changed.");
    } catch (error) {
      const description =
        error instanceof ApiError
          ? error.status === 401
            ? "Your current password is incorrect."
            : error.message
          : "Unable to change password.";
      message.error(description);
    } finally {
      setChangingPassword(false);
    }
  }

  return (
    <Flex vertical align="center" style={{ padding: "24px 16px" }}>
      <Space direction="vertical" size="large" style={{ width: "100%", maxWidth: 480 }}>
        <Button type="link" style={{ paddingLeft: 0 }} onClick={() => router.push("/")}>
          Back to todos
        </Button>
        <Card title="Profile">
          <Typography.Paragraph>
            <strong>Email:</strong> {user?.email}
          </Typography.Paragraph>
          <Typography.Paragraph>
            <strong>Username:</strong> {user?.username}
          </Typography.Paragraph>
          <Form
            layout="vertical"
            initialValues={{ displayName: user?.displayName }}
            onFinish={handleUpdateProfile}
            disabled={savingProfile}
          >
            <Form.Item
              label="Display name"
              name="displayName"
              rules={[
                { required: true, message: "Enter a display name" },
                { max: 100, message: "Display name must not exceed 100 characters" },
              ]}
            >
              <Input />
            </Form.Item>
            <Form.Item>
              <Button type="primary" htmlType="submit" loading={savingProfile}>
                Save profile
              </Button>
            </Form.Item>
          </Form>
        </Card>
        <Card title="Change password">
          <Form
            form={passwordForm}
            layout="vertical"
            onFinish={handleChangePassword}
            disabled={changingPassword}
          >
            <Form.Item
              label="Current password"
              name="currentPassword"
              rules={[{ required: true, message: "Enter your current password" }]}
            >
              <Input.Password autoComplete="current-password" />
            </Form.Item>
            <Form.Item
              label="New password"
              name="newPassword"
              rules={[
                { required: true, message: "Enter a new password" },
                { min: 8, message: "New password must be at least 8 characters" },
              ]}
            >
              <Input.Password autoComplete="new-password" />
            </Form.Item>
            <Form.Item>
              <Button type="primary" htmlType="submit" loading={changingPassword}>
                Change password
              </Button>
            </Form.Item>
          </Form>
        </Card>
      </Space>
    </Flex>
  );
}

export default function ProfilePage() {
  return (
    <RequireAuth>
      <AppHeader />
      <ProfileContent />
    </RequireAuth>
  );
}
