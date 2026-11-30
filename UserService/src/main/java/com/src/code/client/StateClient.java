package com.src.code.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "location-service",
        contextId = "stateClient",
        url = "${services.location-service.url}"
)
public interface StateClient {

    @GetMapping("/api/v1/states/{id}/active")
    Boolean isActiveState(@PathVariable("id") Integer id);
}