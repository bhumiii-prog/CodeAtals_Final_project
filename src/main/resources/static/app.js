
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

function showReport(report) {
    currentReport = report;

    const projectTitle = document.getElementById("project-analysis-title");
    const projectDescription = document.getElementById("project-analysis-description");

    if (projectTitle) {
        projectTitle.textContent = "Project analysis";
    }

    if (projectDescription) {
        const projectName = report.folder || report.label || "Selected project";
        projectDescription.textContent = `Analysis results for: ${projectName}`;
    }

    renderClasses(report);

    try {
        drawGraph(report);
    } catch (error) {
        console.error("Graph rendering failed:", error);
    }

    try {
        renderSkippedFiles(report);
    } catch (error) {
        console.error("Skipped-file rendering failed:", error);
    }

    console.log(
        "DEBUG: Skipped-file details:",
        JSON.stringify(report.skippedFiles ?? report.skipped, null, 2)
    );
}

function renderSkippedFiles(report) {
    console.log(
        "DEBUG: HTML elements:",
        document.getElementById("skipped-files"),
        document.getElementById("skipped-count")
    );
    const container = document.getElementById("skipped-files");
    const count = document.getElementById("skipped-count");

    if (!container || !count) {
        console.error("Skipped-files HTML elements are missing.");
        return;
    }

    const skipped = Array.isArray(report.skippedFiles)
        ? report.skippedFiles
        : Array.isArray(report.skipped)
            ? report.skipped
            : [];

    count.textContent =
        `${skipped.length} skipped`;

    container.replaceChildren();
    console.log("DEBUG: Container cleared:", container.innerHTML);
    console.log("DEBUG: Skipped array:", skipped);

    if (skipped.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty-state";
        empty.textContent = "No skipped Java files. All files parsed successfully.";
        container.appendChild(empty);
        return;
    }

    skipped.forEach(file => {
        const card = document.createElement("article");
        card.className = "skipped-file";

        const heading = document.createElement("h3");
        const fileName = (file.path || "File path unavailable")
            .split("/")
            .pop();

        heading.textContent = fileName;
        card.appendChild(heading);

        const className = fileName.replace(/\.java$/i, "");

        const classLabel = document.createElement("p");
        classLabel.className = "skipped-class-name";
        classLabel.textContent = `File / primary class: ${className}`;
        card.appendChild(classLabel);

        const location = document.createElement("p");
        const line = Number(file.line) || 0;
        const column = Number(file.column) || 0;

        location.textContent = line > 0
            ? `Line ${line}, Column ${column > 0 ? column : "unavailable"}`
            : "Source location unavailable";

        card.appendChild(location);

        const reason = document.createElement("p");
        reason.textContent = `Reason: ${file.message || "Unknown parse error"}`;
        card.appendChild(reason);

        if (file.sourceLine) {
            const codeBox = document.createElement("div");
            codeBox.className = "skipped-code-box";

            const source = document.createElement("pre");
            source.className = "skipped-source";
            source.textContent = file.sourceLine;
            codeBox.appendChild(source);

            if (column > 0) {
                const caret = document.createElement("pre");
                caret.className = "skipped-caret";
                caret.textContent = " ".repeat(column - 1) + "^^";
                codeBox.appendChild(caret);
            }
            card.appendChild(codeBox);
        }

        container.appendChild(card);
    });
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
    console.log("Selected class:", className);
    console.log("Report keys:", Object.keys(currentReport));
    console.log("Skipped files:", currentReport.skipped);
    console.log("Skipped files alternate:", currentReport.skippedFiles);
    console.log("Rule violations:", currentReport.violations);
    console.log("FULL SKIPPED DATA:", JSON.stringify(currentReport.skipped, null, 2));

    const panel = document.getElementById("panel");
    const scores = currentReport.scores ?? {};
    const scoreInfo = scores[className] ?? {};
    const details = currentReport.details ?? [];
    const violations = currentReport.violations ?? [];
    const skippedFiles = currentReport.skippedFiles ?? currentReport.skipped ?? [];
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

// Find syntax errors belonging to the selected Java file.
    const parseErrors = (currentReport.skipped ?? []).filter(file => {
        const path = String(file.path ?? "");
        const fileName = path.split(/[\\/]/).pop() || "";
        const fileClassName = fileName.replace(/\.java$/i, "");

        return fileClassName === className;
    });

    const violationList = document.getElementById("p-viol");
    violationList.replaceChildren();

// Display normal rule violations.
    for (const violation of classViolations) {
        const li = document.createElement("li");

        const rule = getField(
            violation, "ruleName", "rule_name", "rule", "name"
        );
        const message = getField(violation, "message");

        li.textContent = [rule || "Rule violation", message]
            .filter(Boolean)
            .join(" — ");

        violationList.appendChild(li);
    }

// Display Java syntax errors.
    for (const file of parseErrors) {
        const li = document.createElement("li");

        const line = Number(file.line) || 0;
        const column = Number(file.column) || 0;
        const message = file.message || "Syntax error";

        li.textContent =
            `Java parse error${line ? ` at line ${line}` : ""}` +
            `${column ? `, column ${column}` : ""}: ${message}`;

        violationList.appendChild(li);
    }

// Show the empty message only when neither type exists.
    if (classViolations.length === 0 && parseErrors.length === 0) {
        const li = document.createElement("li");
        li.textContent = "No rule violations or parse errors.";
        violationList.appendChild(li);
    }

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
        .extent([[0, 0], [900, 500]])
        .scaleExtent([0.2, 4])
        .on("zoom", event => {
            world.attr("transform", event.transform);
        });


    svg.call(zoom);


    // Draw the dependency lines.
    const lineGroup = world.append("g");

    let lines = lineGroup.selectAll("line");
    if (links.length > 0) {
        lines = lines
            .data(links)
            .enter()
            .append("line")
            .attr("stroke", d => d.inCycle ? CYCLE_RED : "#94a3b8")
            .attr("stroke-width", d => d.inCycle ? 2.5 : 1.5)
            .attr("marker-end", d => linkMarker(d));
    }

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

       showReport(report);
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

const fileInput = document.getElementById("upload");
const dropZone = document.getElementById("drop-zone");
const uploadStatus = document.getElementById("upload-info");
const selectedProjectName = document.getElementById("selected-project-name");
const uploadButton = document.getElementById("upload-go");

const MAX_FILES = 2000;
const ignoredDirectories = new Set([
    ".git", "target", "build", "out", "node_modules", ".idea"
]);

let selectedUploadFiles = [];
let selectedUploadPaths = [];

function setUploadSelection(files, paths = []) {
    const entries = Array.from(files).map((file, index) => ({
        file,
        path: paths[index] || file.webkitRelativePath || file.name
    }));

    const javaEntries = entries.filter(entry => {
        const parts = entry.path.replace(/\\/g, "/").split("/");

        if (!entry.file.name.toLowerCase().endsWith(".java")) {
            return false;
        }

        return !parts.some(part => ignoredDirectories.has(part));
    });

    const ignoredCount = entries.length - javaEntries.length;

    selectedUploadFiles = javaEntries.map(entry => entry.file);
    selectedUploadPaths = javaEntries.map(entry => entry.path);

    if (javaEntries.length === 0) {
        selectedProjectName.textContent = "No project selected";
        uploadStatus.textContent =
            `No Java files found. ${ignoredCount} other or ignored file(s).`;
        uploadStatus.className = "upload-status";
        uploadButton.disabled = true;
        return;
    }

    if (javaEntries.length > MAX_FILES) {
        selectedProjectName.textContent =
            `${javaEntries.length} Java files selected`;
        uploadStatus.textContent =
            `Too many Java files. Maximum allowed: ${MAX_FILES}.`;
        uploadStatus.className = "upload-status error";
        uploadButton.disabled = true;
        return;
    }

    selectedProjectName.textContent =
        `${javaEntries.length} Java file(s) selected`;

    uploadStatus.textContent =
        `${javaEntries.length} Java file(s) found, ${ignoredCount} other or ignored file(s) ignored.`;

    uploadStatus.className = "upload-status";
    uploadButton.disabled = false;
}

fileInput.addEventListener("change", () => {
    const files = Array.from(fileInput.files);
    const paths = files.map(file => file.webkitRelativePath || file.name);

    setUploadSelection(files, paths);

    // Let the user select the same folder again if needed.
    fileInput.value = "";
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
    const paths = files.map(file => file.webkitRelativePath || file.name);

    setUploadSelection(files, paths);
});

async function testUpload() {
    if (selectedUploadFiles.length === 0) {
        uploadStatus.textContent = "Please select a project folder first.";
        uploadStatus.className = "upload-status error";
        return;
    }

    const formData = new FormData();

    selectedUploadFiles.forEach((file, index) => {
        formData.append("files", file, file.name);
        formData.append("paths", selectedUploadPaths[index]);
    });

    uploadButton.disabled = true;
    uploadButton.textContent = "Analyzing...";
    uploadStatus.textContent = "Uploading and analyzing Java files...";
    uploadStatus.className = "upload-status";

    try {
        const response = await fetch("/api/upload", {
            method: "POST",
            body: formData
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || "Project analysis failed.");
        }

        if (!Array.isArray(data.classes)) {
            throw new Error("The server did not return an analysis report.");
        }

        showReport(data);

        uploadStatus.textContent =
            `Analysis complete: ${data.classes.length} class(es) found.`;
        uploadStatus.className = "upload-status success";

    } catch (error) {
        uploadStatus.textContent = `Analysis failed: ${error.message}`;
        uploadStatus.className = "upload-status error";

    } finally {
        uploadButton.textContent = "Analyze upload";
        uploadButton.disabled = selectedUploadFiles.length === 0
            || selectedUploadFiles.length > MAX_FILES;
    }
}

uploadButton.addEventListener("click", testUpload);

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

// =====================================
// Previous Analyses - CodeAtlas History
// =====================================

const historyList = document.getElementById("history-list");
const historyStatus = document.getElementById("history-status");
const refreshHistoryButton = document.getElementById("refresh-history");
const clearHistoryButton = document.getElementById("clear-history");

clearHistoryButton.addEventListener("click", async () => {
    if (!confirm("Are you sure you want to clear all history?")) return;

    const response = await fetch("/api/analyses", {
        method: "DELETE"
    });

    if (response.ok) {
        await loadAnalysisHistory();
    } else {
        alert("Could not clear history.");
    }
});

async function loadAnalysisHistory() {
    historyStatus.textContent = "Loading saved analyses...";
    historyList.replaceChildren();

    try {
        const response = await fetch("/api/analyses");

        if (!response.ok) {
            throw new Error("Could not load analysis history.");
        }

        const analyses = await response.json();

        if (analyses.length === 0) {
            historyStatus.textContent = "No saved analyses yet.";
            return;
        }

        historyStatus.textContent =
            `${analyses.length} saved analysis record(s)`;

        analyses.forEach(analysis => {
            const card = document.createElement("div");
            card.className = "history-card";

            const title = document.createElement("h3");
            title.textContent = analysis.label;

            const details = document.createElement("p");
            details.textContent =
                `ID: ${analysis.id} | Classes: ${analysis.classCount} | ` +
                `Max risk: ${analysis.maxRisk} | ` +
                `Skipped files: ${analysis.skippedFiles}`;

            const date = document.createElement("p");
            date.textContent = `Saved: ${analysis.createdAt}`;

            const openButton = document.createElement("button");
            openButton.type = "button";
            openButton.textContent = "Open Report";

            openButton.addEventListener("click", async () => {
                openButton.disabled = true;

                try {
                    const reportResponse = await fetch(
                        `/api/analyses/${encodeURIComponent(analysis.id)}`
                    );

                    if (!reportResponse.ok) {
                        throw new Error("Could not open this report.");
                    }

                    const report = await reportResponse.json();

                    showReport(report);

                    document.getElementById("project-analysis-title")
                        .scrollIntoView({ behavior: "smooth" });
                } catch (error) {
                    alert(error.message);
                } finally {
                    openButton.disabled = false;
                }
            });

            card.append(title, details, date, openButton);
            historyList.appendChild(card);
        });

    } catch (error) {
        historyStatus.textContent = error.message;
    }
}

refreshHistoryButton.addEventListener("click", loadAnalysisHistory);

loadAnalysisHistory();
