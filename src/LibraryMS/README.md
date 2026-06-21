# 📚 Library Management System
### Java Swing GUI + MySQL | Eclipse Project

---

## Project Structure

```
LibraryMS/
├── database_setup.sql          ← Run this in MySQL FIRST
├── db_config.properties        ← Auto-created on first run (host/port/dbname/user)
├── README.md
└── src/
    └── library/
        ├── Main.java            ← Entry point — Run this
        ├── db/
        │   ├── DatabaseConnection.java
        │   ├── BookDAO.java
        │   ├── BorrowDAO.java
        │   └── UserDAO.java
        ├── model/
        │   ├── Book.java
        │   ├── BorrowRecord.java
        │   └── User.java
        ├── ui/
        │   ├── Theme.java
        │   ├── UIFactory.java
        │   ├── DBConfigDialog.java   ← DB credentials dialog (shown at startup)
        │   ├── LoginFrame.java
        │   ├── MainFrame.java
        │   ├── ViewBooksPanel.java
        │   ├── AddBookPanel.java
        │   ├── SearchPanel.java
        │   ├── UpdateBookPanel.java
        │   ├── DeleteBookPanel.java
        │   ├── BorrowPanel.java
        │   └── ReportsPanel.java
        └── util/
            ├── PasswordUtil.java
            └── Validator.java
```

---

## Step 1 — Prerequisites

| Requirement | Version |
|---|---|
| Java JDK | 8 or later |
| Eclipse IDE | Any recent version |
| MySQL Server | 5.7 or 8.x |
| MySQL Connector/J | 8.x (JDBC driver JAR) |

---

## Step 2 — Set Up the Database

1. Open **MySQL Workbench** (or MySQL CLI).
2. Run the file `database_setup.sql` — it will:
   - Create the `library_ms` database
   - Create the `users`, `books`, and `borrow_records` tables
   - Insert the default **admin** account
   - Insert 5 sample books

```sql
-- In MySQL Workbench:
File → Open SQL Script → database_setup.sql → ▶ Run
```

---

## Step 3 — Import into Eclipse

1. Open Eclipse → **File → New → Java Project**
2. Name it `LibraryMS` → click **Finish**
3. In the **Package Explorer**, expand `LibraryMS`
4. Copy the **entire `src/library/` folder** into Eclipse's `src/` folder
   - You can drag-and-drop or use File Explorer / Finder
5. Eclipse will auto-detect the packages

---

## Step 4 — Add the MySQL JDBC Driver

1. Download `mysql-connector-j-8.x.x.jar` from:
   👉 https://dev.mysql.com/downloads/connector/j/
   (Choose **Platform Independent**, then download the `.zip`, extract the `.jar`)

2. In Eclipse, **right-click** the project → **Build Path → Configure Build Path**

3. Click the **Libraries** tab → **Add External JARs**

4. Browse to and select `mysql-connector-j-8.x.x.jar` → **Open → Apply and Close**

---

## Step 5 — Run the Application

1. In Eclipse, open `src/library/Main.java`
2. Right-click → **Run As → Java Application**
3. The **Database Connection Setup** dialog will appear:

```
┌─────────────────────────────────────┐
│   🗄️  MySQL Connection Setup         │
│                                     │
│  Host:     localhost   Port: 3306   │
│  Database: library_ms               │
│  Username: root                     │
│  Password: ••••••••                 │
│                                     │
│  [✓] Save credentials               │
│  [ 🔌  Connect to Database ]        │
└─────────────────────────────────────┘
```

4. Fill in your MySQL credentials → Click **Connect**
5. On success, the **Login screen** opens

---

## Step 6 — Log In

| Account | Username | Password | Role |
|---|---|---|---|
| Default Admin | `admin` | `Admin@123` | Full access |
| New User | (register) | (you choose) | Member access |

- **Register** tab: create a personal account
- **Login** tab: sign in with username + password

---

## Features by Role

| Feature | Admin | Member |
|---|---|---|
| View all books | ✅ | ✅ |
| Search books | ✅ | ✅ |
| Borrow / Return books | ✅ | ✅ (own records) |
| Add book | ✅ | ❌ |
| Update book | ✅ | ❌ |
| Delete book | ✅ | ❌ |
| Reports & CSV export | ✅ | ✅ |

---

## Application Screens

### 🔌 DB Config Dialog
- Shown on every launch if no saved config / password mismatch
- Host, port, database name, username, password fields
- Saves host/port/dbname/user to `db_config.properties` (password NOT saved for security)

### 🔐 Login / Register
- SHA-256 hashed passwords (never stored as plain text)
- Username validation: 3–50 chars, alphanumeric + underscore
- Password validation: minimum 6 characters

### 📖 View Books
- Full table of all books with all fields
- Refresh button

### ➕ Add Book
- All fields with real-time validation
- Duplicate ISBN detection

### 🔍 Search
- Searches title, author, ISBN, and genre simultaneously

### ✏️ Update Book
- Find book via search → load into editor → save changes
- Validates that available copies ≤ total copies

### 🗑️ Delete Book
- Search to locate book
- Double confirmation: dialog + must type the book title exactly

### 🔖 Borrow / Return
- Search available books → set loan period (1–90 days) → borrow
- Borrow records table with status colour-coding:
  - 🔵 Borrowed  🟢 Returned  🔴 Overdue
- Admin sees all records; members see only their own

### 📊 Reports
- Summary cards: Titles, Total Copies, Available, Borrowed, Overdue
- Genre breakdown table
- Top 10 most-borrowed books table
- CSV export for both tables

---

## Troubleshooting

| Problem | Solution |
|---|---|
| `mysql-connector` class not found | Add the JAR to Build Path (Step 4) |
| `Access denied for user 'root'` | Check MySQL password in DB Config Dialog |
| `Unknown database 'library_ms'` | Run `database_setup.sql` first |
| Tables don't exist | Re-run `database_setup.sql` |
| Blank screen after login | Check MySQL is running (`services.msc` on Windows) |
| `db_config.properties` not found | Normal on first run — the dialog will create it |

---

## Security Notes

- Passwords are stored as **SHA-256 hashes** — never plain text
- The DB Config dialog does **not save your MySQL password** to disk
- The `db_config.properties` file stores only host, port, db name, and username

---

## Default Admin Credentials

```
Username : admin
Password : Admin@123
```

Change the password by updating the `users` table:
```sql
UPDATE users SET password = SHA2('YourNewPassword', 256) WHERE username = 'admin';
```
