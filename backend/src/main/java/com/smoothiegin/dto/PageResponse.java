package com.smoothiegin.dto;

import java.util.List;

/** One page of results. {@code page} is 1-based. */
public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {
}
