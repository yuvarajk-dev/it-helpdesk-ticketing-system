/* ==========================================================================
   IT Helpdesk Ticketing System — Frontend Logic
   Author: Yuvaraj K
   ========================================================================== */

const API_URL = "/api/tickets";
const ITEMS_PER_PAGE = 8;

// ===== DOM REFERENCES =====
const elements = {
    // Dashboard
    countTotal: document.getElementById("count-total"),
    countOpen: document.getElementById("count-open"),
    countProgress: document.getElementById("count-progress"),
    countResolved: document.getElementById("count-resolved"),
    countHigh: document.getElementById("count-high"),

    // Toolbar
    searchInput: document.getElementById("search-input"),
    filterStatus: document.getElementById("filter-status"),
    filterPriority: document.getElementById("filter-priority"),
    filterCategory: document.getElementById("filter-category"),
    filterSort: document.getElementById("filter-sort"),

    // Table
    loadingSpinner: document.getElementById("loading-spinner"),
    tableWrapper: document.getElementById("table-wrapper"),
    ticketsBody: document.getElementById("tickets-body"),
    emptyState: document.getElementById("empty-state"),
    pagination: document.getElementById("pagination"),

    // Ticket Modal
    modalTicket: document.getElementById("modal-ticket"),
    modalTicketTitle: document.getElementById("modal-ticket-title"),
    ticketForm: document.getElementById("ticket-form"),
    formTicketId: document.getElementById("form-ticket-id"),
    formTitle: document.getElementById("form-title"),
    formDescription: document.getElementById("form-description"),
    formCategory: document.getElementById("form-category"),
    formPriority: document.getElementById("form-priority"),
    formEngineer: document.getElementById("form-engineer"),
    btnFormSubmitText: document.getElementById("btn-form-submit-text"),

    // Details Modal
    modalDetails: document.getElementById("modal-details"),
    detailsTicketNumber: document.getElementById("details-ticket-number"),
    detailsTitle: document.getElementById("details-title"),
    detailsDescription: document.getElementById("details-description"),
    detailsCategory: document.getElementById("details-category"),
    detailsPriority: document.getElementById("details-priority"),
    detailsStatus: document.getElementById("details-status"),
    detailsEngineer: document.getElementById("details-engineer"),
    detailsCreated: document.getElementById("details-created"),
    detailsUpdated: document.getElementById("details-updated"),

    // Delete Modal
    modalDelete: document.getElementById("modal-delete"),
    deleteTicketId: document.getElementById("delete-ticket-id"),

    // Toast
    toastContainer: document.getElementById("toast-container"),
};

// ===== STATE =====
let currentPage = 1;
let allTickets = [];
let deleteTargetId = null;
let isSubmitting = false;
let searchDebounceTimer = null;

// ===== INITIALIZE =====
document.addEventListener("DOMContentLoaded", () => {
    initDarkMode();
    initEventListeners();
    loadDashboard();
    loadTickets();
    lucide.createIcons();
});

// ===== DARK MODE =====
function initDarkMode() {
    const saved = localStorage.getItem("helpdesk-theme");
    if (saved === "dark") {
        document.documentElement.setAttribute("data-theme", "dark");
    }
    updateDarkModeIcon();
}

function toggleDarkMode() {
    const isDark = document.documentElement.getAttribute("data-theme") === "dark";
    if (isDark) {
        document.documentElement.removeAttribute("data-theme");
        localStorage.setItem("helpdesk-theme", "light");
    } else {
        document.documentElement.setAttribute("data-theme", "dark");
        localStorage.setItem("helpdesk-theme", "dark");
    }
    updateDarkModeIcon();
}

function updateDarkModeIcon() {
    const icon = document.getElementById("dark-mode-icon");
    const isDark = document.documentElement.getAttribute("data-theme") === "dark";
    if (icon) {
        icon.setAttribute("data-lucide", isDark ? "sun" : "moon");
        lucide.createIcons();
    }
}

