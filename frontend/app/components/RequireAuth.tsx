"use client";

import { useEffect } from "react";
import type { ReactNode } from "react";
import { useRouter } from "next/navigation";
import { Flex, Spin } from "antd";
import { useAuth } from "./AuthProvider";

/**
 * Client-side guard that renders its children only for an authenticated user.
 * While the session is being restored it shows a spinner; once resolved without a
 * user it redirects to the login screen.
 */
export default function RequireAuth({ children }: { children: ReactNode }) {
  const { user, initializing } = useAuth();
  const router = useRouter();

  useEffect(() => {
    if (!initializing && user === null) {
      router.replace("/login");
    }
  }, [initializing, user, router]);

  if (initializing || user === null) {
    return (
      <Flex align="center" justify="center" style={{ minHeight: "60vh" }}>
        <Spin size="large" />
      </Flex>
    );
  }

  return <>{children}</>;
}
