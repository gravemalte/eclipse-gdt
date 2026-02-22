# Eclipse Go Development Tools (GDT)

> Go language support for Eclipse, powered by [gopls](https://pkg.go.dev/golang.org/x/tools/gopls).

![Eclipse](https://img.shields.io/badge/Eclipse-2025__12+-blue?logo=eclipseide)
![Go](https://img.shields.io/badge/Go-1.21+-00ACD7?logo=go)
![License](https://img.shields.io/badge/License-EPL--2.0-orange)

---

## Features

- **Syntax highlighting** via TextMate grammar
- **Code completion** powered by gopls
- **Diagnostics** — errors and warnings inline as you type
- **Hover documentation** — doc comments on hover
- **Go to definition** — navigate to any symbol
- **Format on save** — automatic `gofmt`-compatible formatting via gopls
- **Go project nature** — Eclipse project integration with Go nature and builder
- **Project Explorer icon** — `.go` files show the Go file icon

---

## Requirements

| Requirement | Version |
|---|---|
| Eclipse | 2025-12 or later |
| Java | 21 or later |
| Go toolchain | 1.21 or later |
| gopls | latest (`go install golang.org/x/tools/gopls@latest`) |

---

## Installation

### From Update Site

1. Open **Help → Install New Software...**
2. Click **Add...** and enter the update site URL
3. Select **Eclipse GDT** and click **Next**
4. Accept the license and click **Finish**
5. Restart Eclipse when prompted

### From Source

```bash
git clone https://github.com/gravemalte/eclipse-gdt.git
cd eclipse-gdt
mvn clean verify
```

The built update site will be at `relang/target/repository/`.

---

## Configuration

### gopls Path

Eclipse GDT needs to know where your `gopls` binary is located.

1. Open **Window → Preferences → Go**
2. Set the path to your `gopls` binary

**Finding your gopls path:**
```bash
# macOS / Linux
which gopls          # e.g. /home/user/go/bin/gopls

# Windows
where gopls
```

> **Tip:** If you installed Go via the official installer, gopls is typically at  
> `~/go/bin/gopls` on Linux/macOS or `%USERPROFILE%\go\bin\gopls.exe` on Windows.

---

## Getting Started

1. Install Eclipse GDT from the update site
2. Configure the gopls path in **Window → Preferences → Go**
3. Create a new Eclipse project and add a `go.mod` file:
   ```bash
   go mod init myproject
   ```
4. Create a `.go` file — gopls will activate automatically
5. Start coding with full IDE support

---

## Project Structure

```
eclipse-gdt/
├── bundles/
│   ├── org.eclipse.gdt.core/        # Project nature, builder, markers
│   ├── org.eclipse.gdt.lsp/         # gopls integration via LSP4E
│   ├── org.eclipse.gdt.ui/          # Editor, icons, preference page
│   └── org.eclipse.gdt.debug/       # Debug support (in progress)
├── feature/
│   └── org.eclipse.gdt.feature/     # Eclipse feature definition
└── relang/
    ├── gdt.target                  # Target platform definition
    └── site.xml                    # Update site category definition
```

---

## Development

### Prerequisites

- Eclipse for RCP and RAP Developers (2025-12+)
- Java 21+
- Maven 3.9+

### Building

```bash
mvn clean verify
```

### Running in Eclipse

1. Import all projects into your Eclipse workspace
2. Open the **Run Configurations** dialog
3. Create a new **Eclipse Application** configuration
4. Click **Run**

### Target Platform

The target platform is defined in `relang/gdt.target`. Open it in Eclipse and click **Set as Active Target Platform** before developing.

---

## Known Limitations
- **Debug support** is not yet implemented (`org.eclipse.gdt.debug` is a placeholder).
- **Go modules with multiple workspaces** (`go.work`) are supported by gopls but not yet explicitly configured in Eclipse GDT.

---

## Contributing

Contributions are welcome! Please open an issue before submitting a pull request for larger changes.

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/my-feature`)
3. Commit your changes
4. Open a pull request

---

## License

This project is licensed under the [Eclipse Public License 2.0](LICENSE).

---

## Acknowledgements

- [gopls](https://github.com/golang/tools/tree/master/gopls) — the official Go language server by the Go team
- [LSP4E](https://github.com/eclipse-lsp4e/lsp4e) — Eclipse LSP client framework
- [tm4e](https://github.com/eclipse/tm4e) — TextMate grammar support for Eclipse
