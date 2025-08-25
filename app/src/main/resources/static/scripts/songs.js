const API_URL = "http://localhost:8080/api/songs";
const PAGE_SIZE = 10;

let currentPage = 0;
let totalPages = 0;
let lastSearchType = "all";
let lastSearchValue = "";

function displaySongs(songs, newTotalPages) {

    totalPages = newTotalPages;
    const results = document.getElementById("search-results");
    const pagination = document.getElementById("pagination-controls");
    results.innerHTML = "";
    pagination.innerHTML = "";

    if (!songs || songs.length === 0) {
        results.innerHTML = `<div class="song-item">No songs found</div>`;
        return;
    }

    songs.forEach(song => {
        const item = document.createElement("div");
        item.className = "song-item";

        function renderLimited(names, ids) {
            if (!names || names.length === 0) return "none";
            const limit = 2;
            if (names.length > limit) {
                const visible = names.slice(0, limit).map((n,i)=>`${n} (ID: ${ids[i]})`).join(", ");
                const hidden = names.slice(limit).map((n,i)=>`${n} (ID: ${ids[limit+i]})`);
                return `${visible} <span class="more" data-hidden="${hidden.join(", ")}">+${hidden.length} more</span>`;
            }
            return names.map((n,i)=>`${n} (ID: ${ids[i]})`).join(", ");
        }

        item.innerHTML = `
            <div>${song.name}</div>
            <div>${song.id}</div>
            <div>${formatDuration(song.duration)}</div>
            <div>${song.releaseDate || "N/A"}</div>
            <div>${renderLimited(song.authorNames, song.authorIds)}</div>
            <div>${renderLimited(song.albumNames, song.albumIds)}</div>
            <div>${renderLimited(song.genres, song.genres)}</div>
            <div>
                <button onclick='editSong(${JSON.stringify(song)})'>🖉</button>
                <button onclick='deleteSong(${song.id})'>🗑️</button>
                <button onclick='manageRelations(${JSON.stringify(song)})'>⚙️</button>
            </div>
        `;
        results.appendChild(item);
    });

    results.querySelectorAll(".more").forEach(span => {
        span.addEventListener("click", e => {
            e.target.outerHTML = e.target.dataset.hidden;
        });
    });

    updatePagination();
}

function formatDuration(iso) {
    if (!iso || iso === "PT0S") return "0:00";

    const regex = /PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?/;
    const [, h, m, s] = regex.exec(iso).map(x => (x ? parseInt(x) : 0));

    const hh = h > 0 ? h + ":" : "";
    const mm = String(m || 0).padStart(2, "0");
    const ss = String(s || 0).padStart(2, "0");
    return `${hh}${mm}:${ss}`;
}

async function fetchSongs(searchType, searchValue, page) {
    let url;

    switch (searchType) {
        case "all":
            url = `${API_URL}?page=${page}&size=${PAGE_SIZE}`;
            break;
        case "name":
            url = `${API_URL}/search/by-name?name=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "authorName":
            url = `${API_URL}/search/by-author-name?authorName=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "albumName":
            url = `${API_URL}/search/by-album-name?albumName=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "genre":
            url = `${API_URL}/search/by-genre?genre=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "songId":
            url = `${API_URL}/${searchValue}`;
            break;
        case "authorId":
            url = `${API_URL}/search/by-author?authorId=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "albumId":
            url = `${API_URL}/search/by-album?albumId=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "filter":
            url = `${API_URL}/search/filter?page=${page}&size=${PAGE_SIZE}`;
            break;
        default:
            url = `${API_URL}?page=${page}&size=${PAGE_SIZE}`;
    }

    try {
        if (searchType === "filter") {
            const filter = parseSearchQuery(searchValue);

            const res = await fetch(url, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(filter)
            });

            if (!res.ok) {
                return { content: [], totalPages: 0 };
            }

            return await res.json();
        }
    } catch (error) {
        return { content: [], totalPages: 0 };
    }

    try {
        const res = await fetch(url);

        if (searchType === "songId") {
            if (res.ok) {
                const song = await res.json();
                return { content: [song], totalPages: 1 };
            } else if (res.status === 404) {
                return { content: [], totalPages: 0 };
            } else {
                return { content: [], totalPages: 0 };
            }
        }

        if (!res.ok) {
            return { content: [], totalPages: 0 };
        }

        const data = await res.json();
        return data;
    } catch (error) {
        return { content: [], totalPages: 0 };
    }
}

const searchTypeSelect = document.getElementById("searchType");
const searchInput = document.getElementById("searchInput");

