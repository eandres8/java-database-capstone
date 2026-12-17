# Simple CI: Example

## Learning objectives

At the end of this reading, you will be able to:

* Explain CI and how to implement it using GitHub Actions

## Introduction
Continuous Integration (CI) is a software development practice where developers frequently merge their code changes into a shared repository. Each merge triggers automated processes such as builds and tests to ensure the new code doesn't break the existing functionality.

The key goal of CI is to detect issues early, making it easier and faster to deliver quality software.

CI is powerful when used in agile development, where software is developed incrementally and iteratively.
In Agile, short development cycles (sprints) and rapid feedback loops make CI a natural fit. Every time new code is added, CI validates that the overall system still works, supporting Agile's focus on frequently delivering working software.

## CI tools: GitHub Actions
One of the most popular tools for implementing CI is GitHub Actions. It's built directly into GitHub, making it easy to set up, run, and manage workflows that respond to GitHub events like `push`, `pull_request`, or `issue`.

GitHub Actions allows you to define custom CI workflows using a configuration file written in YAML.

## What is a workflow?
In GitHub Actions, a workflow is a set of rules and instructions that describe the CI process. It is stored in your GitHub repository under:

```
.github/workflows/
```

Each workflow is triggered by an event, for example, when someone pushes code to the main branch and defines jobs consisting of steps. Each step performs a task (checking out code, installing dependencies, running tests, and others).

## Structure of a YAML file
The configuration file for a CI workflow is written in YAML (Yet Another Markup Language). YAML is a human-readable language often used for configuration because of its simplicity and clear structure.

A typical YAML file contains:

* `name`: Optional name of the workflow
* `on`: Defines what event triggers the workflow (e.g., push, pull_request)
* `jobs`: The tasks to run, structured in steps

## Structure breakdown
```yml
name: Java Linting Workflow
on: [push]
jobs:
  lint:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout Code
        uses: actions/checkout@v3
      - name: Set up JDK
        uses: actions/setup-java@v4
        with:
          java-version: '17'
      - name: Run Checkstyle
        run: |
          mkdir checkstyle
          curl -L -o checkstyle/checkstyle.jar https://github.com/checkstyle/checkstyle/releases/download/checkstyle-10.12.1/checkstyle-10.12.1-all.jar
          java -jar checkstyle/checkstyle.jar -c /google_checks.xml src/
```

## Java linting example

Let's break down the above CI workflow that performs Java linting using Checkstyle, a popular code quality tool.

### 1. Workflow trigger
```
on: [push]
```

This tells GitHub to run this workflow whenever someone pushes code to the repository.

### 2. Job definition
```
jobs:
  lint:
    runs-on: ubuntu-latest
```

Defines a job named `lint` that runs on an Ubuntu virtual machine provided by GitHub.

### 3. Steps
Each job contains multiple steps. These run sequentially.

**a. Checkout code**
```
- name: Checkout Code
  uses: actions/checkout@v3
```

This step checks out the repository's code so the next steps can work with it.

**b. Set up Java environment**
```
- name: Set up JDK
  uses: actions/setup-java@v4
  with:
    java-version: '17'
```

Configures the virtual environment with Java 17, so that tools like Checkstyle can run.

**c. Run checkstyle**
```
- name: Run Checkstyle
  run: |
    mkdir checkstyle
    curl -L -o checkstyle/checkstyle.jar https://github.com/checkstyle/checkstyle/releases/download/checkstyle-10.12.1/checkstyle-10.12.1-all.jar
    java -jar checkstyle/checkstyle.jar -c /google_checks.xml src/
```

* Downloads Checkstyle.
* Runs it using the Google Java Style Guide (`google_checks.xml`).
* Scans the `src/` directory for linting errors.

This workflow automates Java linting every time code is pushed, helping developers identify and fix formatting or style issues early in the development process.

## Benefits of using GitHub Actions for CI

* Fully integrated: No need for external CI servers
* Free for open-source: GitHub offers generous free minutes
* Customizable: Runs tests, linters, builds, and deploys
* Community-driven: Thousands of prebuilt actions available

## Summary

In this reading, you learned that:

* Using GitHub Actions provides a foundational DevOps skill that applies across many programming languages and project types.