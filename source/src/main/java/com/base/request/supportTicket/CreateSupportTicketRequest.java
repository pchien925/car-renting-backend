package com.base.request.supportTicket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSupportTicketRequest {
    @NotBlank(message = "Title cannot be empty")
    private String title;

    private String description;

    private Long categoryId;

    private Long refTypeId;

    private Long refId;
}