"use client";

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import type { ReactNode } from "react";
import { authApi, setOnAuthExpired } from "@/lib/api";
import type { LoginRequest, RegisterRequest, User } from "@/lib/types";

interface AuthContextValue {
  user: User | null;
  initializing: boolean;
  login: (credentials: LoginRequest) => Promise<void>;
  register: (payload: RegisterRequest) => Promise<void>;
  logout: () => Promise<void>;
  setUser: (user: User) => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [initializing, setInitializing] = useState(true);

  useEffect(() => {
    let active = true;
    async function restoreSession() {
      const refreshed = await authApi.refresh();
      if (!active) {
        return;
      }
      if (refreshed) {
        try {
          const profile = await authApi.getProfile();
          if (active) {
            setUser(profile);
          }
        } catch {
          if (active) {
            setUser(null);
          }
        }
      }
      if (active) {
        setInitializing(false);
      }
    }
    void restoreSession();
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => setOnAuthExpired(() => setUser(null)), []);

  const login = useCallback(async (credentials: LoginRequest) => {
    await authApi.login(credentials);
    const profile = await authApi.getProfile();
    setUser(profile);
  }, []);

  const register = useCallback(async (payload: RegisterRequest) => {
    await authApi.register(payload);
    await authApi.login({ identifier: payload.email, password: payload.password });
    const profile = await authApi.getProfile();
    setUser(profile);
  }, []);

  const logout = useCallback(async () => {
    await authApi.logout();
    setUser(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({ user, initializing, login, register, logout, setUser }),
    [user, initializing, login, register, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (context === null) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
