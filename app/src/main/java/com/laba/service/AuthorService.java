package com.laba.service;

import com.laba.dto.AuthorDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;

/**
 * Service interface for managing authors.
 */
public interface AuthorService {

    /**
     * Gets an author by id.
     *
     * @param id author id
     * @return AuthorDto
     * @throws IllegalArgumentException if id is null
     * @throws jakarta.persistence.EntityNotFoundException if the author not found
     */
    public AuthorDto getAuthorById(Long id);

    /**
     * Finds authors by name (case-insensitive).
     *
     * @param name album name
     * @param page the page
     * @param size the size
     * @return paginated list of matching authors
     * @throws IllegalArgumentException if name is null or blank
     */
    public Page<AuthorDto> findAuthorsByName(String name, int page, int size);

    /**
     * Gets a paginated list of all authors.
     *
     * @param page the page
     * @param size the size
     * @return paginated list of authors
     */
    public Page<AuthorDto> getAllAuthors(int page, int size);

    /**
     * Finds authors by filter.
     *
     * @param filter AuthorDto filter
     * @param page the page
     * @param size the size
     * @return paginated list of matching authors
     */
    public Page<AuthorDto> findAuthorsByFilter(AuthorDto filter, int page, int size);

    /**
     * Finds authors by song id.
     *
     * @param songId song id
     * @param page the page
     * @param size the size
     * @return paginated list of matching authors
     * @throws IllegalArgumentException if id is null
     * @throws IllegalStateException if song not found
     */
    public Page<AuthorDto> findAuthorsBySongId(Long songId, int page, int size);

    /**
     * Finds authors by song name (case-insensitive).
     *
     * @param songName song name
     * @param page the page
     * @param size the size
     * @return paginated list of matching authors
     * @throws IllegalArgumentException if name is null or blank
     */
    public Page<AuthorDto> findAuthorsBySongName(String songName, int page, int size);

    /**
     * Saves a new author.
     *
     * @param authorDto AuthorDto
     */
    public void saveAuthor(AuthorDto authorDto);

    /**
     * Saves an existing author.
     *
     * @param authorDto AuthorDto
     * @throws EntityNotFoundException if author not found
     */
    public void updateAuthor(AuthorDto authorDto);

    /**
     * Deletes an existing author.
     *
     * @param authorId author id
     * @throws IllegalArgumentException if author id is null
     * @throws EntityNotFoundException if author not found
     */
    public void deleteAuthor(Long authorId);

    /**
     * Adds a song to author.
     *
     * @param authorId author id
     * @param songId song id
     * @throws IllegalArgumentException if song id or author id is null
     * @throws EntityNotFoundException if song or author not found
     * @throws IllegalStateException if song already assigned
     */
    public void addSongToAuthor(Long authorId, Long songId);

    /**
     * Removes a song from author.
     *
     * @param songId song id
     * @param authorId author id
     * @throws IllegalArgumentException if song id or author id is null
     * @throws EntityNotFoundException if author or song not found
     * @throws IllegalStateException if song not assigned
     */
    public void removeSongFromAuthor(Long authorId, Long songId);

}
