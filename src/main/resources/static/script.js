
const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");

const loginTab = document.getElementById("loginTab");
const registerTab = document.getElementById("registerTab");

const message = document.getElementById("message");

// Switch to Login
function showLogin() {
    loginForm.style.display = "block";
    registerForm.style.display = "none";

    loginTab.classList.add("active");
    registerTab.classList.remove("active");

    message.textContent = "";
}

// Switch to Register
function showRegister() {
    loginForm.style.display = "none";
    registerForm.style.display = "block";

    registerTab.classList.add("active");
    loginTab.classList.remove("active");

    message.textContent = "";
}

// Tab click events
loginTab.addEventListener("click", showLogin);
registerTab.addEventListener("click", showRegister);


// REGISTER
registerForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const userData = {
        fullName: document.getElementById("fullName").value.trim(),
        email: document.getElementById("registerEmail").value.trim(),
        password: document.getElementById("registerPassword").value
    };

    message.style.color = "#064E3B";
    message.textContent = "Creating your account...";

    try {
        const response = await fetch("/api/auth/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(userData)
        });

        const result = await response.text();

        if (response.ok) {
            registerForm.reset();
            showLogin();

            message.style.color = "green";
            message.textContent =
                "Registration successful! Please login.";
        } else {
            message.style.color = "red";
            message.textContent = result || "Registration failed.";
        }

    } catch (error) {
        message.style.color = "red";
        message.textContent = "Unable to connect to server.";
        console.error("Registration error:", error);
    }
});



// LOGIN
loginForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const loginData = {
        email: document.getElementById("loginEmail").value.trim(),
        password: document.getElementById("loginPassword").value
    };

    message.style.color = "#064E3B";
    message.textContent = "Logging in...";

    try {
        const response = await fetch("/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(loginData)
        });

        const result = await response.json();

        if (response.ok) {
            sessionStorage.setItem("fullName", result.fullName);
            sessionStorage.setItem("userId", result.userId);

            window.location.href = "/dashboard.html";
        } else {
            message.style.color = "red";
            message.textContent = result.message || "Invalid email or password.";
        }

    } catch (error) {
        message.style.color = "red";
        message.textContent = "Unable to connect to server.";
        console.error("Login error:", error);
    }
});
