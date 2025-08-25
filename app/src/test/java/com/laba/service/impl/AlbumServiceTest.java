package com.laba.service.impl;

import com.laba.dao.AlbumDao;
import com.laba.dao.SongDao;
import com.laba.dto.AlbumDto;
import com.laba.entity.Album;
import com.laba.entity.Genre;
import com.laba.entity.Song;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;

@ExtendWith(MockitoExtension.class)
class AlbumServiceTest {

    @Mock
    private AlbumDao albumDao;
    @Mock
    private SongDao songDao;
    private AlbumServiceImpl albumService;
    private Album album;
    private AlbumDto albumDto;
    private Song song;

    @BeforeEach
    void setUp() {
        song = new Song();
        song.setId(2L);
        song.setName("S");
        song.setGenres(new HashSet<>(List.of(Genre.ROCK)));
        song.setAlbums(new HashSet<>());

        album = new Album();
        album.setId(1L);
        album.setName("A");
        album.setSongs(new HashSet<>(List.of(song)));

        albumDto = AlbumDto.fromEntity(album);

        albumService = new AlbumServiceImpl(albumDao, songDao);
    }

    @Test
    void testGetAlbumByIdFound() {
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));
        AlbumDto result = albumService.getAlbumById(1L);
        assertNotNull(result);
        assertEquals(album.getName(), result.getName());
    }

    @Test
    void testGetAlbumByIdNotFound() {
        when(albumDao.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> albumService.getAlbumById(99L));
    }

    @Test
    void testGetAlbumByIdNull() {
        assertThrows(IllegalArgumentException.class, () -> albumService.getAlbumById(null));
    }

    @Test
    void testGetAllAlbums() {
        when(albumDao.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result = albumService.getAllAlbums(0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAlbumsByNameSuccess() {
        when(albumDao.findByNameIgnoreCase(eq("A"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result = albumService.findAlbumsByName("A", 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAlbumsByNameCaseInsensitive() {
        when(albumDao.findByNameIgnoreCase(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result1 = albumService.findAlbumsByName("A", 0, 10);
        Page<AlbumDto> result2 = albumService.findAlbumsByName("a", 0, 10);
        assertEquals(1, result1.getContent().size());
        assertEquals(1, result2.getContent().size());
        verify(albumDao, times(2)).findByNameIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void testFindAlbumsByNameInvalid() {
        assertThrows(IllegalArgumentException.class, () -> albumService.findAlbumsByName(null, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> albumService.findAlbumsByName("   ", 0, 10));
    }

    @Test
    void testFindAlbumsByGenre() {
        when(albumDao.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result = albumService.findAlbumsByGenre(Genre.ROCK, 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAlbumsByGenreNull() {
        assertThrows(IllegalArgumentException.class, () -> albumService.findAlbumsByGenre(null, 0, 10));
    }

    @Test
    void testFindAlbumsBySongId() {
        when(songDao.existsById(2L)).thenReturn(true);
        when(albumDao.findBySongsId(eq(2L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result = albumService.findAlbumsBySongId(2L, 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAlbumsBySongIdNull() {
        assertThrows(IllegalArgumentException.class, () -> albumService.findAlbumsBySongId(null, 0, 10));
    }

    @Test
    void testFindAlbumsBySongName() {
        when(albumDao.findBySongsNameIgnoreCase(eq("S"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result = albumService.findAlbumsBySongName("S", 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAlbumsBySongNameCaseInsensitive() {
        when(albumDao.findBySongsNameIgnoreCase(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result1 = albumService.findAlbumsBySongName("S", 0, 10);
        Page<AlbumDto> result2 = albumService.findAlbumsBySongName("s", 0, 10);
        assertEquals(1, result1.getContent().size());
        assertEquals(1, result2.getContent().size());
        verify(albumDao, times(2)).findBySongsNameIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void testFindAlbumsBySongNameInvalid() {
        assertThrows(IllegalArgumentException.class, () -> albumService.findAlbumsBySongName(null, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> albumService.findAlbumsBySongName("   ", 0, 10));
    }

    @Test
    void testFindAlbumsByFilterNull() {
        when(albumDao.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result = albumService.findAlbumsByFilter(null, 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAlbumsByFilterWithName() {
        AlbumDto filter = new AlbumDto();
        filter.setName("A");
        when(albumDao.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(album)));
        Page<AlbumDto> result = albumService.findAlbumsByFilter(filter, 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testSaveAlbumSuccess() {
        AlbumDto dto = AlbumDto.fromEntity(album);
        albumService.saveAlbum(dto);
        verify(albumDao).save(any(Album.class));
    }

    @Test
    void testUpdateAlbumSuccess() {
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));
        AlbumDto dto = AlbumDto.fromEntity(album);
        albumService.updateAlbum(dto);
        verify(albumDao).save(any(Album.class));
    }

    @Test
    void testUpdateAlbum_missingId() {
        AlbumDto dto = AlbumDto.fromEntity(album);
        dto.setId(null);
        assertThrows(EntityNotFoundException.class, () -> albumService.updateAlbum(dto));
    }

    @Test
    void testDeleteAlbumSuccess() {
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));
        albumService.deleteAlbum(1L);
        verify(albumDao, times(1)).delete(album);
    }

    @Test
    void testDeleteAlbumNotFound() {
        when(albumDao.findById(2L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> albumService.deleteAlbum(2L));
    }

    @Test
    void testDeleteAlbumNull() {
        assertThrows(IllegalArgumentException.class, () -> albumService.deleteAlbum(null));
    }

    @Test
    void testAddSongSuccess() {
        Album newAlbum = new Album();
        newAlbum.setId(3L);
        newAlbum.setSongs(new HashSet<>());

        Song newSong = new Song();
        newSong.setId(4L);
        newSong.setAlbums(new HashSet<>());

        when(albumDao.findById(3L)).thenReturn(Optional.of(newAlbum));
        when(songDao.findById(4L)).thenReturn(Optional.of(newSong));

        albumService.addSong(3L, 4L);
        assertTrue(newAlbum.getSongs().contains(newSong));
        assertTrue(newSong.getAlbums().contains(newAlbum));
        verify(albumDao, times(1)).save(newAlbum);
        verify(songDao, times(1)).save(newSong);
    }

    @Test
    void testAddSongAlreadyExists() {
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));
        when(songDao.findById(2L)).thenReturn(Optional.of(song));
        assertThrows(IllegalStateException.class, () -> albumService.addSong(1L, 2L));
    }

    @Test
    void testRemoveSongSuccess() {
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));
        when(songDao.findById(2L)).thenReturn(Optional.of(song));
        albumService.removeSong(1L, 2L);
        assertFalse(album.getSongs().contains(song));
        assertFalse(song.getAlbums().contains(album));
    }

    @Test
    void testRemoveSongNotExists() {
        Album emptyAlbum = new Album();
        emptyAlbum.setId(5L);
        emptyAlbum.setSongs(new HashSet<>());
        when(albumDao.findById(5L)).thenReturn(Optional.of(emptyAlbum));
        when(songDao.findById(2L)).thenReturn(Optional.of(song));
        assertThrows(IllegalStateException.class, () -> albumService.removeSong(5L, 2L));
    }

}