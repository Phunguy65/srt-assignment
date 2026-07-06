package com.srt.todo.application.usecase;

import com.srt.todo.domain.model.User;
import java.util.UUID;

public interface GetProfile {

  User getById(UUID userId);
}
