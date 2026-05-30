package com.base.mapper;

import com.base.dto.review.ReviewDto;
import com.base.model.Review;
import com.base.request.review.CreateReviewRequest;
import com.base.request.review.UpdateReviewRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {BookingMapper.class})
public interface ReviewMapper {

    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToReviewDto")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "carRating", target = "carRating")
    @Mapping(source = "ownerRating", target = "ownerRating")
    @Mapping(source = "comment", target = "comment")
    @Mapping(source = "booking", target = "booking", qualifiedByName = "fromEntityToDetailDto")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createdDate", target = "createdDate")
    ReviewDto fromEntityToReviewDto(Review entity);

    @IterableMapping(elementTargetType = ReviewDto.class, qualifiedByName = "fromEntityToReviewDto")
    List<ReviewDto> fromEntityToReviewDtoList(List<Review> entities);

    @Mapping(source = "carRating", target = "carRating")
    @Mapping(source = "ownerRating", target = "ownerRating")
    @Mapping(source = "comment", target = "comment")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateRequestToEntity")
    Review fromCreateRequestToEntity(CreateReviewRequest request);

    @Mapping(source = "carRating", target = "carRating")
    @Mapping(source = "ownerRating", target = "ownerRating")
    @Mapping(source = "comment", target = "comment")
    @Mapping(source = "status", target = "status")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUpdateRequestToEntity")
    void fromUpdateRequestToEntity(UpdateReviewRequest request, @MappingTarget Review review);
}