// ===== EVENT LISTENERS =====
function initEventListeners() {
    // Navbar buttons
    document.getElementById("btn-new-ticket").addEventListener("click", openCreateModal);
    document.getElementById("btn-export-csv").addEventListener("click", exportCsv);
    document.getElementById("btn-dark-mode").addEventListener("click", toggleDarkMode);

    // Search with debounce
    elements.searchInput.addEventListener("input", () => {
        clearTimeout(searchDebounceTimer);
        searchDebounceTimer = setTimeout(() => {
            currentPage = 1;
            loadTickets();
        }, 300);
    });

    // Filters
    elements.filterStatus.addEventListener("change", () => { currentPage = 1; loadTickets(); });
    elements.filterPriority.addEventListener("change", () => { currentPage = 1; loadTickets(); });
    elements.filterCategory.addEventListener("change", () => { currentPage = 1; loadTickets(); });
    elements.filterSort.addEventListener("change", () => { currentPage = 1; loadTickets(); });

    // Ticket Form
    elements.ticketForm.addEventListener("submit", handleFormSubmit);
    document.getElementById("modal-ticket-close").addEventListener("click", closeTicketModal);
    document.getElementById("btn-form-cancel").addEventListener("click", closeTicketModal);

    // Character counters
    elements.formTitle.addEventListener("input", () => {
        document.getElementById("count-title").textContent = `${elements.formTitle.value.length} / 100`;
        clearFieldError("title");
    });
    elements.formDescription.addEventListener("input", () => {
        document.getElementById("count-description").textContent = `${elements.formDescription.value.length} / 1000`;
        clearFieldError("description");
    });
    elements.formEngineer.addEventListener("input", () => {
        document.getElementById("count-engineer").textContent = `${elements.formEngineer.value.length} / 50`;
    });

    // Details Modal
    document.getElementById("modal-details-close").addEventListener("click", closeDetailsModal);
    document.getElementById("btn-details-close").addEventListener("click", closeDetailsModal);

    // Delete Modal
    document.getElementById("btn-delete-cancel").addEventListener("click", closeDeleteModal);
    document.getElementById("btn-delete-confirm").addEventListener("click", confirmDelete);

    // Empty state create button
    document.getElementById("btn-empty-create").addEventListener("click", openCreateModal);

    // Table row actions (event delegation)
    elements.ticketsBody.addEventListener("click", handleTableAction);

    // Close modals on overlay click
    [elements.modalTicket, elements.modalDetails, elements.modalDelete].forEach(modal => {
        modal.addEventListener("click", (e) => {
            if (e.target === modal) closeAllModals();
        });
    });

    // Close modals on Escape key
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") closeAllModals();
    });
}

// ===== DASHBOARD =====
async function loadDashboard() {
    try {
        const res = await fetch(`${API_URL}/stats`);
        if (!res.ok) throw new Error("Failed to load stats");
        const stats = await res.json();

        animateCounter(elements.countTotal, stats.totalTickets);
        animateCounter(elements.countOpen, stats.openTickets);
        animateCounter(elements.countProgress, stats.inProgressTickets);
        animateCounter(elements.countResolved, stats.resolvedTickets);
        animateCounter(elements.countHigh, stats.highPriorityTickets);
    } catch (err) {
        console.error("Dashboard load error:", err);
    }
}

function animateCounter(element, target) {
    const duration = 600;
    const start = parseInt(element.textContent) || 0;
    const increment = target - start;
    const startTime = performance.now();

    function update(currentTime) {
        const elapsed = currentTime - startTime;
        const progress = Math.min(elapsed / duration, 1);
        // Ease-out cubic
        const ease = 1 - Math.pow(1 - progress, 3);
        element.textContent = Math.round(start + increment * ease);
        if (progress < 1) requestAnimationFrame(update);
    }

    requestAnimationFrame(update);
}

