package com.base.mapper;

import com.base.dto.booking.BookingDto;
import com.base.model.Booking;
import com.base.request.booking.CreateBookingRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {UserMapper.class, CarMapper.class})
public interface BookingMapper {

    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToListDto")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "note", target = "note")
    @Mapping(source = "state", target = "state")
    @Mapping(source = "paymentStatus", target = "paymentStatus")
    @Mapping(source = "depositAmount", target = "depositAmount")
    @Mapping(source = "totalAmount", target = "totalAmount")
    @Mapping(source = "renter", target = "renter", qualifiedByName = "fromUserToSimpleDto")
    @Mapping(source = "car", target = "car", qualifiedByName = "fromEntityToListDto")
    BookingDto fromEntityToListDto(Booking entity);

    @IterableMapping(elementTargetType = BookingDto.class, qualifiedByName = "fromEntityToListDto")
    List<BookingDto> fromEntityToListDtoList(List<Booking> entities);

    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToDetailDto")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "note", target = "note")
    @Mapping(source = "state", target = "state")
    @Mapping(source = "paymentStatus", target = "paymentStatus")
    @Mapping(source = "depositAmount", target = "depositAmount")
    @Mapping(source = "totalAmount", target = "totalAmount")
    @Mapping(source = "discountAmount", target = "discountAmount")
    @Mapping(source = "renter", target = "renter", qualifiedByName = "fromUserToSimpleDto")
    @Mapping(source = "car", target = "car", qualifiedByName = "fromEntityToDetailDto")
    BookingDto fromEntityToDetailDto(Booking entity);

    @Mapping(target = "car", ignore = true)
    @Mapping(target = "renter", ignore = true)
    @Mapping(target = "coupon", ignore = true)
    @Mapping(target = "discountAmount", ignore = true)
    @Mapping(target = "state", ignore = true)
    @Mapping(target = "paymentStatus", ignore = true)
    @Mapping(target = "depositAmount", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "status", ignore = true)
    Booking fromCreateRequestToEntity(CreateBookingRequest request);
}

