package com.base.mapper;

import com.base.dto.transaction.TransactionDto;
import com.base.model.Transaction;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TransactionMapper {

    @BeanMapping(ignoreByDefault = true)
    @Named("toDto")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "booking.id", target = "bookingId")
    @Mapping(source = "type", target = "type")
    @Mapping(source = "direction", target = "direction")
    @Mapping(source = "state", target = "state")
    @Mapping(source = "gateway", target = "gateway")
    @Mapping(source = "amount", target = "amount")
    @Mapping(source = "gatewayTxnRef", target = "gatewayTxnRef")
    @Mapping(source = "gatewayTxnNo", target = "gatewayTxnNo")
    @Mapping(source = "gatewayBankCode", target = "gatewayBankCode")
    @Mapping(source = "responseCode", target = "gatewayResponseCode")
    @Mapping(source = "gatewayOrderInfo", target = "gatewayOrderInfo")
    @Mapping(source = "expiredAt", target = "expiredAt")
    @Mapping(source = "createdDate", target = "createdAt")
    TransactionDto toDto(Transaction entity);

    @IterableMapping(elementTargetType = TransactionDto.class, qualifiedByName = "toDto")
    List<TransactionDto> toDtoList(List<Transaction> entities);
}