// ===== LOAD TICKETS =====
async function loadTickets() {
    showLoading(true);

    try {
        const params = new URLSearchParams();
        const keyword = elements.searchInput.value.trim();
        const status = elements.filterStatus.value;
        const priority = elements.filterPriority.value;
        const category = elements.filterCategory.value;
        const sort = elements.filterSort.value;

        if (keyword) params.append("keyword", keyword);
        if (status) params.append("status", status);
        if (priority) params.append("priority", priority);
        if (category) params.append("category", category);
        if (sort) params.append("sort", sort);

        const url = `${API_URL}/search?${params.toString()}`;
        const res = await fetch(url);
        if (!res.ok) throw new Error("Failed to load tickets");
        allTickets = await res.json();

        renderTickets();
    } catch (err) {
        console.error("Load tickets error:", err);
        showToast("Failed to load tickets", "error");
    } finally {
        showLoading(false);
    }
}

function showLoading(show) {
    elements.loadingSpinner.style.display = show ? "flex" : "none";
    if (show) {
        elements.tableWrapper.style.display = "none";
        elements.emptyState.style.display = "none";
    }
}

// ===== RENDER TICKETS =====
function renderTickets() {
    const totalPages = Math.ceil(allTickets.length / ITEMS_PER_PAGE);
    if (currentPage > totalPages && totalPages > 0) currentPage = totalPages;

    const start = (currentPage - 1) * ITEMS_PER_PAGE;
    const pageTickets = allTickets.slice(start, start + ITEMS_PER_PAGE);

    if (allTickets.length === 0) {
        elements.tableWrapper.style.display = "none";
        elements.emptyState.style.display = "flex";
        lucide.createIcons();
        return;
    }

    elements.emptyState.style.display = "none";
    elements.tableWrapper.style.display = "block";

    elements.ticketsBody.innerHTML = pageTickets.map(ticket => {
        const initials = getInitials(ticket.assignedEngineer);
        return `
            <tr class="fade-in">
                <td>
                    <span class="ticket-id" data-action="view" data-id="${ticket.id}">${escapeHtml(ticket.ticketNumber)}</span>
                </td>
                <td>
                    <span class="ticket-title">${escapeHtml(ticket.title)}</span>
                </td>
                <td>
                    <span class="badge badge-category">${escapeHtml(ticket.categoryDisplayName || ticket.category)}</span>
                </td>
                <td>
                    <span class="badge badge-${ticket.priority.toLowerCase()}">${ticket.priority}</span>
                </td>
                <td>
                    <span class="badge badge-${getStatusClass(ticket.status)}">${formatStatus(ticket.status)}</span>
                </td>
                <td>
                    ${ticket.assignedEngineer
                        ? `<span class="engineer-name">
                               <span class="engineer-avatar">${initials}</span>
                               ${escapeHtml(ticket.assignedEngineer)}
                           </span>`
                        : '<span style="color:var(--text-muted)">—</span>'}
                </td>
                <td>${ticket.createdAtFormatted || "—"}</td>
                <td>
                    <div class="actions-cell">
                        <button class="action-btn action-btn-view" data-action="view" data-id="${ticket.id}" title="View Details">
                            <i data-lucide="eye"></i>
                        </button>
                        <button class="action-btn action-btn-edit" data-action="edit" data-id="${ticket.id}" title="Edit Ticket">
                            <i data-lucide="pencil"></i>
                        </button>
                        ${ticket.status !== "IN_PROGRESS" && ticket.status !== "RESOLVED"
                            ? `<button class="action-btn action-btn-progress" data-action="progress" data-id="${ticket.id}" title="Move to In Progress">
                                   <i data-lucide="clock"></i>
                               </button>` : ""}
                        ${ticket.status !== "RESOLVED"
                            ? `<button class="action-btn action-btn-resolve" data-action="resolve" data-id="${ticket.id}" title="Resolve Ticket">
                                   <i data-lucide="check-circle"></i>
                               </button>` : ""}
                        ${ticket.status === "RESOLVED"
                            ? `<button class="action-btn action-btn-reopen" data-action="reopen" data-id="${ticket.id}" title="Reopen Ticket">
                                   <i data-lucide="rotate-ccw"></i>
                               </button>` : ""}
                        <button class="action-btn action-btn-delete" data-action="delete" data-id="${ticket.id}" title="Delete Ticket">
                            <i data-lucide="trash-2"></i>
                        </button>
                    </div>
                </td>
            </tr>`;
    }).join("");

    renderPagination(totalPages);
    lucide.createIcons();
}

