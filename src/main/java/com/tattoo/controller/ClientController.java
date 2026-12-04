package com.tattoo.controller;

import com.tattoo.dto.ApiResponse;
import com.tattoo.dto.ErrorResponse;
import com.tattoo.model.Client;
import com.tattoo.repository.ClientRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Client Management", description = "Manage tattoo salon clients")
public class ClientController {
    private final ClientRepository clientRepository;
    public ClientController(ClientRepository clientRepository) { this.clientRepository = clientRepository; }

    @Operation(summary = "Get all clients", description = "Returns all registered clients.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping
    public ResponseEntity<?> getAllClients() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Clients retrieved successfully", clientRepository.findAll()));
    }

    @Operation(summary = "Get client by ID", description = "Returns a client by ID or 404 if not found.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getClientById(@Parameter(description = "Client ID", required = true) @PathVariable Long id) {
        Client client = clientRepository.findById(id).orElse(null);
        if (client == null) return error(HttpStatus.NOT_FOUND, "Client not found with id: " + id, "/api/clients/" + id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Client found", client));
    }

    @Operation(summary = "Create client", description = "Registers a new client. Email must be unique.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request")
    })
    @PostMapping
    public ResponseEntity<?> createClient(@Valid @RequestBody Client client) {
        if (clientRepository.existsByEmail(client.getEmail())) return error(HttpStatus.BAD_REQUEST, "Email already exists", "/api/clients");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Client created successfully", clientRepository.save(client)));
    }

    @Operation(summary = "Update client", description = "Updates an existing client's information.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateClient(@PathVariable Long id, @Valid @RequestBody Client details) {
        Client client = clientRepository.findById(id).orElse(null);
        if (client == null) return error(HttpStatus.NOT_FOUND, "Client not found", "/api/clients/" + id);
        if (!details.getEmail().equalsIgnoreCase(client.getEmail()) && clientRepository.existsByEmail(details.getEmail())) {
            return error(HttpStatus.BAD_REQUEST, "Email already exists", "/api/clients/" + id);
        }
        client.setFirstName(details.getFirstName());
        client.setLastName(details.getLastName());
        client.setEmail(details.getEmail());
        client.setPhone(details.getPhone());
        client.setBirthDate(details.getBirthDate());
        client.setIsActive(details.getIsActive());
        return ResponseEntity.ok(new ApiResponse<>(true, "Client updated", clientRepository.save(client)));
    }

    @Operation(summary = "Delete client", description = "Deletes a client by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteClient(@PathVariable Long id) {
        if (!clientRepository.existsById(id)) return error(HttpStatus.NOT_FOUND, "Client not found", "/api/clients/" + id);
        clientRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Client deleted successfully", null));
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, status.value(), LocalDateTime.now(), path));
    }
}
