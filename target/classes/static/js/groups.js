document.addEventListener("DOMContentLoaded", () => {
    const page = document.querySelector(".group-management-page");
    if (!page) {
        return;
    }

    const groupList = document.getElementById("group-list");
    const searchForm = document.getElementById("group-search-form");
    const searchInput = document.getElementById("search-group-id");
    const updateForm = document.getElementById("group-update-form");
    const deleteButton = document.getElementById("delete-group-button");
    const hiddenIdInput = document.getElementById("selected-group-id-input");
    const nameHeading = document.getElementById("selected-group-name");
    const idValue = document.getElementById("selected-group-id");
    const adminValue = document.getElementById("selected-admin-id");
    const groupNameInput = document.getElementById("group-name-input");
    const adminIdInput = document.getElementById("admin-id-input");
    const updateButton = document.getElementById("update-group-button");
    const groupCount = document.getElementById("group-count");
    const adminCount = document.getElementById("admin-count");
    const groupsWithAdmin = document.getElementById("groups-with-admin");
    const layout = document.querySelector(".groups-layout");
    const detailStack = document.getElementById("selected-record-anchor");
    const prefersReducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

    let statusBanner = document.getElementById("group-status");

    const normalizeName = (name) => {
        if (typeof name !== "string") {
            return "Unnamed Group";
        }

        const trimmed = name.trim();
        return trimmed ? trimmed : "Unnamed Group";
    };

    const getSelectedId = () => hiddenIdInput && hiddenIdInput.value ? Number(hiddenIdInput.value) : null;

    const ensureStatusBanner = () => {
        if (statusBanner) {
            return statusBanner;
        }

        statusBanner = document.createElement("div");
        statusBanner.id = "group-status";
        statusBanner.className = "status-banner";
        if (layout && layout.parentNode) {
            layout.parentNode.insertBefore(statusBanner, layout);
        }
        return statusBanner;
    };

    const showStatus = (message, type = "success") => {
        const banner = ensureStatusBanner();
        banner.textContent = message;
        banner.className = `status-banner status-${type}`;
    };

    const clearStatus = () => {
        if (!statusBanner) {
            return;
        }
        statusBanner.textContent = "";
        statusBanner.className = "status-banner";
    };

    const setFormDisabled = (disabled) => {
        [groupNameInput, adminIdInput, updateButton, deleteButton].forEach((element) => {
            if (element) {
                element.disabled = disabled;
            }
        });
    };

    const setActiveListItem = (groupId) => {
        if (!groupList) {
            return;
        }

        groupList.querySelectorAll(".group-list-item").forEach((item) => {
            item.classList.toggle("active", Number(item.dataset.groupId) === groupId);
        });
    };

    const recalculateStats = () => {
        if (!groupList) {
            return;
        }

        const items = Array.from(groupList.querySelectorAll(".group-list-item"));
        const adminIds = items
            .map((item) => item.dataset.adminId)
            .filter((value) => value !== "" && value !== undefined);

        if (groupCount) {
            groupCount.textContent = String(items.length);
        }
        if (groupsWithAdmin) {
            groupsWithAdmin.textContent = String(adminIds.length);
        }
        if (adminCount) {
            adminCount.textContent = String(new Set(adminIds).size);
        }
    };

    const updateListItem = (group) => {
        if (!groupList) {
            return;
        }

        const item = groupList.querySelector(`[data-group-id="${group.groupID}"]`);
        if (!item) {
            return;
        }

        item.dataset.groupName = group.groupName ?? "";
        item.dataset.adminId = group.adminID ?? "";

        const title = item.querySelector(".group-list-title");
        const adminChip = item.querySelector(".group-admin-chip");

        if (title) {
            title.textContent = normalizeName(group.groupName);
        }
        if (adminChip) {
            adminChip.textContent = group.adminID !== null && group.adminID !== undefined
                ? `Admin ${group.adminID}`
                : "No admin";
        }

        recalculateStats();
    };

    const removeListItem = (groupId) => {
        if (!groupList) {
            return;
        }

        const item = groupList.querySelector(`[data-group-id="${groupId}"]`);
        if (item) {
            item.remove();
        }

        recalculateStats();
    };

    const scrollToSelectedRecord = () => {
        if (!detailStack) {
            return;
        }

        const rect = detailStack.getBoundingClientRect();
        const detailIsOutsideViewport = rect.top < 16 || rect.top > window.innerHeight * 0.28;
        const mobileStack = window.innerWidth < 961;

        if (!detailIsOutsideViewport && !mobileStack) {
            return;
        }

        detailStack.scrollIntoView({
            behavior: prefersReducedMotion.matches ? "auto" : "smooth",
            block: "start"
        });
    };

    const renderNoSelection = (message) => {
        hiddenIdInput.value = "";
        nameHeading.textContent = message || "No group selected";
        idValue.textContent = "N/A";
        adminValue.textContent = "N/A";
        groupNameInput.value = "";
        adminIdInput.value = "";
        page.dataset.selectedGroupId = "";
        setActiveListItem(-1);
        setFormDisabled(true);
        history.replaceState({}, "", "/groups");
    };

    const renderGroup = (group, options = {}) => {
        const groupId = Number(group.groupID);
        hiddenIdInput.value = String(groupId);
        page.dataset.selectedGroupId = String(groupId);
        nameHeading.textContent = normalizeName(group.groupName);
        idValue.textContent = String(groupId);
        adminValue.textContent = group.adminID !== null && group.adminID !== undefined
            ? String(group.adminID)
            : "N/A";
        groupNameInput.value = group.groupName ?? "";
        adminIdInput.value = group.adminID !== null && group.adminID !== undefined
            ? String(group.adminID)
            : "";
        if (searchInput) {
            searchInput.value = String(groupId);
        }

        setFormDisabled(false);
        setActiveListItem(groupId);
        updateListItem(group);
        history.replaceState({}, "", `/groups?groupId=${groupId}`);

        if (options.scrollIntoView) {
            scrollToSelectedRecord();
        }
    };

    const extractError = async (response) => {
        const contentType = response.headers.get("content-type") || "";
        if (contentType.includes("application/json")) {
            const data = await response.json();
            return data.message || JSON.stringify(data);
        }

        const text = await response.text();
        if (!text) {
            return `Request failed with status ${response.status}.`;
        }

        const stripped = text.replace(/<[^>]+>/g, " ").replace(/\s+/g, " ").trim();
        return stripped || `Request failed with status ${response.status}.`;
    };

    const loadGroup = async (groupId, options = {}) => {
        const response = await fetch(`/groups/${groupId}`, {
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error(await extractError(response));
        }

        const group = await response.json();
        renderGroup(group, options);
        return group;
    };

    if (groupList) {
        groupList.addEventListener("click", async (event) => {
            const item = event.target.closest(".group-list-item");
            if (!item) {
                return;
            }

            event.preventDefault();
            const groupId = Number(item.dataset.groupId);
            try {
                clearStatus();
                await loadGroup(groupId, { scrollIntoView: true });
            } catch (error) {
                showStatus(error.message || `Unable to load group ${groupId}.`, "error");
            }
        });
    }

    if (searchForm) {
        searchForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            const groupId = Number(searchInput.value);
            if (!groupId) {
                showStatus("Enter a valid Group ID before searching.", "error");
                return;
            }

            try {
                clearStatus();
                await loadGroup(groupId, { scrollIntoView: true });
            } catch (error) {
                showStatus(error.message || `Unable to load group ${groupId}.`, "error");
            }
        });
    }

    if (updateForm) {
        updateForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            const groupId = getSelectedId();
            if (!groupId) {
                showStatus("Select a group before updating it.", "error");
                return;
            }

            const payload = {
                groupName: groupNameInput.value,
                adminID: adminIdInput.value ? Number(adminIdInput.value) : null
            };

            try {
                const response = await fetch(`/groups/update/${groupId}`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Accept": "application/json"
                    },
                    body: JSON.stringify(payload)
                });

                if (!response.ok) {
                    throw new Error(await extractError(response));
                }

                const updatedGroup = await response.json();
                renderGroup(updatedGroup);
                showStatus(`Group ${groupId} updated successfully.`, "success");
            } catch (error) {
                showStatus(error.message || `Unable to update group ${groupId}.`, "error");
            }
        });
    }

    if (deleteButton) {
        deleteButton.addEventListener("click", async () => {
            const groupId = getSelectedId();
            if (!groupId) {
                showStatus("Select a group before deleting it.", "error");
                return;
            }

            if (!window.confirm(`Delete group ${groupId}?`)) {
                return;
            }

            try {
                const response = await fetch(`/groups/delete/${groupId}`, {
                    method: "POST",
                    headers: {
                        "Accept": "text/plain"
                    }
                });

                if (!response.ok) {
                    throw new Error(await extractError(response));
                }

                removeListItem(groupId);
                const nextItem = groupList ? groupList.querySelector(".group-list-item") : null;
                if (nextItem) {
                    await loadGroup(Number(nextItem.dataset.groupId), { scrollIntoView: true });
                } else {
                    renderNoSelection("No group selected");
                    scrollToSelectedRecord();
                }

                showStatus(`Group ${groupId} deleted successfully.`, "success");
            } catch (error) {
                showStatus(error.message || `Unable to delete group ${groupId}.`, "error");
            }
        });
    }

    if (!getSelectedId()) {
        renderNoSelection("No group selected");
    } else {
        recalculateStats();
    }
});
