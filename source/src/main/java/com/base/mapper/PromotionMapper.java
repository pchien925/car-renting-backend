package com.base.mapper;

import com.base.dto.promotion.PromotionDto;
import com.base.model.Promotion;
import com.base.request.promotion.CreatePromotionRequest;
import com.base.request.promotion.UpdatePromotionRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PromotionMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "discountType", target = "discountType")
    @Mapping(source = "discountValue", target = "discountValue")
    @Mapping(source = "maxDiscount", target = "maxDiscount")
    @Mapping(source = "minOrderValue", target = "minOrderValue")
    @Mapping(source = "limitCoupon", target = "limitCoupon")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "bannerUrl", target = "bannerUrl")
    @Mapping(source = "state", target = "state")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createdBy", target = "createdBy")
    @Mapping(source = "createdDate", target = "createdDate")
    @Mapping(source = "modifiedBy", target = "modifiedBy")
    @Mapping(source = "modifiedDate", target = "modifiedDate")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToPromotionDto")
    PromotionDto fromEntityToPromotionDto(Promotion promotion);

    @IterableMapping(elementTargetType = PromotionDto.class, qualifiedByName = "fromEntityToPromotionDto")
    List<PromotionDto> fromEntitiesToPromotionDtoList(List<Promotion> promotions);

    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "discountType", target = "discountType")
    @Mapping(source = "discountValue", target = "discountValue")
    @Mapping(source = "maxDiscount", target = "maxDiscount")
    @Mapping(source = "minOrderValue", target = "minOrderValue")
    @Mapping(source = "limitCoupon", target = "limitCoupon")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "bannerUrl", target = "bannerUrl")
    @BeanMapping(ignoreByDefault = true)
    Promotion fromCreatePromotionRequestToPromotion(CreatePromotionRequest request);

    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "discountType", target = "discountType")
    @Mapping(source = "discountValue", target = "discountValue")
    @Mapping(source = "maxDiscount", target = "maxDiscount")
    @Mapping(source = "minOrderValue", target = "minOrderValue")
    @Mapping(source = "limitCoupon", target = "limitCoupon")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "bannerUrl", target = "bannerUrl")
    @Mapping(source = "status", target = "status")
    @BeanMapping(ignoreByDefault = true)
    void fromUpdatePromotionRequestToPromotion(UpdatePromotionRequest request, @MappingTarget Promotion promotion);
}


