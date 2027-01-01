package com.src.locationservice.service;

import com.src.locationservice.dto.StateRequest;
import com.src.locationservice.dto.StateResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StateService {

    StateResponse createState(StateRequest request);

    StateResponse getStateById(Integer id);

    Page<StateResponse> getAllStates(Pageable pageable);

    StateResponse updateState(Integer id, StateRequest request);

    void deleteState(Integer id);

    // Retrieve all active states without pagination
    List<StateResponse> getAllActiveStates();

    boolean isActiveState(Integer id);

    List<StateResponse> getStatesByIds(List<Integer> ids);
}