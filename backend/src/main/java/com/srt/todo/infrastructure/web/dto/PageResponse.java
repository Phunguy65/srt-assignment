package com.srt.todo.infrastructure.web.dto;

import java.util.List;

/** Stable pagination envelope decoupled from Spring's Page type. */
public record PageResponse<T>(
    List<T> content, int page, int size, long totalElements, int totalPages) {}