searchTypeSelect.addEventListener("change", () => {
    if (searchTypeSelect.value === "filter") {
        searchInput.placeholder = "Example: name:Song author:1 album:2 genre:POP id:10 duration:3:45 date:2025-01-01";
    } else {
        searchInput.placeholder = "Enter search value";
    }
});

async function searchSongs() {
    const searchInput = document.getElementById("searchInput").value.trim();
    const searchType = document.getElementById("searchType").value;

    currentPage = 0;
    lastSearchType = searchType;
    lastSearchValue = searchInput;

    const data = await fetchSongs(searchType, searchInput, currentPage);
    displaySongs(data.content, data.totalPages);
}

function parseSearchQuery(query) {
    const filter = {};
    const parts = query.match(/(\w+:[^\s]+|\w+)/g) || [];

    parts.forEach(part => {
        if (part.includes(":")) {
            const [key, value] = part.split(":");

            switch (key.toLowerCase()) {
                case "name":
                    filter.name = value;
                    break;
                case "author":
                    filter.authorIds = [value];
                    break;
                case "album":
                    filter.albumIds = [value];
                    break;
                case "genre":
                    filter.genres.push(value.toUpperCase());
                    break;
                case "id":
                    filter.id = Number(value);
                    break;
                case "duration":
                    const timeParts = value.split(":").map(Number);
                    let totalSeconds = 0;
                    if (timeParts.length === 3) { // HH:MM:SS
                        totalSeconds = timeParts[0]*3600 + timeParts[1]*60 + timeParts[2];
                    } else if (timeParts.length === 2) { // MM:SS
                        totalSeconds = timeParts[0]*60 + timeParts[1];
                    } else if (timeParts.length === 1) { // SS
                        totalSeconds = timeParts[0];
                    }
                    filter.duration = totalSeconds;
                    break;
                case "date":
                    filter.releaseDate = value;
                    break;
            }
        } else {
            filter.name = part;
        }
    });

    return filter;
}

function updatePagination() {
    let paginationDiv = document.getElementById("pagination-controls");
    if (!paginationDiv) {
        paginationDiv = document.createElement("div");
        paginationDiv.id = "pagination-controls";
        document.body.insertBefore(paginationDiv, document.getElementById("search-results").nextSibling);
    }

    paginationDiv.innerHTML = `
        <button id="prevPage">⇦</button>
        <span>Page ${currentPage + 1} of ${totalPages}</span>
        <button id="nextPage">⇨</button>
    `;

    document.getElementById("prevPage").onclick = () => changePage(-1);
    document.getElementById("nextPage").onclick = () => changePage(1);
}

async function changePage(direction) {
    const newPage = currentPage + direction;
    if (newPage < 0) return;

    if (lastSearchType && lastSearchValue !== undefined) {
        const data = await fetchSongs(lastSearchType, lastSearchValue, newPage);
        if (data.totalPages === 0 || newPage >= data.totalPages) return;

        currentPage = newPage;
        totalPages = data.totalPages;
        displaySongs(data.content);
        updatePagination();
    }
}

function initSongForm() {
    const form = document.getElementById("createSongForm");
    const btn = form.querySelector("button[type='submit']"); //
    form.onsubmit = async (e) => {
        e.preventDefault();

        const name = document.getElementById("songName").value.trim();
        const hours = parseInt(document.getElementById("hours").value || 0, 10);
        const minutes = parseInt(document.getElementById("minutes").value || 0, 10);
        const seconds = parseInt(document.getElementById("seconds").value || 0, 10);
        //const durationStr = document.getElementById("songDuration").value;
        const releaseDateStr = document.getElementById("releaseDate").value;

        if (!name) return alert("Enter song name");

        let isoDuration = "PT";
        if (hours > 0) isoDuration += hours + "H";
        if (minutes > 0) isoDuration += minutes + "M";
        if (seconds > 0) isoDuration += seconds + "S";
        if (isoDuration === "PT") isoDuration = "PT0S";

        btn.disabled = true;

        const songDto = {
            name,
            duration: isoDuration,
            releaseDate: releaseDateStr,
            genres: [],
            authorIds: [],
            albumIds: []
        };

        try {
            const res = await fetch(API_URL, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(songDto)
            });

            console.log("Response status:", res.status);
            console.log("Response ok:", res.ok);

            const text = await res.text();
            console.log("Response body:", text);

            if (res.ok) {
                alert("Song created successfully!");
                form.reset();
                searchSongs();
            } else {
                alert("Error creating song: " + text);
            }
        } catch (error) {
            alert("Network error: " + error.message);
        } finally {
            btn.disabled = false;
        }
    };
}

