package com.srt.todo.application.usecase;

import com.srt.todo.application.command.AuthenticateUserCommand;
import com.srt.todo.domain.model.User;

public interface AuthenticateUser {

  User authenticate(AuthenticateUserCommand command);
}
