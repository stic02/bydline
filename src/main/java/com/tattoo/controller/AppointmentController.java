package com.tattoo.controller;

import com.tattoo.dto.ApiResponse;
import com.tattoo.dto.ErrorResponse;
import com.tattoo.model.Appointment;
import com.tattoo.repository.AppointmentRepository;
import com.tattoo.repository.ArtistRepository;
import com.tattoo.repository.ClientRepository;
import com.tattoo.repository.ServiceRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Appointment Management", description = "Create, view, update and cancel tattoo appointments")
public class AppointmentController {
    private final AppointmentRepository appointmentRepository;
    private final ClientRepository clientRepository;
    private final ArtistRepository artistRepository;
    private final ServiceRepository serviceRepository;

    public AppointmentController(AppointmentRepository appointmentRepository,
                                 ClientRepository clientRepository,
                                 ArtistRepository artistRepository,
                                 ServiceRepository serviceRepository) {
        this.appointmentRepository = appointmentRepository;
        this.clientRepository = clientRepository;
        this.artistRepository = artistRepository;
        this.serviceRepository = serviceRepository;
    }

    @Operation(summary = "Get all appointments", description = "Returns all appointments stored in the database.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping
    public ResponseEntity<?> getAllAppointments() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointments retrieved", appointmentRepository.findAll()));
    }

    @Operation(summary = "Get appointment by ID", description = "Returns one appointment by its ID or a 404 error if it does not exist.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getAppointmentById(@PathVariable Long id) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        if (appointment == null) return error(HttpStatus.NOT_FOUND, "Appointment not found", "/api/appointments/" + id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointment found", appointment));
    }

    @Operation(summary = "Create appointment", description = "Creates an appointment after validating the referenced client, artist and service.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request")
    })
    @PostMapping
    public ResponseEntity<?> createAppointment(@Valid @RequestBody Appointment appointment) {
        if (appointment.getClient() == null || appointment.getClient().getId() == null
                || appointment.getArtist() == null || appointment.getArtist().getId() == null
                || appointment.getService() == null || appointment.getService().getId() == null) {
            return error(HttpStatus.BAD_REQUEST, "Client, artist and service IDs are required", "/api/appointments");
        }

        var client = clientRepository.findById(appointment.getClient().getId()).orElse(null);
        var artist = artistRepository.findById(appointment.getArtist().getId()).orElse(null);
        var service = serviceRepository.findById(appointment.getService().getId()).orElse(null);
        if (client == null || artist == null || service == null) {
            return error(HttpStatus.BAD_REQUEST, "Invalid client, artist or service ID", "/api/appointments");
        }

        appointment.setClient(client);
        appointment.setArtist(artist);
        appointment.setService(service);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Appointment booked", appointmentRepository.save(appointment)));
    }

    @Operation(summary = "Get appointments by client", description = "Returns all appointments belonging to a client.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/client/{clientId}")
    public ResponseEntity<?> getByClient(@PathVariable Long clientId) {
        if (!clientRepository.existsById(clientId)) return error(HttpStatus.NOT_FOUND, "Client not found", "/api/appointments/client/" + clientId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointments found", appointmentRepository.findByClientId(clientId)));
    }

    @Operation(summary = "Cancel appointment", description = "Changes an existing appointment status to CANCELLED.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable Long id) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        if (appointment == null) return error(HttpStatus.NOT_FOUND, "Appointment not found", "/api/appointments/" + id);
        appointment.setStatus("CANCELLED");
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointment cancelled", appointmentRepository.save(appointment)));
    }

    @Operation(summary = "Delete appointment", description = "Deletes an appointment by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable Long id) {
        if (!appointmentRepository.existsById(id)) return error(HttpStatus.NOT_FOUND, "Appointment not found", "/api/appointments/" + id);
        appointmentRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointment deleted", null));
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, status.value(), LocalDateTime.now(), path));
    }
}
