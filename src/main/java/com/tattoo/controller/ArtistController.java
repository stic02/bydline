package com.tattoo.controller;

import com.tattoo.dto.ApiResponse;
import com.tattoo.dto.ErrorResponse;
import com.tattoo.model.Artist;
import com.tattoo.repository.ArtistRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/artists")
@Tag(name = "Artist Management", description = "Manage tattoo artists")
public class ArtistController {
    private final ArtistRepository artistRepository;
    public ArtistController(ArtistRepository artistRepository) { this.artistRepository = artistRepository; }

    @Operation(summary = "Get all artists", description = "Returns all tattoo artists.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping
    public ResponseEntity<?> getAllArtists() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Artists retrieved", artistRepository.findAll()));
    }

    @Operation(summary = "Get artist by ID", description = "Returns one artist by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getArtistById(@PathVariable Long id) {
        Artist artist = artistRepository.findById(id).orElse(null);
        if (artist == null) return error(HttpStatus.NOT_FOUND, "Artist not found", "/api/artists/" + id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Artist found", artist));
    }

    @Operation(summary = "Create artist", description = "Creates an artist after bean validation.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request")
    })
    @PostMapping
    public ResponseEntity<?> createArtist(@Valid @RequestBody Artist artist) {
        if (artistRepository.findBySpecialization(artist.getSpecialization()).stream().anyMatch(a -> a.getEmail().equalsIgnoreCase(artist.getEmail()))) {
            return error(HttpStatus.BAD_REQUEST, "Artist with this email and specialization already exists", "/api/artists");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Artist created", artistRepository.save(artist)));
    }

    @Operation(summary = "Update artist", description = "Updates an existing artist.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateArtist(@PathVariable Long id, @Valid @RequestBody Artist details) {
        Artist artist = artistRepository.findById(id).orElse(null);
        if (artist == null) return error(HttpStatus.NOT_FOUND, "Artist not found", "/api/artists/" + id);
        artist.setName(details.getName());
        artist.setSpecialization(details.getSpecialization());
        artist.setExperienceYears(details.getExperienceYears());
        artist.setEmail(details.getEmail());
        artist.setPhone(details.getPhone());
        artist.setBio(details.getBio());
        artist.setRating(details.getRating());
        return ResponseEntity.ok(new ApiResponse<>(true, "Artist updated", artistRepository.save(artist)));
    }

    @Operation(summary = "Delete artist", description = "Deletes an artist by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteArtist(@PathVariable Long id) {
        if (!artistRepository.existsById(id)) return error(HttpStatus.NOT_FOUND, "Artist not found", "/api/artists/" + id);
        artistRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Artist deleted", null));
    }

    @Operation(summary = "Get artists by specialization", description = "Finds artists by their specialization.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping("/specialization/{specialization}")
    public ResponseEntity<?> getBySpecialization(@PathVariable String specialization) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Artists found", artistRepository.findBySpecialization(specialization)));
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, status.value(), LocalDateTime.now(), path));
    }
}
