package com.tattoo.controller;

import com.tattoo.dto.ApiResponse;
import com.tattoo.dto.ErrorResponse;
import com.tattoo.model.TattooStyle;
import com.tattoo.repository.TattooStyleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/styles")
@Tag(name = "Tattoo Style Management", description = "Manage tattoo styles")
public class TattooStyleController {
    private final TattooStyleRepository repository;
    public TattooStyleController(TattooStyleRepository repository) { this.repository = repository; }

    @Operation(summary = "Get all tattoo styles", description = "Returns all tattoo styles.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping
    public ResponseEntity<?> getAll() { return ResponseEntity.ok(new ApiResponse<>(true, "Styles retrieved", repository.findAll())); }

    @Operation(summary = "Get style by ID", description = "Returns one tattoo style by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        TattooStyle style = repository.findById(id).orElse(null);
        if (style == null) return error(HttpStatus.NOT_FOUND, "Tattoo style not found", "/api/styles/" + id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Style found", style));
    }

    @Operation(summary = "Create tattoo style", description = "Creates a new tattoo style.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request")
    })
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody TattooStyle style) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Style created", repository.save(style)));
    }

    @Operation(summary = "Update tattoo style", description = "Updates an existing tattoo style.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody TattooStyle details) {
        TattooStyle style = repository.findById(id).orElse(null);
        if (style == null) return error(HttpStatus.NOT_FOUND, "Tattoo style not found", "/api/styles/" + id);
        style.setStyleName(details.getStyleName());
        style.setDescription(details.getDescription());
        style.setPopularityScore(details.getPopularityScore());
        return ResponseEntity.ok(new ApiResponse<>(true, "Style updated", repository.save(style)));
    }

    @Operation(summary = "Delete tattoo style", description = "Deletes a tattoo style by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) return error(HttpStatus.NOT_FOUND, "Tattoo style not found", "/api/styles/" + id);
        repository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Style deleted", null));
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, status.value(), LocalDateTime.now(), path));
    }
}
