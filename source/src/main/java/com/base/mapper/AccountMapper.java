package com.base.mapper;

import com.base.dto.account.AccountDto;
import com.base.model.Account;
import com.base.request.account.CreateAccountRequest;
import com.base.request.user.CreateUserRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AccountMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "username", target = "username")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "isSuperAdmin", target = "isSuperAdmin")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromAccountToDto")
    AccountDto fromAccountToDto(Account account);

    @IterableMapping(elementTargetType = AccountDto.class, qualifiedByName = "fromAccountToDto")
    List<AccountDto> fromEntityToAccountDtoList(List<Account> accounts);

    @Mapping(source = "username", target = "username")
    @Mapping(source = "email", target = "email")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateAccountRequestToEntity")
    Account fromCreateRequestToEntity(CreateAccountRequest request);

    @Mapping(source = "username", target = "username")
    @Mapping(source = "email", target = "email")
    @Mapping(target = "password", ignore = true)
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateUserRequestToEntity")
    Account fromCreateUserRequestToAccount(CreateUserRequest request);
}
