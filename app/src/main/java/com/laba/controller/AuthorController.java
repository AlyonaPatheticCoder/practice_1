package com.laba.controller;

import com.laba.dto.AuthorDto;
import com.laba.service.AuthorService;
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

/**
 * REST controller for managing authors.
 */
@RestController
@RequestMapping("/api/authors")
@Validated
public class AuthorController {

    private final AuthorService authorService;

    /**
     * Instantiates a new Author controller.
     *
     * @param authorService the author service
     */
    @Autowired
    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    /**
     * Gets author by id.
     *
     * @param id the id
     */
    @GetMapping("/{id}")
    public ResponseEntity<AuthorDto> getAuthorById(@PathVariable @Positive Long id) {
        AuthorDto author = authorService.getAuthorById(id);
        return ResponseEntity.ok(author);
    }

    /**
     * Gets all authors.
     *
     * @param page the page
     * @param size the size
     */
    @GetMapping
    public ResponseEntity<Page<AuthorDto>> getAllAuthors(
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(authorService.getAllAuthors(page, size));
    }

    /**
     * Find authors by name.
     *
     * @param name the name
     * @param page the page
     * @param size the size
     */
    @GetMapping("/search/by-name")
    public ResponseEntity<Page<AuthorDto>> findAuthorsByName(
            @RequestParam @NotBlank String name,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(authorService.findAuthorsByName(name, page, size));
    }

    /**
     * Find authors by filter.
     *
     * @param filter the filter
     * @param page   the page
     * @param size   the size
     */
    @PostMapping("/search/filter")
    public ResponseEntity<Page<AuthorDto>> findAuthorsByFilter(
            @RequestBody AuthorDto filter,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(authorService.findAuthorsByFilter(filter, page, size));
    }

    /**
     * Find authors by song id.
     *
     * @param songId the song id
     * @param page   the page
     * @param size   the size
     */
    @GetMapping("/search/by-song")
    public ResponseEntity<Page<AuthorDto>> findAuthorsBySongId(
            @RequestParam @Positive Long songId,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(authorService.findAuthorsBySongId(songId, page, size));
    }

    /**
     * Find authors by song name.
     *
     * @param songName the song name
     * @param page     the page
     * @param size     the size
     */
    @GetMapping("/search/by-song-name")
    public ResponseEntity<Page<AuthorDto>> findAuthorsBySongName(
            @RequestParam @NotBlank String songName,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "10") @Positive int size) {
        return ResponseEntity.ok(authorService.findAuthorsBySongName(songName, page, size));
    }

    /**
     * Create author.
     *
     * @param authorDto the author dto
     */
    @PostMapping
    public ResponseEntity<String> createAuthor(@RequestBody @Valid AuthorDto authorDto) {
        authorService.saveAuthor(authorDto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Author created successfully");
    }

    /**
     * Update author.
     *
     * @param id        the id
     * @param authorDto the author dto
     */
    @PutMapping("/{id}")
    public ResponseEntity<String> updateAuthor(@PathVariable @Positive Long id,
                                               @RequestBody @Valid AuthorDto authorDto) {
        authorDto.setId(id);
        authorService.updateAuthor(authorDto);
        return ResponseEntity.ok("Author updated successfully");
    }

    /**
     * Delete author.
     *
     * @param id the id
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAuthor(@PathVariable @Positive Long id) {
        authorService.deleteAuthor(id);
        return ResponseEntity.ok("Author deleted successfully");
    }

    /**
     * Add song to author.
     *
     * @param authorId the author id
     * @param songId   the song id
     */
    @PostMapping("/{authorId}/songs/{songId}")
    public ResponseEntity<String> addSongToAuthor(@PathVariable @Positive Long authorId,
                                                  @PathVariable @Positive Long songId) {
        authorService.addSongToAuthor(authorId, songId);
        return ResponseEntity.ok("Song added to author successfully");
    }

    /**
     * Remove song from author.
     *
     * @param authorId the author id
     * @param songId   the song id
     */
    @DeleteMapping("/{authorId}/songs/{songId}")
    public ResponseEntity<String> removeSongFromAuthor(@PathVariable @Positive Long authorId,
                                                       @PathVariable @Positive Long songId) {
        authorService.removeSongFromAuthor(authorId, songId);
        return ResponseEntity.ok("Song removed from author successfully");
    }
}