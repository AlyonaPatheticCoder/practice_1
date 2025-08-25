package com.laba.controller;

import com.laba.dto.AlbumDto;
import com.laba.entity.Genre;
import com.laba.service.AlbumService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * REST controller for managing albums.
 */
@RestController
@RequestMapping("/api/albums")
@Validated
public class AlbumController {

    private final AlbumService albumService;

    /**
     * Instantiates a new Album controller.
     *
     * @param albumService the album service
     */
    @Autowired
    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    /**
     * Gets song by id.
     *
     * @param id song id
     */
    @GetMapping("/{id}")
    public ResponseEntity<AlbumDto> getAlbumById(@PathVariable @Positive Long id) {
        AlbumDto album = albumService.getAlbumById(id);
        return ResponseEntity.ok(album);
    }

    /**
     * Gets all albums.
     *
     * @param page the page
     * @param size the size
     * @return the all albums
     */
    @GetMapping
    public ResponseEntity<Page<AlbumDto>> getAllAlbums(
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(albumService.getAllAlbums(page, size));
    }

    /**
     * Find albums by name.
     *
     * @param name the name
     * @param page the page
     * @param size the size
     */
    @GetMapping("/search/by-name")
    public ResponseEntity<Page<AlbumDto>> findAlbumsByName(
            @RequestParam @NotBlank String name,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(albumService.findAlbumsByName(name, page, size));
    }

    /**
     * Find albums by filter.
     *
     * @param filter the filter
     * @param page   the page
     * @param size   the size
     */
    @PostMapping("/search/filter")
    public ResponseEntity<Page<AlbumDto>> findAlbumsByFilter(
            @RequestBody @Valid AlbumDto filter,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        Set<Genre> genreEnums = Optional.ofNullable(filter.getGenres())
                .orElse(Collections.emptySet())
                .stream()
                .map(Genre::fromString)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        filter.setGenres(filter.getGenres());
        return ResponseEntity.ok(albumService.findAlbumsByFilter(filter, page, size));
    }

    /**
     * Find albums by song id.
     *
     * @param songId the song id
     * @param page   the page
     * @param size   the size
     */
    @GetMapping("/search/by-song")
    public ResponseEntity<Page<AlbumDto>> findAlbumsBySongId(
            @RequestParam @Positive Long songId,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(albumService.findAlbumsBySongId(songId, page, size));
    }

    /**
     * Find albums by song name.
     *
     * @param songName the song name
     * @param page     the page
     * @param size     the size
     */
    @GetMapping("/search/by-song-name")
    public ResponseEntity<Page<AlbumDto>> findAlbumsBySongName(
            @RequestParam @NotBlank String songName,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(albumService.findAlbumsBySongName(songName, page, size));
    }

    /**
     * Find albums by genre.
     *
     * @param genre the genre
     * @param page  the page
     * @param size  the size
     */
    @GetMapping("/search/by-genre")
    public ResponseEntity<Page<AlbumDto>> findAlbumsByGenre(
            @RequestParam @NotBlank String genre,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        Genre g = Genre.fromString(genre);
        if (g == null) {
            throw new IllegalArgumentException("Invalid genre: " + genre);
        }
        return ResponseEntity.ok(albumService.findAlbumsByGenre(g, page, size));
    }

    /**
     * Create album.
     *
     * @param albumDto the album dto
     */
    @PostMapping
    public ResponseEntity<String> createAlbum(@RequestBody @Valid AlbumDto albumDto) {
        albumService.saveAlbum(albumDto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Album created successfully");
    }

    /**
     * Update album.
     *
     * @param id       the id
     * @param albumDto the album dto
     */
    @PutMapping("/{id}")
    public ResponseEntity<String> updateAlbum(@PathVariable @Positive Long id,
                                              @RequestBody @Valid AlbumDto albumDto) {
        albumDto.setId(id);
        albumService.updateAlbum(albumDto);
        return ResponseEntity.ok("Album updated successfully");
    }

    /**
     * Delete album.
     *
     * @param id the id
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAlbum(@PathVariable @Positive Long id) {
        albumService.deleteAlbum(id);
        return ResponseEntity.ok("Album deleted successfully");
    }

    /**
     * Add song.
     *
     * @param albumId the album id
     * @param songId  the song id
     */
    @PostMapping("/{albumId}/songs/{songId}")
    public ResponseEntity<String> addSong(@PathVariable @Positive Long albumId,
                                          @PathVariable @Positive Long songId) {
        albumService.addSong(albumId, songId);
        return ResponseEntity.ok("Song added to album successfully");
    }

    /**
     * Remove song.
     *
     * @param albumId the album id
     * @param songId  the song id
     */
    @DeleteMapping("/{albumId}/songs/{songId}")
    public ResponseEntity<String> removeSong(@PathVariable @Positive Long albumId,
                                             @PathVariable @Positive Long songId) {
        albumService.removeSong(albumId, songId);
        return ResponseEntity.ok("Song removed from album successfully");
    }
}