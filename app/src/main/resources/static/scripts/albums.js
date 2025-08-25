const API_URL = "http://localhost:8080/api/albums";
const PAGE_SIZE = 10;
let totalPages = 0;
let currentPage = 0;
let lastSearchType = "all";
let lastSearchValue = "";

function displayAlbums(albums, newTotalPages) {

    totalPages = newTotalPages;
    const results = document.getElementById("search-results");
    results.innerHTML = "";

    if (!albums || albums.length === 0) {
        results.innerHTML = `<div class="album-item">No albums found</div>`;
        document.getElementById("pageInfo").textContent = "";
        return;
    }

    albums.forEach(album => {
        const item = document.createElement("div");
        item.className = "album-item";

        let durationStr = "N/A";
        if (album.duration) {
            const totalSeconds = Math.floor(album.duration.seconds || 0);
            const h = Math.floor(totalSeconds / 3600);
            const m = Math.floor((totalSeconds % 3600) / 60);
            const s = totalSeconds % 60;
            durationStr = `${h > 0 ? h + ":" : ""}${String(m).padStart(2,'0')}:${String(s).padStart(2,'0')}`;
        }

        let genresStr = "none";
        if (album.genres && album.genres.length > 0) {
            genresStr = Array.from(album.genres).join(", ");
        }

        let songsHTML = "none";
        if (album.songNames && album.songNames.length > 0) {
            const limit = 2;
            if (album.songNames.length > limit) {
                const visible = Array.from(album.songNames).slice(0, limit)
                    .map((n, i) => `${n} (ID: ${Array.from(album.songIds)[i]})`).join(", ");
                const hidden = Array.from(album.songNames).slice(limit)
                    .map((n, i) => `${n} (ID: ${Array.from(album.songIds)[limit + i]})`);
                songsHTML = `${visible} <span class="more" data-hidden="${hidden.join(", ")}">+${hidden.length} more</span>`;
            } else {
                songsHTML = Array.from(album.songNames).map((n, i) => `${n} (ID: ${Array.from(album.songIds)[i]})`).join(", ");
            }
        }

        item.innerHTML = `
            <div>${album.name}</div>
            <div>${album.id}</div>
            <div>${durationStr}</div>
            <div>${songsHTML}</div>
            <div>${genresStr}</div>
            <div>
                <button onclick='editAlbum(${JSON.stringify(album)})'>🖉</button>
                <button onclick='deleteAlbum(${album.id})'>🗑️</button>
                <button onclick='manageSongs(${JSON.stringify(album)})'>⚙️</button>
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

async function fetchAlbums(searchType, searchValue, page) {
    let url;

    switch (searchType) {
        case "all":
            url = `${API_URL}?page=${page}&size=${PAGE_SIZE}`;
            break;
        case "name":
            url = `${API_URL}/search/by-name?name=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "songName":
            url = `${API_URL}/search/by-song-name?songName=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "genre":
            url = `${API_URL}/search/by-genre?genre=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "songId":
            url = `${API_URL}/search/by-song?songId=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "filter":
            url = `${API_URL}/search/filter?page=${page}&size=${PAGE_SIZE}`;
            break;
        case "albumId":
            url = `${API_URL}/${searchValue}`;
            break;
        default:
            url = `${API_URL}?page=${page}&size=${PAGE_SIZE}`;
    }

    try {
        if (searchType === "filter") {
            const filter = parseAlbumSearchQuery(searchValue);

            const res = await fetch(url, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(filter)
            });

            if (!res.ok) return { content: [], totalPages: 0 };
            return await res.json();
        }

        const res = await fetch(url);

        if (searchType === "albumId") {
            if (res.ok) {
                const album = await res.json();
                return { content: [album], totalPages: 1 };
            } else return { content: [], totalPages: 0 };
        }

        if (!res.ok) return { content: [], totalPages: 0 };
        return await res.json();
    } catch (error) {
        return { content: [], totalPages: 0 };
    }
}

function parseAlbumSearchQuery(query) {
    const filter = { genres: [], songIds: [] };
    const parts = query.match(/(\w+:[^\s]+|\w+)/g) || [];

    parts.forEach(part => {
        if (part.includes(":")) {
            const [key, value] = part.split(":");
            switch (key.toLowerCase()) {
                case "name": filter.name = value; break;
                case "song": filter.songIds.push(Number(value)); break;
                case "genre": filter.genres.push(value); break;
                case "id": filter.id = Number(value); break;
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
        const data = await fetchAlbums(lastSearchType, lastSearchValue, newPage);
        if (data.totalPages === 0 || newPage >= data.totalPages) return;

        currentPage = newPage;
        displayAlbums(data.content, data.totalPages);
    }
}

const searchTypeSelect = document.getElementById("searchType");
const searchInput = document.getElementById("searchInput");

searchTypeSelect.addEventListener("change", () => {
    if (searchTypeSelect.value === "filter") {
        searchInput.placeholder = "Example: name:Album song:1 genre:POP id:10";
    } else {
        searchInput.placeholder = "Enter search value";
    }
});

async function searchAlbums() {
    const searchInput = document.getElementById("searchInput").value.trim();
    const searchType = document.getElementById("searchType").value;

    currentPage = 0;
    lastSearchType = searchType;
    lastSearchValue = searchInput;

    const data = await fetchAlbums(searchType, searchInput, currentPage);
    displayAlbums(data.content, data.totalPages);
}

function initAlbumForm() {
    const form = document.getElementById("createAlbumForm");
    const btn = form.querySelector("button[type='submit']");

    form.onsubmit = async (e) => {
        e.preventDefault();

        const name = document.getElementById("albumName").value.trim();

        if (!name) {
            alert("Enter album name");
            return;
        }

        btn.disabled = true;

        const albumDto = {
            name,
            songIds: []
        };

        try {
            const res = await fetch(API_URL, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(albumDto)
            });

            console.log("Response status:", res.status);
            console.log("Response ok:", res.ok);

            const text = await res.text();
            console.log("Response body:", text);

            if (res.ok) {
                alert("Album created successfully!");
                form.reset();
                searchAlbums();
            } else {
                alert("Error creating album: " + text);
            }
        } catch (error) {
            alert("Network error: " + error.message);
        } finally {
            btn.disabled = false;
        }
    };
}

async function editAlbum(album) {
    const newName = prompt("Enter new album name", album.name);
    if (!newName) return;

    const updatedAlbum = {
        ...album,
        name: newName
    };

    try {
        const res = await fetch(`${API_URL}/${album.id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(updatedAlbum)
        });

        if (res.ok) {
            alert("Album updated successfully!");
            searchAlbums();
        } else {
            const err = await res.text();
            alert("Error updating album: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

async function deleteAlbum(albumId) {
    if (!confirm("Are you sure you want to delete this album?")) return;

    try {
        const res = await fetch(`${API_URL}/${albumId}`, { method: "DELETE" });
        if (res.ok) {
            alert("Album deleted successfully!");
            searchAlbums();
        } else {
            const err = await res.text();
            alert("Error deleting album: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}


async function manageSongs(album) {
    const subAction = prompt("Type 'add' to add song or 'remove' to remove song:").toLowerCase();
    const songId = prompt("Enter song ID:");
    if (!songId) return;

    let method, url;
    if (subAction === "add") {
        method = "POST";
        url = `${API_URL}/${album.id}/songs/${songId}`;
    } else if (subAction === "remove") {
        method = "DELETE";
        url = `${API_URL}/${album.id}/authors/${songId}`;
    } else {
        alert("Invalid action");
        return;
    }

    try {
        const res = await fetch(url, { method });
        if (res.ok) {
            alert(`Song ${subAction}ed successfully!`);
        } else {
            const err = await res.text();
            alert("Error: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

window.onload = () => {
    initAlbumForm();
};
//mmm