Management System (Java Swing + JDBC + MySQL)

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
Prerequisites
Java Development Kit (JDK): JDK 11 or JDK 17+ installed and available on PATH (javac and java).

MySQL Server: MySQL 8.0 running on localhost:3306.

MySQL Connector/J: Included in lib/mysql-connector-j-26.10.0.jar.

Setup and Installation
1. Initialize the Database
Open MySQL Workbench or the MySQL command-line client and run database/schema.sql (and database/seed.sql if using seed statements):

SQL
SOURCE D:/Library_ManagementSystem/database/schema.sql;
USE library_db;
Ensure an admin user exists in users if not already inserted by schema.sql / seed.sql:

SQL
USE library_db;
INSERT IGNORE INTO users (username, password_hash, role)
VALUES ('admin', 'admin123', 'ADMIN');
2. Configure config/db.properties
Update config/db.properties with your local MySQL credentials:

Properties
db.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=YOUR_MYSQL_PASSWORD
3. Compile and Run
Open a terminal in the project root (Library_ManagementSystem) and run:

DOS
dir /s /b src\*.java > sources.txt
javac -d out -cp "lib/*" @sources.txt
del sources.txt
java -cp "out;lib/*" com.library.Main
Usage Guide
Log In: Launch the application and sign in with your seeded credentials (for example, admin / admin123).

Dashboard: Review library summary counters and click Refresh Dashboard after changes.

Books & Members: Use the Books and Members tabs to add, edit, search, or remove records.

Transactions: Go to Transactions, click Borrow Book, enter the numeric Book ID, numeric Member ID, and Loan Days (default 14), and click OK. Select an active transaction and click Return Selected to record a return.

Reports: Open the Reports tab to view library summaries and activity.

Troubleshooting Notes
Windows javac wildcard error: Pass explicit .java file paths or a source file list (@sources.txt generated via dir /s /b src\*.java) rather than */*.java in Windows Command Prompt.

MySQL 8.0 CHECK constraints: database/schema.sql uses table-level CHECK constraints compatible with MySQL 8.0 (such as available <= quantity).

Duplicate admin entry (Error 1062): If admin is already present in users, avoid re-running a plain INSERT for 'admin' or use INSERT IGNORE.


---

### 2. What Has to Be Pushed to GitHub

Push your updated `README.md` (along with the project files already tracked in your repository—`.gitignore`, `database/`, `docs/`, `lib/`, `src/`, and `tests/`) to the `main` branch of `[https://github.com/kanishka3210/library_management_system_java.git](https://github.com/kanishka3210/library_management_system_java.git)`[cite: 3].

---

### 3. Commands & Commit Message to Push to GitHub

Save `README.md` (`Ctrl + S`), then run these commands in `D:\Library_ManagementSystem>`:

```bat
git add README.md
git commit -m "Update README.md with complete documentation"
git push origin main