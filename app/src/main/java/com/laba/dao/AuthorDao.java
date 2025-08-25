package com.laba.dao;

import com.laba.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * The interface Author dao.
 */
public interface AuthorDao extends JpaRepository<Author, Long>, JpaSpecificationExecutor<Author> {
    /**
     * Finds authors by name, ignoring case.
     *
     * @param name author name
     * @param pageable pagination info
     * @return page of matching authors
     */
    Page<Author> findByNameIgnoreCase(String name, Pageable pageable);

    /**
     * Finds authors containing a song by ID.
     *
     * @param songId song ID
     * @param pageable pagination info
     * @return page of matching authors
     */
    Page<Author> findBySongsId(Long songId, Pageable pageable);

    /**
     * Finds authors containing songs by name, ignoring case.
     *
     * @param songName song name
     * @param pageable pagination info
     * @return page of matching authors
     */
    Page<Author> findBySongsNameIgnoreCase(String songName, Pageable pageable);

}
