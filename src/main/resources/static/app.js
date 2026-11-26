
const folderInput = document.getElementById("folder");
const analyzeButton = document.getElementById("go");
const statusText = document.getElementById("status");
const resultCount = document.getElementById("result-count");
const tableBody = document.getElementById("rows");
let currentReport=null;
let graphSimulation = null;
let zoom=null;
let selected=null;
const CYCLE_RED = "#f13636";

document.getElementById("zoom-in").addEventListener("click", () => {
    d3.select("#graph")
        .transition()
        .call(zoom.scaleBy, 1.4);
});

document.getElementById("zoom-out").addEventListener("click", () => {
    d3.select("#graph")
        .transition()
        .call(zoom.scaleBy, 1 / 1.4);
});

document.getElementById("zoom-reset").addEventListener("click", () => {
    d3.select("#graph")
        .transition()
        .call(zoom.transform, d3.zoomIdentity);
});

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
            row.dataset.className = name;
            row.tabIndex = 0;
            row.classList.add("class-row");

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

function getField(object, ...names) {
    for (const name of names) {
        if (object?.[name] !== undefined && object[name] !== null) {
            return object[name];
        }
    }
    return "";
}

function addTableRow(tbody, values) {
    const row = document.createElement("tr");

    for (const value of values) {
        row.appendChild(createCell(String(value ?? "—")));
    }

    tbody.appendChild(row);
}

function renderList(element, items, getText, emptyMessage) {
    element.replaceChildren();

    if (!items.length) {
        const li = document.createElement("li");
        li.textContent = emptyMessage;
        element.appendChild(li);
        return;
    }

    for (const item of items) {
        const li = document.createElement("li");
        li.textContent = getText(item);
        element.appendChild(li);
    }
}

function showDetails(className) {
    if (!currentReport) return;

    const panel = document.getElementById("panel");
    const scores = currentReport.scores ?? {};
    const scoreInfo = scores[className] ?? {};
    const details = currentReport.details ?? [];
    const violations = currentReport.violations ?? [];
    const impact = currentReport.impact ?? {};

    document.getElementById("p-title").textContent = className;
    document.getElementById("p-risk").textContent =
        `Risk score: ${scoreInfo.total ?? 0}/100`;

    renderList(
        document.getElementById("p-reasons"),
        scoreInfo.factors ?? [],
        factor => factor.explanation ?? factor.name ?? "Risk factor",
        "No risk factors found."
    );

    const outgoing = details
        .filter(dep => getField(dep, "source") === className)
        .sort((a, b) =>
            Number(getField(a, "line") || 0) -
            Number(getField(b, "line") || 0)
        );

    const incoming = details
        .filter(dep => getField(dep, "target") === className)
        .sort((a, b) =>
            Number(getField(a, "line") || 0) -
            Number(getField(b, "line") || 0)
        );

    const outBody = document.getElementById("p-out");
    outBody.replaceChildren();

    for (const dep of outgoing) {
        addTableRow(outBody, [
            getField(dep, "target"),
            getField(dep, "kind"),
            getField(dep, "line") || "—",
            getField(dep, "reason", "message") || "—"
        ]);
    }

    if (!outgoing.length) {
        addTableRow(outBody, ["None", "—", "—", "—"]);
    }

    const inBody = document.getElementById("p-in");
    inBody.replaceChildren();

    for (const dep of incoming) {
        addTableRow(inBody, [
            getField(dep, "source"),
            getField(dep, "kind"),
            getField(dep, "line") || "—",
            getField(dep, "reason", "message") || "—"
        ]);
    }

    if (!incoming.length) {
        addTableRow(inBody, ["None", "—", "—", "—"]);
    }


    const classViolations = violations.filter(violation => {
        const violationClass = getField(
            violation, "className", "class_name"
        );
        const source = getField(violation, "source");
        const target = getField(violation, "target");

        return violationClass === className ||
            source === className ||
            target === className;
    });

    renderList(
        document.getElementById("p-viol"),
        classViolations,
        violation => {
            const rule = getField(
                violation, "ruleName", "rule_name", "rule", "name"
            );
            const source = getField(violation, "source");
            const target = getField(violation, "target");
            const line = getField(violation, "line");
            const message = getField(violation, "message");

            const title = rule || "Rule violation";
            const relationship = source && target
                ? `${source} → ${target}`
                : "";

            return [
                title,
                message,
                relationship,
                line !== "" ? `Line: ${line}` : ""
            ].filter(Boolean).join(" — ");
        },
        "No rule violations."
    );

    const affected = impact[className] ?? {};
    const impactBody = document.getElementById("p-impact");
    impactBody.replaceChildren();

    const impactEntries = Object.entries(affected)
        .sort((a, b) => a[1] - b[1] ||
            a[0].localeCompare(b[0]));

    for (const [name, distance] of impactEntries) {
        addTableRow(impactBody, [name, distance]);
    }

    if (!impactEntries.length) {
        addTableRow(impactBody, ["None", "—"]);
    }

    document.querySelectorAll(".class-row").forEach(row => {
        row.classList.toggle(
            "selected",
            row.dataset.className === className
        );
    });

    panel.hidden = false;
    panel.scrollIntoView({ behavior: "smooth", block: "nearest" });
}

