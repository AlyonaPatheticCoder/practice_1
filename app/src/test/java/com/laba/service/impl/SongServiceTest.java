package com.laba.service.impl;

import com.laba.dao.AlbumDao;
import com.laba.dao.AuthorDao;
import com.laba.dao.SongDao;
import com.laba.dto.SongDto;
import com.laba.entity.Album;
import com.laba.entity.Author;
import com.laba.entity.Genre;
import com.laba.entity.Song;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.Duration;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.PageImpl;

@ExtendWith(MockitoExtension.class)
class SongServiceTest {
    @Mock
    private SongDao songDao;
    @Mock
    private AuthorDao authorDao;
    @Mock
    private AlbumDao albumDao;

    private SongServiceImpl songService;
    private Song song;
    private Author author;
    private Album album;

    @BeforeEach
    void setUp() {
        song = new Song();
        song.setId(1L);
        song.setName("Song");
        song.setDuration(Duration.ofMinutes(3));
        song.setReleaseDate(LocalDate.now().minusDays(1));
        song.setAuthors(new HashSet<>());
        song.setAlbums(new HashSet<>());
        song.setGenres(new HashSet<>());

        author = new Author();
        author.setId(1L);
        author.setName("Author");
        author.setSongs(new HashSet<>());

        album = new Album();
        album.setId(1L);
        album.setName("Album");
        album.setSongs(new HashSet<>());

        songService = new SongServiceImpl(songDao, authorDao, albumDao);
    }

