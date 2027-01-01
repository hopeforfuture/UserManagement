package com.src.locationservice.service.impl;

import com.src.locationservice.dao.CityRepository;
import com.src.locationservice.dao.StateRepository;
import com.src.locationservice.dto.CityRequest;
import com.src.locationservice.dto.CityResponse;
import com.src.locationservice.exception.DuplicateResourceException;
import com.src.locationservice.exception.ResourceNotFoundException;
import com.src.locationservice.model.City;
import com.src.locationservice.model.State;
import com.src.locationservice.service.CityService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;
    private final StateRepository stateRepository;

    @Override
    public CityResponse createCity(CityRequest request) {

        State state = getState(request.getStateId());

        checkDuplicateCity(
                request.getName(),
                request.getStateId(),
                null
        );

        City city = City.builder()
                .name(request.getName().trim())
                .state(state)
                .isActive(
                        request.getIsActive() != null
                                ? request.getIsActive()
                                : true
                )
                .build();

        City savedCity = cityRepository.save(city);

        return mapToResponse(savedCity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CityResponse> getAllCities(Pageable pageable) {

        return cityRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CityResponse getCityById(Integer id) {

        City city = getCity(id);

        return mapToResponse(city);
    }

    @Override
    public CityResponse updateCity(
            Integer id,
            CityRequest request
    ) {

        City city = getCity(id);

        State state = getState(request.getStateId());

        checkDuplicateCity(
                request.getName(),
                request.getStateId(),
                id
        );

        city.setName(request.getName().trim());
        city.setState(state);

        if (request.getIsActive() != null) {
            city.setIsActive(request.getIsActive());
        }

        City updatedCity = cityRepository.save(city);

        return mapToResponse(updatedCity);
    }

    @Override
    public void deleteCity(Integer id) {

        City city = getCity(id);

        cityRepository.delete(city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CityResponse> getCitiesByState(Integer stateId) {

        // Ensure that the state exists.
        getState(stateId);

        return cityRepository.findByState_IdOrderByNameAsc(stateId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public CityResponse updateCityStatus(
            Integer id,
            Boolean isActive
    ) {

        if (isActive == null) {
            throw new IllegalArgumentException(
                    "isActive must not be null"
            );
        }

        City city = getCity(id);
        city.setIsActive(isActive);

        return mapToResponse(cityRepository.save(city));
    }

    private City getCity(Integer id) {

        return cityRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "City not found with ID: " + id
                        )
                );
    }

    private State getState(Integer stateId) {

        return stateRepository.findById(stateId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "State not found with ID: " + stateId
                        )
                );
    }

    private void checkDuplicateCity(
            String name,
            Integer stateId,
            Integer cityId
    ) {

        boolean duplicate;

        if (cityId == null) {
            duplicate =
                    cityRepository.existsByNameIgnoreCaseAndState_Id(
                            name.trim(),
                            stateId
                    );
        } else {
            duplicate =
                    cityRepository
                            .existsByNameIgnoreCaseAndState_IdAndIdNot(
                                    name.trim(),
                                    stateId,
                                    cityId
                            );
        }

        if (duplicate) {
            throw new DuplicateResourceException(
                    "City '" + name.trim()
                            + "' already exists in state ID "
                            + stateId
            );
        }
    }

    @Override
    public List<CityResponse> createCities(
            List<@Valid CityRequest> requests
    ) {

        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException(
                    "City list must not be empty"
            );
        }

        List<City> cities = new ArrayList<>();

        for (CityRequest request : requests) {

            State state = getState(request.getStateId());

            checkDuplicateCity(
                    request.getName(),
                    request.getStateId(),
                    null
            );

            City city = City.builder()
                    .name(request.getName().trim())
                    .state(state)
                    .isActive(
                            request.getIsActive() != null
                                    ? request.getIsActive()
                                    : true
                    )
                    .build();

            cities.add(city);
        }

        return cityRepository.saveAll(cities)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public boolean isActiveCity(Integer cityId) {

        return cityRepository.findById(cityId)
                .map(city -> Boolean.TRUE.equals(city.getIsActive()))
                .orElse(false);
    }

    @Override
    public boolean isValidCityForState(
            Integer cityId,
            Integer stateId
    ) {
        return cityRepository.existsByIdAndState_IdAndIsActiveTrue(
                cityId,
                stateId
        );
    }

    @Override
    public List<CityResponse> getCitiesByIds(List<Integer> ids) {

        return cityRepository.findAllById(ids)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private CityResponse mapToResponse(City city) {

        return CityResponse.builder()
                .id(city.getId())
                .name(city.getName())
                .isActive(city.getIsActive())
                .stateId(city.getState().getId())
                .stateName(city.getState().getName())
                .build();
    }
}