package com.laba.entity;

import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;

/**
 * Song entity.
 */
@Entity
@Table(name = "songs")
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Duration duration;
    private LocalDate releaseDate;

    @ElementCollection(targetClass = Genre.class)
    @Enumerated(EnumType.STRING)
    private Set<Genre> genres = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "song_authors",
            joinColumns = @JoinColumn(name = "song_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private Set<Author> authors = new HashSet<>();

    @ManyToMany(mappedBy = "songs")
    private Set<Album> albums = new HashSet<>();

    /**
     * Default constructor
     */
    public Song() {}

    // getters and setters

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public Duration getDuration() {
        return duration;
    }
    public void setDuration(Duration duration) {
        this.duration = duration;
    }
    public LocalDate getReleaseDate() {
        return releaseDate;
    }
    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }
    public Set<Genre> getGenres() {
        return genres;
    }
    public void setGenres(Set<Genre> genres) {
        this.genres = genres;
    }
    public Set<Author> getAuthors() {
        return authors;
    }
    public void setAuthors(Set<Author> authors) {
        this.authors = authors;
    }
    public Set<Album> getAlbums() {
        return albums;
    }
    public void setAlbums(Set<Album> albums) {
        this.albums = albums;
    }

    /**
     * Add author to song.
     *
     * @param author to add
     */
    public void addAuthor(Author author) {
        if (author != null && !authors.contains(author)) {
            authors.add(author);
            author.addSong(this);
        }
    }

    /**
     * Remove author from song.
     *
     * @param author to remove.
     */
    public void removeAuthor(Author author) {
        if (author != null && authors.remove(author)) {
            author.removeSong(this);
        }
    }

    /**
     * Add album to song.
     *
     * @param album to add
     */
    public void addAlbum(Album album) {
        if (album != null && !albums.contains(album)) {
            albums.add(album);
            album.addSong(this);
        }
    }

    /**
     * Remove album from song.
     *
     * @param album to remove.
     */
    public void removeAlbum(Album album) {
        if (album != null && albums.remove(album)) {
            album.removeSong(this);
        }
    }

    /**
     * Add genre to song.
     *
     * @param genre to add
     */
    public void addGenre(Genre genre) {
        if (genre != null && !genres.contains(genre)) {
            genres.add(genre);
        }
    }

    /**
     * Remove genre from song.
     *
     * @param genre to remove.
     */
    public void removeGenre(Genre genre) {
        genres.remove(genre);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Song song)) return false;
        return Objects.equals(id, song.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
