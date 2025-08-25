package com.laba.dao;

import com.laba.entity.Album;
import com.laba.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


/**
 * The interface Album dao.
 */
public interface AlbumDao extends JpaRepository<Album, Long>, JpaSpecificationExecutor<Album> {
    /**
     * Finds albums by name, ignoring case.
     *
     * @param name album name
     * @param pageable pagination info
     * @return page of matching albums
     */
    Page<Album> findByNameIgnoreCase(String name, Pageable pageable);

    /**
     * Finds albums containing a song by ID.
     *
     * @param songId song ID
     * @param pageable pagination info
     * @return page of matching albums
     */
    @Query("SELECT a FROM Album a JOIN a.songs s WHERE s.id = :songId")
    Page<Album> findBySongsId(@Param("songId") Long songId, Pageable pageable);

    /**
     * Finds albums containing songs by name, ignoring case.
     *
     * @param songName song name
     * @param pageable pagination info
     * @return page of matching albums
     */
    @Query("SELECT DISTINCT a FROM Album a JOIN a.songs s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :songName, '%'))")
    Page<Album> findBySongsNameIgnoreCase(@Param("songName") String songName, Pageable pageable);

    /**
     * Finds albums containing songs of certain genre.
     *
     * @param genre song genre
     * @param pageable pagination info
     * @return page of matching albums
     */
    @Query("SELECT DISTINCT a FROM Album a JOIN a.songs s JOIN s.genres g WHERE g = :genre")
    Page<Album> findByGenresContaining(@Param("genre") Genre genre, Pageable pageable);
}
