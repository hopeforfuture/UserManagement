package com.src.locationservice.controller;

import com.src.locationservice.dto.StateRequest;
import com.src.locationservice.dto.StateResponse;
import com.src.locationservice.service.StateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/states")
@RequiredArgsConstructor
public class StateController {

    private final StateService stateService;

    @PostMapping
    public ResponseEntity<StateResponse> createState(
            @Valid @RequestBody StateRequest request) {

        StateResponse response = stateService.createState(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StateResponse> getStateById(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                stateService.getStateById(id)
        );
    }

    @GetMapping
    public ResponseEntity<Page<StateResponse>> getAllStates(
            @PageableDefault(
                    size = 10,
                    sort = "name",
                    direction = Sort.Direction.ASC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                stateService.getAllStates(pageable)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<StateResponse> updateState(
            @PathVariable Integer id,
            @Valid @RequestBody StateRequest request) {

        return ResponseEntity.ok(
                stateService.updateState(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteState(
            @PathVariable Integer id) {

        stateService.deleteState(id);

        return ResponseEntity.ok(
                Map.of("message", "State deleted successfully")
        );
    }

    @GetMapping("/active")
    public ResponseEntity<List<StateResponse>> getActiveStates() {

        return ResponseEntity.ok(
                stateService.getAllActiveStates()
        );
    }

    @GetMapping("/{id}/active")
    public ResponseEntity<Boolean> isActiveState(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                stateService.isActiveState(id)
        );
    }

    @GetMapping("/by-ids")
    public ResponseEntity<List<StateResponse>> getStatesByIds(
            @RequestParam List<Integer> ids) {

        return ResponseEntity.ok(
                stateService.getStatesByIds(ids)
        );
    }
}