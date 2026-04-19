package com.base.dto.carCalendarException;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class CarCalendarExceptionDto {
    @JsonWebString
    private Long id;

    private Date startDate;

    private Date endDate;

    private String reason;

    @JsonWebString
    private Long carId;
}

