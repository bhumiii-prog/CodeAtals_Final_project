# CodeAtlas — Code Intelligence

CodeAtlas is a Java code analysis and visualization tool designed to help developers understand code structure, dependencies, complexity, and potential risks.

## Features

- **Dependency Graph:** Visualizes relationships between Java classes.
- **Code Metrics:** Displays metrics such as Weighted Methods per Class (WMC), Coupling Between Objects (CBO), fan-in, and fan-out.
- **Risk Analysis:** Highlights potential risks using complexity, coupling, code smells, bug patterns, and dependency cycles.
- **Bug Pattern Detection:** Checks for selected patterns such as empty catch blocks, unclosed resources, and unsafe string comparisons.
- **Cycle Detection:** Identifies dependency cycles and package-level dependency issues.
- **Dependency Impact:** Highlights classes that may be affected when a selected class changes.
- **Source Analysis:** Reports Java files that could not be parsed, including available error locations and source lines.
- **Interactive Web Interface:** Displays analysis results and a dependency graph in the browser.

## Technology Stack

- **Language:** Java
- **Build Tool:** Apache Maven
- **Java Parsing:** JavaParser
- **Web Framework:** Javalin
- **Frontend:** HTML, CSS, JavaScript
- **Graph Visualization:** D3.js
- **Data Storage:** SQLite

## Prerequisites

- A Java Development Kit compatible with the Java release configured in `pom.xml`.
- Apache Maven.
- A modern web browser.

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/bhumiii-prog/CodeAtals_Final_project.git
cd CodeAtals_Final_project
```

### 2. Build the project

```bash
mvn clean package
```

### 3. Run the application

From the project root, run:

```bash
mvn exec:java -Dexec.mainClass=ApiServer
```

Wait for the server to start. Then open:

http://localhost:7071

## Using CodeAtlas

1. Open the CodeAtlas web interface.
2. Select a Java project using the project-selection interface.
3. Run the analysis.
4. Review the class metrics, risk indicators, and dependency graph.
5. Select a class to inspect its details and dependency impact.
6. Review any reported findings and skipped Java files.

## Running SelfCheck

Run the project's self-check program with:

```bash
mvn exec:java -Dexec.mainClass=SelfCheck
```

The self-check exercises dependency graph behavior, cycle detection, metrics, skipped-file reporting, ranking, and additional bug-pattern checks.

## Project Structure

```text
CodeAtlas_Final_Project/
├── src/
│   └── main/
│       ├── java/          # Java backend and analysis logic
│       └── resources/
│           └── static/    # HTML, CSS, and JavaScript frontend
├── samples/               # Sample Java projects and test cases
├── pom.xml                # Maven configuration
├── .gitignore
└── README.md
```

## Limitations

- Analysis results depend on the implemented static-analysis rules and heuristics.
- Parse errors can prevent individual Java files from being analyzed.
- Risk scores are indicators for investigation, not guarantees that a defect exists.

## License

No license has been specified for this project yet.
