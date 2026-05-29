# Library Management (Java Swing)

A small **Library Management System** built in Java with a simple **Swing GUI**.

This repo is intentionally kept lightweight (no Maven/Gradle yet). We can modernize the structure later.

## Features

- Admin login + Admin panel
- Add books (prevents duplicate ISBNs)
- Add users (stored as `RegularUser` records)
- Search books (title + author)
- View all books / available books / borrowed books
- Import books from a CSV file (`title,author,isbn`)
- Borrow / Return books
- **Persistence**: data is saved to disk and reloaded on next run

## Requirements

- Java JDK (tested with `javac 20`)
- Works on Windows (PowerShell)

## Run

From the project folder:

```bash
javac *.java
java Main
```

## Admin Login

- Username: `Admin1`
- Password: `admin123`

> Note: This is a demo credential for a student project.

## Import Books File Format

Use a text file with one book per line:

```text
The Hobbit,J.R.R. Tolkien,9780000000001
Clean Code,Robert C. Martin,9780132350884
```

In the GUI:

- Admin Panel → **Add From File** → select the file

## Data Persistence

The app saves data to `library-data.ser` in the project directory.

- This file is ignored by Git (not committed)
- Delete it if you want a fresh library state

## Notes / Next Improvements (later)

- Move sources into a `src/` package structure (no default package)
- Track which user borrowed which book (currently it tracks the borrowed list)
- Add stronger validation and nicer search (partial match)
- Add Maven/Gradle build
