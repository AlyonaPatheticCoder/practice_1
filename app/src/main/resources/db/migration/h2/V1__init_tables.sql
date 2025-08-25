CREATE TABLE authors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE songs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    duration BIGINT,
    release_date DATE
);

CREATE TABLE song_genres (
    song_id BIGINT NOT NULL,
    genre VARCHAR(50) NOT NULL,
    CONSTRAINT fk_song_genre_song FOREIGN KEY (song_id) REFERENCES songs(id)
);

CREATE TABLE albums (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE album_songs (
    album_id BIGINT NOT NULL,
    song_id BIGINT NOT NULL,
    CONSTRAINT pk_album_songs PRIMARY KEY (album_id, song_id),
    CONSTRAINT fk_album_song_album FOREIGN KEY (album_id) REFERENCES albums(id),
    CONSTRAINT fk_album_song_song FOREIGN KEY (song_id) REFERENCES songs(id)
);

CREATE TABLE song_authors (
    song_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    CONSTRAINT pk_song_authors PRIMARY KEY (song_id, author_id),
    CONSTRAINT fk_song_author_song FOREIGN KEY (song_id) REFERENCES songs(id),
    CONSTRAINT fk_song_author_author FOREIGN KEY (author_id) REFERENCES authors(id)
);