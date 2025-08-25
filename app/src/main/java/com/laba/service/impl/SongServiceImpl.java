package com.laba.service.impl;

import com.laba.dao.AlbumDao;
import com.laba.dao.AuthorDao;
import com.laba.dao.SongDao;
import com.laba.dto.SongDto;
import com.laba.entity.Album;
import com.laba.entity.Author;
import com.laba.entity.Genre;
import com.laba.entity.Song;
import com.laba.service.SongService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Join;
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
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * {@link SongService} Implementation
 */
@Service
public class SongServiceImpl implements SongService {

    private final SongDao songDao;
    private final AuthorDao authorDao;
    private final AlbumDao albumDao;

    @Autowired
    public SongServiceImpl(SongDao songDao, AuthorDao authorDao, AlbumDao albumDao) {
        this.songDao = songDao;
        this.authorDao = authorDao;
        this.albumDao = albumDao;
    }

    @Transactional(readOnly = true)
    @Override
    public SongDto getSongById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        Song song = songDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Song not found"));

        Hibernate.initialize(song.getAuthors());
        Hibernate.initialize(song.getAlbums());
        Hibernate.initialize(song.getGenres());

        return SongDto.fromEntity(song);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<SongDto> getAllSongs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songsPage = songDao.findAll(pageable);

        songsPage.forEach(song -> {
            Hibernate.initialize(song.getAuthors());
            Hibernate.initialize(song.getAlbums());
            Hibernate.initialize(song.getGenres());
        });

