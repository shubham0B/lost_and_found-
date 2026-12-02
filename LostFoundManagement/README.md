# Campus Lost & Found Management System

A modern, production-grade desktop application for college and university campuses built entirely in **Java Swing** with **MySQL** using the **MVC (Model-View-Controller) + DAO (Data Access Object)** architectural pattern.

---

## 🌟 Key Features

### 👨‍🎓 Student Features
- **Account Registration & Authentication:** Validated signup preventing duplicate emails and student IDs with secure SHA-256 salted password hashing.
- **Interactive Student Dashboard:** Real-time metrics tracking personal lost reports, found reports, active claims, and returned items.
- **Report Lost Possession:** Detailed reporting with category classification, loss location, date, distinguishing features, and photograph upload.
- **Report Found Item:** Community reporting with image upload and safe custody tracking.
- **Campus Directory & Smart Search:** Multi-parameter search by keywords, category, item type (Lost/Found), location, and report date.
- **Automatic Matching Engine:** Rule-based algorithm that automatically cross-references lost and found items using category matching, keyword tokenization, location proximity, and date closeness (no external AI required).
- **Ownership Verification Claims:** Students can submit claims with specific identifying marks (serial numbers, wallpapers, receipts) without leaking sensitive contact information to other students.
- **Claim Status Tracking:** Live tracking of administrative approval, rejection, and review remarks.
- **Profile Management:** Update personal contact details, department, semester, and change password.

### 🛡️ Administrator Features
- **Secure Administrator Access:** Safe initial admin setup dialog prevents public arbitrary admin registration.
- **Administrative Control Center:** Real-time metrics on registered students, lost items, found items, pending reports, active claims, and returned items.
- **Built-in Java 2D Charts:** Native lightweight bar chart component visualizing item status distribution.
- **Report Review & Moderation:** Verify, approve, or reject incoming reports before public directory display.
- **Claim Adjudication via Database Transactions:** Atomically approves a verified claim, rejects competing claims for the same item, updates item status to `CLAIM_PENDING`, and records audit logs.
- **Physical Handover & Return Recording:** Atomic transaction marking items as `RETURNED` upon physical student verification.
- **Student Account Management:** Directory of registered students with department, semester, and contact details.
- **Comprehensive Audit Trail (`item_history`):** Complete chronological history of all status changes, approvals, rejections, and administrative remarks.
- **Data Export:** One-click export of tables, search directories, claims, and student registries to CSV format.

---

## 🏗️ Architecture & Technology Stack

```
LostFoundManagement/
│
├── bin/                          # Compiled bytecode .class files
├── database/
│   └── lost_found_db.sql         # Database schema, foreign keys, indexes, and test data
├── lib/
│   └── mysql-connector-j-8.3.0.jar # MySQL JDBC Type-4 Driver
├── src/
│   ├── main/
│   │   └── Main.java             # System look & feel, DB connectivity check, launcher
│   ├── database/
│   │   └── DBConnection.java     # Singleton JDBC connection manager with transaction support
│   ├── model/
│   │   ├── User.java             # Student & Admin entity
│   │   ├── Item.java             # Lost / Found item entity
│   │   ├── Claim.java            # Ownership claim entity
│   │   └── ItemHistory.java      # Audit trail entity
│   ├── dao/
│   │   ├── UserDAO.java          # PreparedStatements for user operations
│   │   ├── ItemDAO.java          # PreparedStatements for item queries & filters
│   │   ├── ClaimDAO.java         # PreparedStatements & Transactions for claims
│   │   └── HistoryDAO.java       # Audit logging DAO
│   ├── service/
│   │   ├── AuthService.java      # Login, registration, profile & password management
│   │   ├── ItemService.java      # Reporting, image saving, approvals
│   │   └── ClaimService.java     # Claim submission, transactional handovers
│   ├── ui/
│   │   ├── components/
│   │   │   ├── BarChartPanel.java       # Native Java 2D distribution chart
│   │   │   ├── PlaceholderTextField.java # Antialiased text field with placeholder
│   │   │   ├── PlaceholderPasswordField.java # Password field with placeholder
│   │   │   ├── RoundedPanel.java        # Smooth anti-aliased card panel
│   │   │   └── StatCard.java            # Metric counter card with icon & badge
│   │   ├── WelcomeFrame.java            # Landing screen with branding
│   │   ├── LoginFrame.java              # Student & Admin authentication
│   │   ├── RegisterFrame.java           # Student account registration
│   │   ├── StudentDashboard.java        # Modern sidebar workspace for students
│   │   ├── AdminDashboard.java          # Admin analytics and management workspace
│   │   ├── ReportLostFrame.java         # Lost item submission form
│   │   ├── ReportFoundFrame.java        # Found item submission form
│   │   ├── SearchItemFrame.java         # Filterable directory with JTable
│   │   ├── ItemDetailsFrame.java        # Full details, scaled photo & actions
│   │   ├── ClaimFrame.java              # Ownership proof submission dialog
│   │   ├── ManageClaimsFrame.java       # Admin claim review & decision window
│   │   ├── MatchingSuggestionsDialog.java # Rule-based match results popup
│   │   └── AdminSetupDialog.java        # Safe initial admin setup
│   ├── util/
│   │   ├── ExportUtil.java       # Standard CSV export utility
│   │   ├── ImageUtil.java        # Safe upload saving, scaling & placeholders
│   │   ├── MatchEngine.java      # Automatic rule-based matching engine
│   │   ├── PasswordUtil.java     # SHA-256 cryptographic hashing & salting
│   │   ├── SessionManager.java   # Thread-safe in-memory session holder
│   │   ├── UITheme.java          # Design system colors, fonts & table styles
│   │   └── Validation.java       # RegEx input validation
│   └── test/
│       └── SystemTest.java       # Headless automated unit test suite
├── uploads/                      # Safely stored uploaded item photographs
├── database.properties           # Configurable MySQL host, port, credentials
├── compile.bat                   # 1-Click Windows compile script
├── run.bat                       # 1-Click Windows execution script
├── setup_db.bat                  # 1-Click database import script
├── build.ps1                     # PowerShell build automation script
└── README.md                     # Documentation
```

