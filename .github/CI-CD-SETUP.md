# GitHub Actions CI/CD Pipeline

This document describes the automated build and deployment pipeline for the Tank Wars project.

## Workflows

### 1. Build and Deploy (`build-deploy.yml`)

**Triggers:** On push and pull requests to `main` and `dev` branches

**Jobs:**

- **build**:
  - Runs on multiple OS platforms: Ubuntu, macOS, Windows
  - Java 17
  - Steps:
    1. Checks out code
    2. Sets up JDK 17
    3. Makes gradlew executable (Unix only)
    4. Runs Spotless format validation (`spotlessCheck`)
    5. Builds the project (`build`)
    6. Builds executable JAR for desktop (`dist`)

- **deploy-artifacts** (runs only on successful build to `main` branch):
  - Builds the executable JAR
  - Creates a GitHub release with version tag
  - Uploads the JAR as a release asset

- **quality-gate**:
  - Final status check ensuring all builds passed

### 2. Code Quality & Tests (`code-quality.yml`)

**Triggers:** On push, pull requests, and daily schedule (2 AM UTC)

**Jobs:**

- **quality-checks**:
  - Checks code formatting with Spotless
  - Applies formatting if needed
  - Compiles Java code
  - Comments on PRs if formatting corrections needed

- **test**:
  - Runs unit tests
  - Uploads test reports and coverage

- **dependency-check**:
  - Checks for available dependency updates

## Configuration Files

### Build Configuration (`build.gradle`)

**Spotless Configuration:**

- Formats Java files with Google Java Format (1.17.0)
- Removes unused imports
- Trims trailing whitespace
- Applied to all subprojects (core & desktop)

## Local Development

Before pushing, run locally:

```bash
# Format code
./gradlew spotlessApply

# Check formatting
./gradlew spotlessCheck

# Build project
./gradlew build

# Build executable JAR
./gradlew :desktop:dist
```

## Artifact Dependencies

The pipeline requires:

- Java 17+
- Gradle wrapper (`gradlew` scripts)

## Release Process

When pushing to `main`:

1. All quality checks must pass (Spotless formatting)
2. Build produces `desktop-1.0.jar`
3. GitHub automatically creates a release with version tag `vN` (where N is the run number)
4. JAR artifact is uploaded to the release as `TankWars-Desktop-N.jar`

## Adjusting Rules

### To modify Spotless behavior:

Edit `build.gradle` in the `spotless` block under `subprojects`

### To exclude files from analysis:

Add exclusion patterns to the `spotless` block in `build.gradle`

## Future Enhancements

PMD and CheckStyle static analysis can be added in the future by configuring additional Gradle plugins or custom tasks.