        return songsPage.map(SongDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<SongDto> findSongsByName(String name, int page, int size) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be null or blank");
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songsPage = songDao.findByNameIgnoreCase(name.trim(), pageable);

        songsPage.forEach(song -> {
            Hibernate.initialize(song.getAuthors());
            Hibernate.initialize(song.getAlbums());
        });

        return songsPage.map(SongDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<SongDto> findSongsByAuthorId(Long authorId, int page, int size) {
        if (authorId == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        if (!authorDao.existsById(authorId)) {
            throw new IllegalArgumentException("Author not found");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songsPage = songDao.findByAuthors_Id(authorId, pageable);

        songsPage.forEach(song -> {
            Hibernate.initialize(song.getAlbums());
            Hibernate.initialize(song.getGenres());
        });

        return songsPage.map(SongDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<SongDto> findSongsByAuthorName(String authorName, int page, int size) {
        if (authorName == null || authorName.isBlank()) {
            throw new IllegalArgumentException("Name must not be null or blank");
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songsPage = songDao.findByAuthors_NameIgnoreCase(authorName.trim(), pageable);
        songsPage.forEach(song -> Hibernate.initialize(song.getAuthors()));

        return songsPage.map(SongDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<SongDto> findSongsByAlbumId(Long albumId, int page, int size) {
        if (albumId == null) {
            throw new IllegalArgumentException("Id must not be null");
        }
        if (!albumDao.existsById(albumId)) {
            throw new EntityNotFoundException("Album not found");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songsPage = songDao.findByAlbums_Id(albumId, pageable);

        songsPage.forEach(song -> {
            Hibernate.initialize(song.getAlbums());
            Hibernate.initialize(song.getGenres());
        });

        return songsPage.map(SongDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<SongDto> findSongsByAlbumName(String albumName, int page, int size) {
        if (albumName == null || albumName.isBlank()) {
            throw new IllegalArgumentException("Name must not be null or blank");
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songsPage = songDao.findByAlbums_NameIgnoreCase(albumName.trim(), pageable);

        songsPage.forEach(song -> Hibernate.initialize(song.getAlbums()));

        return songsPage.map(SongDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<SongDto> findSongsByGenre(Genre genre, int page, int size) {
        if (genre == null) {
            throw new IllegalArgumentException("Genre must not be null");
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songsPage = songDao.findByGenresContaining(genre, pageable);

        songsPage.forEach(song -> {
            Hibernate.initialize(song.getAlbums());
            Hibernate.initialize(song.getGenres());
        });

        return songsPage.map(SongDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<SongDto> findSongsByFilter(SongDto filter, int page, int size) {
        if (filter == null) {
            return getAllSongs(page, size);
        }

        Specification<Song> spec = Specification.where(null);

        if (filter.getId() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("id"), filter.getId()));
        }
        if (filter.getName() != null && !filter.getName().isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), filter.getName().toLowerCase()));
        }
        if (filter.getDuration() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("duration"), filter.getDuration()));
        }
        if (filter.getReleaseDate() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("releaseDate"), filter.getReleaseDate()));
        }
        if (filter.getGenres() != null && !filter.getGenres().isEmpty()) {
            Set<Genre> genreEnums = filter.getGenres().stream()
                    .map(Genre::fromString)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            if (!genreEnums.isEmpty()) {
                spec = spec.and((root, query, cb) -> {
                    Join<Song, Genre> genresJoin = root.join("genres");
                    return genresJoin.in(genreEnums);
                });
            } else {
                spec = spec.and((root, query, cb) -> cb.disjunction());
            }
        }

        if (filter.getAuthorIds() != null && !filter.getAuthorIds().isEmpty()) {
            spec = spec.and((root, query, cb) -> root.join("authors").get("id").in(filter.getAuthorIds()));
        }
        if (filter.getAlbumIds() != null && !filter.getAlbumIds().isEmpty()) {
            spec = spec.and((root, query, cb) -> root.join("albums").get("id").in(filter.getAlbumIds()));
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Song> songsPage = songDao.findAll(spec, pageable);

        songsPage.forEach(song -> {
            Hibernate.initialize(song.getAuthors());
            Hibernate.initialize(song.getAlbums());
        });

        return songsPage.map(SongDto::fromEntity);
    }

    @Override
    @Transactional
    public void saveSong(SongDto songDto) {
        Song song = songDto.toEntity();
        songDao.save(song);
    }

    @Override
    @Transactional
    public void updateSong(SongDto songDto) {

        Song existingSong = songDao.findById(songDto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Song not found"));

        if (songDto.getName() != null && !songDto.getName().isBlank()) {
            existingSong.setName(songDto.getName().trim());
        }
        if (songDto.getDuration() != null) {
            existingSong.setDuration(songDto.getDuration());
        }
        if (songDto.getReleaseDate() != null) {
            existingSong.setReleaseDate(songDto.getReleaseDate());
        }

        if (songDto.getGenres() != null) {
            Set<Genre> newGenres = songDto.getGenres().stream()
                    .map(Genre::fromString)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            existingSong.setGenres(newGenres);
        }

        if (songDto.getAuthorIds() != null && !songDto.getAuthorIds().isEmpty()) {
            List<Author> authors = authorDao.findAllById(songDto.getAuthorIds());
            existingSong.setAuthors(new HashSet<>(authors));
        }
        if (songDto.getAlbumIds() != null && !songDto.getAlbumIds().isEmpty()) {
            List<Album> albums = albumDao.findAllById(songDto.getAlbumIds());
            existingSong.setAlbums(new HashSet<>(albums));
        }

        songDao.save(existingSong);
    }

    @Transactional
    @Override
    public void deleteSong(Long songId) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id can't be null");
        }
        Song song = songDao.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found"));
        songDao.delete(song);
    }

    @Transactional
    @Override
    public void addAuthor(Long songId, Long authorId) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id must not be null");
        }
        if (authorId == null) {
            throw new IllegalArgumentException("Author id must not be null");
        }
        Song song = songDao.findById(songId).orElseThrow(() -> new EntityNotFoundException("Song not found"));
        Author author = authorDao.findById(authorId).orElseThrow(() -> new EntityNotFoundException("Author not found"));

        if (song.getAuthors().contains(author)) {
            throw new IllegalStateException("Author already assigned");
        }

        song.addAuthor(author);
        songDao.save(song);
    }

    @Transactional
    @Override
    public void removeAuthor(Long songId, Long authorId) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id must not be null");
        }
        if (authorId == null) {
            throw new IllegalArgumentException("Author id must not be null");
        }
        Song song = songDao.findById(songId).orElseThrow(() -> new EntityNotFoundException("Song not found"));
        Author author = authorDao.findById(authorId).orElseThrow(() -> new EntityNotFoundException("Author not found"));

        if (!song.getAuthors().contains(author)) {
            throw new IllegalStateException("Author not assigned to this song");
        }

        song.removeAuthor(author);
        songDao.save(song);
    }

    @Transactional
    @Override
    public void addAlbum(Long songId, Long albumId) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id must not be null");
        }
        if (albumId == null) {
            throw new IllegalArgumentException("Album id must not be null");
        }
        Song song = songDao.findById(songId).orElseThrow(() -> new EntityNotFoundException("Song not found"));
        Album album = albumDao.findById(albumId).orElseThrow(() -> new EntityNotFoundException("Album not found"));

        if (song.getAlbums().contains(album)) {
            throw new IllegalStateException("Album already contains this song");
        }

        song.addAlbum(album);
        songDao.save(song);
    }

    @Transactional
    @Override
    public void removeAlbum(Long songId, Long albumId) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id must not be null");
        }
        if (albumId == null) {
            throw new IllegalArgumentException("Album id must not be null");
        }
        Song song = songDao.findById(songId).orElseThrow(() -> new EntityNotFoundException("Song not found"));
        Album album = albumDao.findById(albumId).orElseThrow(() -> new EntityNotFoundException("Album not found"));

        if (!song.getAlbums().contains(album)) {
            throw new IllegalStateException("Album does not contain this song");
        }

        song.removeAlbum(album);
        songDao.save(song);
    }

    @Transactional
    @Override
    public void addGenre(Long songId, Genre genre) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id must not be null");
        }
        if (genre == null) {
            throw new IllegalArgumentException("Genre must not be null");
        }

        Song song = songDao.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found"));

        if (song.getGenres().contains(genre)) {
            throw new IllegalStateException("Song already has genre " + genre);
        }

        song.getGenres().add(genre);
        songDao.save(song);
    }

    @Transactional
    @Override
    public void removeGenre(Long songId, Genre genre) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id must not be null");
        }
        if (genre == null) {
            throw new IllegalArgumentException("Genre must not be null");
        }

        Song song = songDao.findById(songId)
                .orElseThrow(() -> new EntityNotFoundException("Song not found"));

        if (!song.getGenres().contains(genre)) {
            throw new IllegalStateException("Song does not have genre " + genre);
        }

        song.getGenres().remove(genre);
        songDao.save(song);
    }

}