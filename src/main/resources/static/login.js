function getCsrfToken() {
    const cookie = document.cookie
        .split("; ")
        .find(row => row.startsWith("XSRF-TOKEN="));

    return cookie ? decodeURIComponent(cookie.split("=")[1]) : "";
}

document.getElementById("loginForm").addEventListener("submit", async function (event) {
    event.preventDefault();

    const message = document.getElementById("message");

    const loginData = {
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

        const response = await fetch("/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "X-XSRF-TOKEN": getCsrfToken()
            },
            credentials: "same-origin",
            body: JSON.stringify(loginData)
        });

        const responseText = await response.text();

        let result;
        try {
            result = JSON.parse(responseText);
        } catch {
            result = { message: responseText };
        }

        if (response.ok) {
            message.textContent = "Login successful! Redirecting...";
            message.style.color = "green";

            sessionStorage.setItem("loggedInUser", JSON.stringify(result));

            setTimeout(() => {
                window.location.href = "index.html";
            }, 1000);

        } else {
            message.textContent = result.message || "Invalid email or password.";
            message.style.color = "red";
        }

    } catch (error) {
        message.textContent = "Unable to connect to the server.";
        message.style.color = "red";
    }
});
