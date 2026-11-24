
const folderInput = document.getElementById("folder");
const analyzeButton = document.getElementById("go");
const statusText = document.getElementById("status");
const resultCount = document.getElementById("result-count");
const tableBody = document.getElementById("rows");

function showStatus(message, type = "") {
    statusText.textContent = message;
    statusText.className = type;
}

function showEmptyState(message) {
    tableBody.replaceChildren();

    const row = document.createElement("tr");
    const cell = document.createElement("td");

    cell.colSpan = 8;
    cell.className = "empty-state";
    cell.textContent = message;

    row.appendChild(cell);
    tableBody.appendChild(row);
}

function createCell(value) {
    const cell = document.createElement("td");
    cell.textContent = value ?? "—";
    return cell;
}

function getRiskClass(score) {
    if (score >= 60) return "risk-high";
    if (score >= 30) return "risk-mid";
    return "risk-low";
}

function renderClasses(report) {
    const classes = Array.isArray(report.classes) ? report.classes : [];
    const scores = report.scores ?? {};

    const sortedClasses = [...classes].sort((a, b) => {
        const scoreA = Number(scores[a.class_name]?.total ?? 0);
        const scoreB = Number(scores[b.class_name]?.total ?? 0);

        return scoreB - scoreA ||
            String(a.class_name).localeCompare(String(b.class_name));
    });

    tableBody.replaceChildren();

    if (sortedClasses.length === 0) {
        showEmptyState("No classes were found in this project.");
    } else {
        for (const item of sortedClasses) {
            const name = item.class_name ?? "Unknown class";
            const score = Number(scores[name]?.total ?? 0);
            const factors = scores[name]?.factors ?? [];

            const mainReason = factors.length > 0
                ? factors[0].explanation ?? "No explanation available"
                : "No major risk factor reported";

            const row = document.createElement("tr");

            row.appendChild(createCell(name));

            const riskCell = document.createElement("td");
            const badge = document.createElement("span");

            badge.className = `risk-badge ${getRiskClass(score)}`;
            badge.textContent = String(score);
            riskCell.appendChild(badge);
            row.appendChild(riskCell);

            row.appendChild(createCell(mainReason));
            row.appendChild(createCell(item.wmc));
            row.appendChild(createCell(item.cbo));
            row.appendChild(createCell(item.fanIn));
            row.appendChild(createCell(item.fanOut));
            row.appendChild(createCell(item.inCycle ? "Yes" : "No"));

            tableBody.appendChild(row);
        }
    }

    const skippedCount = Array.isArray(report.skipped)
        ? report.skipped.length
        : 0;

    resultCount.textContent = `${classes.length} classes`;

    const skippedMessage = skippedCount > 0
        ? ` ${skippedCount} file(s) skipped.`
        : "";

    showStatus(
        `Analysis complete: ${classes.length} classes found.${skippedMessage}`,
        "success"
    );
}

async function analyzeProject() {
    const folder = folderInput.value.trim();

    if (!folder) {
        showStatus("Please enter a project folder.", "error");
        showEmptyState("Enter a folder to begin analysis.");
        resultCount.textContent = "Awaiting analysis";
        return;
    }

    analyzeButton.disabled = true;
    analyzeButton.textContent = "Analyzing...";
    showStatus("Analyzing your project. Please wait.");
    resultCount.textContent = "Analysis running";
    showEmptyState("Working on your project...");

    try {
        const url = `/api/analyze?folder=${encodeURIComponent(folder)}`;
        const response = await fetch(url);

        const report = await response.json();

        if (!response.ok) {
            throw new Error(report.error ?? "Analysis failed.");
        }

        renderClasses(report);
    } catch (error) {
        showStatus(
            error.message || "Could not connect to the analysis server.",
            "error"
        );

        resultCount.textContent = "Analysis failed";
        showEmptyState("No results available. Check the folder and try again.");
    } finally {
        analyzeButton.disabled = false;
        analyzeButton.innerHTML = 'Analyze project <span aria-hidden="true">→</span>';
    }
}

analyzeButton.addEventListener("click", analyzeProject);

folderInput.addEventListener("keydown", event => {
    if (event.key === "Enter" && !analyzeButton.disabled) {
        analyzeProject();
    }
});

async function testUpload() {
    const input = document.getElementById("project-files");
    const status = document.getElementById("upload-status");

    if (!input.files.length) {
        status.textContent = "Please select a Java file first.";
        status.className = "upload-status error";
        return;
    }

    const formData = new FormData();

    for (const file of input.files) {
        formData.append("files", file);
    }

    status.textContent = "Testing upload...";

    try {
        const response = await fetch("/api/upload-analyze", {
            method: "POST",
            body: formData
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || "Upload failed");
        }

        status.textContent =
            "Upload test successful: " + data.files.join(", ");
        status.className = "upload-status success";
    } catch (error) {
        status.textContent = "Upload test failed: " + error.message;
        status.className = "upload-status error";
    }
}

const fileInput = document.getElementById("project-files");
const dropZone = document.getElementById("drop-zone");
const uploadStatus = document.getElementById("upload-status");
const selectedProjectName = document.getElementById("selected-project-name");

function displaySelectedFiles(files) {
    const selectedFiles = Array.from(files);

    if (selectedFiles.length === 0) {
        selectedProjectName.textContent = "No project selected";
    } else if (
        selectedFiles.length === 1 &&
        selectedFiles[0].name.toLowerCase().endsWith(".zip")
    ) {
        selectedProjectName.textContent =
            "Selected project: " + selectedFiles[0].name;
    } else {
        selectedProjectName.textContent =
            "Selected files: " +
            selectedFiles.map(file => file.name).join(", ");
    }

    if (selectedFiles.length === 0) {
        uploadStatus.textContent = "No files selected.";
        uploadStatus.className = "upload-status";
        return;
    }

    const hasZip = selectedFiles.some(file =>
        file.name.toLowerCase().endsWith(".zip")
    );

    const allJava = selectedFiles.every(file =>
        file.name.toLowerCase().endsWith(".java")
    );

    if ((!hasZip && !allJava) || (hasZip && selectedFiles.length !== 1)) {
        uploadStatus.textContent =
            "Choose one ZIP project or one or more Java (.java) files.";
        uploadStatus.className = "upload-status error";
        fileInput.value = "";
        return;
    }

    uploadStatus.textContent =
        `${selectedFiles.length} file(s) selected: ` +
        selectedFiles.map(file => file.name).join(", ");

    uploadStatus.className = "upload-status success";
}

fileInput.addEventListener("change", () => {
    displaySelectedFiles(fileInput.files);
});

dropZone.addEventListener("dragover", event => {
    event.preventDefault();
    dropZone.classList.add("drag-over");
});

dropZone.addEventListener("dragleave", () => {
    dropZone.classList.remove("drag-over");
});

dropZone.addEventListener("drop", event => {
    event.preventDefault();
    dropZone.classList.remove("drag-over");

    const files = Array.from(event.dataTransfer.files);

    try {
        const transfer = new DataTransfer();

        files.forEach(file => transfer.items.add(file));
        fileInput.files = transfer.files;

        displaySelectedFiles(fileInput.files);
    } catch {
        uploadStatus.textContent =
            "Unable to read the dropped files. Please use Browse files.";
        uploadStatus.className = "upload-status error";
    }
});

document.getElementById("analyze-upload")
    .addEventListener("click", testUpload);
