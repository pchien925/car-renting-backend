package com.base.dto.car;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class UnavailableDateDto {
    private Date startDate;
    private Date endDate;
    private String type; //"BOOKING", "EXCEPTION"
}

