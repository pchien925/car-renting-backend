package com.base.request.handoverReport;

import com.base.validation.ReportType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateHandoverReportRequest {
    @NotNull(message = "Report type is required")
    @ReportType(message = "Report type must be either PICKUP (1) or RETURN (2)")
    private Integer reportType;

    @NotNull(message = "Odometer is required")
    private Integer odometer;

    @NotNull(message = "Fuel level is required")
    private Integer fuelLevel;

    private String note;

    @NotNull(message = "Booking ID is required")
    private Long bookingId;

    private List<CreateHandoverImageRequest> images;

    @Valid
    private List<CreateHandoverFeeRequest> fees;
}
