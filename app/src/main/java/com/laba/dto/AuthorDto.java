package com.laba.dto;

import com.laba.entity.Author;
import com.laba.entity.Song;
import com.laba.validation.LimitType;
import com.laba.validation.MaxConstraint;
import jakarta.validation.constraints.NotBlank;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AuthorDto class.
 * Represents Data Transfer object for {@link Author}
 */
public class AuthorDto {

    private Long id;

    @NotBlank(message = "Author name must not be blank")
    @MaxConstraint(max = 50, type = LimitType.STRING, message = "Author name must not exceed {max} characters")
    private String name;

    @MaxConstraint(max = 1000, type = LimitType.COLLECTION, message = "Too many songs (max {max})")
    private Set<Long> songIds = new HashSet<>();

    @MaxConstraint(max = 1000, type = LimitType.COLLECTION, message = "Too many songs (max {max})")
    private Set<String> songNames = new HashSet<>();

    /**
     * Default constructor
     */
    public AuthorDto() {}

    /**
     * AuthorDto constructor with id and name
     *
     * @param id AuthorDto id
     * @param name AuthorDto name
     */
    public AuthorDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Converts {@link Author} entity to DTO representation.
     *
     * @param author entity to convert
     * @return corresponding AuthorDto, or null if input is null
     */
    public static AuthorDto fromEntity(Author author) {

        if (author == null) {
            return null;
        }

        AuthorDto dto = new AuthorDto();
        dto.setId(author.getId());
        dto.setName(author.getName());

        if (author.getSongs() != null) {
            dto.setSongIds(author.getSongs().stream()
                    .map(Song::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet()));

            dto.setSongNames(author.getSongs().stream()
                    .map(Song::getName)
                    .filter(Objects::nonNull)
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.toSet()));
        }

        return dto;
    }

    /**
     * Converts AuthorDto back to {@link Author} entity.
     *
     * @return a new {@link Author} instance.
     */
    public Author toEntity() {

        Author author = new Author();
        author.setId(this.id);
        author.setName(this.name);

        if (this.songIds != null && !this.songIds.isEmpty()) {
            Set<Song> songs = this.songIds.stream().map(id -> {
                Song s = new Song();
                s.setId(id);
                return s;
            }).collect(Collectors.toSet());
            author.setSongs(songs);
        }

        return author;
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