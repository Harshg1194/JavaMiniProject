# Blood Bank Management System

A Java desktop and console application for managing blood donors, blood unit inventory, and patient blood requests backed by a MySQL database via JDBC.

## Features

- **Donor Management (CRUD)**
  - Register new donors (validates age `18–65` and valid blood groups) and optionally add donated units directly to inventory
  - View all registered donors
  - Search donors by **ID**, **Blood Group**, or **Name** (case-insensitive partial match)
  - Update existing donor details
  - Delete donor records (with confirmation)
- **Blood Inventory Management**
  - Tracks available units across all 8 blood groups: `A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`
  - Add stock units to any blood group
- **Blood Requests & Fulfillment**
  - Submit patient blood requests with hospital and contact details
  - Automatically marks requests as `FULFILLED` and deducts stock when sufficient units are available, or saves them as `PENDING` when stock is insufficient
  - Fulfill `PENDING` requests from the GUI once sufficient stock is added
- **Dual User Interfaces**
  - **Desktop GUI (`BloodBankGUI`)**: Java Swing interface built with `CardLayout`, `JTable`, forms, and validation dialogs
  - **Console CLI (`Main`)**: Menu-driven terminal interface using `Scanner`

## Tech Stack

- **Language:** Java (SE / Swing)
- **Database:** MySQL (e.g., via XAMPP on `localhost:3306`)
- **Database Connectivity:** JDBC (`lib/mysql-connector-j-8.0.32.jar`)

## Project Structure

```text
BloodBankManagementSystem/
├── lib/
│   └── mysql-connector-j-8.0.32.jar   # MySQL Type-4 JDBC driver
├── src/
│   ├── Main.java                      # Console menu-driven application
│   ├── BloodBankGUI.java              # Java Swing desktop GUI application
│   ├── BloodBankDB.java               # JDBC connection, schema init, and SQL operations
│   ├── Donor.java                     # Donor POJO model
│   └── BloodRequest.java              # Blood request POJO model
├── .vscode/settings.json              # VS Code Java source/lib configuration
└── BloodBankManagementSystem.iml      # IntelliJ IDEA module configuration
```

## Database Schema

The database (`blood_bank`) and tables are created automatically on startup by `BloodBankDB.initDatabase()` (via `createDatabaseIfNotExist=true` in the JDBC URL):

1. **`donors`**
   - `id` (`INT AUTO_INCREMENT PRIMARY KEY`)
   - `name` (`VARCHAR(100) NOT NULL`)
   - `age` (`INT NOT NULL`)
   - `gender` (`VARCHAR(20) NOT NULL`)
   - `blood_group` (`VARCHAR(5) NOT NULL`)
   - `phone` (`VARCHAR(20) NOT NULL`)
   - `city` (`VARCHAR(80) NOT NULL`)
2. **`blood_inventory`**
   - `blood_group` (`VARCHAR(5) PRIMARY KEY`)
   - `units` (`INT NOT NULL DEFAULT 0`) — pre-seeded with all 8 blood groups (`A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`) using `INSERT IGNORE`
3. **`blood_requests`**
   - `id` (`INT AUTO_INCREMENT PRIMARY KEY`)
   - `patient_name` (`VARCHAR(100) NOT NULL`)
   - `blood_group` (`VARCHAR(5) NOT NULL`)
   - `units` (`INT NOT NULL`)
   - `hospital` (`VARCHAR(100) NOT NULL`)
   - `phone` (`VARCHAR(20) NOT NULL`)
   - `status` (`VARCHAR(20) NOT NULL` — `FULFILLED` or `PENDING`)

## Setup & Running

### 1. Start MySQL
- Start **MySQL** (for example, in **XAMPP Control Panel**) on `localhost:3306`.
- Default credentials in `src/BloodBankDB.java`:
  - **User:** `root`
  - **Password:** `""` (empty)
  - Update `URL`, `USER`, or `PASSWORD` in `src/BloodBankDB.java` if your local MySQL setup differs.

### 2. Run from IDE (IntelliJ IDEA / VS Code)
Both `BloodBankManagementSystem.iml` and `.vscode/settings.json` are pre-configured with `lib/mysql-connector-j-8.0.32.jar`:
- Run **`BloodBankGUI`** for the Swing desktop UI.
- Run **`Main`** for the console UI.

### 3. Run from Command Line (Windows)
```powershell
javac -cp "lib/mysql-connector-j-8.0.32.jar" -d "out/production/BloodBankManagementSystem" src/*.java

# Launch Desktop GUI
java -cp "out/production/BloodBankManagementSystem;lib/mysql-connector-j-8.0.32.jar" BloodBankGUI

# Or launch Console CLI
java -cp "out/production/BloodBankManagementSystem;lib/mysql-connector-j-8.0.32.jar" Main
```

## Sample SQL (Insert 5 Donors)

```sql
USE blood_bank;

INSERT INTO donors (name, age, gender, blood_group, phone, city) VALUES
('Aarav Sharma', 25, 'M', 'O+', '9876543210', 'Mumbai'),
('Priya Patel', 29, 'F', 'A+', '9876543211', 'Ahmedabad'),
('Rohan Verma', 32, 'M', 'B+', '9876543212', 'Delhi'),
('Sneha Nair', 24, 'F', 'AB+', '9876543213', 'Kochi'),
('Vikram Singh', 36, 'M', 'O-', '9876543214', 'Jaipur');
```