// ===== PAGINATION =====
function renderPagination(totalPages) {
    if (totalPages <= 1) {
        elements.pagination.innerHTML = "";
        return;
    }

    let html = `
        <button ${currentPage === 1 ? "disabled" : ""} data-page="${currentPage - 1}">
            <i data-lucide="chevron-left"></i>
        </button>`;

    const maxVisible = 5;
    let startPage = Math.max(1, currentPage - Math.floor(maxVisible / 2));
    let endPage = Math.min(totalPages, startPage + maxVisible - 1);
    if (endPage - startPage < maxVisible - 1) {
        startPage = Math.max(1, endPage - maxVisible + 1);
    }

    if (startPage > 1) {
        html += `<button data-page="1">1</button>`;
        if (startPage > 2) html += `<span class="pagination-info">…</span>`;
    }

    for (let i = startPage; i <= endPage; i++) {
        html += `<button data-page="${i}" class="${i === currentPage ? "active" : ""}">${i}</button>`;
    }

    if (endPage < totalPages) {
        if (endPage < totalPages - 1) html += `<span class="pagination-info">…</span>`;
        html += `<button data-page="${totalPages}">${totalPages}</button>`;
    }

    html += `
        <button ${currentPage === totalPages ? "disabled" : ""} data-page="${currentPage + 1}">
            <i data-lucide="chevron-right"></i>
        </button>
        <span class="pagination-info">${allTickets.length} ticket${allTickets.length !== 1 ? "s" : ""}</span>`;

    elements.pagination.innerHTML = html;

    elements.pagination.querySelectorAll("button[data-page]").forEach(btn => {
        btn.addEventListener("click", () => {
            currentPage = parseInt(btn.dataset.page);
            renderTickets();
            window.scrollTo({ top: elements.ticketsBody.offsetTop - 100, behavior: "smooth" });
        });
    });

    lucide.createIcons();
}

// ===== TABLE ACTIONS =====
async function handleTableAction(e) {
    const actionEl = e.target.closest("[data-action]");
    if (!actionEl) return;

    const action = actionEl.dataset.action;
    const id = actionEl.dataset.id;

    switch (action) {
        case "view":
            openDetailsModal(id);
            break;
        case "edit":
            openEditModal(id);
            break;
        case "progress":
            await updateTicketStatus(id, "IN_PROGRESS");
            break;
        case "resolve":
            await updateTicketStatus(id, "RESOLVED");
            break;
        case "reopen":
            await reopenTicket(id);
            break;
        case "delete":
            openDeleteModal(id);
            break;
    }
}

// ===== STATUS UPDATE =====
async function updateTicketStatus(id, status) {
    try {
        const res = await fetch(`${API_URL}/${id}/status`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ status }),
        });

        if (!res.ok) throw new Error("Status update failed");

        const statusLabel = status === "IN_PROGRESS" ? "In Progress" : "Resolved";
        showToast(`Ticket moved to ${statusLabel}`, "success");
        loadDashboard();
        loadTickets();
    } catch (err) {
        showToast("Failed to update status", "error");
    }
}

async function reopenTicket(id) {
    try {
        const res = await fetch(`${API_URL}/${id}/reopen`, {
            method: "PATCH",
        });

        if (!res.ok) throw new Error("Reopen failed");

        showToast("Ticket reopened successfully", "success");
        loadDashboard();
        loadTickets();
    } catch (err) {
        showToast("Failed to reopen ticket", "error");
    }
}

// ===== CREATE / EDIT MODAL =====
function openCreateModal() {
    resetForm();
    elements.modalTicketTitle.textContent = "Create New Ticket";
    elements.btnFormSubmitText.textContent = "Create Ticket";
    elements.formTicketId.value = "";
    openModal(elements.modalTicket);
}

