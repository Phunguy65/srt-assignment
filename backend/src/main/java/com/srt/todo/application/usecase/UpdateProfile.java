package com.srt.todo.application.usecase;

import com.srt.todo.application.command.UpdateProfileCommand;
import com.srt.todo.domain.model.User;

public interface UpdateProfile {

  User update(UpdateProfileCommand command);
}
