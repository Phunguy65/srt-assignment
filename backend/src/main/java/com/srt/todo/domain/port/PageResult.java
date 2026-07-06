package com.srt.todo.domain.port;

import java.util.List;

/** Framework-agnostic paginated result carrying content plus paging metadata. */
public record PageResult<T>(
    List<T> content, int page, int size, long totalElements, int totalPages) {}
