package com.tattoo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "portfolios")
public class Portfolio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @NotBlank
    @Column(name = "image_url")
    private String imageUrl;

    private String title;

    private String description;

    @ManyToOne
    @JoinColumn(name = "tattoo_style_id")
    private TattooStyle tattooStyle;

    @Column(name = "created_date")
    private LocalDate createdDate;

    public Portfolio() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Artist getArtist() { return artist; }
    public void setArtist(Artist artist) { this.artist = artist; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TattooStyle getTattooStyle() { return tattooStyle; }
    public void setTattooStyle(TattooStyle tattooStyle) { this.tattooStyle = tattooStyle; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
}