async function openEditModal(id) {
    try {
        const res = await fetch(`${API_URL}/${id}`);
        if (!res.ok) throw new Error("Failed to load ticket");
        const ticket = await res.json();

        resetForm();
        elements.modalTicketTitle.textContent = `Edit ${ticket.ticketNumber}`;
        elements.btnFormSubmitText.textContent = "Update Ticket";
        elements.formTicketId.value = ticket.id;
        elements.formTitle.value = ticket.title || "";
        elements.formDescription.value = ticket.description || "";
        elements.formCategory.value = ticket.category || "OTHER";
        elements.formPriority.value = ticket.priority || "MEDIUM";
        elements.formEngineer.value = ticket.assignedEngineer || "";

        // Update char counts
        document.getElementById("count-title").textContent = `${elements.formTitle.value.length} / 100`;
        document.getElementById("count-description").textContent = `${elements.formDescription.value.length} / 1000`;
        document.getElementById("count-engineer").textContent = `${elements.formEngineer.value.length} / 50`;

        openModal(elements.modalTicket);
    } catch (err) {
        showToast("Failed to load ticket details", "error");
    }
}

async function handleFormSubmit(e) {
    e.preventDefault();

    if (isSubmitting) return;

    // Validate
    if (!validateForm()) return;

    isSubmitting = true;
    const submitBtn = document.getElementById("btn-form-submit");
    submitBtn.disabled = true;

    const isEdit = !!elements.formTicketId.value;
    const payload = {
        title: elements.formTitle.value.trim(),
        description: elements.formDescription.value.trim(),
        category: elements.formCategory.value,
        priority: elements.formPriority.value,
        assignedEngineer: elements.formEngineer.value.trim() || null,
    };

    try {
        const url = isEdit ? `${API_URL}/${elements.formTicketId.value}` : API_URL;
        const method = isEdit ? "PUT" : "POST";

        const res = await fetch(url, {
            method,
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload),
        });

        if (!res.ok) {
            const err = await res.json();
            const errorMsg = err.details ? err.details.join(", ") : err.message;
            showToast(errorMsg || "Validation failed", "error");
            return;
        }

        showToast(isEdit ? "Ticket updated successfully" : "Ticket created successfully", "success");
        closeTicketModal();
        loadDashboard();
        loadTickets();
    } catch (err) {
        showToast("An error occurred. Please try again.", "error");
    } finally {
        isSubmitting = false;
        submitBtn.disabled = false;
    }
}

function validateForm() {
    let valid = true;
    const title = elements.formTitle.value.trim();
    const description = elements.formDescription.value.trim();

    if (!title) {
        showFieldError("title", "Title is required");
        valid = false;
    } else if (title.length < 3) {
        showFieldError("title", "Title must be at least 3 characters");
        valid = false;
    } else if (title.length > 100) {
        showFieldError("title", "Title must not exceed 100 characters");
        valid = false;
    }

    if (!description) {
        showFieldError("description", "Description is required");
        valid = false;
    } else if (description.length < 10) {
        showFieldError("description", "Description must be at least 10 characters");
        valid = false;
    } else if (description.length > 1000) {
        showFieldError("description", "Description must not exceed 1000 characters");
        valid = false;
    }

    return valid;
}

function showFieldError(field, message) {
    const errorEl = document.getElementById(`error-${field}`);
    const inputEl = document.getElementById(`form-${field}`);
    if (errorEl) errorEl.textContent = message;
    if (inputEl) inputEl.classList.add("invalid");
}

function clearFieldError(field) {
    const errorEl = document.getElementById(`error-${field}`);
    const inputEl = document.getElementById(`form-${field}`);
    if (errorEl) errorEl.textContent = "";
    if (inputEl) inputEl.classList.remove("invalid");
}

function resetForm() {
    elements.ticketForm.reset();
    ["title", "description"].forEach(clearFieldError);
    document.getElementById("count-title").textContent = "0 / 100";
    document.getElementById("count-description").textContent = "0 / 1000";
    document.getElementById("count-engineer").textContent = "0 / 50";
}

