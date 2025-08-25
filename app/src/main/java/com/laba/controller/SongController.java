package com.laba.controller;
import com.laba.dto.SongDto;
import com.laba.entity.Genre;
import com.laba.service.SongService;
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
 * REST controller for managing songs.
 */
@RestController
@RequestMapping("/api/songs")
@Validated
public class SongController {

    private final SongService songService;

    /**
     * Instantiates a new Song controller.
     *
     * @param songService the song service
     */
    @Autowired
    public SongController(SongService songService) {
        this.songService = songService;
    }

    /**
     * Gets song by id.
     *
     * @param id the id
     */
    @GetMapping("/{id}")
    public ResponseEntity<SongDto> getSongById(@PathVariable @Positive Long id) {
        SongDto song = songService.getSongById(id);
        return ResponseEntity.ok(song);
    }

    /**
     * Gets all songs.
     *
     * @param page the page
     * @param size the size
     */
    @GetMapping
    public ResponseEntity<Page<SongDto>> getAllSongs(
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(songService.getAllSongs(page, size));
    }

    /**
     * Find songs by name.
     *
     * @param name the name
     * @param page the page
     * @param size the size
     */
    @GetMapping("/search/by-name")
    public ResponseEntity<Page<SongDto>> findSongsByName(
            @RequestParam @NotBlank String name,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(songService.findSongsByName(name, page, size));
    }

    /**
     * Find songs by author id.
     *
     * @param authorId the author id
     * @param page     the page
     * @param size     the size
     */
    @GetMapping("/search/by-author")
    public ResponseEntity<Page<SongDto>> findSongsByAuthorId(
            @RequestParam @Positive Long authorId,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(songService.findSongsByAuthorId(authorId, page, size));
    }

    /**
     * Find songs by album id.
     *
     * @param albumId the album id
     * @param page    the page
     * @param size    the size
     */
    @GetMapping("/search/by-album")
    public ResponseEntity<Page<SongDto>> findSongsByAlbumId(
            @RequestParam @Positive Long albumId,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(songService.findSongsByAlbumId(albumId, page, size));
    }

    /**
     * Find songs by genre.
     *
     * @param genre the genre
     * @param page  the page
     * @param size  the size
     */
    @GetMapping("/search/by-genre")
    public ResponseEntity<Page<SongDto>> findSongsByGenre(
            @RequestParam String genre,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        Genre g = Genre.fromString(genre);
        if (g == null) {
            throw new IllegalArgumentException("Invalid genre: " + genre);
        }
        return ResponseEntity.ok(songService.findSongsByGenre(g, page, size));
    }

    /**
     * Find songs by filter.
     *
     * @param filter the filter
     * @param page   the page
     * @param size   the size
     */
    @PostMapping("/search/filter")
    public ResponseEntity<Page<SongDto>> findSongsByFilter(
            @RequestBody SongDto filter,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {

        Set<Genre> genreEnums = Optional.ofNullable(filter.getGenres())
                .orElse(Collections.emptySet())
                .stream()
                .map(Genre::fromString)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        filter.setGenres(filter.getGenres());
        return ResponseEntity.ok(songService.findSongsByFilter(filter, page, size));
    }

    /**
     * Find songs by author name.
     *
     * @param authorName the author name
     * @param page       the page
     * @param size       the size
     */
    @GetMapping("/search/by-author-name")
    public ResponseEntity<Page<SongDto>> findSongsByAuthorName(
            @RequestParam @NotBlank String authorName,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(songService.findSongsByAuthorName(authorName, page, size));
    }

    /**
     * Find songs by album name.
     *
     * @param albumName the album name
     * @param page      the page
     * @param size      the size
     */
    @GetMapping("/search/by-album-name")
    public ResponseEntity<Page<SongDto>> findSongsByAlbumName(
            @RequestParam @NotBlank String albumName,
            @RequestParam(defaultValue = "0")  @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(songService.findSongsByAlbumName(albumName, page, size));
    }

    /**
     * Add author.
     *
     * @param songId   the song id
     * @param authorId the author id
     */
    @PostMapping("/{songId}/authors/{authorId}")
    public ResponseEntity<String> addAuthor(@PathVariable @Positive Long songId,
                                            @PathVariable @Positive Long authorId) {
        songService.addAuthor(songId, authorId);
        return ResponseEntity.ok("Author added successfully");
    }

    /**
     * Remove author.
     *
     * @param songId   the song id
     * @param authorId the author id
     */
    @DeleteMapping("/{songId}/authors/{authorId}")
    public ResponseEntity<String> removeAuthor(@PathVariable @Positive Long songId,
                                               @PathVariable @Positive Long authorId) {
        songService.removeAuthor(songId, authorId);
        return ResponseEntity.ok("Author removed successfully");
    }

    /**
     * Add album.
     *
     * @param songId  the song id
     * @param albumId the album id
     */
    @PostMapping("/{songId}/albums/{albumId}")
    public ResponseEntity<String> addAlbum(@PathVariable @Positive Long songId,
                                           @PathVariable @Positive Long albumId) {
        songService.addAlbum(songId, albumId);
        return ResponseEntity.ok("Album added successfully");
    }

    /**
     * Remove album.
     *
     * @param songId  the song id
     * @param albumId the album id
     */
    @DeleteMapping("/{songId}/albums/{albumId}")
    public ResponseEntity<String> removeAlbum(@PathVariable @Positive Long songId,
                                              @PathVariable @Positive Long albumId) {
        songService.removeAlbum(songId, albumId);
        return ResponseEntity.ok("Album removed successfully");
    }

    /**
     * Create song.
     *
     * @param songDto the song dto
     */
    @PostMapping
    public ResponseEntity<String> createSong(@RequestBody @Valid SongDto songDto) {
        songService.saveSong(songDto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Song created successfully");
    }

    /**
     * Update song.
     *
     * @param id      the id
     * @param songDto the song dto
     */
    @PutMapping("/{id}")
    public ResponseEntity<String> updateSong(@PathVariable @Positive Long id,
                                             @RequestBody @Valid SongDto songDto) {
        songDto.setId(id);
        songService.updateSong(songDto);
        return ResponseEntity.ok("Song updated successfully");
    }

    /**
     * Delete song.
     *
     * @param id the id
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSong(@PathVariable @Positive Long id) {
        songService.deleteSong(id);
        return ResponseEntity.ok("Song deleted successfully");
    }

    /**
     * Add genre.
     *
     * @param songId the song id
     * @param genre  the genre
     */
    @PostMapping("/{songId}/genres")
    public ResponseEntity<String> addGenre(@PathVariable @Positive Long songId,
                                           @RequestParam Genre genre) {
        songService.addGenre(songId, genre);
        return ResponseEntity.ok("Genre added successfully");
    }

    /**
     * Remove genre.
     *
     * @param songId the song id
     * @param genre  the genre
     */
    @DeleteMapping("/{songId}/genres")
    public ResponseEntity<String> removeGenre(@PathVariable @Positive Long songId,
                                              @RequestParam Genre genre) {
        songService.removeGenre(songId, genre);
        return ResponseEntity.ok("Genre removed successfully");
    }

}