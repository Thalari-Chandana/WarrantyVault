
const productForm = document.getElementById("productForm");
const message = document.getElementById("message");

const heading = document.querySelector(".form-container h2");
const saveButton = document.getElementById("saveProductBtn");

// Check whether this page was opened for editing
const urlParams = new URLSearchParams(window.location.search);
const editId = urlParams.get("editId");

// Load existing product details when editing
async function loadProductForEdit() {

    if (!editId) {
        return;
    }

    heading.textContent = "Edit Product";
    saveButton.textContent = "Update Product";

    message.style.color = "#064E3B";
    message.textContent = "Loading product details...";

    try {

        const response = await fetch(`/api/products/${editId}`, {
            method: "GET",
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error("Unable to load product details.");
        }

        const product = await response.json();

        document.getElementById("productName").value =
            product.productName || "";

        document.getElementById("brand").value =
            product.brand || "";

        document.getElementById("modelNumber").value =
            product.modelNumber || "";

        document.getElementById("purchaseDate").value =
            product.purchaseDate || "";

        document.getElementById("purchasePrice").value =
            product.purchasePrice ?? "";

        document.getElementById("warrantyDurationMonths").value =
            product.warrantyDurationMonths ?? "";

        document.getElementById("description").value =
            product.description || "";

        message.textContent = "";

    } catch (error) {

        message.style.color = "red";
        message.textContent = error.message;

        console.error("Load product error:", error);
    }
}


// Add or update product
productForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const productData = {

        productName: document.getElementById("productName").value.trim(),

        brand: document.getElementById("brand").value.trim(),

        modelNumber: document.getElementById("modelNumber").value.trim(),

        purchaseDate: document.getElementById("purchaseDate").value,

        purchasePrice: Number(
            document.getElementById("purchasePrice").value
        ),

        warrantyDurationMonths: Number(
            document.getElementById("warrantyDurationMonths").value
        ),

        description: document.getElementById("description").value.trim()
    };

    message.style.color = "#064E3B";
    message.textContent = editId
        ? "Updating product..."
        : "Saving product...";

    try {

        const response = await fetch(
            editId ? `/api/products/${editId}` : "/api/products",
            {
                method: editId ? "PUT" : "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                credentials: "same-origin",

                body: JSON.stringify(productData)
            }
        );

        const result = await response.text();

        if (response.ok) {

            message.style.color = "green";

            message.textContent = editId
                ? "Product updated successfully!"
                : "Product added successfully!";

            productForm.reset();

            setTimeout(function() {
                window.location.href = "/dashboard.html";
            }, 1500);

        } else {

            message.style.color = "red";
            message.textContent = result || "Unable to save product.";

        }

    } catch (error) {

        message.style.color = "red";
        message.textContent = "Unable to connect to server.";

        console.error("Save product error:", error);
    }

});


// Run when page loads
loadProductForEdit();
