# DOCS/CONTRIBUTING.md

# Contributing to MapMood

We welcome contributions to MapMood!

## Table of Contents

- [Reporting Bugs](#reporting-bugs)
- [Suggesting Enhancements](#suggesting-enhancements)
- [Pull Requests](#pull-requests)
- [Code Style Guidelines](#code-style-guidelines)
- [Commit Message Guidelines](#commit-message-guidelines)
- [Code Review Process](#code-review-process)
- [Development Environment](#development-environment)

## Reporting Bugs

*   If you find a bug, please ensure it hasn't already been reported by searching the project's issue tracker (if applicable).
*   If it's a new bug, open a new issue. Include a clear title, a detailed description of the steps to reproduce the bug, expected behavior, and actual behavior. Include screenshots if helpful.

## Suggesting Enhancements

*   Open an issue to suggest new features or improvements. Provide as much detail as possible about the feature and why it would be beneficial.

## Pull Requests

1.  **Fork** the repository.
2.  Create a new **branch** for your feature or bug fix (`git checkout -b feature/your-feature-name` or `bugfix/issue-number`).
3.  Make your changes. Adhere to the coding style mentioned in the [Code Style Guidelines](#code-style-guidelines).
4.  Ensure any new code is covered by tests if applicable.
5.  Commit your changes with clear, descriptive commit messages. See [Commit Message Guidelines](#commit-message-guidelines).
6.  Push your branch to your fork (`git push origin your-branch-name`).
7.  Open a **Pull Request** against the main repository's `main` (or `develop`) branch.
8.  Clearly describe the changes in your Pull Request. Link to any relevant issues.

## Code Style Guidelines

* Follow standard Java conventions as outlined in the [DEVELOPER_GUIDE.md](DEVELOPER_GUIDE.md).
* Use consistent naming conventions:
  * Classes: PascalCase (e.g., `MoodNote`)
  * Methods/Variables: camelCase (e.g., `getUserLocation()`)
  * Constants: UPPER_SNAKE_CASE (e.g., `MAX_IMAGE_SIZE`)
* Keep methods focused and not exceeding 30-40 lines where possible.
* Use descriptive variable and method names.
* Add JavaDoc comments for all public methods and classes.
* Organize imports and remove unused ones.
* Use Android Material Design guidelines for UI components.

## Commit Message Guidelines

We follow a simplified version of the Conventional Commits format:

* Format: `<type>: <description>`
* Types:
  * `feat`: A new feature
  * `fix`: A bug fix
  * `docs`: Documentation changes
  * `style`: Code style changes (formatting, missing semicolons, etc.)
  * `refactor`: Code changes that neither fix bugs nor add features
  * `test`: Adding or modifying tests
  * `chore`: Changes to build process, auxiliary tools, libraries, etc.

Examples:
* `feat: add mood filtering by date`
* `fix: resolve map marker click not responding`
* `docs: update installation instructions`

## Code Review Process

1. All pull requests require at least one review before merging.
2. Reviewers will check for:
   * Adherence to code style guidelines
   * Proper test coverage
   * No regression issues
   * Documentation updates if needed
3. Address all review comments and request a re-review once changes are made.
4. Once approved, maintainers will merge the PR.

## Development Environment

* Android Studio Arctic Fox (2020.3.1) or newer
* Java 8 or newer
* Android SDK with API level 33 (Android 13) installed
* Google Play Services SDK
* A physical Android device or emulator for testing

Thank you for contributing!