package com.srt.todo.application.usecase;

import com.srt.todo.application.command.RegisterUserCommand;
import com.srt.todo.domain.model.User;

public interface RegisterUser {

  User register(RegisterUserCommand command);
}
