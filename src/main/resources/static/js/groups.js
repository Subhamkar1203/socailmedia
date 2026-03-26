document.addEventListener("DOMContentLoaded", () => {
    const page = document.querySelector(".group-management-page");
    if (!page) return;

    const groupList = document.getElementById("group-list");
    const searchForm = document.getElementById("group-search-form");
    const searchInput = document.getElementById("search-group-id");
    const updateForm = document.getElementById("group-update-form");
    const deleteButton = document.getElementById("delete-group-button");
    const createForm = document.getElementById("group-create-form");

    const hiddenIdInput = document.getElementById("selected-group-id-input");
    const nameHeading = document.getElementById("selected-group-name");
    const idValue = document.getElementById("selected-group-id");
    const adminValue = document.getElementById("selected-admin-id");

    const groupNameInput = document.getElementById("group-name-input");
    const adminIdInput = document.getElementById("admin-id-input");

    let statusBanner = document.getElementById("group-status");

    const getSelectedId = () =>
        hiddenIdInput && hiddenIdInput.value ? Number(hiddenIdInput.value) : null;

    const showStatus = (msg, type = "success") => {
        if (!statusBanner) return;
        statusBanner.textContent = msg;
        statusBanner.className = `status-banner status-${type}`;
    };

    const extractError = async (response) => {
        try {
            const data = await response.json();
            return data.message || JSON.stringify(data);
        } catch {
            return `Request failed (${response.status})`;
        }
    };

    const renderGroup = (group) => {
        hiddenIdInput.value = group.groupID;
        nameHeading.textContent = group.groupName;
        idValue.textContent = group.groupID;
        adminValue.textContent = group.adminID ?? "N/A";

        groupNameInput.value = group.groupName;
        adminIdInput.value = group.adminID ?? "";
    };

    const loadGroup = async (id) => {
        const res = await fetch(`/api/groups/${id}`);
        if (!res.ok) throw new Error(await extractError(res));
        const data = await res.json();
        renderGroup(data);
    };

    if (groupList) {
        groupList.addEventListener("click", async (e) => {
            const item = e.target.closest(".group-list-item");
            if (!item) return;

            e.preventDefault();
            const id = Number(item.dataset.groupId);

            try {
                await loadGroup(id);
            } catch (err) {
                showStatus(err.message, "error");
            }
        });
    }

    if (searchForm) {
        searchForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const id = Number(searchInput.value);

            if (!id) {
                showStatus("Enter valid ID", "error");
                return;
            }

            try {
                await loadGroup(id);
            } catch (err) {
                showStatus(err.message, "error");
            }
        });
    }

    if (updateForm) {
        updateForm.addEventListener("submit", async (e) => {
            e.preventDefault();

            const id = getSelectedId();
            if (!id) return showStatus("Select group first", "error");

            const payload = {
                groupName: groupNameInput.value,
                adminID: adminIdInput.value ? Number(adminIdInput.value) : null,
            };

            try {
                const res = await fetch(`/api/groups/${id}`, {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify(payload),
                });

                if (!res.ok) throw new Error(await extractError(res));

                const data = await res.json();
                renderGroup(data);
                showStatus("Updated successfully");

            } catch (err) {
                showStatus(err.message, "error");
            }
        });
    }

    if (deleteButton) {
        deleteButton.addEventListener("click", async () => {
            const id = getSelectedId();
            if (!id) return showStatus("Select group first", "error");

            if (!confirm(`Delete group ${id}?`)) return;

            try {
                const res = await fetch(`/api/groups/${id}`, {
                    method: "DELETE",
                });

                if (!res.ok) throw new Error(await extractError(res));

                showStatus("Deleted successfully");

                setTimeout(() => {
                    window.location.href = "/groups";
                }, 500);

            } catch (err) {
                showStatus(err.message, "error");
            }
        });
    }

    if (createForm) {
        createForm.addEventListener("submit", async (e) => {
            e.preventDefault();

            const name = document.getElementById("create-group-name").value;
            const admin = document.getElementById("create-admin-id").value;

            const payload = {
                groupName: name,
                adminID: admin ? Number(admin) : null,
            };

            try {
                const res = await fetch("/api/groups", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify(payload),
                });

                if (!res.ok) throw new Error(await extractError(res));

                const data = await res.json();

                showStatus(`Created group ${data.groupID}`);

                setTimeout(() => {
                    window.location.href = `/groups?groupId=${data.groupID}`;
                }, 500);

            } catch (err) {
                showStatus(err.message, "error");
            }
        });
    }
});
