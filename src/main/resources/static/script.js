function getCsrfToken() {
    const cookie = document.cookie
        .split("; ")
        .find(row => row.startsWith("XSRF-TOKEN="));

    return cookie ? decodeURIComponent(cookie.split("=")[1]) : "";
}

// Check whether the user is logged in
async function checkLogin() {
    try {
        const response = await fetch("/api/auth/me", {
            method: "GET",
            credentials: "same-origin"
        });

        if (!response.ok) {
            window.location.href = "login.html";
            return false;
        }

        const csrfResponse = await fetch("/api/auth/csrf", {
            method: "GET",
            credentials: "same-origin"
        });

        if (!csrfResponse.ok || !getCsrfToken()) {
            console.error("Unable to obtain CSRF token");
            return false;
        }

        return true;

    } catch (error) {
        window.location.href = "login.html";
        return false;
    }
}

checkLogin().then(isLoggedIn => {
    if (!isLoggedIn) {
        return;
    }

    initializeDashboard();
});

function initializeDashboard() {

    const analyzeButton = document.getElementById("analyzeButton");
    const uploadStatus = document.getElementById("uploadStatus");
    const logoutButton = document.getElementById("logoutButton");

    logoutButton.addEventListener("click", async () => {
        try {
            const response = await fetch("/api/auth/logout", {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "X-XSRF-TOKEN": getCsrfToken()
                }
            });

            if (response.ok) {
                window.location.href = "login.html";
            } else {
                alert("Logout failed. Please try again.");
            }
        } catch (error) {
            alert("Unable to connect to the server.");
        }
    });

    function showStatus(message, type = "") {
        uploadStatus.textContent = message;
        uploadStatus.className = "upload-status";

        if (type) {
            uploadStatus.classList.add(type);
        }
    }

    analyzeButton.addEventListener("click", async () => {
        const studentFile = document.getElementById("studentFile").files[0];
        const referenceFile = document.getElementById("referenceFile").files[0];

        if (!studentFile || !referenceFile) {
            showStatus("Please select both Java files.", "error");
            return;
        }

        const maxFileSize = 1 * 1024 * 1024; // 1 MB

        if (studentFile.size === 0 || referenceFile.size === 0) {
            showStatus("Empty files are not allowed.", "error");
            return;
        }

        if (studentFile.size > maxFileSize || referenceFile.size > maxFileSize) {
            showStatus("Each Java file must be smaller than 1 MB.", "error");
            return;
        }

        if (!studentFile.name.endsWith(".java") ||
            !referenceFile.name.endsWith(".java")) {
            showStatus("Only .java files are allowed.", "error");
            return;
        }

        analyzeButton.disabled = true;
        analyzeButton.textContent = "UPLOADING...";
        showStatus("Uploading student submission...", "pending");

        try {
            // Upload the student's Java file
            const studentForm = new FormData();
            studentForm.append("file", studentFile);

            const studentResponse = await fetch(
                "/api/uploads/student",
                {
                    method: "POST",
                    credentials: "same-origin",
                    headers: {
                        "X-XSRF-TOKEN": getCsrfToken()
                    },
                    body: studentForm
                }
            );

            if (!studentResponse.ok) {
                throw new Error("Could not upload the student file.");
            }

            const submission = await studentResponse.json();

            // Upload the reference Java file
            analyzeButton.textContent = "UPLOADING REFERENCE...";
            showStatus("Student file saved. Uploading reference solution...", "pending");

            const referenceForm = new FormData();
            referenceForm.append("file", referenceFile);
            referenceForm.append("problemName", referenceFile.name);
            referenceForm.append("sourceType", "AI_GENERATED");

            const referenceResponse = await fetch("/api/uploads/reference", {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "X-XSRF-TOKEN": getCsrfToken()
                },
                body: referenceForm
            });

            if (!referenceResponse.ok) {
                throw new Error("Could not upload the reference file.");
            }

            const reference = await referenceResponse.json();

            // Request analysis using the saved IDs
            analyzeButton.textContent = "ANALYZING...";
            showStatus("Both files saved. Checking analysis status...", "pending");

            const analysisResponse = await fetch(
                `/api/analyze?submissionId=${submission.id}&referenceSolutionId=${reference.id}`,
                {
                    method: "POST",
                    credentials: "same-origin",
                    headers: {
                        "X-XSRF-TOKEN": getCsrfToken()
                    }
                }
            );

            if (!analysisResponse.ok) {
                throw new Error("Files were uploaded, but the analysis request failed.");
            }

            const result = await analysisResponse.json();

            document.getElementById("structuralSimilarity").textContent =
                result.structuralSimilarity == null
                    ? "-"
                    : Number(result.structuralSimilarity).toFixed(2);

            document.getElementById("logicSimilarity").textContent =
                result.logicSimilarity == null
                    ? "-"
                    : Number(result.logicSimilarity).toFixed(2);

            document.getElementById("operationSimilarity").textContent =
                result.operationSimilarity == null
                    ? "-"
                    : Number(result.operationSimilarity).toFixed(2);

            document.getElementById("overallSimilarity").textContent =
                result.overallSimilarity == null
                    ? "-"
                    : Number(result.overallSimilarity).toFixed(2);

            document.getElementById("dataFlowSimilarity").textContent =
                result.dataFlowSimilarity == null
                    ? "-"
                    : Number(result.dataFlowSimilarity).toFixed(2);

            document.getElementById("controlFlowSimilarity").textContent =
                result.controlFlowSimilarity == null
                    ? "-"
                    : Number(result.controlFlowSimilarity).toFixed(2);

            document.getElementById("astTreeSimilarity").textContent =
                result.astTreeSimilarity == null
                    ? "-"
                    : Number(result.astTreeSimilarity).toFixed(2);


            showStatus("Analysis completed successfully.", "success");

            document.getElementById("status").textContent = result.status ?? "COMPLETED";


        } catch (error) {
            console.error(error);

            // Clear stale scores from any previous successful analysis.
            const scoreIds = [
                "structuralSimilarity",
                "logicSimilarity",
                "operationSimilarity",
                "overallSimilarity",
                "dataFlowSimilarity",
                "controlFlowSimilarity",
                "astTreeSimilarity"
            ];

            scoreIds.forEach(id => {
                const element = document.getElementById(id);
                if (element) {
                    element.textContent = "-";
                }
            });

            document.getElementById("status").textContent = "FAILED";
            showStatus(error.message || "Something went wrong.", "error");
            document.getElementById("status").textContent = "FAILED";
        } finally {
            analyzeButton.disabled = false;
            analyzeButton.textContent = "ANALYZE";
        }
    });

    const loadHistoryButton = document.getElementById("loadHistoryButton");
    const historyTableBody = document.getElementById("historyTableBody");
    const historyStatus = document.getElementById("historyStatus");

    loadHistoryButton.addEventListener("click", async () => {
        loadHistoryButton.disabled = true;
        historyStatus.textContent = "Loading analysis history...";
        historyTableBody.replaceChildren();

        try {
            const response = await fetch("/api/analysis-results");

            if (!response.ok) {
                throw new Error("Could not load analysis history.");
            }

            const records = await response.json();

            if (!Array.isArray(records)) {
                throw new Error("Unexpected history response.");
            }

            if (records.length === 0) {
                historyStatus.textContent = "No previous analyses found.";
                return;
            }

            records.forEach(record => {
                const row = document.createElement("tr");

                const values = [
                    record.submissionFileName ?? "-",
                    record.referenceName ?? "-",
                    record.overallSimilarity == null
                        ? "-"
                        : `${Number(record.overallSimilarity).toFixed(2)}%`,
                    record.astTreeSimilarity == null
                        ? "-"
                        : `${Number(record.astTreeSimilarity).toFixed(2)}%`,
                    record.status ?? "-"
                ];

                values.forEach(value => {
                    const cell = document.createElement("td");
                    cell.textContent = value;
                    row.appendChild(cell);
                });

                historyTableBody.appendChild(row);
            });

            historyStatus.textContent =
                `Loaded ${records.length} previous analysis record(s).`;

        } catch (error) {
            console.error("History loading failed:", error);
            historyStatus.textContent =
                error.message || "Could not load analysis history.";
        } finally {
            loadHistoryButton.disabled = false;
        }
    });
}
