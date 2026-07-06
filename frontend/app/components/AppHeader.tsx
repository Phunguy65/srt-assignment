"use client";

import { useRouter } from "next/navigation";
import { App, Button, Dropdown, Flex, Space, Typography } from "antd";
import { LogoutOutlined, UserOutlined } from "@ant-design/icons";
import type { MenuProps } from "antd";
import { useAuth } from "./AuthProvider";

/** Top navigation bar showing the current user with profile and logout actions. */
export default function AppHeader() {
  const { user, logout } = useAuth();
  const router = useRouter();
  const { message } = App.useApp();

  async function handleLogout() {
    try {
      await logout();
      router.replace("/login");
    } catch {
      message.error("Unable to log out. Please try again.");
    }
  }

  const menuItems: MenuProps["items"] = [
    {
      key: "profile",
      icon: <UserOutlined />,
      label: "Profile",
      onClick: () => router.push("/profile"),
    },
    {
      key: "logout",
      icon: <LogoutOutlined />,
      label: "Log out",
      onClick: handleLogout,
    },
  ];

  return (
    <Flex
      align="center"
      justify="space-between"
      style={{ padding: "12px 24px", borderBottom: "1px solid #f0f0f0" }}
    >
      <Typography.Title level={4} style={{ margin: 0 }}>
        Todo List
      </Typography.Title>
      <Dropdown menu={{ items: menuItems }} trigger={["click"]}>
        <Button type="text">
          <Space>
            <UserOutlined />
            {user?.displayName ?? "Account"}
          </Space>
        </Button>
      </Dropdown>
    </Flex>
  );
}
