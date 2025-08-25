CREATE INDEX idx_album_name ON albums (name);
CREATE INDEX idx_album_songs_song_id ON album_songs (song_id);
CREATE INDEX idx_album_songs_album_id ON album_songs (album_id);

CREATE INDEX idx_song_name ON songs (name);
CREATE INDEX idx_song_release_date ON songs (release_date);
CREATE INDEX idx_song_authors_author_id ON song_authors (author_id);
CREATE INDEX idx_song_authors_song_id ON song_authors (song_id);

CREATE INDEX idx_author_name ON authors (name);

CREATE INDEX idx_album_songs_album_song ON album_songs (album_id, song_id);
CREATE INDEX idx_song_authors_song_author ON song_authors (song_id, author_id);