package com.base.mapper;

import com.base.dto.setting.SettingDto;
import com.base.model.Setting;
import com.base.request.setting.CreateSettingRequest;
import com.base.request.setting.UpdateSettingRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SettingMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "groupName", target = "groupName")
    @Mapping(source = "keyName", target = "keyName")
    @Mapping(source = "valueData", target = "valueData")
    @Mapping(source = "dataType", target = "dataType")
    @Mapping(source = "isSystem", target = "isSystem")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToSettingDto")
    SettingDto fromEntityToSettingDto(Setting setting);

    @IterableMapping(elementTargetType = SettingDto.class, qualifiedByName = "fromEntityToSettingDto")
    List<SettingDto> fromEntityToSettingDtoList(List<Setting> settings);

    @Mapping(source = "groupName", target = "groupName")
    @Mapping(source = "keyName", target = "keyName")
    @Mapping(source = "valueData", target = "valueData")
    @Mapping(source = "dataType", target = "dataType")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateSettingRequestToEntity")
    Setting fromCreateSettingRequestToEntity(CreateSettingRequest request);

    @Mapping(source = "valueData", target = "valueData")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUpdateSettingRequestToEntity")
    void fromUpdateSettingRequestToEntity(UpdateSettingRequest request, @MappingTarget Setting setting);
}
