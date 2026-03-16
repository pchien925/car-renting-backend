package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.location.LocationDto;
import com.base.model.criteria.LocationCriteria;
import com.base.request.location.CreateLocationRequest;
import com.base.request.location.UpdateLocationRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LocationService {
    LocationDto create(CreateLocationRequest request);

    LocationDto update(UpdateLocationRequest request);

    LocationDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<LocationDto>> list(LocationCriteria criteria, Pageable pageable);

    ResponseListDto<List<LocationDto>> autoComplete(LocationCriteria criteria);
}
