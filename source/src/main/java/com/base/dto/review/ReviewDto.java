package com.base.dto.review;

import com.base.dto.booking.BookingDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class ReviewDto {
    @JsonWebString
    private Long id;

    private Integer carRating;

    private Integer ownerRating;

    private String comment;


    private BookingDto booking;

    private Integer status;

    private Date createdDate;
}

