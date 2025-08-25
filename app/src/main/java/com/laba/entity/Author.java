package com.laba.entity;

import jakarta.persistence.*;
import java.util.*;

/**
 * Author entity.
 * Represents an author containing songs.
 */
@Entity
@Table(name = "authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToMany(mappedBy = "authors", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Song> songs = new HashSet<>();

    /**
     * Default constructor
     */
    public Author() {}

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
     * Add song to author.
     *
     * @param song song to add
     */
    public void addSong(Song song) {
        if (song != null && !songs.contains(song)) {
            songs.add(song);
            song.addAuthor(this);
        }
    }

    /**
     * Remove song from author.
     *
     * @param song the song to remove.
     */
    public void removeSong(Song song) {
        if (song != null && songs.remove(song)) {
            song.removeAuthor(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Author author)) return false;
        return Objects.equals(id, author.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
