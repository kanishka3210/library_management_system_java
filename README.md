# Library Management System (Java Swing + JDBC + MySQL)

A desktop Library Management System built with **Java SE (Swing)**, **JDBC**, and **MySQL 8.0** using a layered GUI–Service–DAO architecture under `com.library.*`. It supports role-based login (`ADMIN` / `LIBRARIAN`), full book and member management, book borrow/return transactions with automatic availability updates, live dashboard metrics, and reporting.

## Features

- **Role-Based Authentication:** Login screen (`LoginDialog` + `AuthService`) authenticating against the `users` table (`ADMIN` and `LIBRARIAN` roles).
- **Dashboard Overview:** Displays live counts for Total Books, Available Books, Total Members, Active Borrowings, Overdue Books, and Today's Returns with a refresh action.
- **Book Management:** Add, update, search, delete, and track copy quantities and availability (`BookPanel`, `BookService` / `LibraryService`, `BookDAO`, `Book`).
- **Member Management:** Add, update, search, delete, and track member details and status (`MemberPanel`, `LibraryService`, `MemberDAO`, `Member`).
- **Borrow & Return Transactions:** Issue books with loan days/due dates and process returns (`TransactionPanel`, `TransactionDAO`, `Transaction`), automatically updating available book counts.
- **Reports:** View and generate library reports (`ReportPanel`, `ReportService`).

## Project Structure

```text
Library_ManagementSystem/
├── config/
│   └── db.properties                  # JDBC connection settings (URL, user, password)
├── database/
│   ├── schema.sql                     # Database and table definitions (with MySQL 8.0 CHECK constraints)
│   └── seed.sql                       # Seed script for initial data
├── docs/
│   └── USER_MANUAL.md                 # End-user guide
├── lib/
│   └── mysql-connector-j-26.10.0.jar  # MySQL JDBC driver
├── src/
│   └── com/
│       └── library/
│           ├── Main.java              # Application entry point
│           ├── dao/                 # BookDAO, MemberDAO, TransactionDAO
│           ├── gui/                 # LoginDialog, MainFrame, BookPanel, MemberPanel, TransactionPanel, ReportPanel
│           ├── model/               # Book, Member, Transaction
│           ├── service/             # AuthService, LibraryService, ReportService
│           └── util/                # DatabaseConnection, ValidationUtils
├── tests/
│   └── LibraryServiceTest.java      # Service test class
├── .gitignore
└── README.md