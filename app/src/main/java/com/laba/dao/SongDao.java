package com.laba.dao;

import com.laba.entity.Genre;
import com.laba.entity.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * The interface Song dao.
 */
public interface SongDao extends JpaRepository<Song, Long>, JpaSpecificationExecutor<Song> {

    /**
     * Finds songs by name, ignoring case.
     *
     * @param name song name
     * @param pageable pagination info
     * @return page of matching songs
     */
    Page<Song> findByNameIgnoreCase(String name, Pageable pageable);

    /**
     * Finds songs containing authors by name, ignoring case.
     *
     * @param authorName author name
     * @param pageable pagination info
     * @return page of matching songs
     */
    Page<Song> findByAuthors_NameIgnoreCase(String authorName, Pageable pageable);

    /**
     * Finds songs containing an author by ID.
     *
     * @param authorId author ID
     * @param pageable pagination info
     * @return page of matching songs
     */
    Page<Song> findByAuthors_Id(Long authorId, Pageable pageable);

    /**
     * Finds songs containing albums by name, ignoring case.
     *
     * @param albumName album name
     * @param pageable pagination info
     * @return page of matching songs
     */
    Page<Song> findByAlbums_NameIgnoreCase(String albumName, Pageable pageable);

    /**
     * Finds songs containing an album by ID.
     *
     * @param albumId album ID
     * @param pageable pagination info
     * @return page of matching songs
     */
    Page<Song> findByAlbums_Id(Long albumId, Pageable pageable);

    /**
     * Finds songs of certain genre.
     *
     * @param genre song genre
     * @param pageable pagination info
     * @return page of matching songs
     */
    Page<Song> findByGenresContaining(Genre genre, Pageable pageable);

}
