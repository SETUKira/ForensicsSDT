# Forensics Scanner

A Kotlin command-line application for creating records of files and searching their extracted text. For each processed file, the application stores the extracted text and file metadata, linked by a shared `id`.

## Features

- Processes `.txt`, `.md`, `.pdf`, and `.docx` files from a selected directory.
- Extracts text from supported files.
- Stores file metadata: name, extension, path, size, and SHA-256 hash.
- Creates a separate scan record directory under `scans/`.
- Searches extracted text for a keyword and displays the matching file metadata.

## Requirements

- JDK 26 (as configured by `jvmToolchain(26)` in Gradle).
- Gradle.

## Run the application

From the project root, run:

```bash
./gradlew run
```

If the project does not include the Gradle wrapper, run `main()` from IntelliJ IDEA or use an installed Gradle distribution:

```bash
gradle run
```

In the application menu:

1. Select `Create Record` and enter the path to the directory containing the files.
2. Select `View Existing`, choose a record, and enter a keyword to search for.
3. Select `Exit` to close the application.

## Output

The application creates a `scans/` directory in the project root. Each scan creates a timestamped subdirectory, for example:

```text
scans/
└── 2026-12-06T12-51-33V0.01alpha/
    ├── body.json
    └── content.json
```

`body.json` contains file metadata. `content.json` contains the extracted text, extraction method, and processing time. Entries in both files are linked by their `id` field.

Example entry in `content.json`:

```json
{
  "id": 4,
  "extractedTxt": "i <3 my gf",
  "extractionMethod": "parsing",
  "processedAt": "2026-12-06, 12-46-51"
}
```

## Gradle dependencies

Add the required libraries to `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.google.code.gson:gson:2.15.0")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.20.1")
    implementation("org.apache.pdfbox:pdfbox:3.0.8")
    implementation("org.apache.poi:poi-ooxml:5.5.1")

    testImplementation(kotlin("test-junit5"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
```

After changing the Gradle file, reload the Gradle project in IntelliJ IDEA.

## Tests

Run the tests with:

```bash
./gradlew test
```

## Note

The `scans/` directory contains generated scan records and is usually excluded from Git using `.gitignore`.