---

## 🎨 Modern UI Design System

- **Palette:**
  - Primary Navy: `#0F172A` & `#1E293B`
  - Accent Blue: `#2563EB` (Hover: `#1D4ED8`)
  - Background Neutral: `#F8FAFC`
  - Cards & Surfaces: `#FFFFFF` with `#E2E8F0` border
  - Success Green: `#10B981` (Background: `#ECFDF5`)
  - Warning Orange: `#F59E0B` (Background: `#FEF3C7`)
  - Danger Red: `#EF4444` (Background: `#FEF2F2`)
  - Resolved Purple: `#7E22CE`
- **Typography:** Anti-aliased `Segoe UI` font hierarchy with crisp text rendering.
- **Responsive Layout:** Engineered with `BorderLayout`, `GridBagLayout`, `GridLayout`, and `CardLayout`.

---

## 🚀 Quick Start Guide

### Prerequisites
1. **Java Development Kit (JDK 17 or higher, tested on JDK 25)**
2. **MySQL Server 8.0 or higher**

---

### Step 1: Database Setup

1. Make sure your local MySQL service is running.
2. Open terminal / command prompt in `LostFoundManagement/` and run:
   ```cmd
   setup_db.bat
   ```
   *Or import manually using MySQL CLI / MySQL Workbench / phpMyAdmin:*
   ```cmd
   mysql -u root -p < database/lost_found_db.sql
   ```

---

### Step 2: Configure Database Credentials

Open `LostFoundManagement/database.properties` and verify your MySQL credentials:
```properties
db.host=localhost
db.port=3306
db.name=lost_found_db
db.user=root
db.password=root
```
*(If your MySQL password is empty or different, simply update the `db.password` value here).*

---

### Step 3: Compile & Run

#### Option A: Using Included Scripts (Fastest)
1. Double-click `compile.bat` (or run in CMD: `compile.bat`)
2. Double-click `run.bat` (or run in CMD: `run.bat`)

#### Option B: Using Command Line Manually
```cmd
cd LostFoundManagement
javac -encoding UTF-8 -cp "lib/*" -d bin src/main/*.java src/database/*.java src/model/*.java src/dao/*.java src/service/*.java src/ui/*.java src/ui/components/*.java src/util/*.java
java -cp "bin;lib/*" main.Main
```

#### Option C: In IntelliJ IDEA
1. Open IntelliJ IDEA → **Open** → Select the `LostFoundManagement` folder.
2. Go to **File** → **Project Structure** → **Libraries** → Click `+` → **Java** → Select `lib/mysql-connector-j-8.3.0.jar`.
3. Set Project SDK to JDK 17+ (or JDK 25).
4. Mark `src` folder as **Sources Root**.
5. Open `src/main/Main.java` and click the green **Run** button.