    @Test
    void testGetSongById_success() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        SongDto result = songService.getSongById(1L);
        assertNotNull(result);
        assertEquals(song.getName(), result.getName());
        verify(songDao).findById(1L);
    }

    @Test
    void testGetSongById_nullId() {
        assertThrows(IllegalArgumentException.class, () -> songService.getSongById(null));
    }

    @Test
    void testGetSongById_notFound() {
        when(songDao.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> songService.getSongById(1L));
    }

    @Test
    void testGetAllSongs_success() {
        when(songDao.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(song)));
        Page<SongDto> result = songService.getAllSongs(0, 10);
        assertEquals(1, result.getTotalElements());
        assertEquals(song.getName(), result.getContent().get(0).getName());
        verify(songDao).findAll(any(Pageable.class));
    }

    @Test
    void testFindByNameCaseInsensitive() {
        when(songDao.findByNameIgnoreCase(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(song)));
        Page<SongDto> result1 = songService.findSongsByName("S", 0, 10);
        Page<SongDto> result2 = songService.findSongsByName("s", 0, 10);
        assertEquals(1, result1.getContent().size());
        assertEquals(1, result2.getContent().size());
        verify(songDao, times(2)).findByNameIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void testFindSongsByName_invalidName_throws() {
        assertThrows(IllegalArgumentException.class, () -> songService.findSongsByName(" ", 0, 10));
    }

    @Test
    void testFindSongsByAuthorId_success() {
        when(authorDao.existsById(1L)).thenReturn(true);
        when(songDao.findByAuthors_Id(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(song)));
        Page<SongDto> result = songService.findSongsByAuthorId(1L, 0, 10);
        assertThat(result.getContent()).hasSize(1);
        verify(songDao).findByAuthors_Id(eq(1L), any(Pageable.class));
    }

    @Test
    void testFindSongsByAuthorId_authorNotFound_throws() {
        when(authorDao.existsById(1L)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> songService.findSongsByAuthorId(1L, 0, 10));
    }

    @Test
    void testSongsByAuthorNameCaseInsensitive() {
        when(songDao.findByAuthors_NameIgnoreCase(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(song)));
        Page<SongDto> result1 = songService.findSongsByAuthorName("A", 0, 10);
        Page<SongDto> result2 = songService.findSongsByAuthorName("a", 0, 10);
        assertEquals(1, result1.getContent().size());
        assertEquals(1, result2.getContent().size());
        verify(songDao, times(2)).findByAuthors_NameIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void testFindSongsByAlbumId_success() {
        when(albumDao.existsById(1L)).thenReturn(true);
        when(songDao.findByAlbums_Id(eq(1L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(song)));
        Page<SongDto> result = songService.findSongsByAlbumId(1L, 0, 10);
        assertEquals(1, result.getContent().size());
        verify(songDao).findByAlbums_Id(eq(1L), any(Pageable.class));
    }

    @Test
    void testFindSongsByAlbumId_albumNotFound_throws() {
        when(albumDao.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> songService.findSongsByAlbumId(1L, 0, 10));
    }


    @Test
    void testSongsByAlbumNameCaseInsensitive() {
        when(songDao.findByAlbums_NameIgnoreCase(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(song)));
        Page<SongDto> result1 = songService.findSongsByAlbumName("A", 0, 10);
        Page<SongDto> result2 = songService.findSongsByAlbumName("a", 0, 10);
        assertEquals(1, result1.getContent().size());
        assertEquals(1, result2.getContent().size());
        verify(songDao, times(2)).findByAlbums_NameIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void testFindSongsByGenre_success() {
        when(songDao.findByGenresContaining(eq(Genre.ROCK), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(song)));
        Page<SongDto> result = songService.findSongsByGenre(Genre.ROCK, 0, 10);
        assertEquals(1, result.getContent().size());
        verify(songDao).findByGenresContaining(eq(Genre.ROCK), any(Pageable.class));
    }

    @Test
    void testFindSongsByGenre_null_throws() {
        assertThrows(IllegalArgumentException.class, () -> songService.findSongsByGenre(null, 0, 10));
    }

    @Test
    void testFindSongsByFilter_success() {
        SongDto filter = new SongDto();
        filter.setName("Song");

        Pageable pageable = PageRequest.of(0, 10);
        Page<Song> songPage = new PageImpl<>(List.of(song), pageable, 1);
        when(songDao.findAll((Specification<Song>) any(), eq(pageable))).thenReturn(songPage);

        Page<SongDto> result = songService.findSongsByFilter(filter, 0, 10);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Song");
        verify(songDao).findAll((Specification<Song>) any(), eq(pageable));
    }

    @Test
    void testFindSongsByFilter_null_returnsAll() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Song> songPage = new PageImpl<>(List.of(song), pageable, 1);
        when(songDao.findAll(pageable)).thenReturn(songPage);
        Page<SongDto> result = songService.findSongsByFilter(null, 0, 10);
        assertThat(result.getContent()).hasSize(1);
        verify(songDao).findAll(pageable);
    }

    @Test
    void testSaveSong_success() {
        SongDto dto = SongDto.fromEntity(song);
        songService.saveSong(dto);
        verify(songDao).save(any(Song.class));
    }

    @Test
    void testUpdateSong_success() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        SongDto dto = SongDto.fromEntity(song);
        songService.updateSong(dto);
        verify(songDao).save(any(Song.class));
    }

    @Test
    void testUpdateSong_missingId() {
        SongDto dto = SongDto.fromEntity(song);
        dto.setId(null);
        assertThrows(EntityNotFoundException.class, () -> songService.updateSong(dto));
    }

    @Test
    void testDeleteSong_success() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        songService.deleteSong(1L);
        verify(songDao).delete(song);
    }

    @Test
    void testDeleteSong_nullId() {
        assertThrows(IllegalArgumentException.class, () -> songService.deleteSong(null));
    }

    @Test
    void testAddAuthor_success() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        songService.addAuthor(1L, 1L);
        assertTrue(song.getAuthors().contains(author));
        verify(songDao).save(song);
    }

    @Test
    void testAddAuthor_alreadyAssigned() {
        song.getAuthors().add(author);
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        assertThrows(IllegalStateException.class, () -> songService.addAuthor(1L, 1L));
    }

    @Test
    void testRemoveAuthor_success() {
        song.getAuthors().add(author);
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        songService.removeAuthor(1L, 1L);
        assertFalse(song.getAuthors().contains(author));
        verify(songDao).save(song);
    }

    @Test
    void testRemoveAuthor_notAssigned() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        assertThrows(IllegalStateException.class, () -> songService.removeAuthor(1L, 1L));
    }

    @Test
    void testAddAlbum_success() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));
        songService.addAlbum(1L, 1L);
        assertTrue(song.getAlbums().contains(album));
        verify(songDao).save(song);
    }

    @Test
    void testAddAlbum_alreadyAssigned() {
        song.getAlbums().add(album);
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));
        assertThrows(IllegalStateException.class, () -> songService.addAlbum(1L, 1L));
    }

    @Test
    void testRemoveAlbum_success() {
        song.getAlbums().add(album);
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));
        songService.removeAlbum(1L, 1L);
        assertFalse(song.getAlbums().contains(album));
        verify(songDao).save(song);
    }

    @Test
    void testRemoveAlbum_notAssigned() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        when(albumDao.findById(1L)).thenReturn(Optional.of(album));

        assertThrows(IllegalStateException.class, () -> songService.removeAlbum(1L, 1L));
    }

    @Test
    void testAddGenre_success() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        songService.addGenre(1L, Genre.ROCK);
        assertTrue(song.getGenres().contains(Genre.ROCK));
        verify(songDao).save(song);
    }

    @Test
    void testAddGenre_alreadyExists() {
        song.getGenres().add(Genre.ROCK);
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        assertThrows(IllegalStateException.class, () -> songService.addGenre(1L, Genre.ROCK));
    }

    @Test
    void testRemoveGenre_success() {
        song.getGenres().add(Genre.ROCK);
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        songService.removeGenre(1L, Genre.ROCK);
        assertFalse(song.getGenres().contains(Genre.ROCK));
        verify(songDao).save(song);
    }

    @Test
    void testRemoveGenre_notExists() {
        when(songDao.findById(1L)).thenReturn(Optional.of(song));
        assertThrows(IllegalStateException.class, () -> songService.removeGenre(1L, Genre.ROCK));
    }
}