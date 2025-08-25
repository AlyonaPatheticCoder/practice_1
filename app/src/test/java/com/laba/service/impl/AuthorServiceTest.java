package com.laba.service.impl;

import com.laba.dao.AuthorDao;
import com.laba.dao.SongDao;
import com.laba.dto.AuthorDto;
import com.laba.entity.Author;
import com.laba.entity.Song;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorDao authorDao;
    @Mock
    private SongDao songDao;
    private AuthorServiceImpl authorService;
    private Author author;
    private AuthorDto authorDto;
    private Song song;

    @BeforeEach
    void setUp() {
        song = new Song();
        song.setId(2L);
        song.setName("S");
        song.setAuthors(new HashSet<>());

        author = new Author();
        author.setId(1L);
        author.setName("A");
        author.setSongs(new HashSet<>(List.of(song)));
        song.getAuthors().add(author);

        authorDto = AuthorDto.fromEntity(author);
        authorService = new AuthorServiceImpl(authorDao, songDao);
    }

    @Test
    void testGetAuthorByIdFound() {
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        AuthorDto result = authorService.getAuthorById(1L);
        assertNotNull(result);
        assertEquals(author.getName(), result.getName());
    }

    @Test
    void testGetAuthorByIdNotFound() {
        when(authorDao.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> authorService.getAuthorById(1L));
    }

    @Test
    void testGetAuthorByIdNull() {
        assertThrows(IllegalArgumentException.class, () -> authorService.getAuthorById(null));
    }

    @Test
    void testGetAllAuthors() {
        when(authorDao.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(author)));
        Page<AuthorDto> result = authorService.getAllAuthors(0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAuthorsByNameSuccess() {
        when(authorDao.findByNameIgnoreCase(eq("A"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(author)));
        Page<AuthorDto> result = authorService.findAuthorsByName("A", 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAuthorsByNameCaseInsensitive() {
        when(authorDao.findByNameIgnoreCase(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(author)));
        Page<AuthorDto> result1 = authorService.findAuthorsByName("A", 0, 10);
        Page<AuthorDto> result2 = authorService.findAuthorsByName("a", 0, 10);
        assertEquals(1, result1.getContent().size());
        assertEquals(1, result2.getContent().size());
        verify(authorDao, times(2)).findByNameIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void testFindAuthorsByNameInvalid() {
        assertThrows(IllegalArgumentException.class, () -> authorService.findAuthorsByName(null, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> authorService.findAuthorsByName("   ", 0, 10));
    }

    @Test
    void testFindAuthorsByFilterNull() {
        when(authorDao.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(author)));
        Page<AuthorDto> result = authorService.findAuthorsByFilter(null, 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAuthorsByFilterWithName() {
        AuthorDto filter = new AuthorDto();
        filter.setName("A");
        when(authorDao.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(author)));
        Page<AuthorDto> result = authorService.findAuthorsByFilter(filter, 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAuthorsBySongId() {
        when(songDao.existsById(2L)).thenReturn(true);
        when(authorDao.findBySongsId(eq(2L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(author)));
        Page<AuthorDto> result = authorService.findAuthorsBySongId(2L, 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAuthorsBySongIdNull() {
        assertThrows(IllegalArgumentException.class, () -> authorService.findAuthorsBySongId(null, 0, 10));
    }

    @Test
    void testFindAuthorsBySongName() {
        when(authorDao.findBySongsNameIgnoreCase(eq("S"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(author)));
        Page<AuthorDto> result = authorService.findAuthorsBySongName("S", 0, 10);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testFindAuthorsBySongNameCaseInsensitive() {
        when(authorDao.findBySongsNameIgnoreCase(anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(author)));
        Page<AuthorDto> result1 = authorService.findAuthorsBySongName("S", 0, 10);
        Page<AuthorDto> result2 = authorService.findAuthorsBySongName("s", 0, 10);
        assertEquals(1, result1.getContent().size());
        assertEquals(1, result2.getContent().size());
        verify(authorDao, times(2)).findBySongsNameIgnoreCase(anyString(), any(Pageable.class));
    }

    @Test
    void testFindAuthorsBySongNameInvalid() {
        assertThrows(IllegalArgumentException.class, () -> authorService.findAuthorsBySongName(null, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> authorService.findAuthorsBySongName("   ", 0, 10));
    }

    @Test
    void testSaveAuthorSuccess() {
        AuthorDto dto = AuthorDto.fromEntity(author);
        authorService.saveAuthor(dto);
        verify(authorDao).save(any(Author.class));
    }

    @Test
    void testUpdateAuthorSuccess() {
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        AuthorDto dto = AuthorDto.fromEntity(author);
        authorService.updateAuthor(dto);
        verify(authorDao).save(any(Author.class));
    }

    @Test
    void testUpdateAuthor_missingId() {
        AuthorDto dto = AuthorDto.fromEntity(author);
        dto.setId(null);
        assertThrows(EntityNotFoundException.class, () -> authorService.updateAuthor(dto));
    }

    @Test
    void testDeleteAuthorSuccess() {
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        authorService.deleteAuthor(1L);
        verify(authorDao, times(1)).delete(author);
    }

    @Test
    void testDeleteAuthorNotFound() {
        when(authorDao.findById(2L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> authorService.deleteAuthor(2L));
    }

    @Test
    void testDeleteAuthorNull() {
        assertThrows(IllegalArgumentException.class, () -> authorService.deleteAuthor(null));
    }

    @Test
    void testAddSongToAuthorSuccess() {
        Author newAuthor = new Author();
        newAuthor.setId(3L);
        newAuthor.setSongs(new HashSet<>());
        Song newSong = new Song();
        newSong.setId(4L);
        newSong.setAuthors(new HashSet<>());

        when(authorDao.findById(3L)).thenReturn(Optional.of(newAuthor));
        when(songDao.findById(4L)).thenReturn(Optional.of(newSong));

        authorService.addSongToAuthor(3L, 4L);
        assertTrue(newAuthor.getSongs().contains(newSong));
        assertTrue(newSong.getAuthors().contains(newAuthor));
        verify(authorDao, times(1)).save(newAuthor);
        verify(songDao, times(1)).save(newSong);
    }

    @Test
    void testAddSongAlreadyExists() {
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        when(songDao.findById(2L)).thenReturn(Optional.of(song));
        assertThrows(IllegalStateException.class, () -> authorService.addSongToAuthor(1L, 2L));
    }

    @Test
    void testRemoveSongFromAuthorSuccess() {
        when(authorDao.findById(1L)).thenReturn(Optional.of(author));
        when(songDao.findById(2L)).thenReturn(Optional.of(song));
        authorService.removeSongFromAuthor(1L, 2L);
        assertFalse(author.getSongs().contains(song));
        assertFalse(song.getAuthors().contains(author));
    }

    @Test
    void testRemoveSongNotExists() {
        Author emptyAuthor = new Author();
        emptyAuthor.setId(5L);
        emptyAuthor.setSongs(new HashSet<>());
        when(authorDao.findById(5L)).thenReturn(Optional.of(emptyAuthor));
        when(songDao.findById(2L)).thenReturn(Optional.of(song));
        assertThrows(IllegalStateException.class, () -> authorService.removeSongFromAuthor(5L, 2L));
    }
}