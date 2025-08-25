package com.laba.dto;

import com.laba.entity.*;
import com.laba.validation.LimitType;
import com.laba.validation.MaxConstraint;
import jakarta.validation.constraints.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * SongDto class.
 * Represents Data Transfer object for {@link Song}
 */
public class SongDto {

    private Long id;

    @NotBlank(message = "Song name must not be blank")
    @MaxConstraint(max = 50, type = LimitType.STRING, message = "Song name must not exceed {max} characters")
    private String name;

    @MaxConstraint(max = 12, type = LimitType.DURATION, message = "Duration must not exceed {max} hours")
    private Duration duration;

    @PastOrPresent(message = "Release date cannot be in the future")
    private LocalDate releaseDate;

    private Set<String> genres = new HashSet<>();

    private Set<Long> authorIds = new HashSet<>();
    private Set<String> authorNames = new HashSet<>();

    private Set<Long> albumIds = new HashSet<>();
    private Set<String> albumNames = new HashSet<>();

    /**
     * Default constructor
     */
    public SongDto() {}

    /**
     * Converts {@link Song} entity to DTO representation.
     *
     * @param song entity to convert
     * @return corresponding SongDto, or null if input is null
     */
    public static SongDto fromEntity(Song song) {
        if (song == null) {
            return null;
        }

        SongDto dto = new SongDto();
        dto.setId(song.getId());
        dto.setName(song.getName());
        dto.setDuration(song.getDuration());
        dto.setReleaseDate(song.getReleaseDate());
        dto.setGenres(new HashSet<>(Optional.ofNullable(song.getGenres())
                .orElse(Collections.emptySet()))
                .stream()
                .map(Enum::name)
                .collect(Collectors.toSet()));

        if (song.getAuthors() != null) {
            dto.setAuthorIds(song.getAuthors().stream()
                    .map(Author::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet()));

            dto.setAuthorNames(song.getAuthors().stream()
                    .map(Author::getName)
                    .filter(Objects::nonNull)
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.toSet()));
        }

        if (song.getAlbums() != null) {
            dto.setAlbumIds(song.getAlbums().stream()
                    .map(Album::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet()));

            dto.setAlbumNames(song.getAlbums().stream()
                    .map(Album::getName)
                    .filter(Objects::nonNull)
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.toSet()));
        }

        return dto;
    }

    /**
     * Converts SongDto back to {@link Song} entity.
     *
     * @return a new {@link Song} instance.
     */
    public Song toEntity() {
        Song song = new Song();
        song.setId(this.id);
        song.setName(this.name);
        song.setDuration(this.duration);
        song.setReleaseDate(this.releaseDate);

        if (this.genres != null && !this.genres.isEmpty()) {
            Set<Genre> genreSet = this.genres.stream()
                    .map(Genre::fromString)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            song.setGenres(genreSet);
        }

        if (this.authorIds != null && !this.authorIds.isEmpty()) {
            Set<Author> authors = this.authorIds.stream().map(id -> {
                Author a = new Author();
                a.setId(id);
                return a;
            }).collect(Collectors.toSet());
            song.setAuthors(authors);
        }

        if (this.albumIds != null && !this.albumIds.isEmpty()) {
            Set<Album> albums = this.albumIds.stream().map(id -> {
                Album a = new Album();
                a.setId(id);
                return a;
            }).collect(Collectors.toSet());
            song.setAlbums(albums);
        }

        return song;
    }

    //getters and setters

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id; }
    public String getName() { return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public Duration getDuration() {
        return duration;
    }
    public void setDuration(Duration duration) {
        this.duration = duration;
    }
    public LocalDate getReleaseDate() {
        return releaseDate;
    }
    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }
    public Set<String> getGenres() {
        return genres;
    }
    public void setGenres(Set<String> genres) {
        this.genres = genres;
    }
    public Set<Long> getAuthorIds() {
        return authorIds;
    }
    public void setAuthorIds(Set<Long>  authorIds) {
        this.authorIds = authorIds;
    }
    public Set<String> getAuthorNames() {
        return authorNames;
    }
    public void setAlbumIds(Set<Long>  albumIds) {
        this.albumIds = albumIds;
    }
    public Set<Long> getAlbumIds() {
        return albumIds;
    }
    public void setAuthorNames(Set<String> authorNames) {
        this.authorNames = authorNames;
    }
    public Set<String> getAlbumNames() {
        return albumNames;
    }
    public void setAlbumNames(Set<String> albumNames) {
        this.albumNames = albumNames;
    }

}