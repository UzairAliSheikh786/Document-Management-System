# Document Management System (Java)

A local desktop-assisted document management application built with Java 17. This project is part of my Software Engineering learning journey and demonstrates object-oriented design, file handling, local persistence, authentication fundamentals, and automated checks.

## Features

- Account registration and login.
- Password hashing with PBKDF2-HMAC-SHA256 (600,000 iterations) and a unique random salt per account.
- Upload, list, download, and delete documents.
- Per-account document ownership checks.
- Persistent account hashes and document metadata.
- File-size validation (maximum 25 MB).
- Protection against accidental overwrite during download.
- Dependency-free automated checks for username validation and password hashing.

## Requirements

- Java Development Kit (JDK) 17 or later.
- A desktop environment for file selection dialogs.

## Run

Clone the repository and open a terminal in the project folder:

```bash
javac DMSMain.java DMSMainTest.java
java DMSMainTest
java DMSMain
```

On first launch, register an account, then log in. Use the menu to manage documents.

## Storage

The application creates this local data directory at runtime:

```text
DMS_Data/
├── users.properties
├── documents.properties
└── documents/
    ├── 1.blob
    └── ...
```

The original document names and metadata are stored separately from document contents. Passwords are not stored in plaintext; PBKDF2 hashes and salts are stored locally.

## Security and limitations

This is an educational, single-machine application—not a production document-management service.

- It does not provide network access, multi-device synchronization, administrator roles, account recovery, or centralized identity management.
- The local data directory is protected only by the operating system account and filesystem permissions. Do not share it with untrusted users.
- Password hashing does not encrypt stored documents. Use full-disk encryption and trusted backups where appropriate.
- File type validation, malware scanning, audit logging, rate limiting, and formal security review are not implemented.
- The application relies on a graphical file chooser for upload and download.
- Keep the `DMS_Data/` folder private. Never commit real documents or account data.

## Project structure

```text
Document-Management-System/
├── .github/workflows/java-ci.yml
├── .gitignore
├── DMSMain.java
├── DMSMainTest.java
└── README.md
```

## CI

GitHub Actions compiles the application and runs the lightweight test class using Java 17 on pushes and pull requests to `main`, and can also be started manually.

## Learning outcomes

- Java classes, methods, collections, and exception handling.
- Local file operations and persistent metadata.
- Password hashing and basic authentication concepts.
- Input validation and per-user access checks.
- Automated compilation and regression checks.

## Search Keywords

java, document-management-system, document-management, file-management, file-storage, file-upload, file-download, file-deletion, java-swing, desktop-application, java-17, object-oriented-programming, oop, encapsulation, abstraction, authentication, user-registration, user-login, password-hashing, pbkdf2-hmac-sha256, secure-password-storage, salt-generation, access-control, document-ownership, metadata-management, local-persistence, properties-file, input-validation, file-size-validation, exception-handling, java-io, java-nio, automated-testing, dependency-free-tests, github-actions, continuous-integration
