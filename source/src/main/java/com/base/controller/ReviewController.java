package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.review.ReviewDto;
import com.base.model.criteria.ReviewCriteria;
import com.base.request.review.CreateReviewRequest;
import com.base.request.review.UpdateReviewRequest;
import com.base.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class ReviewController extends ABasicController {
    private final ReviewService reviewService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('REV_C')")
    public ApiResponse<ReviewDto> create(@Valid @RequestBody CreateReviewRequest request) {
        return makeSuccessResponse(reviewService.create(request), "Create review successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('REV_V')")
    public ApiResponse<ReviewDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(reviewService.getById(id), "Get review successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('REV_U')")
    public ApiResponse<ReviewDto> update(@Valid @RequestBody UpdateReviewRequest request) {
        return makeSuccessResponse(reviewService.update(request), "Update review successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('REV_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        reviewService.delete(id);
        return makeSuccessResponse("Delete review successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('REV_L')")
    public ApiResponse<ResponseListDto<List<ReviewDto>>> list(ReviewCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(reviewService.list(criteria, pageable), "Get review list successfully");
    }

    @GetMapping(value = "/public-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<ReviewDto>>> publicList(ReviewCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(reviewService.publicList(criteria, pageable), "Get public review list successfully");
    }
}

