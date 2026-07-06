package com.srt.todo.infrastructure.config;

import com.srt.todo.application.port.PasswordHasher;
import com.srt.todo.application.usecase.AuthenticateUser;
import com.srt.todo.application.usecase.AuthenticateUserInteractor;
import com.srt.todo.application.usecase.ChangePassword;
import com.srt.todo.application.usecase.ChangePasswordInteractor;
import com.srt.todo.application.usecase.CreateTodo;
import com.srt.todo.application.usecase.CreateTodoInteractor;
import com.srt.todo.application.usecase.DeleteTodo;
import com.srt.todo.application.usecase.DeleteTodoInteractor;
import com.srt.todo.application.usecase.GetProfile;
import com.srt.todo.application.usecase.GetProfileInteractor;
import com.srt.todo.application.usecase.GetTodo;
import com.srt.todo.application.usecase.GetTodoInteractor;
import com.srt.todo.application.usecase.ListTodos;
import com.srt.todo.application.usecase.ListTodosInteractor;
import com.srt.todo.application.usecase.RegisterUser;
import com.srt.todo.application.usecase.RegisterUserInteractor;
import com.srt.todo.application.usecase.ToggleTodoStatus;
import com.srt.todo.application.usecase.ToggleTodoStatusInteractor;
import com.srt.todo.application.usecase.UpdateProfile;
import com.srt.todo.application.usecase.UpdateProfileInteractor;
import com.srt.todo.application.usecase.UpdateTodo;
import com.srt.todo.application.usecase.UpdateTodoInteractor;
import com.srt.todo.domain.port.TodoRepository;
import com.srt.todo.domain.port.UserRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires application interactors as Spring beans, keeping framework concerns in infrastructure. */
@Configuration
public class UseCaseConfiguration {

  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  public CreateTodo createTodo(TodoRepository repository, Clock clock) {
    return new CreateTodoInteractor(repository, clock);
  }

  @Bean
  public GetTodo getTodo(TodoRepository repository) {
    return new GetTodoInteractor(repository);
  }

  @Bean
  public ListTodos listTodos(TodoRepository repository) {
    return new ListTodosInteractor(repository);
  }

  @Bean
  public UpdateTodo updateTodo(TodoRepository repository, Clock clock) {
    return new UpdateTodoInteractor(repository, clock);
  }

  @Bean
  public ToggleTodoStatus toggleTodoStatus(TodoRepository repository, Clock clock) {
    return new ToggleTodoStatusInteractor(repository, clock);
  }

  @Bean
  public DeleteTodo deleteTodo(TodoRepository repository) {
    return new DeleteTodoInteractor(repository);
  }

  @Bean
  public RegisterUser registerUser(UserRepository repository, PasswordHasher passwordHasher) {
    return new RegisterUserInteractor(repository, passwordHasher);
  }

  @Bean
  public AuthenticateUser authenticateUser(
      UserRepository repository, PasswordHasher passwordHasher) {
    return new AuthenticateUserInteractor(repository, passwordHasher);
  }

  @Bean
  public GetProfile getProfile(UserRepository repository) {
    return new GetProfileInteractor(repository);
  }

  @Bean
  public UpdateProfile updateProfile(UserRepository repository) {
    return new UpdateProfileInteractor(repository);
  }

  @Bean
  public ChangePassword changePassword(UserRepository repository, PasswordHasher passwordHasher) {
    return new ChangePasswordInteractor(repository, passwordHasher);
  }
}