#### Option D: In Eclipse IDE
1. Open Eclipse → **File** → **New** → **Java Project**.
2. Uncheck "Use default location" and browse to `LostFoundManagement`.
3. Right-click project → **Properties** → **Java Build Path** → **Libraries** tab → **Add JARs...** (or **Add External JARs...**) → Select `lib/mysql-connector-j-8.3.0.jar`.
4. Right-click `Main.java` → **Run As** → **Java Application**.

#### Option E: In Apache NetBeans
1. File → **Open Project** (or New Project from Existing Sources).
2. Right-click **Libraries** node → **Add JAR/Folder** → Add `lib/mysql-connector-j-8.3.0.jar`.
3. Set Main Class to `main.Main` and click **Run**.

---

## 🔑 Pre-Configured Test Accounts

| Role | Name | Email | Password | Student ID | Department |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Administrator** | Campus Administration | `admin@college.edu` | `admin123` | — | Administration |
| **Student** | Rahul Sharma | `rahul.sharma@college.edu` | `student123` | `CS2023001` | Computer Science |
| **Student** | Priya Verma | `priya.verma@college.edu` | `student123` | `EC2023045` | Electronics |
| **Student** | Aman Gupta | `aman.gupta@college.edu` | `student123` | `ME2022089` | Mechanical |
| **Student** | Sneha Patel | `sneha.patel@college.edu` | `student123` | `IT2024012` | Information Tech |

---

## 🧪 Automated System Verification Tests

The application includes an automated headless unit test suite verifying:
- Cryptographic salt generation & SHA-256 hashing.
- Verification against database seed password hashes.
- RegEx input validations (Email, Phone, Student ID, Dates).
- Entity models, role permissions, and claimable statuses.
- Rule-based matching tokenization.

To run the automated test suite:
```cmd
cd LostFoundManagement
powershell -ExecutionPolicy Bypass -Command ".\build.ps1; java -cp 'bin;lib/*' test.SystemTest"
```
**Test Result: 28 / 28 Tests Passed (100% Success).**

---

## 🔒 Security & Best Practices Implemented

1. **Password Security:** Salted SHA-256 cryptographic hashing prevents dictionary and rainbow-table attacks. Passwords are never stored in plain text.
2. **SQL Injection Prevention:** 100% of queries use parameterized `java.sql.PreparedStatement`.
3. **Database Transactions:** Multi-step operations (claim approval, competing claim rejection, item status changes, return handovers) execute with `setAutoCommit(false)`, `commit()`, and `rollback()` on failure.
4. **Role-Based Access Control:** Students cannot access admin dashboards or approve claims; Administrators are authenticated against separate privileges.
5. **Student Privacy Protection:** Contact numbers and private details of reporters are hidden from unauthorized students in the directory.
6. **Safe Image Uploads:** User-uploaded photographs are saved with sanitized UUID-based names in the `uploads/` folder; malicious extensions are restricted.
7. **Thread Safety:** Swing UI updates run on the Event Dispatch Thread (`SwingUtilities.invokeLater`).

---

## 🎓 Academic / Practical Examination Q&A

**Q1: What architectural pattern is implemented?**
> **A:** The system follows the **MVC + DAO** pattern.
> - **Model:** `User`, `Item`, `Claim`, `ItemHistory` hold plain Java data.
> - **DAO:** `UserDAO`, `ItemDAO`, `ClaimDAO`, `HistoryDAO` isolate SQL queries using `PreparedStatement`.
> - **Service:** `AuthService`, `ItemService`, `ClaimService` enforce business rules, transaction boundaries, and validations.
> - **View (UI):** Swing frames and custom panels render the presentation layer.

**Q2: How does the Automatic Matching Engine work without external AI?**
> **A:** `MatchEngine.java` computes a composite match percentage (0–100%) using:
> 1. Category equality (+40%)
> 2. Keyword overlap in item name & description via stop-word tokenization (+35%)
> 3. Campus location similarity (+15%)
> 4. Date proximity (+10%)
> Items scoring 30% or above are suggested as candidate matches.

**Q3: How are ACID transactions guaranteed during claim approval?**
> **A:** In `ClaimDAO.approveClaimWithTransaction()`, `conn.setAutoCommit(false)` starts a transaction. It updates the approved claim, rejects other pending claims for that item, updates the item to `CLAIM_PENDING`, and logs into `item_history`. If any step fails, `conn.rollback()` restores state, preventing data inconsistency.
