# Calculator

A keyboard-driven desktop calculator built with Processing. Its interface follows the supplied Adobe XD mockup, including the bundled Open Sans fonts, color palette, and sign icons.

![Calculator interface design reference](images/calculator-mockup.png)

## Features

- Addition, subtraction, multiplication, and division, including chained expressions evaluated with standard operator precedence.
- Decimal input, sign toggle, grouped thousands, repeated equals, and separate current-entry and full-expression clearing.
- Division-by-zero handling and display fitting for long expressions and large or small results.
- Mouse controls for the operations shown in the mockup, with digits entered from the keyboard.
- A custom calculator icon for the application window.

## Run

1. Install Processing 4.5.8 (Java mode).
2. Clone this repository into a folder named `Calculator` and open `Calculator.pde` in Processing.
3. Keep the `fonts`, `images`, and `symbols` folders beside `Calculator.pde`, then click Run.
## Releases

Standalone builds for Windows 64-bit, Intel macOS, and Linux 64-bit are available on the [GitHub Releases](https://github.com/theanasuddin/Calculator/releases/latest) page. Apple Silicon Macs can run the Intel build with Rosetta. Each release includes SHA-256 checksums.

## Releases

The [GitHub Releases](https://github.com/theanasuddin/Calculator/releases/latest) page has the published Windows x64, Intel macOS, and Linux x64 v1.0.0 packages. The release workflow now targets Windows x64, Intel and Apple Silicon macOS, and x64 and ARM64 Linux for upcoming releases. Each release includes SHA-256 checksums.

Tagged releases require signing credentials in repository Actions secrets: `WINDOWS_SIGNING_PFX_BASE64` and `WINDOWS_SIGNING_PFX_PASSWORD` for Windows, plus `APPLE_CERTIFICATE_P12_BASE64`, `APPLE_CERTIFICATE_PASSWORD`, `APPLE_SIGNING_IDENTITY`, `APPLE_ID`, `APPLE_APP_SPECIFIC_PASSWORD`, and `APPLE_TEAM_ID` for macOS signing and notarization. Never commit signing certificates or passwords.

## Controls

| Action | Mouse | Keyboard |
|---|---|---|
| Enter digits | — | `0`–`9` |
| Decimal point | `.` button | `.` or `,` |
| Add, subtract, multiply, divide | Operator ring | `+`, `-`, `*`/`x`, `/` |
| Change sign | `+/−` button | `N` |
| Calculate | `=` button | `Enter` or `=` |
| Clear current entry | `Clear` | `Backspace` or `C` |
| Clear everything | `Clear All` | `Esc` or `A` |

Multiplication and division take precedence over addition and subtraction; operators at the same precedence are evaluated left to right. Pressing equals again repeats the last operation. Division by zero displays an error; entering a digit starts a new calculation. An entry accepts up to 16 digits, and a calculation can contain up to 64 operands.

## Test

The calculator model has no Processing dependency and can be tested with a JDK:

```sh
mkdir -p build/tests
javac -Xlint:all -Werror -d build/tests CalculatorModel.java tests/CalculatorModelTest.java
java -cp build/tests CalculatorModelTest
```

The same model tests run automatically on pushes and pull requests through GitHub Actions. To verify the sketch itself, open it in Processing 4.5.8 and run it.
