package com.base.request.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class UpdateReviewRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;

    @NotNull(message = "Booking id cannot be null")
    private Long bookingId;

    @NotNull(message = "Car rating cannot be null")
    @Min(value = 1, message = "Car rating must be between 1 and 5")
    @Max(value = 5, message = "Car rating must be between 1 and 5")
    private Integer carRating;

    @NotNull(message = "Owner rating cannot be null")
    @Min(value = 1, message = "Owner rating must be between 1 and 5")
    @Max(value = 5, message = "Owner rating must be between 1 and 5")
    private Integer ownerRating;

    @Size(max = 2000, message = "Comment must be less than or equal to 2000 characters")
    private String comment;

    private Integer status;
}

