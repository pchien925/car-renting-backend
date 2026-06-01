package com.base.request.handoverReport;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfirmHandoverReportRequest {
    @NotNull(message = "Handover report ID is required")
    private Long id;

    private String note;
}