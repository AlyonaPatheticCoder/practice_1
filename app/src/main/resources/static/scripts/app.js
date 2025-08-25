const API_URL = "http://localhost:8080/api/songs";
const PAGE_SIZE = 10;

let currentPage = 0;
let totalPages = 0;

function displayAllSongs(songs) {
    const list = document.getElementById("song-list");
    list.innerHTML = "";

    if (!songs || songs.length === 0) {
        list.innerHTML = `<div class="song-item">No songs found</div>`;
        return;
    }

    songs.forEach(song => {
        const div = document.createElement("div");
        div.className = "song-item";

        function renderLimitedList(items) {
            if (!items || items.length === 0) return "none";
            const limit = 2;
            if (items.length > limit) {
                const visible = items.slice(0, limit).join(", ");
                const hidden = items.slice(limit).join(", ");
                return `${visible} <span class="more" data-hidden="${hidden}">+${items.length - limit} more</span>`;
            }
            return items.join(", ");
        }

        div.innerHTML = `
            <div>${song.name}</div>
            <div>${song.id}</div>
            <div>${formatDuration(song.duration)}</div>
            <div>${song.releaseDate || "N/A"}</div>
            <div>${renderLimitedList(song.authorNames)}</div>
            <div>${renderLimitedList(song.albumNames)}</div>
            <div>${renderLimitedList(song.genres)}</div>
        `;

        list.appendChild(div);
    });

    document.querySelectorAll(".more").forEach(span => {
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

async function fetchAllSongs(page) {
    try {
        const res = await fetch(`${API_URL}?page=${page}&size=${PAGE_SIZE}`);
        if (!res.ok) return { content: [], totalPages: 0 };

        const data = await res.json();
        return data;
    } catch (error) {
        console.error("Error fetching songs:", error);
        return { content: [], totalPages: 0 };
    }
}

async function loadAllSongs() {
    const data = await fetchAllSongs(currentPage);
    totalPages = data.totalPages;
    displayAllSongs(data.content);
}

function updatePagination() {
    let paginationDiv = document.getElementById("pagination-controls");
    if (!paginationDiv) {
        paginationDiv = document.createElement("div");
        paginationDiv.id = "pagination-controls";
        document.body.insertBefore(paginationDiv, document.getElementById("song-list").nextSibling);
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
    if (newPage < 0 || newPage >= totalPages) return;

    currentPage = newPage;
    await loadAllSongs();
}