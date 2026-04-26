package com.base.dto.bookingHistory;

import com.base.dto.user.UserDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class BookingHistoryDto {
    @JsonWebString
    private Long id;

    private Integer state;

    private String reason;

    private Date createdDate;

    private UserDto changeBy;
}

