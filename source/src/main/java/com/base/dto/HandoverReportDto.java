package com.base.dto;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class HandoverReportDto {
    @JsonWebString
    private Long id;

    private Integer reportType;

    private Integer odometer;

    private Integer fuelLevel;

    private String note;

    private Integer state;

    private List<HandoverImageDto> images;

    private List<HandoverFeeDto> fees;

    @JsonWebString
    private Long bookingId;

    private Date createdDate;
}

