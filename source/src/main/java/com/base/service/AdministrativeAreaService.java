package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.administrativeArea.AdministrativeAreaDto;
import com.base.model.criteria.AdministrativeAreaCriteria;
import com.base.request.administrativeArea.CreateAdministrativeAreaRequest;
import com.base.request.administrativeArea.GetOrCreateAdministrativeAreaRequest;
import com.base.request.administrativeArea.UpdateAdministrativeAreaRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdministrativeAreaService {
    AdministrativeAreaDto create(CreateAdministrativeAreaRequest request);

    AdministrativeAreaDto update(UpdateAdministrativeAreaRequest request);

    AdministrativeAreaDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<AdministrativeAreaDto>> list(AdministrativeAreaCriteria criteria, Pageable pageable);

    ResponseListDto<List<AdministrativeAreaDto>> autoComplete(AdministrativeAreaCriteria criteria);

    AdministrativeAreaDto getOrCreate(GetOrCreateAdministrativeAreaRequest request);
}
