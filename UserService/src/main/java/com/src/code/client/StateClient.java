package com.src.code.client;

import com.src.code.dto.StateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "location-service",
        contextId = "stateClient",
        url = "${services.location-service.url}"
)
public interface StateClient {

    @GetMapping("/api/v1/states/{id}/active")
    Boolean isActiveState(@PathVariable("id") Integer id);

    @GetMapping("/api/v1/states/by-ids")
    List<StateResponse> getStatesByIds(
            @RequestParam("ids") List<Integer> ids
    );
}