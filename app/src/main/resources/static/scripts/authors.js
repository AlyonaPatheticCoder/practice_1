const API_URL = "http://localhost:8080/api/authors";
const PAGE_SIZE = 10;
let currentPage = 0;
let totalPages = 0;
let lastSearchType = "all";
let lastSearchValue = "";

function displayAuthors(authors, newTotalPages) {
    totalPages = newTotalPages;
    const results = document.getElementById("search-results");
    results.innerHTML = "";
    const pagination = document.getElementById("pagination-controls");
    pagination.innerHTML = "";

    if (!authors || authors.length === 0) {
        results.innerHTML = `<div class="author-item">No authors found</div>`;
        document.getElementById("pageInfo").textContent = "";
        return;
    }

    authors.forEach(author => {
        const item = document.createElement("div");
        item.className = "author-item";

        let songsHTML = "none";
        if (author.songNames && author.songNames.length > 0) {
            const limit = 2;
            if (author.songNames.length > limit) {
                const visible = author.songNames.slice(0, limit)
                    .map((n, i) => `${n} (ID: ${author.songIds[i]})`).join(", ");
                const hidden = author.songNames.slice(limit)
                    .map((n, i) => `${n} (ID: ${author.songIds[limit + i]})`);
                songsHTML = `${visible} <span class="more" data-hidden="${hidden.join(", ")}">+${hidden.length} more</span>`;
            } else {
                songsHTML = author.songNames.map((n, i) => `${n} (ID: ${author.songIds[i]})`).join(", ");
            }
        }

        item.innerHTML = `
            <div>${author.name}</div>
            <div>${author.id}</div>
            <div>${songsHTML}</div>
            <div>
                <button onclick='editAuthor(${JSON.stringify(author)})'>🖉</button>
                <button onclick='deleteAuthor(${author.id})'>🗑️</button>
                <button onclick='manageSongs(${JSON.stringify(author)})'>⚙️</button>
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


async function fetchAuthors(searchType, searchValue, page) {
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
        case "authorId":
            url = `${API_URL}/${searchValue}`;
            break;
        case "songId":
            url = `${API_URL}/search/by-song?songId=${encodeURIComponent(searchValue)}&page=${page}&size=${PAGE_SIZE}`;
            break;
        case "filter":
            url = `${API_URL}/search/filter?page=${page}&size=${PAGE_SIZE}`;
            break;
        default:
            url = `${API_URL}?page=${page}&size=${PAGE_SIZE}`;
    }

    try {
        if (searchType === "filter") {
            const filter = parseAuthorSearchQuery(searchValue);

            const res = await fetch(url, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(filter)
            });

            if (!res.ok){
                return { content: [], totalPages: 0 };
            }
            return await res.json();
        }

        const res = await fetch(url);

        if (searchType === "authorId") {
            if (res.ok) {
                const author = await res.json();
                return { content: [author], totalPages: 1 };
            } else return { content: [], totalPages: 0 };
        }

        if (!res.ok) return { content: [], totalPages: 0 };
        return await res.json();
    } catch (error) {
        return { content: [], totalPages: 0 };
    }
}

function parseAuthorSearchQuery(query) {
    const filter = { songIds: [] };
    const parts = query.match(/(\w+:[^\s]+|\w+)/g) || [];

    parts.forEach(part => {
        if (part.includes(":")) {
            const [key, value] = part.split(":");
            switch (key.toLowerCase()) {
                case "name": filter.name = value; break;
                case "song": filter.songIds.push(Number(value)); break;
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
        const data = await fetchAuthors(lastSearchType, lastSearchValue, newPage);
        if (data.totalPages === 0 || newPage >= data.totalPages) return;

        currentPage = newPage;
        displayAuthors(data.content, data.totalPages);
    }
}

const searchTypeSelect = document.getElementById("searchType");
const searchInput = document.getElementById("searchInput");

searchTypeSelect.addEventListener("change", () => {
    if (searchTypeSelect.value === "filter") {
        searchInput.placeholder = "Example: name:Author song:1 id:10";
    } else {
        searchInput.placeholder = "Enter search value";
    }
});

async function searchAuthors() {
    const searchInput = document.getElementById("searchInput").value.trim();
    const searchType = document.getElementById("searchType").value;

    currentPage = 0;
    lastSearchType = searchType;
    lastSearchValue = searchInput;

    const data = await fetchAuthors(searchType, searchInput, currentPage);
    displayAuthors(data.content, data.totalPages);
}


function initAuthorForm() {
    const form = document.getElementById("createAuthorForm");
    const btn = form.querySelector("button[type='submit']");
    form.onsubmit = async (e) => {
        e.preventDefault();

        const name = document.getElementById("authorName").value.trim();

        if (!name)
            return alert("Enter author name");

        btn.disabled = true;

        const authorDto = {
            name,
            songIds: []
        };

        try {
            const res = await fetch(API_URL, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(authorDto)
            });

            console.log("Response status:", res.status);
            console.log("Response ok:", res.ok);

            const text = await res.text();
            console.log("Response body:", text);

            if (res.ok) {
                alert("Author created successfully!");
                form.reset();
                searchAuthors();
            } else {
                alert("Error creating author: " + text);
            }
        } catch (error) {
            alert("Network error: " + error.message);
        } finally {
        btn.disabled = false;
        }
    };
}

async function editAuthor(author) {
    const newName = prompt("Enter new author name", author.name);
    if (!newName) return;

    const updatedAuthor = {
        ...author,
        name: newName
    };

    try {
        const res = await fetch(`${API_URL}/${author.id}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(updatedAuthor)
        });

        if (res.ok) {
            alert("Author updated successfully!");
            searchAuthors();
        } else {
            const err = await res.text();
            alert("Error updating author: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

async function deleteAuthor(authorId) {
    if (!confirm("Are you sure you want to delete this author?")) return;

    try {
        const res = await fetch(`${API_URL}/${authorId}`, { method: "DELETE" });
        if (res.ok) {
            alert("Author deleted successfully!");
            searchAuthors();
        } else {
            const err = await res.text();
            alert("Error deleting author: " + err);
        }
    } catch (error) {
        alert("Network error: " + error.message);
    }
}

async function manageSongs(author) {
    const subAction = prompt("Type 'add' to add song or 'remove' to remove song:").toLowerCase();
    const songId = prompt("Enter song ID:");
    if (!songId) return;

    let method, url;
    if (subAction === "add") {
        method = "POST";
        url = `${API_URL}/${author.id}/songs/${songId}`;
    } else if (subAction === "remove") {
        method = "DELETE";
        url = `${API_URL}/${author.id}/authors/${songId}`;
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
    initAuthorForm();
};