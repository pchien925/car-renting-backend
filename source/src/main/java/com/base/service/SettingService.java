package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.setting.SettingDto;
import com.base.model.criteria.SettingCriteria;
import com.base.request.setting.CreateSettingRequest;
import com.base.request.setting.UpdateSettingRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SettingService {
    SettingDto create(CreateSettingRequest request);

    SettingDto update(UpdateSettingRequest request);

    SettingDto getById(Long id);

    SettingDto getByKey(String key);

    void delete(Long id);

    ResponseListDto<List<SettingDto>> list(SettingCriteria criteria, Pageable pageable);

    ResponseListDto<List<SettingDto>> publicList(SettingCriteria criteria, Pageable pageable);
}