async function editSong(song) {
    const newName = prompt("Enter new song name", song.name);
    if (!newName) return;

    const newDuration = prompt("Enter new duration (HH:MM:SS or MM:SS)", song.duration);
    if (!newDuration) return;

    const newReleaseDate = prompt("Enter new release date (YYYY-MM-DD)", song.releaseDate);

    const parts = newDuration.split(":").map(Number);
    let isoDuration = "PT";
    if (parts.length === 3) {
        isoDuration += (parts[0] > 0 ? parts[0] + "H" : "") +
            (parts[1] > 0 ? parts[1] + "M" : "") +
            (parts[2] > 0 ? parts[2] + "S" : "");
    } else if (parts.length === 2) {
        isoDuration += (parts[0] > 0 ? parts[0] + "M" : "") +
            (parts[1] > 0 ? parts[1] + "S" : "");
    } else if (parts.length === 1) {
        isoDuration += (parts[0] > 0 ? parts[0] + "S" : "");
    }
    if (isoDuration === "PT") isoDuration = "PT0S";

    const updatedSong = {
        ...song,
        name: newName,
        duration: isoDuration,
        releaseDate: newReleaseDate
    };

    try {
        const res = await fetch(`${API_URL}/${song.id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(updatedSong)
        });

        if (res.ok) {
            alert("Song updated successfully!");
            searchSongs();
        } else {
            const err = await res.text();
            alert("Error updating song: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

async function deleteSong(songId) {
    if (!confirm("Are you sure you want to delete this song?")) return;

    try {
        const res = await fetch(`${API_URL}/${songId}`, { method: "DELETE" });
        if (res.ok) {
            alert("Song deleted successfully!");
            searchSongs();
        } else {
            const err = await res.text();
            alert("Error deleting song: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

async function manageRelations(song) {
    const action = prompt("Type 'authors', 'albums', or 'genres' to manage:").toLowerCase();
    if (!action) return;

    switch (action) {
        case "authors":
            await manageAuthors(song);
            break;
        case "albums":
            await manageAlbums(song);
            break;
        case "genres":
            await manageGenres(song);
            break;
        default:
            alert("Invalid action");
    }
}

async function manageAuthors(song) {
    const subAction = prompt("Type 'add' to add author or 'remove' to remove author:").toLowerCase();
    const authorId = prompt("Enter author ID:");
    if (!authorId) return;

    let method, url;
    if (subAction === "add") {
        method = "POST";
        url = `${API_URL}/${song.id}/authors/${authorId}`;
    } else if (subAction === "remove") {
        method = "DELETE";
        url = `${API_URL}/${song.id}/authors/${authorId}`;
    } else {
        alert("Invalid action");
        return;
    }

    try {
        const res = await fetch(url, { method });
        if (res.ok) {
            alert(`Author ${subAction}ed successfully!`);
        } else {
            const err = await res.text();
            alert("Error: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

async function manageAlbums(song) {
    const subAction = prompt("Type 'add' to add album or 'remove' to remove album:").toLowerCase();
    const albumId = prompt("Enter album ID:");
    if (!albumId) return;

    let method, url;
    if (subAction === "add") {
        method = "POST";
        url = `${API_URL}/${song.id}/albums/${albumId}`;
    } else if (subAction === "remove") {
        method = "DELETE";
        url = `${API_URL}/${song.id}/albums/${albumId}`;
    } else {
        alert("Invalid action");
        return;
    }

    try {
        const res = await fetch(url, { method });
        if (res.ok) {
            alert(`Album ${subAction}ed successfully!`);
        } else {
            const err = await res.text();
            alert("Error: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

async function manageGenres(song) {
    const subAction = prompt("Type 'add' to add genre or 'remove' to remove genre:").toLowerCase();
    const genre = prompt("Enter genre (e.g., ROCK, POP, JAZZ):");
    if (!genre) return;

    let method, url;
    if (subAction === "add") {
        method = "POST";
        const g = genre.toUpperCase();
        url = `${API_URL}/${song.id}/genres?genre=${encodeURIComponent(g)}`;
    } else if (subAction === "remove") {
        method = "DELETE";
        const g = genre.toUpperCase();
        url = `${API_URL}/${song.id}/genres?genre=${encodeURIComponent(g)}`;
    } else {
        alert("Invalid action");
        return;
    }

    try {
        const res = await fetch(url, { method });
        if (res.ok) {
            alert(`Genre ${subAction}ed successfully!`);
        } else {
            const err = await res.text();
            alert("Error: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

window.onload = () => {
    initSongForm();
};