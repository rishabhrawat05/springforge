<p align="center">
   <img width="1700" height="500" alt="image" src="https://github.com/user-attachments/assets/b250e3f0-45d7-4c04-8380-647c6927ebfe" />

</p>

<h1 align="center">SpringForge</h1>

<p align="center">
  A fast, interactive command-line tool for scaffolding Spring Boot projects without leaving your terminal.
</p>

<p align="center">
  <img src="https://img.shields.io/github/v/release/rishabhrawat05/springforge" alt="Latest release" />
  <img src="https://img.shields.io/github/license/rishabhrawat05/springforge" alt="License" />
  <img src="https://img.shields.io/github/actions/workflow/status/rishabhrawat05/springforge/release.yml" alt="Build status" />
  <img src="https://img.shields.io/badge/Java-21%2B-orange" alt="Java 21+" />
  <img src="https://img.shields.io/github/stars/rishabhrawat05/springforge" alt="Stars" />
</p>

---

## Overview

SpringForge is a terminal-based project generator for Spring Boot applications. It wraps the Spring Initializr API in a guided, keyboard-driven wizard, so you can configure a new project, select dependencies, and download a ready-to-build codebase without opening a browser.

Instead of navigating start.spring.io manually, you run a single command and answer a short series of prompts directly in your terminal.

## Features

- Interactive terminal wizard with arrow-key navigation and live search
- Searchable, multi-select dependency picker covering the full Spring Initializr catalog
- Supports Maven and Gradle, multiple Java versions, and all current Spring Boot releases
- Generates a complete, ready-to-import project by calling the official Spring Initializr service
- Single self-contained CLI binary with no external configuration required
- Cross-platform: Windows, macOS, and Linux

## Installation

### macOS / Linux

```bash
curl -fsSL https://raw.githubusercontent.com/YOUR_USERNAME/springforge/main/install.sh | bash
```

### Windows (PowerShell)

```powershell
irm https://raw.githubusercontent.com/YOUR_USERNAME/springforge/main/install.ps1 | iex
```

Both installers download the latest release, install it to a local directory, and add it to your `PATH` automatically. Restart your terminal afterward to pick up the change.

**Requirements:** Java 21 or later must be installed and available on your `PATH`.

You can verify your Java version with:

```bash
java -version
```

### Manual installation

If you prefer not to run the install script, you can download a release archive directly:

1. Go to the [Releases](https://github.com/rishabhrawat05/springforge/releases) page
2. Download the latest `springforge-<version>.zip`
3. Extract it anywhere on your machine
4. Add the extracted `bin/` folder to your `PATH`
5. Run `springforge` from any terminal

## Usage

Create a new project:

```bash
springforge create my-project
```

You will be guided through a short wizard covering:

- Project name and Group ID
- Build tool (Maven or Gradle)
- Java version
- Spring Boot version
- Dependencies (searchable, multi-select)
- A final confirmation before the project is generated

Once confirmed, SpringForge downloads and extracts your project to the current directory.

### Wizard controls

| Key            | Action                          |
|----------------|----------------------------------|
| Up / Down      | Move between options             |
| Space          | Toggle a dependency selection     |
| Type           | Filter the dependency list        |
| Enter          | Confirm the current step          |
| Esc            | Cancel the wizard                 |

## Example

```bash
$ springforge create inventory
Project Name: inventory
Group ID: org.example
Build Tool: Gradle Project
Java Version: 21
Spring Boot Version: 4.1.0.RELEASE
Dependencies: Spring Web, Spring Data JPA, PostgreSQL Driver, Lombok
Create inventory with these settings? Yes

Project downloaded successfully.
```

## Configuration

SpringForge fetches its list of available Java versions, Spring Boot versions, build tools, and dependencies directly from the Spring Initializr metadata endpoint, so the options presented always reflect what is currently supported upstream.

## Building from source

```bash
git clone https://github.com/YOUR_USERNAME/springforge.git
cd springforge
./gradlew clean installDist
```

The built distribution will be available at `build/install/springforge/bin/`.

## Contributing

Contributions are welcome. Please open an issue to discuss any significant change before submitting a pull request.

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/my-feature`)
3. Commit your changes
4. Push to your fork and open a pull request

## License

This project is licensed under the [MIT License](LICENSE).

## Acknowledgements

- [Spring Initializr](https://start.spring.io) for providing the project generation service this tool builds on
- [Lanterna](https://github.com/mabe02/lanterna) for terminal UI rendering
- [Picocli](https://picocli.info) for command-line argument parsing
