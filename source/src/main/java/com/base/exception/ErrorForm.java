package com.base.exception;

import lombok.*;

@Getter
@Setter
@Builder
public class ErrorForm {
    private String field;
    private String message;
}
