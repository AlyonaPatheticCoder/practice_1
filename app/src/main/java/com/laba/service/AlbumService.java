package com.laba.service;

import com.laba.dto.AlbumDto;
import com.laba.entity.Genre;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;

/**
 * Service interface for managing albums.
 */
public interface AlbumService {

    /**
     * Gets an album by id.
     *
     * @param id album id
     * @return AlbumDto
     * @throws IllegalArgumentException if id is null
     * @throws jakarta.persistence.EntityNotFoundException if the album is not found
     */
    public AlbumDto getAlbumById(Long id);

    /**
     * Gets a paginated list of all albums.
     *
     * @param page the page
     * @param size the size
     * @return paginated list of albums
     */
    public Page<AlbumDto> getAllAlbums(int page, int size);

    /**
     * Finds albums by name (case-insensitive).
     *
     * @param name album name
     * @param page the page
     * @param size the size
     * @return paginated list of matching albums
     * @throws IllegalArgumentException if name is null or blank
     */
    public Page<AlbumDto> findAlbumsByName(String name, int page, int size);

    /**
     * Finds albums by filter.
     *
     * @param filter AlbumDto filter
     * @param page the page
     * @param size the size
     * @return paginated list of matching albums
     */
    public Page<AlbumDto> findAlbumsByFilter(AlbumDto filter, int page, int size);

    /**
     * Finds albums by song id.
     *
     * @param songId song id
     * @param page the page
     * @param size the size
     * @return paginated list of matching albums
     * @throws IllegalArgumentException if id is null
     * @throws IllegalStateException if song not found
     */
    public Page<AlbumDto> findAlbumsBySongId(Long songId, int page, int size);

    /**
     * Finds albums by genre.
     *
     * @param genre genre
     * @param page the page
     * @param size the size
     * @return paginated list of matching albums
     */
    public Page<AlbumDto> findAlbumsByGenre(Genre genre, int page, int size);

    /**
     * Finds albums by song name (case-insensitive).
     *
     * @param songName song name
     * @param page the page
     * @param size the size
     * @return paginated list of matching albums
     * @throws IllegalArgumentException if name is null or blank
     */
    public Page<AlbumDto> findAlbumsBySongName(String songName, int page, int size);

    /**
     * Saves a new album.
     *
     * @param albumDto AlbumDto
     */
    public void saveAlbum(AlbumDto albumDto);

    /**
     * Saves an existing album.
     *
     * @param albumDto AlbumDto
     * @throws EntityNotFoundException if album not found
     */
    public void updateAlbum(AlbumDto albumDto);

    /**
     * Deletes an existing album.
     *
     * @param albumId album id
     * @throws IllegalArgumentException if album id is null
     * @throws EntityNotFoundException if album not found
     */
    public void deleteAlbum(Long albumId);

    /**
     * Adds a song to album.
     *
     * @param albumId album id
     * @param songId song id
     * @throws IllegalArgumentException if song id or album id is null
     * @throws EntityNotFoundException if song or album not found
     * @throws IllegalStateException if song already assigned
     */
    public void addSong(Long albumId, Long songId);

    /**
     * Removes a song from album.
     *
     * @param songId song id
     * @param albumId album id
     * @throws IllegalArgumentException if song id or album id is null
     * @throws EntityNotFoundException if album or song not found
     * @throws IllegalStateException if song not assigned
     */
    public void removeSong(Long albumId, Long songId);

}
