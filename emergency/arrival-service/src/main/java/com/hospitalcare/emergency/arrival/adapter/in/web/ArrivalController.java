package com.hospitalcare.emergency.arrival.adapter.in.web;

import com.hospitalcare.emergency.arrival.application.port.in.RegisterArrivalUseCase;
import com.hospitalcare.emergency.arrival.domain.EncounterId;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** REST entry point for registering patient arrivals at the emergency department. */
@RestController
@RequestMapping("/arrivals")
class ArrivalController {

    private final RegisterArrivalUseCase registerArrival;

    ArrivalController(RegisterArrivalUseCase registerArrival) {
        this.registerArrival = registerArrival;
    }

    @PostMapping
    ResponseEntity<ArrivalResponse> register(@RequestBody ArrivalRequest request) {
        EncounterId id = registerArrival.registerArrival(request.toCommand());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id.value())
                .toUri();
        return ResponseEntity.created(location).body(new ArrivalResponse(id.value()));
    }
}
