package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.review.ReviewDto;
import com.base.model.criteria.ReviewCriteria;
import com.base.request.review.CreateReviewRequest;
import com.base.request.review.UpdateReviewRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReviewService {
    ReviewDto create(CreateReviewRequest request);

    ReviewDto update(UpdateReviewRequest request);

    ReviewDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<ReviewDto>> list(ReviewCriteria criteria, Pageable pageable);

    ResponseListDto<List<ReviewDto>> publicList(ReviewCriteria criteria, Pageable pageable);
}

