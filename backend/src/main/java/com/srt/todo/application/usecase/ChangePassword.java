package com.srt.todo.application.usecase;

import com.srt.todo.application.command.ChangePasswordCommand;

public interface ChangePassword {

  void change(ChangePasswordCommand command);
}
