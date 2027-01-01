package com.src.locationservice.service.impl;

import com.src.locationservice.dao.CityRepository;
import com.src.locationservice.dao.StateRepository;
import com.src.locationservice.dto.StateRequest;
import com.src.locationservice.dto.StateResponse;
import com.src.locationservice.exception.DuplicateResourceException;
import com.src.locationservice.exception.ResourceNotFoundException;
import com.src.locationservice.model.City;
import com.src.locationservice.model.State;
import com.src.locationservice.service.StateService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StateServiceImpl implements StateService {

    private final StateRepository stateRepository;
    private final CityRepository cityRepository;

    @Override
    public StateResponse createState(StateRequest request) {

        String name = request.getName().trim();

        if (stateRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException(
                    "State already exists: " + name
            );
        }

        State state = new State();
        state.setName(name);
        state.setIsActive(
                request.getIsActive() != null
                        ? request.getIsActive()
                        : true
        );

        State savedState = stateRepository.save(state);

        return mapToResponse(savedState);
    }

    @Override
    @Transactional(readOnly = true)
    public StateResponse getStateById(Integer id) {

        State state = findStateById(id);

        return mapToResponse(state);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StateResponse> getAllStates(Pageable pageable) {

        return stateRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public StateResponse updateState(
            Integer id,
            StateRequest request
    ) {
        State state = findStateById(id);

        String name = request.getName().trim();

        // Check duplicate state name
        if (stateRepository.existsByNameIgnoreCaseAndIdNot(
                name, id)) {
            throw new DuplicateResourceException(
                    "Another state already exists with name: " + name
            );
        }

        state.setName(name);

        if (request.getIsActive() != null) {
            state.setIsActive(request.getIsActive());
        }

        // Update capital city
        if (request.getCapitalCityId() != null) {

            City capitalCity = cityRepository
                    .findById(request.getCapitalCityId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Capital city not found with id: "
                                            + request.getCapitalCityId()
                            )
                    );

            // Validate that the city belongs to this state
            if (!capitalCity.getState().getId().equals(state.getId())) {
                throw new IllegalArgumentException(
                        "Capital city must belong to the selected state"
                );
            }

            state.setCapitalCity(capitalCity);
        } else {
            state.setCapitalCity(null);
        }

        State updatedState = stateRepository.save(state);

        return mapToResponse(updatedState);
    }

    @Override
    public void deleteState(Integer id) {

        State state = findStateById(id);

        stateRepository.delete(state);
    }

    private State findStateById(Integer id) {
        return stateRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "State not found with id: " + id
                        )
                );
    }

    // Retrieve all active states without pagination
    @Override
    @Transactional(readOnly = true)
    public List<StateResponse> getAllActiveStates() {

        return stateRepository.findByIsActiveTrueOrderByNameAsc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActiveState(Integer id) {

        return stateRepository.existsByIdAndIsActiveTrue(id);
    }

    @Override
    public List<StateResponse> getStatesByIds(List<Integer> ids) {

        return stateRepository.findAllById(ids)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private StateResponse mapToResponse(State state) {

        return StateResponse.builder()
                .id(state.getId())
                .name(state.getName())
                .isActive(state.getIsActive())
                .build();
    }
}