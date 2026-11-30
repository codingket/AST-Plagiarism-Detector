function getCsrfToken() {
    const cookie = document.cookie
        .split("; ")
        .find(row => row.startsWith("XSRF-TOKEN="));

    return cookie ? decodeURIComponent(cookie.split("=")[1]) : "";
}

document.getElementById("registerForm").addEventListener("submit", async function (event) {
    event.preventDefault();

    const message = document.getElementById("message");

    const userData = {
        name: document.getElementById("name").value.trim(),
        rollNo: document.getElementById("rollNo").value.trim(),
        email: document.getElementById("email").value.trim(),
        password: document.getElementById("password").value
    };

    try {
        const csrfResponse = await fetch("/api/auth/csrf", {
            method: "GET",
            credentials: "same-origin"
        });

        if (!csrfResponse.ok || !getCsrfToken()) {
            throw new Error("Unable to obtain CSRF token");
        }

        const response = await fetch("/api/auth/register", {
            method: "POST",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json",
                "X-XSRF-TOKEN": getCsrfToken()
            },
            body: JSON.stringify(userData)
        });

        const result = await response.text();

        if (response.ok) {
            message.textContent = "Registration successful! Redirecting to login...";
            message.style.color = "green";

            setTimeout(() => {
                window.location.href = "login.html";
            }, 1500);
        } else {
            message.textContent = result;
            message.style.color = "red";
        }

    } catch (error) {
        message.textContent = "Unable to connect to the server.";
        message.style.color = "red";
    }
});
