package com.minibank.controller.shared.api;

/**
 * Pagination block per API Contract §1.5.
 *
 * @param page          zero-based page index
 * @param size          page size requested
 * @param totalElements total matching elements across all pages
 * @param totalPages    total number of pages with the given {@code size}
 */
public record Pagination(int page, int size, long totalElements, int totalPages) {
}
