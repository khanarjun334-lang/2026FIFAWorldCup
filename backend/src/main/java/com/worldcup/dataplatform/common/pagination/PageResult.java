package com.worldcup.dataplatform.common.pagination;

import java.util.List;

public record PageResult<T>(
        int page,
        int pageSize,
        long total,
        List<T> list
) {

    public static <T> PageResult<T> of(int page, int pageSize, long total, List<T> list) {
        return new PageResult<>(page, pageSize, total, List.copyOf(list));
    }
}
