package com.tattoo.controller;

import com.tattoo.dto.ApiResponse;
import com.tattoo.dto.ErrorResponse;
import com.tattoo.model.Payment;
import com.tattoo.repository.AppointmentRepository;
import com.tattoo.repository.PaymentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Management", description = "Manage appointment payments")
public class PaymentController {
    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;

    public PaymentController(PaymentRepository paymentRepository, AppointmentRepository appointmentRepository) {
        this.paymentRepository = paymentRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Operation(summary = "Get all payments", description = "Returns all payments.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping
    public ResponseEntity<?> getAll() { return ResponseEntity.ok(new ApiResponse<>(true, "Payments retrieved", paymentRepository.findAll())); }

    @Operation(summary = "Get payment by ID", description = "Returns a payment by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Payment payment = paymentRepository.findById(id).orElse(null);
        if (payment == null) return error(HttpStatus.NOT_FOUND, "Payment not found", "/api/payments/" + id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment found", payment));
    }

    @Operation(summary = "Create payment", description = "Creates a payment and validates the appointment ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request")
    })
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Payment payment) {
        if (payment.getAppointment() == null || payment.getAppointment().getId() == null)
            return error(HttpStatus.BAD_REQUEST, "Appointment ID is required", "/api/payments");
        var appointment = appointmentRepository.findById(payment.getAppointment().getId()).orElse(null);
        if (appointment == null) return error(HttpStatus.BAD_REQUEST, "Appointment not found", "/api/payments");
        payment.setAppointment(appointment);
        if (payment.getPaymentStatus() == null) payment.setPaymentStatus("PENDING");
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Payment created", paymentRepository.save(payment)));
    }

    @Operation(summary = "Update payment", description = "Updates payment information.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody Payment details) {
        Payment payment = paymentRepository.findById(id).orElse(null);
        if (payment == null) return error(HttpStatus.NOT_FOUND, "Payment not found", "/api/payments/" + id);
        payment.setAmount(details.getAmount());
        payment.setPaymentMethod(details.getPaymentMethod());
        payment.setPaymentStatus(details.getPaymentStatus());
        payment.setPaymentDate(details.getPaymentDate());
        payment.setTransactionId(details.getTransactionId());
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment updated", paymentRepository.save(payment)));
    }

    @Operation(summary = "Delete payment", description = "Deletes a payment by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!paymentRepository.existsById(id)) return error(HttpStatus.NOT_FOUND, "Payment not found", "/api/payments/" + id);
        paymentRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment deleted", null));
    }

    @Operation(summary = "Get payment by transaction ID", description = "Finds a payment using its unique transaction ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<?> getByTransaction(@PathVariable String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId).orElse(null);
        if (payment == null) return error(HttpStatus.NOT_FOUND, "Payment not found", "/api/payments/transaction/" + transactionId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Payment found", payment));
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, status.value(), LocalDateTime.now(), path));
    }
}
