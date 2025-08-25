package com.laba.entity;

import jakarta.persistence.*;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Album entity.
 * Represents an album containing songs.
 */
@Entity
@Table(name = "albums")
public class Album {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToMany
    @JoinTable(
            name = "album_songs",
            joinColumns = @JoinColumn(name = "album_id"),
            inverseJoinColumns = @JoinColumn(name = "song_id")
    )
    private Set<Song> songs = new HashSet<>();

    /**
     * Default constructor
     */
    public Album() {}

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
    public Set<Song> getSongs() {
        return songs;
    }
    public void setSongs(Set<Song> songs) {
        this.songs = songs;
    }


    /**
     * Add song to album.
     *
     * @param song song to add
     */
    public void addSong(Song song) {
        if (song != null && !songs.contains(song)) {
            songs.add(song);
            song.getAlbums().add(this);
        }
    }

    /**
     * Remove song from album.
     *
     * @param song the song to remove.
     */
    public void removeSong(Song song) {
        if (song != null && songs.remove(song)) {
            song.getAlbums().remove(this);
        }
    }

    /**
     * Transient method to get album duration.
     * Gets album duration based on songs duration in album.
     *
     * @return the duration
     */
    @Transient
    public Duration getDuration() {
        return songs.stream()
                .map(Song::getDuration)
                .filter(Objects::nonNull)
                .reduce(Duration.ZERO, Duration::plus);
    }

    /**
     * Transient method to get album genres.
     * Gets album genres based on songs genres in album.
     *
     * @return the genres
     */
    @Transient
    public Set<Genre> getGenres() {
        return songs.stream()
                .flatMap(song -> song.getGenres().stream())
                .collect(Collectors.toSet());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Album album)) return false;
        return Objects.equals(id, album.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}