function selectClass(className) {
    selected = className;
    showDetails(className);

    document.querySelectorAll(".class-row").forEach(row => {
        row.classList.toggle(
            "selected",
            row.dataset.className === className
        );
    });

    d3.selectAll(".graph-node")
        .select(".selection-ring")
        .attr("opacity", d =>
            d.id === className ? 1 : 0
        );
    applyImpact();
}

function linkMarker(link) {
    if (link.impactLink) {
        return "url(#arrow-orange)";
    }

    if (link.inCycle) {
        return "url(#arrow-red)";
    }

    return "url(#arrow)";
}

function labelText(d) {
    const toggle = document.getElementById("impact-toggle");

    const shortName = d.id.split(".").pop();

    if (!selected || !toggle.checked || !currentReport) {
        return shortName;
    }

    const distances = currentReport.impact?.[selected] || {};
    const steps = distances[d.id];

    return steps === undefined
        ? shortName
        : `${shortName} · ${steps}`;
}

function applyImpact() {
    const toggle = document.getElementById("impact-toggle");
    const note = document.getElementById("impact-note");

    const nodeSelection = d3.selectAll("#graph .graph-node");
    const lineSelection = d3.selectAll("#graph line");
    const labelSelection = d3.selectAll("#graph .graph-label");

    // Clear any previous impact styling.
    nodeSelection
        .classed("dim", false)
        .classed("affected", false);

    lineSelection
        .classed("dim", false)
        .classed("impact-link", false)
        .each(link => {
            link.impactLink = false;
        })
        .attr("marker-end", linkMarker);

    labelSelection
        .classed("dim", false)
        .text(labelText);

    d3.selectAll("#graph .graph-node title")
        .text(d => d.id.split(".").pop());

    note.textContent = "";

    // No selection or impact highlighting disabled.
    if (!selected || !toggle.checked || !currentReport) {
        return;
    }

    const distances = currentReport.impact?.[selected] || {};
    const affected = new Set(Object.keys(distances));

    // Highlight affected boxes and fade unrelated boxes.
    nodeSelection
        .classed("affected", d => affected.has(d.id))
        .classed(
            "dim",
            d => d.id !== selected && !affected.has(d.id)
        );

    // Highlight links that carry the impact backwards.
    lineSelection
        .classed("impact-link", link => {
            const source = typeof link.source === "object"
                ? link.source.id
                : link.source;

            const target = typeof link.target === "object"
                ? link.target.id
                : link.target;

            const isImpactLink =
                affected.has(source) &&
                (target === selected || affected.has(target));

            link.impactLink = isImpactLink;
            return isImpactLink;
        })
        .classed("dim", link => !link.impactLink)
        .attr("marker-end", linkMarker);

    // Update labels and tooltips.
    labelSelection
        .classed(
            "dim",
            d => d.id !== selected && !affected.has(d.id)
        )
        .text(labelText);

    d3.selectAll("#graph .graph-node title")
        .text(d => {
            const steps = distances[d.id];
            const name = d.id.split(".").pop();

            return steps === undefined
                ? name
                : `${name} — may be affected, ${steps} steps away`;
        });

    // Write the impact summary.
    const names = [...affected];
    const count = names.length;

    if (count === 0) {
        note.textContent =
            `Nothing in this project depends on ${selected}, ` +
            "so changing it should not affect other classes (by structure). " +
            "Based on structure only. Behaviour is not analysed.";
        return;
    }

    const nearestDistance = Math.min(
        ...Object.values(distances).map(Number)
    );

    const nearestNames = Object.entries(distances)
        .filter(([, steps]) => Number(steps) === nearestDistance)
        .map(([name]) => name);

    note.textContent =
        `Changing ${selected} may affect ${count} class(es). ` +
        `Nearest: ${nearestNames.join(", ")}. ` +
        "Based on structure only. Behaviour is not analysed.";
}

