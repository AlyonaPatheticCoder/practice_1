package com.laba.service;

import com.laba.dto.SongDto;
import com.laba.entity.Genre;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;

/**
 * Service interface for managing songs.
 */
public interface SongService {

    /**
     * Gets a song by id.
     *
     * @param id song id
     * @return SongDto
     * @throws IllegalArgumentException if id is null
     * @throws jakarta.persistence.EntityNotFoundException if the song is not found
     */
    public SongDto getSongById(Long id);

    /**
     * Gets a paginated list of all songs.
     *
     * @param page the page
     * @param size the size
     * @return paginated list of songs
     */
    public Page<SongDto> getAllSongs(int page, int size);

    /**
     * Finds songs by name (case-insensitive).
     *
     * @param name song name
     * @param page the page
     * @param size the size
     * @return paginated list of matching songs
     * @throws IllegalArgumentException if name is null or blank
     */
    public Page<SongDto> findSongsByName(String name, int page, int size);

    /**
     * Finds songs by name author id.
     *
     * @param authorId author id
     * @param page the page
     * @param size the size
     * @return paginated list of matching songs
     * @throws IllegalArgumentException if id is null
     * @throws IllegalStateException if author not found
     */
    public Page<SongDto> findSongsByAuthorId(Long authorId, int page, int size);

    /**
     * Finds songs by name author name (case-insensitive).
     *
     * @param authorName author name
     * @param page the page
     * @param size the size
     * @return paginated list of matching songs
     * @throws IllegalArgumentException if name is null or blank
     */
    public Page<SongDto> findSongsByAuthorName(String authorName, int page, int size);

    /**
     * Finds songs by name album id.
     *
     * @param albumId album id
     * @param page the page
     * @param size the size
     * @return paginated list of matching songs
     * @throws IllegalArgumentException if id is null
     * @throws IllegalStateException if album not found
     */
    public Page<SongDto> findSongsByAlbumId(Long albumId, int page, int size);

    /**
     * Finds songs by name album name (case-insensitive).
     *
     * @param albumName author name
     * @param page the page
     * @param size the size
     * @return paginated list of matching songs
     * @throws IllegalArgumentException if name is null or blank
     */
    public Page<SongDto> findSongsByAlbumName(String albumName, int page, int size);

    /**
     * Finds songs by genre.
     *
     * @param genre genre
     * @param page the page
     * @param size the size
     * @return paginated list of matching songs
     * @throws IllegalArgumentException if genre is null
     */
    public Page<SongDto> findSongsByGenre(Genre genre, int page, int size);

    /**
     * Finds songs by filter.
     *
     * @param filter SongDto filter
     * @param page the page
     * @param size the size
     * @return paginated list of matching songs
     */
    public Page<SongDto> findSongsByFilter(SongDto filter, int page, int size);

    /**
     * Saves a new song.
     *
     * @param songDto SongDto
     */
    public void saveSong(SongDto songDto);

    /**
     * Saves an existing song.
     *
     * @param songDto SongDto
     * @throws EntityNotFoundException if song not found
     */
    public void updateSong(SongDto songDto);

    /**
     * Deletes an existing song.
     *
     * @param songId song id
     * @throws IllegalArgumentException if song id is null
     * @throws EntityNotFoundException if song not found
     */
    public void deleteSong(Long songId);

    /**
     * Adds an author to song.
     *
     * @param songId song id
     * @param authorId author id
     * @throws IllegalArgumentException if song id or author id is null
     * @throws EntityNotFoundException if song or author not found
     * @throws IllegalStateException if author already assigned
     */
    public void addAuthor(Long songId, Long authorId);

    /**
     * Removes an author from song.
     *
     * @param songId song id
     * @param authorId author id
     * @throws IllegalArgumentException if song id or author id is null
     * @throws EntityNotFoundException if song or author not found
     * @throws IllegalStateException if author not assigned
     */
    public void removeAuthor(Long songId, Long authorId);

    /**
     * Adds an album to song.
     *
     * @param songId song id
     * @param albumId album id
     * @throws IllegalArgumentException if song id or album id is null
     * @throws EntityNotFoundException if song or album not found
     * @throws IllegalStateException if album already assigned
     */
    public void addAlbum(Long songId, Long albumId);

    /**
     * Removes an album from song.
     *
     * @param songId song id
     * @param albumId album id
     * @throws IllegalArgumentException if song id or album id is null
     * @throws EntityNotFoundException if song or album not found
     * @throws IllegalStateException if album not assigned
     */
    public void removeAlbum(Long songId, Long albumId);

    /**
     * Adds a genre to song.
     *
     * @param songId song id
     * @param genre Genre genre
     * @throws IllegalArgumentException if song id or genre is null
     * @throws EntityNotFoundException if song not found
     * @throws IllegalStateException if genre already assigned
     */
    public void addGenre(Long songId, Genre genre);

    /**
     * Removes a genre from song.
     *
     * @param songId song id
     * @param genre Genre genre
     * @throws IllegalArgumentException if song id or genre is null
     * @throws EntityNotFoundException if song not found
     * @throws IllegalStateException if genre not assigned
     */
    public void removeGenre(Long songId, Genre genre);
}
