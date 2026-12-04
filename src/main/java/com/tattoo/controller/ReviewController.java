package com.tattoo.controller;

import com.tattoo.dto.ApiResponse;
import com.tattoo.dto.ErrorResponse;
import com.tattoo.model.Review;
import com.tattoo.repository.ArtistRepository;
import com.tattoo.repository.ClientRepository;
import com.tattoo.repository.ReviewRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Review Management", description = "Manage client reviews and ratings")
public class ReviewController {
    private final ReviewRepository reviewRepository;
    private final ClientRepository clientRepository;
    private final ArtistRepository artistRepository;

    public ReviewController(ReviewRepository reviewRepository, ClientRepository clientRepository, ArtistRepository artistRepository) {
        this.reviewRepository = reviewRepository;
        this.clientRepository = clientRepository;
        this.artistRepository = artistRepository;
    }

    @Operation(summary = "Get all reviews", description = "Returns all reviews.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping
    public ResponseEntity<?> getAll() { return ResponseEntity.ok(new ApiResponse<>(true, "Reviews retrieved", reviewRepository.findAll())); }

    @Operation(summary = "Get approved reviews", description = "Returns reviews marked as approved.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping("/approved")
    public ResponseEntity<?> getApproved() { return ResponseEntity.ok(new ApiResponse<>(true, "Approved reviews retrieved", reviewRepository.findByIsApprovedTrue())); }

    @Operation(summary = "Get review by ID", description = "Returns one review by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Review review = reviewRepository.findById(id).orElse(null);
        if (review == null) return error(HttpStatus.NOT_FOUND, "Review not found", "/api/reviews/" + id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Review found", review));
    }

    @Operation(summary = "Create review", description = "Creates a review and validates client and artist references.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request")
    })
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Review review) {
        if (review.getClient() == null || review.getClient().getId() == null || review.getArtist() == null || review.getArtist().getId() == null)
            return error(HttpStatus.BAD_REQUEST, "Client ID and artist ID are required", "/api/reviews");
        var client = clientRepository.findById(review.getClient().getId()).orElse(null);
        var artist = artistRepository.findById(review.getArtist().getId()).orElse(null);
        if (client == null || artist == null) return error(HttpStatus.BAD_REQUEST, "Invalid client or artist ID", "/api/reviews");
        review.setClient(client);
        review.setArtist(artist);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Review created", reviewRepository.save(review)));
    }

    @Operation(summary = "Approve review", description = "Marks a review as approved.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id) {
        Review review = reviewRepository.findById(id).orElse(null);
        if (review == null) return error(HttpStatus.NOT_FOUND, "Review not found", "/api/reviews/" + id);
        review.setIsApproved(true);
        return ResponseEntity.ok(new ApiResponse<>(true, "Review approved", reviewRepository.save(review)));
    }

    @Operation(summary = "Delete review", description = "Deletes a review by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!reviewRepository.existsById(id)) return error(HttpStatus.NOT_FOUND, "Review not found", "/api/reviews/" + id);
        reviewRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Review deleted", null));
    }

    @Operation(summary = "Get reviews by artist", description = "Returns all reviews for an artist.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/artist/{artistId}")
    public ResponseEntity<?> getByArtist(@PathVariable Long artistId) {
        if (!artistRepository.existsById(artistId)) return error(HttpStatus.NOT_FOUND, "Artist not found", "/api/reviews/artist/" + artistId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Reviews found", reviewRepository.findByArtistId(artistId)));
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, status.value(), LocalDateTime.now(), path));
    }
}
