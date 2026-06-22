package com.base.mapper;

import com.base.dto.supportTicket.SupportTicketDto;
import com.base.model.SupportTicket;
import com.base.request.supportTicket.CreateSupportTicketRequest;
import com.base.request.supportTicket.UpdateSupportTicketRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {CategoryMapper.class, SupportRefTypeMapper.class, UserMapper.class})
public interface SupportTicketMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "title", target = "title")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "state", target = "state")
    @Mapping(source = "category", target = "category", qualifiedByName = "fromEntityToCategoryDto")
    @Mapping(source = "refType", target = "refType", qualifiedByName = "fromEntityToSimpleSupportRefTypeDto")
    @Mapping(source = "refId", target = "refId")
    @Mapping(source = "creatorUser", target = "creatorUser", qualifiedByName = "fromUserToPublicDto")
    @Mapping(source = "assignedStaff", target = "assignedStaff", qualifiedByName = "fromUserToPublicDto")
    @Mapping(target = "createdDate", source = "createdDate")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToSupportTicketDto")
    SupportTicketDto fromEntityToSupportTicketDto(SupportTicket supportTicket);

    @IterableMapping(elementTargetType = SupportTicketDto.class, qualifiedByName = "fromEntityToSupportTicketDto")
    List<SupportTicketDto> fromEntityToSupportTicketDtoList(List<SupportTicket> supportTickets);

    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateRequestToEntity")
    SupportTicket fromCreateRequestToEntity(CreateSupportTicketRequest request);

    @Mapping(target = "title", source = "title")
    @Mapping(target = "description", source = "description")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUpdateRequestToEntity")
    void fromUpdateRequestToEntity(UpdateSupportTicketRequest request, @MappingTarget SupportTicket supportTicket);
}