package com.laba.service.impl;

import com.laba.dao.AlbumDao;
import com.laba.dao.SongDao;
import com.laba.dto.AlbumDto;
import com.laba.entity.Album;
import com.laba.entity.Genre;
import com.laba.entity.Song;
import com.laba.service.AlbumService;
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
 * {@link AlbumService} Implementation
 */
@Service
public class AlbumServiceImpl implements AlbumService {

    private final AlbumDao albumDao;
    private final SongDao songDao;

    @Autowired
    public AlbumServiceImpl(AlbumDao albumDao, SongDao songDao) {
        this.albumDao = albumDao;
        this.songDao = songDao;
    }

    @Transactional(readOnly = true)
    @Override
    public AlbumDto getAlbumById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Album id can't be null");
        }

        Album album = albumDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Album not found"));
        Hibernate.initialize(album.getSongs());

        return AlbumDto.fromEntity(album);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AlbumDto> getAllAlbums(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Album> albumsPage = albumDao.findAll(pageable);

        albumsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return albumsPage.map(AlbumDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AlbumDto> findAlbumsByName(String name, int page, int size) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name can't be null or empty");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Album> albumsPage = albumDao.findByNameIgnoreCase(name.trim(), pageable);

        albumsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return albumsPage.map(AlbumDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AlbumDto> findAlbumsByGenre(Genre genre, int page, int size) {
        if (genre == null) {
            throw new IllegalArgumentException("Genre can't be null");
        }

        AlbumDto filter = new AlbumDto();
        filter.getGenres().add(genre.name());

        return findAlbumsByFilter(filter, page, size);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AlbumDto> findAlbumsBySongId(Long songId, int page, int size) {
        if (songId == null) {
            throw new IllegalArgumentException("Song id can't be null");
        }
        if (!songDao.existsById(songId)) {
            throw new IllegalArgumentException("Song not found");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Album> albumsPage = albumDao.findBySongsId(songId, pageable);

        albumsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return albumsPage.map(AlbumDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AlbumDto> findAlbumsBySongName(String songName, int page, int size) {
        if (songName == null || songName.isBlank()){
            throw new IllegalArgumentException("Song name can't be null or empty");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Album> albumsPage = albumDao.findBySongsNameIgnoreCase(songName.trim(), pageable);

        albumsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return albumsPage.map(AlbumDto::fromEntity);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AlbumDto> findAlbumsByFilter(AlbumDto filter, int page, int size) {
        if (filter == null) {
            return getAllAlbums(page, size);
        }

        Specification<Album> spec = Specification.where(null);

        if (filter.getId() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("id"), filter.getId()));
        }
        if (filter.getName() != null && !filter.getName().isBlank()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), filter.getName().toLowerCase()));
        }

        if (filter.getGenres() != null && !filter.getGenres().isEmpty()) {
            Set<Genre> genreEnums = filter.getGenres().stream()
                    .map(Genre::fromString)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            if (!genreEnums.isEmpty()) {
                spec = spec.and((root, query, cb) -> {
                    Join<Album, Song> songsJoin = root.join("songs");
                    Join<Song, Genre> genresJoin = songsJoin.join("genres");
                    return genresJoin.in(genreEnums);
                });
            } else {
                spec = spec.and((root, query, cb) -> cb.disjunction());
            }
        }

        if (filter.getSongIds() != null && !filter.getSongIds().isEmpty()) {
            spec = spec.and((root, query, cb) -> root.join("songs").get("id").in(filter.getSongIds()));
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Album> albumsPage = albumDao.findAll(spec, pageable);
        albumsPage.forEach(a -> Hibernate.initialize(a.getSongs()));

        return albumsPage.map(AlbumDto::fromEntity);
    }

    @Transactional
    @Override
    public void saveAlbum(AlbumDto albumDto) {
        Album album = albumDto.toEntity();
        albumDao.save(album);
    }

    @Transactional
    @Override
    public void updateAlbum(AlbumDto albumDto) {

        Album existingAlbum = albumDao.findById(albumDto.getId())
                .orElseThrow(() -> new EntityNotFoundException("Album not found"));

        if (albumDto.getName() != null && !albumDto.getName().isBlank()) {
            existingAlbum.setName(albumDto.getName().trim());
        }

        if (albumDto.getSongIds() != null && !albumDto.getSongIds().isEmpty()) {
            List<Song> songs = songDao.findAllById(albumDto.getSongIds());
            existingAlbum.setSongs(new HashSet<>(songs));
        }

        albumDao.save(existingAlbum);
    }

    @Transactional
    @Override
    public void deleteAlbum(Long albumId) {
        if (albumId == null) {
            throw new IllegalArgumentException("Album id can't be null");
        }
        Album album = albumDao.findById(albumId).orElseThrow(() -> new EntityNotFoundException("Album not found"));
        albumDao.delete(album);
    }

    @Transactional
    @Override
    public void addSong(Long albumId, Long songId) {
        if (albumId == null) {
            throw new IllegalArgumentException("Album id must not be null");
        }
        if (songId == null) {
            throw new IllegalArgumentException("Song id must not be null");
        }

        Album album = albumDao.findById(albumId).orElseThrow(() -> new EntityNotFoundException("Album not found"));
        Song song = songDao.findById(songId).orElseThrow(() -> new EntityNotFoundException("Song not found"));

        if (album.getSongs().contains(song)) {
            throw new IllegalStateException("Song already belongs to this album");
        }

        album.getSongs().add(song);
        song.getAlbums().add(album);

        albumDao.save(album);
        songDao.save(song);
    }

    @Transactional
    @Override
    public void removeSong(Long albumId, Long songId) {
        if (albumId == null) {
            throw new IllegalArgumentException("Album id must not be null");
        }
        if (songId == null) {
            throw new IllegalArgumentException("Song id must not be null");
        }

        Album album = albumDao.findById(albumId).orElseThrow(() -> new EntityNotFoundException("Album not found"));
        Song song = songDao.findById(songId).orElseThrow(() -> new EntityNotFoundException("Song not found"));

        if (!album.getSongs().contains(song)) {
            throw new IllegalStateException("Song does not belong to this album");
        }

        album.getSongs().remove(song);
        song.getAlbums().remove(album);

        albumDao.save(album);
        songDao.save(song);
    }
}