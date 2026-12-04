package com.tattoo.controller;

import com.tattoo.dto.ApiResponse;
import com.tattoo.dto.ErrorResponse;
import com.tattoo.model.Portfolio;
import com.tattoo.repository.ArtistRepository;
import com.tattoo.repository.PortfolioRepository;
import com.tattoo.repository.TattooStyleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/portfolios")
@Tag(name = "Portfolio Management", description = "Manage artists' portfolio works")
public class PortfolioController {
    private final PortfolioRepository portfolioRepository;
    private final ArtistRepository artistRepository;
    private final TattooStyleRepository styleRepository;

    public PortfolioController(PortfolioRepository portfolioRepository, ArtistRepository artistRepository, TattooStyleRepository styleRepository) {
        this.portfolioRepository = portfolioRepository;
        this.artistRepository = artistRepository;
        this.styleRepository = styleRepository;
    }

    @Operation(summary = "Get all portfolio works", description = "Returns all portfolio entries.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response")
    })
    @GetMapping
    public ResponseEntity<?> getAll() { return ResponseEntity.ok(new ApiResponse<>(true, "Portfolio retrieved", portfolioRepository.findAll())); }

    @Operation(summary = "Get portfolio by ID", description = "Returns one portfolio entry by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Portfolio portfolio = portfolioRepository.findById(id).orElse(null);
        if (portfolio == null) return error(HttpStatus.NOT_FOUND, "Portfolio entry not found", "/api/portfolios/" + id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Portfolio entry found", portfolio));
    }

    @Operation(summary = "Create portfolio entry", description = "Creates a portfolio entry and validates artist/style references.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request")
    })
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Portfolio portfolio) {
        if (portfolio.getArtist() == null || portfolio.getArtist().getId() == null)
            return error(HttpStatus.BAD_REQUEST, "Artist ID is required", "/api/portfolios");
        var artist = artistRepository.findById(portfolio.getArtist().getId()).orElse(null);
        if (artist == null) return error(HttpStatus.BAD_REQUEST, "Artist not found", "/api/portfolios");
        portfolio.setArtist(artist);
        if (portfolio.getTattooStyle() != null && portfolio.getTattooStyle().getId() != null) {
            var style = styleRepository.findById(portfolio.getTattooStyle().getId()).orElse(null);
            if (style == null) return error(HttpStatus.BAD_REQUEST, "Tattoo style not found", "/api/portfolios");
            portfolio.setTattooStyle(style);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, "Portfolio entry created", portfolioRepository.save(portfolio)));
    }

    @Operation(summary = "Update portfolio entry", description = "Updates an existing portfolio entry.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource updated successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation or invalid request"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody Portfolio details) {
        Portfolio portfolio = portfolioRepository.findById(id).orElse(null);
        if (portfolio == null) return error(HttpStatus.NOT_FOUND, "Portfolio entry not found", "/api/portfolios/" + id);
        if (details.getArtist() == null || details.getArtist().getId() == null)
            return error(HttpStatus.BAD_REQUEST, "Artist ID is required", "/api/portfolios/" + id);
        var artist = artistRepository.findById(details.getArtist().getId()).orElse(null);
        if (artist == null) return error(HttpStatus.BAD_REQUEST, "Artist not found", "/api/portfolios/" + id);
        portfolio.setArtist(artist);
        portfolio.setImageUrl(details.getImageUrl());
        portfolio.setTitle(details.getTitle());
        portfolio.setDescription(details.getDescription());
        if (details.getTattooStyle() != null && details.getTattooStyle().getId() != null) {
            var style = styleRepository.findById(details.getTattooStyle().getId()).orElse(null);
            if (style == null) return error(HttpStatus.BAD_REQUEST, "Tattoo style not found", "/api/portfolios/" + id);
            portfolio.setTattooStyle(style);
        } else portfolio.setTattooStyle(null);
        portfolio.setCreatedDate(details.getCreatedDate());
        return ResponseEntity.ok(new ApiResponse<>(true, "Portfolio entry updated", portfolioRepository.save(portfolio)));
    }

    @Operation(summary = "Delete portfolio entry", description = "Deletes a portfolio entry by ID.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Resource deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!portfolioRepository.existsById(id)) return error(HttpStatus.NOT_FOUND, "Portfolio entry not found", "/api/portfolios/" + id);
        portfolioRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Portfolio entry deleted", null));
    }

    @Operation(summary = "Get portfolio by artist", description = "Returns portfolio works belonging to an artist.")
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Resource not found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @GetMapping("/artist/{artistId}")
    public ResponseEntity<?> getByArtist(@PathVariable Long artistId) {
        if (!artistRepository.existsById(artistId)) return error(HttpStatus.NOT_FOUND, "Artist not found", "/api/portfolios/artist/" + artistId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Portfolio entries found", portfolioRepository.findByArtistId(artistId)));
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, String path) {
        return ResponseEntity.status(status).body(new ErrorResponse(message, status.value(), LocalDateTime.now(), path));
    }
}
