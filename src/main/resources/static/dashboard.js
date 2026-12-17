
document.addEventListener("DOMContentLoaded", function () {

    // =====================================
    // 1. GET HTML ELEMENTS
    // =====================================

    const logoutBtn = document.getElementById("logoutBtn");
    const addProductBtn = document.getElementById("addProductBtn");
    const productList = document.getElementById("productList");
    const dashboardCards = document.querySelectorAll(".dashboard-card");
    const productsHeading = document.getElementById("productsHeading");

    // Service History elements
    const serviceModal = document.getElementById("serviceHistoryModal");
    const closeServiceModal = document.getElementById("closeServiceModal");
    const serviceHistoryForm = document.getElementById("serviceHistoryForm");
    const serviceHistoryList = document.getElementById("serviceHistoryList");

    let selectedFilter = "all";
    let currentServiceProductId = null;

    const fullName = sessionStorage.getItem("fullName");

    if (fullName) {
        document.getElementById("welcomeMessage").textContent =
            "Welcome, " + fullName + "!";
    }

    // =====================================
    // 2. DASHBOARD STATISTICS
    // =====================================

    async function loadDashboard() {

        try {

            const response = await fetch("/api/dashboard", {
                method: "GET",
                credentials: "same-origin"
            });

            if (response.status === 401 || response.status === 403) {
                window.location.href = "/";
                return;
            }

            if (!response.ok) {
                throw new Error("Unable to load dashboard statistics");
            }

            const data = await response.json();

            document.getElementById("totalProducts").textContent =
                data.totalProducts;

            document.getElementById("activeWarranties").textContent =
                data.activeWarranties;

            document.getElementById("expiringWarranties").textContent =
                data.expiringSoon;

            document.getElementById("expiredWarranties").textContent =
                data.expiredWarranties;

        } catch (error) {
            console.error("Dashboard error:", error);
        }
    }

    // =====================================
    // 3. WARRANTY STATUS
    // =====================================

    function getStatus(expiryDate) {

        if (!expiryDate) {
            return {
                label: "Unknown",
                className: "status-unknown"
            };
        }

        const today = new Date();

        const todayString =
            today.getFullYear() + "-" +
            String(today.getMonth() + 1).padStart(2, "0") + "-" +
            String(today.getDate()).padStart(2, "0");

        const limit = new Date();
        limit.setDate(limit.getDate() + 30);

        const limitString =
            limit.getFullYear() + "-" +
            String(limit.getMonth() + 1).padStart(2, "0") + "-" +
            String(limit.getDate()).padStart(2, "0");

        if (expiryDate < todayString) {
            return {
                label: "Expired",
                className: "status-expired"
            };
        }

        if (expiryDate <= limitString) {
            return {
                label: "Expiring Soon",
                className: "status-warning"
            };
        }

        return {
            label: "Active",
            className: "status-active"
        };
    }

    // =====================================
    // 4. CHECK WARRANTY COPY
    // =====================================

    async function checkWarrantyCopy(productId, warrantyCell) {

        try {

            const response = await fetch(
                `/api/products/${encodeURIComponent(productId)}/invoices/warranty`,
                {
                    method: "GET",
                    credentials: "same-origin"
                }
            );

            warrantyCell.innerHTML = "";

            if (response.status === 401 || response.status === 403) {
                window.location.href = "/";
                return;
            }

            if (response.ok) {

                const viewButton = document.createElement("button");
                viewButton.type = "button";
                viewButton.className = "warranty-view-btn";
                viewButton.textContent = "View Copy";
                viewButton.dataset.id = productId;

                const replaceButton = document.createElement("button");
                replaceButton.type = "button";
                replaceButton.className = "warranty-upload-btn";
                replaceButton.textContent = "Replace Copy";
                replaceButton.dataset.id = productId;

                warrantyCell.append(viewButton, replaceButton);

            } else if (response.status === 404) {

                const uploadButton = document.createElement("button");
                uploadButton.type = "button";
                uploadButton.className = "warranty-upload-btn";
                uploadButton.textContent = "Upload Copy";
                uploadButton.dataset.id = productId;

                warrantyCell.appendChild(uploadButton);

            } else {
                warrantyCell.textContent = "Unable to check";
                console.error("Warranty check failed:", response.status);
            }

        } catch (error) {
            console.error("Warranty check error:", error);
            warrantyCell.textContent = "Unable to check";
        }
    }

    // =====================================
    // 5. CHECK PURCHASE INVOICE
    // =====================================

    async function checkInvoice(productId, invoiceCell) {

        try {

            const response = await fetch(
                `/api/products/${encodeURIComponent(productId)}/invoices/current`,
                {
                    method: "GET",
                    credentials: "same-origin"
                }
            );

            invoiceCell.innerHTML = "";

            if (response.status === 401 || response.status === 403) {
                window.location.href = "/";
                return;
            }

            if (response.ok) {

                const invoice = await response.json();

                const viewButton = document.createElement("button");
                viewButton.type = "button";
                viewButton.className = "invoice-view-btn";
                viewButton.textContent = "View Invoice";
                viewButton.dataset.productId = productId;
                viewButton.dataset.invoiceId = invoice.id;

                const deleteButton = document.createElement("button");
                deleteButton.type = "button";
                deleteButton.className = "invoice-delete-btn";
                deleteButton.textContent = "Delete Invoice";
                deleteButton.dataset.productId = productId;
                deleteButton.dataset.invoiceId = invoice.id;

                invoiceCell.append(viewButton, deleteButton);

            } else if (response.status === 404) {

                const uploadButton = document.createElement("button");
                uploadButton.type = "button";
                uploadButton.className = "invoice-upload-btn";
                uploadButton.textContent = "Upload Invoice";
                uploadButton.dataset.id = productId;

                invoiceCell.appendChild(uploadButton);

            } else {
                invoiceCell.textContent = "Unable to check";
                console.error("Invoice check failed:", response.status);
            }

        } catch (error) {
            console.error("Invoice check error:", error);
            invoiceCell.textContent = "Unable to check";
        }
    }

    // =====================================
    // 6. SERVICE HISTORY - OPEN MODAL
    // =====================================

    async function openServiceHistory(productId, productName) {

        currentServiceProductId = productId;

        document.getElementById("serviceProductName").textContent =
            productName;

        serviceHistoryForm.reset();

        document.getElementById("serviceId").value = "";

        document.getElementById("saveServiceBtn").textContent =
            "Add Service Record";

        serviceModal.hidden = false;

        await loadServiceHistory(productId);
    }

    // =====================================
    // 7. SERVICE HISTORY - LOAD RECORDS
    // =====================================

    async function loadServiceHistory(productId) {

        serviceHistoryList.textContent = "Loading service records...";

        try {

            const response = await fetch(
                `/api/products/${encodeURIComponent(productId)}/service-history`,
                {
                    method: "GET",
                    credentials: "same-origin"
                }
            );

            if (response.status === 401 || response.status === 403) {
                window.location.href = "/";
                return;
            }

            if (!response.ok) {
                throw new Error("Unable to load service history");
            }

            const records = await response.json();

            serviceHistoryList.innerHTML = "";

            if (records.length === 0) {

                serviceHistoryList.textContent =
                    "No service records found for this product.";

                return;
            }

            records.forEach(record => {

                const card = document.createElement("div");
                card.className = "service-record";

                const heading = document.createElement("h4");
                heading.textContent = record.serviceType;

                const description = document.createElement("p");
                description.textContent =
                    "Description: " + record.description;

                const date = document.createElement("p");
                date.textContent =
                    "Service Date: " + record.serviceDate;

                const cost = document.createElement("p");
                cost.textContent =
                    "Service Cost: ₹" +
                    (record.serviceCost ?? 0);

                const center = document.createElement("p");
                center.textContent =
                    "Service Center: " +
                    (record.serviceCenter || "-");

                // Edit service record
                const editButton = document.createElement("button");
                editButton.type = "button";
                editButton.className = "edit-service-btn";
                editButton.textContent = "Edit";
                editButton.dataset.id = record.id;

                // Delete service record
                const deleteButton = document.createElement("button");
                deleteButton.type = "button";
                deleteButton.className = "delete-service-btn";
                deleteButton.textContent = "Delete";
                deleteButton.dataset.id = record.id;

                card.append(
                    heading,
                    description,
                    date,
                    cost,
                    center,
                    editButton,
                    deleteButton
                );

                serviceHistoryList.appendChild(card);
            });

        } catch (error) {

            console.error("Service history error:", error);

            serviceHistoryList.textContent =
                "Unable to load service history.";
        }
    }

    // =====================================
    // 8. SERVICE HISTORY - ADD / UPDATE
    // =====================================

    serviceHistoryForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        if (!currentServiceProductId) {
            alert("Please select a product.");
            return;
        }

        const serviceId =
            document.getElementById("serviceId").value;

        const requestData = {

            serviceType:
                document.getElementById("serviceType").value.trim(),

            description:
                document.getElementById("serviceDescription").value.trim(),

            serviceDate:
                document.getElementById("serviceDate").value,

            serviceCost:
                document.getElementById("serviceCost").value === ""
                    ? null
                    : Number(document.getElementById("serviceCost").value),

            serviceCenter:
                document.getElementById("serviceCenter").value.trim()
        };

        const saveButton = document.getElementById("saveServiceBtn");

        saveButton.disabled = true;
        saveButton.textContent = "Saving...";

        try {

            const url = serviceId
                ? `/api/products/${encodeURIComponent(currentServiceProductId)}/service-history/${encodeURIComponent(serviceId)}`
                : `/api/products/${encodeURIComponent(currentServiceProductId)}/service-history`;

            const method = serviceId ? "PUT" : "POST";

            const response = await fetch(url, {

                method: method,

                credentials: "same-origin",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(requestData)
            });

            if (response.status === 401 || response.status === 403) {
                window.location.href = "/";
                return;
            }

            if (!response.ok) {

                const errorMessage = await response.text();

                throw new Error(
                    errorMessage || "Unable to save service record"
                );
            }

            alert(
                serviceId
                    ? "Service record updated successfully!"
                    : "Service record added successfully!"
            );

            serviceHistoryForm.reset();

            document.getElementById("serviceId").value = "";

            saveButton.textContent = "Add Service Record";

            await loadServiceHistory(currentServiceProductId);

        } catch (error) {

            console.error("Save service error:", error);

            alert("Unable to save service record: " + error.message);

        } finally {

            saveButton.disabled = false;

            if (!document.getElementById("serviceId").value) {
                saveButton.textContent = "Add Service Record";
            }
        }
    });

    // =====================================
    // 9. SERVICE HISTORY - EDIT / DELETE
    // =====================================

    serviceHistoryList.addEventListener("click", async function (event) {

        // Edit service record
        const editButton = event.target.closest(".edit-service-btn");

        if (editButton) {

            const serviceId = editButton.dataset.id;

            try {

                const response = await fetch(
                    `/api/products/${encodeURIComponent(currentServiceProductId)}/service-history`,
                    {
                        method: "GET",
                        credentials: "same-origin"
                    }
                );

                if (!response.ok) {
                    throw new Error("Unable to retrieve service record");
                }

                const records = await response.json();

                const record = records.find(
                    item => String(item.id) === String(serviceId)
                );

                if (!record) {
                    throw new Error("Service record not found");
                }

                document.getElementById("serviceId").value = record.id;
                document.getElementById("serviceType").value =
                    record.serviceType || "";

                document.getElementById("serviceDescription").value =
                    record.description || "";

                document.getElementById("serviceDate").value =
                    record.serviceDate || "";

                document.getElementById("serviceCost").value =
                    record.serviceCost ?? "";

                document.getElementById("serviceCenter").value =
                    record.serviceCenter || "";

                document.getElementById("saveServiceBtn").textContent =
                    "Update Service Record";

                serviceHistoryForm.scrollIntoView({
                    behavior: "smooth",
                    block: "start"
                });

            } catch (error) {

                console.error("Edit service error:", error);

                alert(error.message);
            }

            return;
        }

        // Delete service record
        const deleteButton = event.target.closest(".delete-service-btn");

        if (deleteButton) {

            const serviceId = deleteButton.dataset.id;

            const confirmed = confirm(
                "Are you sure you want to delete this service record?"
            );

            if (!confirmed) {
                return;
            }

            deleteButton.disabled = true;
            deleteButton.textContent = "Deleting...";

            try {

                const response = await fetch(
                    `/api/products/${encodeURIComponent(currentServiceProductId)}/service-history/${encodeURIComponent(serviceId)}`,
                    {
                        method: "DELETE",
                        credentials: "same-origin"
                    }
                );

                if (response.status === 401 || response.status === 403) {
                    window.location.href = "/";
                    return;
                }

                if (!response.ok) {
                    throw new Error("Service record deletion failed");
                }

                alert("Service record deleted successfully!");

                serviceHistoryForm.reset();

                document.getElementById("serviceId").value = "";

                document.getElementById("saveServiceBtn").textContent =
                    "Add Service Record";

                await loadServiceHistory(currentServiceProductId);

            } catch (error) {

                console.error("Delete service error:", error);

                alert("Unable to delete service record: " + error.message);

                deleteButton.disabled = false;
                deleteButton.textContent = "Delete";
            }
        }
    });

    // Close modal
    closeServiceModal.addEventListener("click", function () {
        serviceModal.hidden = true;
        currentServiceProductId = null;
    });

    // =====================================
    // 10. LOAD PRODUCTS
    // =====================================

    async function loadProducts() {

        try {

            const response = await fetch("/api/products", {
                method: "GET",
                credentials: "same-origin"
            });

            if (response.status === 401 || response.status === 403) {
                window.location.href = "/";
                return;
            }

            if (!response.ok) {
                throw new Error("Unable to load products");
            }

            const products = await response.json();

            productList.innerHTML = "";

            if (products.length === 0) {

                const empty = document.createElement("div");

                empty.className = "empty-products";

                empty.textContent =
                    "No products added yet. Click + Add Product to get started.";

                productList.appendChild(empty);

                return;
            }

            // Search toolbar
            const toolbar = document.createElement("div");
            toolbar.className = "product-toolbar";

            const search = document.createElement("input");
            search.type = "search";
            search.className = "product-search";

            search.placeholder =
                "Search by product name, brand or model...";

            const count = document.createElement("span");
            count.className = "product-count";

            toolbar.append(search, count);
            productList.appendChild(toolbar);

            // Product table
            const wrapper = document.createElement("div");
            wrapper.className = "table-wrapper";

            const table = document.createElement("table");
            table.className = "product-table";

            table.innerHTML = `
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Product Details</th>
                        <th>Model Number</th>
                        <th>Purchase Date</th>
                        <th>Price</th>
                        <th>Warranty Expiry</th>
                        <th>Status</th>
                        <th>Warranty Copy</th>
                        <th>Purchase Invoice</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody></tbody>
            `;

            const tbody = table.querySelector("tbody");

            // =====================================
            // RENDER PRODUCT ROWS
            // =====================================

            function renderRows(searchText = "") {

                tbody.innerHTML = "";

                const statusFiltered = products.filter(product => {

                    const status = getStatus(product.warrantyExpiryDate);

                    if (selectedFilter === "all") {
                        return true;
                    }

                    if (selectedFilter === "active") {
                        return status.label === "Active";
                    }

                    if (selectedFilter === "expiring") {
                        return status.label === "Expiring Soon";
                    }

                    if (selectedFilter === "expired") {
                        return status.label === "Expired";
                    }

                    return true;
                });

                const filtered = statusFiltered.filter(product => {

                    const text =
                        (product.productName || "") + " " +
                        (product.brand || "") + " " +
                        (product.modelNumber || "");

                    return text.toLowerCase().includes(
                        searchText.toLowerCase()
                    );
                });

                count.textContent =
                    filtered.length + " of " + products.length + " products";

                if (filtered.length === 0) {

                    const row = document.createElement("tr");
                    const cell = document.createElement("td");

                    cell.colSpan = 10;
                    cell.className = "no-results";
                    cell.textContent = "No matching products found.";

                    row.appendChild(cell);
                    tbody.appendChild(row);

                    return;
                }

                filtered.forEach((product, index) => {

                    const row = document.createElement("tr");

                    // Serial number
                    const serialCell = document.createElement("td");
                    serialCell.textContent = index + 1;
                    row.appendChild(serialCell);

                    // Product details
                    const nameCell = document.createElement("td");
                    nameCell.className = "product-name-cell";

                    const name = document.createElement("strong");
                    name.textContent = product.productName || "-";

                    const brand = document.createElement("small");
                    brand.textContent =
                        product.brand || "Brand not specified";

                    nameCell.append(name, brand);
                    row.appendChild(nameCell);

                    // Model number
                    const modelCell = document.createElement("td");
                    modelCell.textContent = product.modelNumber || "-";
                    row.appendChild(modelCell);

                    // Purchase date
                    const purchaseCell = document.createElement("td");
                    purchaseCell.textContent = product.purchaseDate || "-";
                    row.appendChild(purchaseCell);

                    // Purchase price
                    const priceCell = document.createElement("td");

                    priceCell.textContent =
                        product.purchasePrice != null
                            ? "₹" + Number(product.purchasePrice)
                                .toLocaleString("en-IN")
                            : "-";

                    row.appendChild(priceCell);

                    // Warranty expiry
                    const expiryCell = document.createElement("td");
                    expiryCell.textContent =
                        product.warrantyExpiryDate || "-";

                    row.appendChild(expiryCell);

                    // Warranty status
                    const status = getStatus(product.warrantyExpiryDate);

                    const statusCell = document.createElement("td");

                    const badge = document.createElement("span");

                    badge.className =
                        "status-badge " + status.className;

                    badge.textContent = status.label;

                    statusCell.appendChild(badge);
                    row.appendChild(statusCell);

                    // Warranty copy
                    const warrantyCell = document.createElement("td");

                    warrantyCell.textContent = "Checking...";

                    row.appendChild(warrantyCell);

                    checkWarrantyCopy(product.id, warrantyCell);

                    // Purchase invoice
                    const invoiceCell = document.createElement("td");

                    invoiceCell.textContent = "Checking...";

                    row.appendChild(invoiceCell);

                    checkInvoice(product.id, invoiceCell);

                    // =====================================
                    // ACTIONS
                    // =====================================

                    const actionCell = document.createElement("td");

                    // Edit Product button
                    const editButton = document.createElement("button");

                    editButton.type = "button";
                    editButton.className = "edit-product-btn";
                    editButton.textContent = "Edit";
                    editButton.dataset.id = product.id;

                    actionCell.appendChild(editButton);

                    // Service History button
                    const serviceButton = document.createElement("button");

                    serviceButton.type = "button";
                    serviceButton.className = "service-history-btn";
                    serviceButton.textContent = "Service History";

                    serviceButton.dataset.id = product.id;
                    serviceButton.dataset.name =
                        product.productName || "Product";

                    actionCell.appendChild(serviceButton);

                    // Delete Product button
                    const deleteButton = document.createElement("button");

                    deleteButton.type = "button";
                    deleteButton.className = "delete-product-btn";
                    deleteButton.textContent = "Delete";
                    deleteButton.dataset.id = product.id;

                    actionCell.appendChild(deleteButton);

                    row.appendChild(actionCell);

                    tbody.appendChild(row);
                });
            }

            renderRows();

            // =====================================
            // SEARCH
            // =====================================

            search.addEventListener("input", function () {
                renderRows(search.value.trim());
            });

            // =====================================
            // DASHBOARD FILTERS
            // =====================================

            dashboardCards.forEach(card => {

                card.addEventListener("click", () => {

                    selectedFilter = card.dataset.filter;

                    dashboardCards.forEach(item => {
                        item.classList.remove("active-card");
                    });

                    card.classList.add("active-card");

                    const headings = {
                        all: "My Products",
                        active: "Active Warranties",
                        expiring: "Expiring Soon",
                        expired: "Expired Warranties"
                    };

                    productsHeading.textContent = headings[selectedFilter];

                    renderRows(search.value.trim());

                    document.querySelector(".products").scrollIntoView({
                        behavior: "smooth",
                        block: "start"
                    });
                });
            });

            // =====================================
            // TABLE CLICK EVENTS
            // =====================================

            tbody.addEventListener("click", async function (event) {

                // Edit Product
                const editButton =
                    event.target.closest(".edit-product-btn");

                if (editButton) {

                    const productId = editButton.dataset.id;

                    window.location.href =
                        `/add-product.html?editId=${encodeURIComponent(productId)}`;

                    return;
                }

                // Open Service History
                const serviceButton =
                    event.target.closest(".service-history-btn");

                if (serviceButton) {

                    await openServiceHistory(
                        serviceButton.dataset.id,
                        serviceButton.dataset.name
                    );

                    return;
                }

                // Upload or replace warranty copy
                const warrantyButton =
                    event.target.closest(".warranty-upload-btn");

                if (warrantyButton) {

                    const productId = warrantyButton.dataset.id;

                    let fileInput = warrantyButton.parentElement
                        .querySelector(".warranty-file-input");

                    if (!fileInput) {

                        fileInput = document.createElement("input");

                        fileInput.type = "file";

                        fileInput.accept =
                            ".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png";

                        fileInput.className = "warranty-file-input";
                        fileInput.hidden = true;

                        warrantyButton.parentElement.appendChild(fileInput);
                    }

                    fileInput.click();

                    return;
                }

                // View warranty copy
                const warrantyViewButton =
                    event.target.closest(".warranty-view-btn");

                if (warrantyViewButton) {

                    const productId = warrantyViewButton.dataset.id;

                    window.open(
                        `/api/products/${encodeURIComponent(productId)}/invoices/warranty/file`,
                        "_blank"
                    );

                    return;
                }

                // Upload purchase invoice
                const invoiceUploadButton =
                    event.target.closest(".invoice-upload-btn");

                if (invoiceUploadButton) {

                    let fileInput = invoiceUploadButton.parentElement
                        .querySelector(".invoice-file-input");

                    if (!fileInput) {

                        fileInput = document.createElement("input");

                        fileInput.type = "file";

                        fileInput.accept =
                            ".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png";

                        fileInput.className = "invoice-file-input";
                        fileInput.hidden = true;

                        invoiceUploadButton.parentElement.appendChild(fileInput);
                    }

                    fileInput.click();

                    return;
                }

                // View purchase invoice
                const invoiceViewButton =
                    event.target.closest(".invoice-view-btn");

                if (invoiceViewButton) {

                    const productId = invoiceViewButton.dataset.productId;
                    const invoiceId = invoiceViewButton.dataset.invoiceId;

                    window.open(
                        `/api/products/${encodeURIComponent(productId)}/invoices/${encodeURIComponent(invoiceId)}/file`,
                        "_blank"
                    );

                    return;
                }

                // Delete purchase invoice
                const invoiceDeleteButton =
                    event.target.closest(".invoice-delete-btn");

                if (invoiceDeleteButton) {

                    const productId = invoiceDeleteButton.dataset.productId;
                    const invoiceId = invoiceDeleteButton.dataset.invoiceId;

                    const confirmed = confirm(
                        "Are you sure you want to delete this purchase invoice?"
                    );

                    if (!confirmed) {
                        return;
                    }

                    invoiceDeleteButton.disabled = true;
                    invoiceDeleteButton.textContent = "Deleting...";

                    try {

                        const deleteResponse = await fetch(
                            `/api/products/${encodeURIComponent(productId)}/invoices/${encodeURIComponent(invoiceId)}`,
                            {
                                method: "DELETE",
                                credentials: "same-origin"
                            }
                        );

                        if (!deleteResponse.ok) {
                            throw new Error("Invoice deletion failed");
                        }

                        alert("Purchase invoice deleted successfully!");

                        await checkInvoice(
                            productId,
                            invoiceDeleteButton.parentElement
                        );

                    } catch (error) {

                        console.error("Invoice delete error:", error);

                        alert("Unable to delete invoice: " + error.message);

                        invoiceDeleteButton.disabled = false;
                        invoiceDeleteButton.textContent = "Delete Invoice";
                    }

                    return;
                }

                // Delete product
                const deleteButton =
                    event.target.closest(".delete-product-btn");

                if (!deleteButton) {
                    return;
                }

                const productId = deleteButton.dataset.id;

                const confirmed = confirm(
                    "Are you sure you want to delete this product?"
                );

                if (!confirmed) {
                    return;
                }

                deleteButton.disabled = true;
                deleteButton.textContent = "Deleting...";

                try {

                    const deleteResponse = await fetch(
                        "/api/products/" + encodeURIComponent(productId),
                        {
                            method: "DELETE",
                            credentials: "same-origin"
                        }
                    );

                    if (!deleteResponse.ok) {
                        throw new Error("Product deletion failed");
                    }

                    alert("Product deleted successfully!");

                    await loadProducts();
                    await loadDashboard();

                } catch (error) {

                    console.error("Delete error:", error);

                    alert("Unable to delete product. Please try again.");

                    deleteButton.disabled = false;
                    deleteButton.textContent = "Delete";
                }
            });

            // =====================================
            // FILE UPLOAD HANDLING
            // =====================================

            tbody.addEventListener("change", async function (event) {

                const fileInput = event.target;

                const isWarrantyFile =
                    fileInput.classList.contains("warranty-file-input");

                const isInvoiceFile =
                    fileInput.classList.contains("invoice-file-input");

                if (!isWarrantyFile && !isInvoiceFile) {
                    return;
                }

                const file = fileInput.files[0];

                if (!file) {
                    return;
                }

                const allowedTypes = [
                    "application/pdf",
                    "image/jpeg",
                    "image/png"
                ];

                if (!allowedTypes.includes(file.type)) {

                    alert("Only PDF, JPG and PNG files are allowed.");

                    fileInput.value = "";

                    return;
                }

                if (file.size > 5 * 1024 * 1024) {

                    alert("File size must not exceed 5 MB.");

                    fileInput.value = "";

                    return;
                }

                const documentCell = fileInput.parentElement;

                const buttonClass = isWarrantyFile
                    ? ".warranty-upload-btn"
                    : ".invoice-upload-btn";

                const uploadButton =
                    documentCell.querySelector(buttonClass);

                if (!uploadButton) {
                    fileInput.value = "";
                    return;
                }

                const productId = uploadButton.dataset.id;

                const formData = new FormData();

                formData.append("file", file);

                uploadButton.disabled = true;
                uploadButton.textContent = "Uploading...";

                try {

                    const uploadUrl = isWarrantyFile
                        ? `/api/products/${encodeURIComponent(productId)}/invoices/warranty`
                        : `/api/products/${encodeURIComponent(productId)}/invoices`;

                    const response = await fetch(uploadUrl, {

                        method: "POST",

                        credentials: "same-origin",

                        body: formData
                    });

                    if (!response.ok) {

                        const message = await response.text();

                        throw new Error(
                            message || "Document upload failed"
                        );
                    }

                    if (isWarrantyFile) {

                        alert("Warranty copy uploaded successfully!");

                        await checkWarrantyCopy(productId, documentCell);

                    } else {

                        alert("Purchase invoice uploaded successfully!");

                        await checkInvoice(productId, documentCell);
                    }

                } catch (error) {

                    console.error("Document upload error:", error);

                    alert("Unable to upload document: " + error.message);

                    uploadButton.disabled = false;
                    uploadButton.textContent = "Retry";

                } finally {

                    fileInput.value = "";
                }
            });

            wrapper.appendChild(table);

            productList.appendChild(wrapper);

        } catch (error) {

            console.error("Product loading error:", error);

            productList.textContent =
                "Unable to load products. Please refresh.";
        }
    }

    // =====================================
    // 11. LOGOUT
    // =====================================

    logoutBtn.addEventListener("click", async function () {

        try {

            const response = await fetch("/api/auth/logout", {

                method: "POST",

                credentials: "same-origin"
            });

            if (response.ok) {

                sessionStorage.clear();

                window.location.href = "/";

            } else {

                alert("Logout failed.");
            }

        } catch (error) {

            console.error("Logout error:", error);

            alert("Unable to connect to server.");
        }
    });

    // =====================================
    // 12. ADD PRODUCT NAVIGATION
    // =====================================

    addProductBtn.addEventListener("click", function () {

        window.location.href = "/add-product.html";
    });

    // =====================================
    // 13. INITIAL PAGE LOAD
    // =====================================

    loadDashboard();
    loadProducts();

});
