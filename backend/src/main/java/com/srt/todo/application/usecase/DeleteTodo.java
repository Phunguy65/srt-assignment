package com.srt.todo.application.usecase;

import java.util.UUID;

public interface DeleteTodo {

  void delete(UUID id, UUID ownerId);
}
