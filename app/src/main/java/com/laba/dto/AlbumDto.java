package com.laba.dto;

import com.laba.entity.Album;
import com.laba.entity.Song;
import com.laba.validation.LimitType;
import com.laba.validation.MaxConstraint;
import jakarta.validation.constraints.NotBlank;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AlbumDto class.
 * Represents Data Transfer object for Album
 */
public class AlbumDto {

    private Long id;

    @NotBlank(message = "Album name must not be blank")
    @MaxConstraint(max = 50, type = LimitType.STRING, message = "Album name must not exceed {max} characters")
    private String name;

    private Duration duration;
    private Set<String> genres = new HashSet<>();
    private Set<Long> songIds = new HashSet<>();
    private Set<String> songNames = new HashSet<>();

    /**
     * Default constructor
     */
    public AlbumDto() {}

    /**
     * AlbumDto constructor with id and name
     *
     * @param id AlbumDto id
     * @param name AlbumDto name
     */
    public AlbumDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Converts {@link Album} entity to DTO representation.
     *
     * @param album entity to convert
     * @return corresponding AlbumDto, or null if input is null
     */
    public static AlbumDto fromEntity(Album album) {

        if (album == null) {
            return null;
        }

        AlbumDto dto = new AlbumDto(album.getId(), album.getName());
        dto.setDuration(album.getDuration());
        dto.setGenres(Optional.ofNullable(album.getGenres())
                .orElse(Collections.emptySet())
                .stream()
                .map(Enum::name)
                .collect(Collectors.toSet()));

        if (album.getSongs() != null) {
            dto.setSongIds(album.getSongs().stream()
                    .map(Song::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet()));

            dto.setSongNames(album.getSongs().stream()
                    .map(Song::getName)
                    .filter(Objects::nonNull)
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.toSet()));
        }

        return dto;
    }

    /**
     * Converts AlbumDto back to {@link Album} entity.
     *
     * @return a new {@link Album} instance.
     */
    public Album toEntity() {
        Album album = new Album();
        album.setId(this.id);
        album.setName(this.name);

        if (this.songIds != null && !this.songIds.isEmpty()) {
            Set<Song> songs = this.songIds.stream().map(id -> {
                Song s = new Song();
                s.setId(id);
                return s;
            }).collect(Collectors.toSet());
            album.setSongs(songs);
        }

        return album;
    }

    //getters and setters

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
    public Set<String> getGenres() {
        return genres;
    }
    public void setGenres(Set<String> genres) {
        this.genres = genres;
    }
    public Set<Long> getSongIds() {
        return songIds;
    }
    public void setSongIds(Set<Long> songIds) {
        this.songIds = songIds;
    }
    public Set<String> getSongNames() {
        return songNames;
    }
    public void setSongNames(Set<String> songNames) {
        this.songNames = songNames;
    }
}