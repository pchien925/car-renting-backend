package com.base.mapper;

import com.base.dto.coupon.CouponDto;
import com.base.model.Coupon;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {PromotionMapper.class, UserMapper.class})
public interface CouponMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "code", target = "code")
    @Mapping(source = "promotion", target = "promotion" ,qualifiedByName = "fromEntityToPromotionDto")
    @Mapping(source = "user", target = "user", qualifiedByName = "fromUserToSimpleDto")
    @Mapping(source = "isUsed", target = "isUsed")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createdBy", target = "createdBy")
    @Mapping(source = "createdDate", target = "createdDate")
    @Mapping(source = "modifiedBy", target = "modifiedBy")
    @Mapping(source = "modifiedDate", target = "modifiedDate")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToCouponDto")
    CouponDto fromEntityToCouponDto(Coupon coupon);

    @IterableMapping(elementTargetType = CouponDto.class, qualifiedByName = "fromEntityToCouponDto")
    List<CouponDto> fromEntitiesToCouponDtoList(List<Coupon> coupons);
}


