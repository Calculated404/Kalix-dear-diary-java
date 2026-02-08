package com.kalix.diary.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PaginatedResponse<T> {
    private List<T> items;
    private long total;
    private int limit;
    private int offset;
    private boolean hasMore;
}
