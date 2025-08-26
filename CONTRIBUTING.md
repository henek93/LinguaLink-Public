# Contributing to LinguaLink

Thank you for your interest in contributing to LinguaLink! We welcome contributions from everyone.

## How to Contribute

### Reporting Bugs

Before creating bug reports, please check the existing issues. When you create a bug report, please include as many details as possible:

- **Use a clear and descriptive title**
- **Describe the exact steps to reproduce the problem**
- **Provide specific examples to demonstrate the steps**
- **Describe what you expected to happen**
- **Include screenshots or error messages if applicable**
- **Specify your Android version and device information**

### Suggesting Features

Feature suggestions are welcome! Please:

- **Use a clear and descriptive title**
- **Provide a detailed description of the suggested feature**
- **Explain why this feature would be useful**
- **Include mockups or examples if applicable**

### Pull Requests

1. **Fork the repository**
2. **Create a feature branch** (`git checkout -b feature/amazing-feature`)
3. **Follow the coding standards** (see below)
4. **Write or update tests** as needed
5. **Update documentation** if necessary
6. **Commit your changes** (`git commit -m 'Add amazing feature'`)
7. **Push to the branch** (`git push origin feature/amazing-feature`)
8. **Open a Pull Request**

## Development Setup

1. Follow the setup instructions in [README.md](README.md)
2. Create your own `gradle.properties` from `gradle.properties.template`
3. Set up your own Firebase project and API keys
4. Run the app to ensure everything works

## Coding Standards

### Kotlin Style

- Follow [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Add KDoc comments for public functions and classes
- Maximum line length: 120 characters

### Architecture

- Follow Clean Architecture principles
- Use MVVM pattern for presentation layer
- Implement proper separation of concerns
- Use dependency injection with Hilt

### Compose Guidelines

- Use `@Composable` functions for UI components
- Follow Compose best practices
- Use `@Preview` for component previews
- Implement proper state management

### Testing

- Write unit tests for business logic
- Write UI tests for critical user flows
- Aim for reasonable test coverage
- Use descriptive test names

## Code Review Process

All submissions require review. We use GitHub pull requests for this purpose:

1. **Automated checks** must pass (build, tests, linting)
2. **Code review** by maintainers
3. **Address feedback** if any
4. **Merge** after approval

## Security

- **Never commit API keys or sensitive data**
- **Use proper error handling**
- **Follow Android security best practices**
- **Report security vulnerabilities privately**

## Documentation

- Update README.md if needed
- Add inline code documentation
- Update API documentation
- Include screenshots for UI changes

## Questions?

Feel free to open an issue for questions or join our discussions.

Thank you for contributing! 🎉