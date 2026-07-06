package com.srt.todo.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.srt.todo.application.usecase.CreateTodo;
import com.srt.todo.application.usecase.DeleteTodo;
import com.srt.todo.application.usecase.GetTodo;
import com.srt.todo.application.usecase.ListTodos;
import com.srt.todo.application.usecase.ToggleTodoStatus;
import com.srt.todo.application.usecase.UpdateTodo;
import com.srt.todo.domain.exception.TodoNotFoundException;
import com.srt.todo.domain.model.Priority;
import com.srt.todo.domain.model.Todo;
import com.srt.todo.domain.port.PageResult;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private CreateTodo createTodo;
  @MockitoBean private GetTodo getTodo;
  @MockitoBean private ListTodos listTodos;
  @MockitoBean private UpdateTodo updateTodo;
  @MockitoBean private ToggleTodoStatus toggleTodoStatus;
  @MockitoBean private DeleteTodo deleteTodo;

  @Test
  void listReturnsPageEnvelope() throws Exception {
    when(listTodos.list(any())).thenReturn(new PageResult<>(List.of(sampleTodo()), 0, 10, 1, 1));

    mockMvc
        .perform(get("/api/todos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.page").value(0))
        .andExpect(jsonPath("$.size").value(10))
        .andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.totalPages").value(1));
  }

  @Test
  void createReturns201WithBody() throws Exception {
    when(createTodo.create(any())).thenReturn(sampleTodo());

    mockMvc
        .perform(
            post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Buy milk\",\"priority\":\"LOW\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.title").value("Sample task"));
  }

  @Test
  void createWithBlankTitleReturns400WithFieldError() throws Exception {
    mockMvc
        .perform(
            post("/api/todos").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.fieldErrors[0].field").value("title"));
  }

  @Test
  void createWithTooLongTitleReturns400() throws Exception {
    String longTitle = "a".repeat(201);
    mockMvc
        .perform(
            post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"" + longTitle + "\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.fieldErrors[0].field").value("title"));
  }

  @Test
  void createWithInvalidPriorityReturns400() throws Exception {
    mockMvc
        .perform(
            post("/api/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Task\",\"priority\":\"URGENT\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void getByIdReturns404WhenMissing() throws Exception {
    UUID id = UUID.randomUUID();
    when(getTodo.getById(id)).thenThrow(new TodoNotFoundException(id));

    mockMvc
        .perform(get("/api/todos/" + id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void toggleReturnsUpdatedTodo() throws Exception {
    Todo todo = sampleTodo();
    when(toggleTodoStatus.toggle(todo.getId())).thenReturn(todo);

    mockMvc
        .perform(patch("/api/todos/" + todo.getId() + "/status"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(todo.getId().toString()));
  }

  @Test
  void deleteReturns204() throws Exception {
    UUID id = UUID.randomUUID();

    mockMvc.perform(delete("/api/todos/" + id)).andExpect(status().isNoContent());
  }

  @Test
  void deleteReturns404WhenMissing() throws Exception {
    UUID id = UUID.randomUUID();
    doThrow(new TodoNotFoundException(id)).when(deleteTodo).delete(id);

    mockMvc
        .perform(delete("/api/todos/" + id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  private static Todo sampleTodo() {
    return Todo.restore(
        UUID.randomUUID(),
        "Sample task",
        "desc",
        com.srt.todo.domain.model.TodoStatus.TODO,
        Priority.MEDIUM,
        null,
        Instant.parse("2026-01-01T00:00:00Z"),
        Instant.parse("2026-01-01T00:00:00Z"));
  }
}
