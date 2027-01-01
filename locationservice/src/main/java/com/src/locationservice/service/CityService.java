package com.src.locationservice.service;

import com.src.locationservice.dto.CityRequest;
import com.src.locationservice.dto.CityResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CityService {

    CityResponse createCity(CityRequest request);

    Page<CityResponse> getAllCities(Pageable pageable);

    CityResponse getCityById(Integer id);

    CityResponse updateCity(Integer id, CityRequest request);

    void deleteCity(Integer id);

    List<CityResponse> getCitiesByState(Integer stateId);

    CityResponse updateCityStatus(Integer id, Boolean isActive);

    List<CityResponse> createCities(List<@Valid CityRequest> requests);

    boolean isActiveCity(Integer cityId);

    boolean isValidCityForState(
            Integer cityId,
            Integer stateId
    );

    List<CityResponse> getCitiesByIds(List<Integer> ids);
}