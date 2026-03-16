package com.base.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseListDto<T> {
    private T content;
    private Long totalElements;
    private Integer totalPages;
}