function drawGraph(report) {
    currentReport=report;
    const svg = d3.select("#graph");

    selected = null;
    document.getElementById("panel").hidden = true;

    document.querySelectorAll(".class-row").forEach(row => {
        row.classList.remove("selected");
    });

    // Stop the previous graph animation.
    if (graphSimulation) {
        graphSimulation.stop();
    }

    console.log("First class object:", report.classes[0]);
    console.log("Class object fields:", Object.keys(report.classes[0] || {}));
    // Build the nodes.
    const nodes = (report.classes || []).map(item => {
        const className = typeof item === "string"
            ? item
            : item.class_name ?? item.name ?? item.className ?? item.id;

        const scoreInfo = report.scores[className] || {};
        const risk = scoreInfo.total ?? 0;

        const inCycle = (report.cycleGroups || []).some(group =>
            group.includes(className)
        );
        return {
            id: className,
            risk: risk,
            inCycle: inCycle
        };
    });
    const nodeNames = new Set(nodes.map(node => node.id));

    const cycleGroupByName = new Map();
    (report.cycleGroups || []).forEach((group, index) => {
        group.forEach(name => {
            cycleGroupByName.set(name, index);
        });
    });

    const cycleGroups = report.cycleGroups || [];
    const cycleNote = document.getElementById("cycle-note");

    if (cycleGroups.length === 0) {
        cycleNote.textContent = "No circular dependencies found.";
    } else {
        const groupNames = cycleGroups
            .map(group => group.join(", "))
            .join("; ");

        cycleNote.textContent =
            `${cycleGroups.length} circular dependency group(s): ${groupNames}`;
    }

    // Build unique links: one line per source-target pair.
    const links = [];
    const seenLinks = new Set();

    (report.details || []).forEach(detail => {
        const source = detail.source;
        const target = detail.target;
        const key = `${source}->${target}`;

        if (
            !source ||
            !target ||
            !nodeNames.has(source) ||
            !nodeNames.has(target) ||
            seenLinks.has(key)
        ) {
            return;
        }

        seenLinks.add(key);
        links.push({ source, target });
    });

    links.forEach(link => {
        const sourceGroup = cycleGroupByName.get(link.source);
        const targetGroup = cycleGroupByName.get(link.target);

        link.inCycle =
            sourceGroup !== undefined &&
            targetGroup !== undefined &&
            sourceGroup === targetGroup;
    });

    // Clear the previous drawing.
    svg.selectAll("*").remove();

    // Define a reusable dependency arrowhead.
    const defs = svg.append("defs");

    defs.append("marker")
        .attr("id", "arrow")
        .attr("viewBox", "0 -5 10 10")
        .attr("refX", 9)
        .attr("refY", 0)
        .attr("markerWidth", 8)
        .attr("markerHeight", 8)
        .attr("markerUnits", "userSpaceOnUse")
        .attr("orient", "auto")
        .append("path")
        .attr("d", "M0,-5L10,0L0,5")
        .attr("fill", "#070707");

    defs.append("marker")
        .attr("id", "arrow-red")
        .attr("viewBox", "0 -5 10 10")
        .attr("refX", 9)
        .attr("refY", 0)
        .attr("markerWidth", 8)
        .attr("markerHeight", 8)
        .attr("markerUnits", "userSpaceOnUse")
        .attr("orient", "auto")
        .append("path")
        .attr("d", "M0,-5L10,0L0,5")
        .attr("fill", CYCLE_RED);

    defs.append("marker")
        .attr("id", "arrow-orange")
        .attr("viewBox", "0 -5 10 10")
        .attr("refX", 9)
        .attr("refY", 0)
        .attr("markerWidth", 8)
        .attr("markerHeight", 8)
        .attr("markerUnits", "userSpaceOnUse")
        .attr("orient", "auto")
        .append("path")
        .attr("d", "M0,-5L10,0L0,5")
        .attr("fill", "#fb802a");

    const world = svg.append("g").attr("class", "graph-world");
    zoom = d3.zoom()
        .scaleExtent([0.2, 4])
        .on("zoom", event => {
            world.attr("transform", event.transform);
        });

    svg.call(zoom);

    // Draw the dependency lines.
    const lineGroup = world.append("g");


    const lines =lineGroup
        .selectAll("line")
        .data(links)
        .join("line")
        .attr("stroke", d => d.inCycle ? CYCLE_RED : "#94a3b8")
        .attr("stroke-width", d => d.inCycle ? 2.5 : 1.5)
        .attr("marker-end", d => linkMarker(d))

    console.log("Arrow test:", {
        marker: svg.select("#arrow").node(),
        lines: lines.size(),
        markerEnd: lines.attr("marker-end")
    });

    // Draw class nodes as colored boxes.
    const nodeGroup = world.append("g");

    const nodeBoxes = nodeGroup
        .selectAll("g")
        .data(nodes)
        .join("g")
        .attr("class", "graph-node");

    function getBoxWidth(d) {
        const textLength = (d.id || "").length;
        const baseWidth = Math.max(96, textLength * 7.5 + 24);
        const riskScale = 0.85 + (d.risk / 100) * 0.3;
        return baseWidth * riskScale;
    }

    function getBoxHeight(d) {
        return 36 * (0.85 + (d.risk / 100) * 0.3);
    }

    nodeBoxes.append("rect")
        .attr("class", "selection-ring")
        .attr("x", d => -getBoxWidth(d) / 2 - 5)
        .attr("y", d => -getBoxHeight(d) / 2 - 5)
        .attr("width", d => getBoxWidth(d) + 10)
        .attr("height", d => getBoxHeight(d) + 10)
        .attr("rx", 11)
        .attr("fill", "none")
        .attr("stroke", "#2563eb")
        .attr("stroke-width", 3)
        .attr("opacity", 0)
        .style("pointer-events", "none");

// Box for each class.
    nodeBoxes.append("rect")
        .attr("x", d => -getBoxWidth(d)/2)
        .attr("y", d =>-getBoxHeight(d)/2)
        .attr("width", d => getBoxWidth(d))
        .attr("height", d => getBoxHeight(d))
        .attr("rx", 8)
        .attr("fill", d => d.risk >= 60 ? "#e25c5c" : d.risk >= 30 ? "#e4c569" : "#68e696")
        .attr("stroke", d => d.inCycle ? CYCLE_RED : "#94a3b8")
        .attr("stroke-width", d => d.inCycle ? 3 : 1);

    function getDisplayName(d) {
        const shortName = d.id.split(".").pop();

        const duplicates = nodes.filter(
            node => node.id.split(".").pop() === shortName
        );

        return duplicates.length > 1 ? d.id : shortName;
    }

// Class name inside the box.
    nodeBoxes.append("text")
        .attr("class","graph-label")
        .text(d => getDisplayName(d))
        .attr("text-anchor", "middle")
        .attr("dominant-baseline", "central")
        .attr("fill", "#070707")
        .attr("font-size", "12px")
        .attr("font-weight", "600")
        .style("pointer-events", "none");

// Tooltip on hover.
    nodeBoxes.append("title")
        .text(d => `${d.id} — Risk: ${d.risk}/100`);

    // Show class name and risk when hovering.
    nodeBoxes.append("title")
        .text(d => `${d.id} — Risk: ${d.risk}/100`);

    const drag = d3.drag()
        .on("start", (event, d) => {
            if (!event.active) {
                graphSimulation.alphaTarget(0.3).restart();
            }
            d.fx = d.x;
            d.fy = d.y;
        })
        .on("drag", (event, d) => {
            d.fx = event.x;
            d.fy = event.y;
        })
        .on("end", (event, d) => {
            if (!event.active) {
                graphSimulation.alphaTarget(0);
            }
            d.fx = null;
            d.fy = null;
        });

    nodeBoxes.call(drag);

    nodeBoxes
        .attr("tabindex", 0)
        .attr("role", "button")
        .attr("aria-label", d => `${d.id}, risk ${d.risk} out of 100`)
        .style("cursor", "pointer")
        .on("click", (event, d) => {
            selectClass(d.id);
        })
        .on("keydown", (event, d) => {
            if (event.key !== "Enter" && event.key !== " ") {
                return;
            }
            event.preventDefault();
            selectClass(d.id);
        });

    // Arrange the graph automatically.
    graphSimulation = d3.forceSimulation(nodes)
        .force("link", d3.forceLink(links).id(d => d.id).distance(100).strength(0.8))
        .force("charge", d3.forceManyBody().strength(-180))
        .force("center", d3.forceCenter(450, 250).strength(0.15))
        .force(
            "collide",
            d3.forceCollide(d =>
                Math.hypot(getBoxWidth(d) / 2, getBoxHeight(d) / 2) + 12
            ).strength(1).iterations(3)
        )
        .on("tick", () => {
            lines
                .attr("x1", d => {
                    const dx = d.target.x - d.source.x;
                    const dy = d.target.y - d.source.y;
                    const scale = 1 / Math.max(
                        Math.abs(dx) / (getBoxWidth(d.source) / 2),
                        Math.abs(dy) / (getBoxHeight(d.source) / 2),
                        0.0001
                    );
                    return d.source.x + dx * scale;
                })
                .attr("y1", d => {
                    const dx = d.target.x - d.source.x;
                    const dy = d.target.y - d.source.y;
                    const scale = 1 / Math.max(
                        Math.abs(dx) / (getBoxWidth(d.source) / 2),
                        Math.abs(dy) / (getBoxHeight(d.source) / 2),
                        0.0001
                    );
                    return d.source.y + dy * scale;
                })
                .attr("x2", d => {
                    const dx = d.target.x - d.source.x;
                    const dy = d.target.y - d.source.y;
                    const scale = 1 / Math.max(
                        Math.abs(dx) / (getBoxWidth(d.target) / 2),
                        Math.abs(dy) / (getBoxHeight(d.target) / 2),
                        0.0001
                    );
                    return d.target.x - dx * scale;
                })
                .attr("y2", d => {
                    const dx = d.target.x - d.source.x;
                    const dy = d.target.y - d.source.y;
                    const scale = 1 / Math.max(
                        Math.abs(dx) / (getBoxWidth(d.target) / 2),
                        Math.abs(dy) / (getBoxHeight(d.target) / 2),
                        0.0001
                    );
                    return d.target.y - dy * scale;
                });



            nodeBoxes.attr(
                "transform",
                d => `translate(${d.x},${d.y})`
            );
        });

    svg.call(zoom.transform, d3.zoomIdentity);
    applyImpact();

    console.log("Report keys:", Object.keys(report));
    console.log("First dependency detail:", report.details?.[0]);
    console.log("Graph nodes:", nodes);
    console.log("Graph links:", links);
    console.log(
        "Node positions:",
        nodes.map(d => ({ id: d.id, x: d.x, y: d.y }))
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

        currentReport=report;
        renderClasses(report);
        drawGraph(report);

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

tableBody.addEventListener("click", event => {
    const row = event.target.closest("tr.class-row");

    if (row) {
        selectClass(row.dataset.className);
    }
});

tableBody.addEventListener("keydown", event => {
    if (event.key !== "Enter" && event.key !== " ") return;

    const row = event.target.closest("tr.class-row");

    if (row) {
        event.preventDefault();
        selectClass(row.dataset.className);
    }
});

document.getElementById("impact-toggle")
    .addEventListener("change", applyImpact);

document.getElementById("p-close").addEventListener("click", () => {
    document.getElementById("panel").hidden = true;
    selected = null;
    document.querySelectorAll(".class-row").forEach(row => {
        row.classList.remove("selected");
    });
    d3.selectAll(".selection-ring")
        .attr("opacity", 0);

    applyImpact();
});

