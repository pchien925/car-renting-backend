package com.base.mapper;

import com.base.dto.bookingHistory.BookingHistoryDto;
import com.base.model.BookingHistory;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {UserMapper.class})
public interface BookingHistoryMapper {

    @Mapping(source = "changeBy", target = "changeBy", qualifiedByName = "fromUserToSimpleDto")
    @Named("fromEntityToDto")
    BookingHistoryDto fromEntityToDto(BookingHistory entity);

    @IterableMapping(elementTargetType = BookingHistoryDto.class, qualifiedByName = "fromEntityToDto")
    List<BookingHistoryDto> fromEntityToDtoList(List<BookingHistory> entities);
}

