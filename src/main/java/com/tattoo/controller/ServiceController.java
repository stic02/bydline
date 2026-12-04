package com.tattoo.controller;

import com.tattoo.dto.ApiResponse;
import com.tattoo.dto.ErrorResponse;
import com.tattoo.model.Service;
import com.tattoo.repository.ServiceRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/services")
@Tag(name = "Service Management", description = "Manage tattoo services")
public class ServiceController {
    private final ServiceRepository serviceRepository;
    public ServiceController(ServiceRepository serviceRepository) { this.serviceRepository = serviceRepository; }

    @Operation(summary = "Get all services", description = "Returns all available tattoo services.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping
    public ResponseEntity<?> getAllServices() { return ResponseEntity.ok(new ApiResponse<>(true, "Services retrieved", serviceRepository.findAll())); }

    @Operation(summary = "Get service by ID", description = "Returns a service by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getServiceById(@PathVariable Long id) {
        Service service = serviceRepository.findById(id).orElse(null);
        if (service == null) return error(HttpStatus.NOT_FOUND, "Service not found", "/api/services/" + id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service found", service));
    }

    @Operation(summary = "Create service", description = "Creates a new tattoo service.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> createService(@Valid @RequestBody Service service) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Service created", serviceRepository.save(service)));
    }

    @Operation(summary = "Update service", description = "Updates an existing tattoo service.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateService(@PathVariable Long id, @Valid @RequestBody Service details) {
        Service service = serviceRepository.findById(id).orElse(null);
        if (service == null) return error(HttpStatus.NOT_FOUND, "Service not found", "/api/services/" + id);
        service.setServiceName(details.getServiceName());
        service.setDescription(details.getDescription());
        service.setPrice(details.getPrice());
        service.setDurationMinutes(details.getDurationMinutes());
        service.setStyle(details.getStyle());
        return ResponseEntity.ok(new ApiResponse<>(true, "Service updated", serviceRepository.save(service)));
    }

    @Operation(summary = "Delete service", description = "Deletes a service by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteService(@PathVariable Long id) {
        if (!serviceRepository.existsById(id)) return error(HttpStatus.NOT_FOUND, "Service not found", "/api/services/" + id);
        serviceRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Service deleted", null));
    }

    @Operation(summary = "Get services by style", description = "Returns services belonging to a tattoo style.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/style/{styleId}")
    public ResponseEntity<?> getByStyle(@PathVariable Long styleId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Services found", serviceRepository.findByStyleId(styleId)));
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, status.value(), LocalDateTime.now(), path));
    }
}
