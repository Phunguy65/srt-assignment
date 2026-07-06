import RequireAuth from "./components/RequireAuth";
import AppHeader from "./components/AppHeader";
import TodoManager from "./components/TodoManager";

export default function Home() {
  return (
    <RequireAuth>
      <AppHeader />
      <main style={{ padding: "24px 16px" }}>
        <TodoManager />
      </main>
    </RequireAuth>
  );
}
