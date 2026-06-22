package com.base.request.supportTicket;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketIdRequest {
    @NotNull(message = "Id cannot be empty")
    private Long id;
}