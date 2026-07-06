package com.srt.todo.infrastructure.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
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
import com.srt.todo.infrastructure.security.CurrentUserResolver;
import com.srt.todo.infrastructure.security.SecurityConfig;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TodoController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class TodoControllerTest {

  private static final UUID OWNER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

  @Autowired private MockMvc mockMvc;

  @MockitoBean private CreateTodo createTodo;
  @MockitoBean private GetTodo getTodo;
  @MockitoBean private ListTodos listTodos;
  @MockitoBean private UpdateTodo updateTodo;
  @MockitoBean private ToggleTodoStatus toggleTodoStatus;
  @MockitoBean private DeleteTodo deleteTodo;
  @MockitoBean private CurrentUserResolver currentUserResolver;
  @MockitoBean private JwtDecoder jwtDecoder;

  @BeforeEach
  void setUp() {
    when(currentUserResolver.requireCurrentUserId()).thenReturn(OWNER_ID);
  }

  @Test
  void listRequiresAuthentication() throws Exception {
    mockMvc.perform(get("/api/todos")).andExpect(status().isUnauthorized());
  }

  @Test
  void listReturnsPageEnvelope() throws Exception {
    when(listTodos.list(any())).thenReturn(new PageResult<>(List.of(sampleTodo()), 0, 10, 1, 1));

    mockMvc
        .perform(get("/api/todos").with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString()))))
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
                .with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Buy milk\",\"priority\":\"LOW\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.title").value("Sample task"));
  }

  @Test
  void createWithBlankTitleReturns400WithFieldError() throws Exception {
    mockMvc
        .perform(
            post("/api/todos")
                .with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\"}"))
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
                .with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString())))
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
                .with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Task\",\"priority\":\"URGENT\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void getByIdReturns404WhenNotOwnedOrMissing() throws Exception {
    UUID id = UUID.randomUUID();
    when(getTodo.getByIdForOwner(id, OWNER_ID)).thenThrow(new TodoNotFoundException(id));

    mockMvc
        .perform(
            get("/api/todos/" + id)
                .with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString()))))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void toggleReturnsUpdatedTodo() throws Exception {
    Todo todo = sampleTodo();
    when(toggleTodoStatus.toggle(todo.getId(), OWNER_ID)).thenReturn(todo);

    mockMvc
        .perform(
            patch("/api/todos/" + todo.getId() + "/status")
                .with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString()))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(todo.getId().toString()));
  }

  @Test
  void deleteReturns204() throws Exception {
    UUID id = UUID.randomUUID();

    mockMvc
        .perform(
            delete("/api/todos/" + id)
                .with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString()))))
        .andExpect(status().isNoContent());
  }

  @Test
  void deleteReturns404WhenNotOwnedOrMissing() throws Exception {
    UUID id = UUID.randomUUID();
    doThrow(new TodoNotFoundException(id)).when(deleteTodo).delete(id, OWNER_ID);

    mockMvc
        .perform(
            delete("/api/todos/" + id)
                .with(jwt().jwt(builder -> builder.subject(OWNER_ID.toString()))))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  private static Todo sampleTodo() {
    return Todo.restore(
        UUID.randomUUID(),
        OWNER_ID,
        "Sample task",
        "desc",
        com.srt.todo.domain.model.TodoStatus.TODO,
        Priority.MEDIUM,
        null,
        Instant.parse("2026-01-01T00:00:00Z"),
        Instant.parse("2026-01-01T00:00:00Z"));
  }
}
