package com.base.dto.booking;

import com.base.dto.car.CarDto;
import com.base.dto.user.UserDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class BookingDto {
    @JsonWebString
    private Long id;

    private Date startDate;

    private Date endDate;

    private String note;

    private Integer state;

    private Integer paymentStatus;

    private BigDecimal depositAmount;

    private BigDecimal discountAmount;

    private BigDecimal totalAmount;

    private UserDto renter;

    private CarDto car;
}

