package com.laba.service.impl;

import com.laba.dao.AuthorDao;
import com.laba.dao.SongDao;
import com.laba.dto.AuthorDto;
import com.laba.entity.Author;
import com.laba.entity.Song;
import com.laba.service.AuthorService;
import jakarta.persistence.EntityNotFoundException;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.util.HashSet;
import java.util.List;

/**
 * {@link AuthorService} Implementation
 */
@Service
public class AuthorServiceImpl implements AuthorService {

    private final AuthorDao authorDao;
    private final SongDao songDao;

    @Autowired
    public AuthorServiceImpl(AuthorDao authorDao, SongDao songDao) {
        this.authorDao = authorDao;
        this.songDao = songDao;
    }

    @Transactional(readOnly = true)
    @Override
    public AuthorDto getAuthorById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Author id can't be null");
        }

        Author author = authorDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Author not found"));
        Hibernate.initialize(author.getSongs());
        return AuthorDto.fromEntity(author);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AuthorDto> getAllAuthors(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Author> authorsPage = authorDao.findAll(pageable);

        authorsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return authorsPage.map(AuthorDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AuthorDto> findAuthorsByName(String name, int page, int size) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name can't be null or empty");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Author> authorsPage = authorDao.findByNameIgnoreCase(name.trim(), pageable);

        authorsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return authorsPage.map(AuthorDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AuthorDto> findAuthorsByFilter(AuthorDto filter, int page, int size) {
        if (filter == null) return getAllAuthors(page, size);

        Specification<Author> spec = Specification.where(null);

        if (filter.getId() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("id"), filter.getId()));
        }
        if (filter.getName() != null && !filter.getName().isBlank()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), filter.getName().toLowerCase()));
        }
        if (filter.getSongIds() != null && !filter.getSongIds().isEmpty()) {
            spec = spec.and((root, query, cb) -> root.join("songs").get("id").in(filter.getSongIds()));
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Author> authorsPage = authorDao.findAll(spec, pageable);
        authorsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return authorsPage.map(AuthorDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AuthorDto> findAuthorsBySongId(Long songId, int page, int size) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id can't be null");
        }

        if (!songDao.existsById(songId)) {
            throw new IllegalArgumentException("Song not found");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Author> authorsPage = authorDao.findBySongsId(songId, pageable);

        authorsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return authorsPage.map(AuthorDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AuthorDto> findAuthorsBySongName(String songName, int page, int size) {
        if (songName == null || songName.isBlank()) {
            throw new IllegalArgumentException("Song name can't be null or empty");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Author> authorsPage = authorDao.findBySongsNameIgnoreCase(songName.trim(), pageable);

        authorsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return authorsPage.map(AuthorDto::fromEntity);
    }

    @Transactional
    @Override
    public void saveAuthor(AuthorDto authorDto) {
        Author author = authorDto.toEntity();
        authorDao.save(author);
    }

    @Transactional
    @Override
    public void updateAuthor(AuthorDto authorDto) {
        Author existingAuthor = authorDao.findById(authorDto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Author not found"));
        if (authorDto.getName() != null && !authorDto.getName().isBlank()) {
            existingAuthor.setName(authorDto.getName().trim());
        }
        if (authorDto.getSongIds() != null && !authorDto.getSongIds().isEmpty()) {
            List<Song> songs = songDao.findAllById(authorDto.getSongIds());
            existingAuthor.setSongs(new HashSet<>(songs));
        }
        authorDao.save(existingAuthor);
    }

    @Transactional
    @Override
    public void deleteAuthor(Long authorId) {
        if (authorId == null) {
            throw new IllegalArgumentException("Author id can't be null");
        }
        Author author = authorDao.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author not found"));
        authorDao.delete(author);
    }

    @Transactional
    @Override
    public void addSongToAuthor(Long authorId, Long songId) {
        if (authorId == null) {
            throw new IllegalArgumentException("Author id can't be null");
        }
        if (songId == null) {
            throw new IllegalArgumentException("Song id can't be null");
        }
        Author author = authorDao.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author not found"));
        Song song = songDao.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found"));

        if (author.getSongs().contains(song)) {
            throw new IllegalStateException("Song already belongs to this author");
        }

        author.getSongs().add(song);
        song.getAuthors().add(author);

        authorDao.save(author);
        songDao.save(song);
    }

    @Transactional
    @Override
    public void removeSongFromAuthor(Long authorId, Long songId) {
        if (authorId == null) {
            throw new IllegalArgumentException("Author id can't be null");
        }
        if (songId == null) {
            throw new IllegalArgumentException("Song id can't be null");
        }
        Author author = authorDao.findById(authorId)
                .orElseThrow(() -> new EntityNotFoundException("Author not found"));
        Song song = songDao.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found"));

        if (!author.getSongs().contains(song)) {
            throw new IllegalStateException("Song does not belong to this author");
        }

        author.getSongs().remove(song);
        song.getAuthors().remove(author);

        authorDao.save(author);
        songDao.save(song);
    }

}