// ===== DETAILS MODAL =====
async function openDetailsModal(id) {
    try {
        const res = await fetch(`${API_URL}/${id}`);
        if (!res.ok) throw new Error("Failed to load ticket");
        const ticket = await res.json();

        elements.detailsTicketNumber.textContent = ticket.ticketNumber;
        elements.detailsTitle.textContent = ticket.title;
        elements.detailsDescription.textContent = ticket.description || "—";
        elements.detailsCategory.innerHTML = `<span class="badge badge-category">${escapeHtml(ticket.categoryDisplayName || ticket.category)}</span>`;
        elements.detailsPriority.innerHTML = `<span class="badge badge-${ticket.priority.toLowerCase()}">${ticket.priority}</span>`;
        elements.detailsStatus.innerHTML = `<span class="badge badge-${getStatusClass(ticket.status)}">${formatStatus(ticket.status)}</span>`;
        elements.detailsEngineer.textContent = ticket.assignedEngineer || "Unassigned";
        elements.detailsCreated.textContent = ticket.createdAtFormatted || "—";
        elements.detailsUpdated.textContent = ticket.updatedAtFormatted || "—";

        openModal(elements.modalDetails);
    } catch (err) {
        showToast("Failed to load ticket details", "error");
    }
}

function closeDetailsModal() {
    closeModal(elements.modalDetails);
}

// ===== DELETE MODAL =====
function openDeleteModal(id) {
    const ticket = allTickets.find(t => t.id == id);
    deleteTargetId = id;
    elements.deleteTicketId.textContent = ticket ? ticket.ticketNumber : `#${id}`;
    openModal(elements.modalDelete);
    lucide.createIcons();
}

function closeDeleteModal() {
    closeModal(elements.modalDelete);
    deleteTargetId = null;
}

async function confirmDelete() {
    if (!deleteTargetId) return;

    try {
        const res = await fetch(`${API_URL}/${deleteTargetId}`, { method: "DELETE" });
        if (!res.ok) throw new Error("Delete failed");

        showToast("Ticket deleted successfully", "success");
        closeDeleteModal();
        loadDashboard();
        loadTickets();
    } catch (err) {
        showToast("Failed to delete ticket", "error");
    }
}

// ===== MODAL HELPERS =====
function openModal(modal) {
    modal.classList.add("active");
    document.body.classList.add("modal-open");
    lucide.createIcons();
}

function closeModal(modal) {
    modal.classList.remove("active");
    document.body.classList.remove("modal-open");
}

function closeTicketModal() {
    closeModal(elements.modalTicket);
}

function closeAllModals() {
    [elements.modalTicket, elements.modalDetails, elements.modalDelete].forEach(closeModal);
}

// ===== TOAST NOTIFICATIONS =====
function showToast(message, type = "info") {
    const iconMap = {
        success: "check-circle",
        error: "x-circle",
        warning: "alert-triangle",
        info: "info",
    };

    const toast = document.createElement("div");
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `
        <i data-lucide="${iconMap[type] || "info"}"></i>
        <span>${escapeHtml(message)}</span>
    `;

    elements.toastContainer.appendChild(toast);
    lucide.createIcons();

    // Auto-remove after 4 seconds
    setTimeout(() => {
        toast.classList.add("removing");
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

// ===== CSV EXPORT =====
function exportCsv() {
    window.location.href = `${API_URL}/export/csv`;
    showToast("Exporting tickets to CSV...", "info");
}

// ===== UTILITY FUNCTIONS =====
function escapeHtml(str) {
    if (!str) return "";
    const div = document.createElement("div");
    div.textContent = str;
    return div.innerHTML;
}

function formatStatus(status) {
    switch (status) {
        case "OPEN": return "Open";
        case "IN_PROGRESS": return "In Progress";
        case "RESOLVED": return "Resolved";
        default: return status;
    }
}

function getStatusClass(status) {
    switch (status) {
        case "OPEN": return "open";
        case "IN_PROGRESS": return "in-progress";
        case "RESOLVED": return "resolved";
        default: return "open";
    }
}

function getInitials(name) {
    if (!name) return "?";
    return name
        .split(" ")
        .map(w => w[0])
        .join("")
        .toUpperCase()
        .slice(0, 2);
}
