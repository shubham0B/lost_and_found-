-- ==========================================================
-- Lost & Found Management System - Fresh Schema & Seed Data
-- Database: lost_found_db
-- ==========================================================

DROP DATABASE IF EXISTS lost_found_db;
CREATE DATABASE lost_found_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lost_found_db;

-- ----------------------------------------------------------
-- Table: users
-- Stores Student and Administrator accounts
-- ----------------------------------------------------------
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    student_id VARCHAR(50) NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    department VARCHAR(100) NOT NULL,
    semester VARCHAR(20) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_email (email),
    INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------
-- Table: items
-- Stores Lost and Found item reports
-- ----------------------------------------------------------
CREATE TABLE items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_name VARCHAR(150) NOT NULL,
    category VARCHAR(50) NOT NULL,
    item_type ENUM('LOST', 'FOUND') NOT NULL,
    location VARCHAR(150) NOT NULL,
    item_date DATE NOT NULL,
    description TEXT NOT NULL,
    image_path VARCHAR(255) DEFAULT NULL,
    status ENUM('PENDING', 'APPROVED', 'AVAILABLE', 'CLAIM_PENDING', 'RETURNED', 'REJECTED', 'CLOSED') NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_items_type (item_type),
    INDEX idx_items_status (status),
    INDEX idx_items_category (category),
    INDEX idx_items_date (item_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------
-- Table: claims
-- Stores ownership claims submitted by students
-- ----------------------------------------------------------
CREATE TABLE claims (
    claim_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    user_id INT NOT NULL,
    proof_description TEXT NOT NULL,
    claim_status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    claim_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_by INT DEFAULT NULL,
    admin_remarks TEXT DEFAULT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_claims_item FOREIGN KEY (item_id) REFERENCES items(item_id) ON DELETE CASCADE,
    CONSTRAINT fk_claims_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_claims_admin FOREIGN KEY (reviewed_by) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_claims_status (claim_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------
-- Table: item_history
-- Audit log of status transitions and administrative actions
-- ----------------------------------------------------------
CREATE TABLE item_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    admin_id INT DEFAULT NULL,
    action VARCHAR(100) NOT NULL,
    remarks TEXT DEFAULT NULL,
    action_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_item FOREIGN KEY (item_id) REFERENCES items(item_id) ON DELETE CASCADE,
    CONSTRAINT fk_history_admin FOREIGN KEY (admin_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_history_item (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ==========================================================
-- Demonstration Seed Accounts
-- Passwords:
-- Admin:   "admin123"   (SHA-256)
-- Student: "student123" (SHA-256)
-- ==========================================================

-- 1. Default Campus Admin
INSERT INTO users (user_id, name, student_id, email, password_hash, phone, department, semester, role) VALUES
(1, 'Campus Administration', NULL, 'admin@college.edu', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '9876543210', 'Administration', 'Staff', 'ADMIN');

-- 2. Registered Students
INSERT INTO users (user_id, name, student_id, email, password_hash, phone, department, semester, role) VALUES
(2, 'Rahul Sharma', 'CS2024001', 'rahul.sharma@college.edu', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', '9876500001', 'Computer Science & Engineering', '5th Semester', 'STUDENT'),
(3, 'Shubham', 'CS2024042', 'shubham@college.edu', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', '9876500002', 'Computer Science & Engineering', '5th Semester', 'STUDENT'),
(4, 'Priya Verma', 'EC2023018', 'priya.verma@college.edu', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', '9876500003', 'Electronics & Communication', '6th Semester', 'STUDENT'),
(5, 'Aman Gupta', 'ME2022033', 'aman.gupta@college.edu', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', '9876500004', 'Mechanical Engineering', '7th Semester', 'STUDENT'),
(6, 'Sneha Patel', 'IT2024090', 'sneha.patel@college.edu', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', '9876500005', 'Information Technology', '3rd Semester', 'STUDENT'),
(7, 'Rohan Mehta', 'CV2023055', 'rohan.mehta@college.edu', '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b', '9876500006', 'Civil Engineering', '4th Semester', 'STUDENT');

-- ==========================================================
-- 3. Realistic Lost & Found Items Registry
-- ==========================================================
INSERT INTO items (item_id, user_id, item_name, category, item_type, location, item_date, description, image_path, status, created_at) VALUES
-- Electronics
(1, 2, 'MacBook Air M2 Space Gray', 'Electronics', 'LOST', 'Central Library 3rd Floor Study Pod', '2026-11-20', 'Space Gray 13-inch MacBook Air with a GitHub Octocat sticker near trackpad. Left in black neoprene zippered pouch.', NULL, 'AVAILABLE', '2026-11-20 10:15:00'),
(2, 4, 'Apple Pencil (2nd Generation)', 'Electronics', 'FOUND', 'Lecture Hall Complex Room 204', '2026-11-21', 'White Apple Pencil found on bench row 4 with small engraved initials P.V. near charging edge.', NULL, 'AVAILABLE', '2026-11-21 11:30:00'),
(3, 3, 'Apple Pencil (2nd Generation)', 'Electronics', 'LOST', 'Lecture Hall Complex Room 204', '2026-11-21', 'Lost my white Apple stylus during Data Structures lecture in LHC 204. Has initials P.V. engraved.', NULL, 'AVAILABLE', '2026-11-21 13:00:00'),
(4, 5, 'Casio fx-991CW ClassWiz Scientific Calculator', 'Electronics', 'FOUND', 'Engineering Block B Physics Lab', '2026-11-19', 'Black casing scientific calculator with hard slide cover found on lab workbench 6.', NULL, 'AVAILABLE', '2026-11-19 16:45:00'),
(5, 2, 'Casio fx-991CW Scientific Calculator', 'Electronics', 'LOST', 'Engineering Block B Physics Lab', '2026-11-19', 'Missing calculator misplaced during evening physics experiment. Roll CS2024001 written inside cover.', NULL, 'AVAILABLE', '2026-11-19 17:30:00'),
(6, 6, 'Sony WH-1000XM4 Wireless Headphones', 'Electronics', 'LOST', 'Reading Hall Main Floor', '2026-11-22', 'Midnight blue over-ear noise cancelling headphones inside black travel case with auxiliary cable.', NULL, 'AVAILABLE', '2026-11-22 09:20:00'),
(7, 7, 'Dell 65W Type-C Laptop Power Adapter', 'Electronics', 'FOUND', 'Campus Cafeteria Corner Table', '2026-11-22', 'Original black Dell 65-watt USB-C charger cord neatly bundled with velcro strap.', NULL, 'AVAILABLE', '2026-11-22 14:10:00'),

-- ID Cards & Documents
(8, 4, 'College Student ID Card & RFID Lanyard', 'ID Cards & Documents', 'FOUND', 'Sports Complex Basketball Court', '2026-11-20', 'Official university lanyard and smart identity card belonging to Electronics department student.', NULL, 'AVAILABLE', '2026-11-20 17:00:00'),
(9, 6, 'Metro Travel Smart Card in Leather Pouch', 'ID Cards & Documents', 'LOST', 'Campus Main Gate Bus Shelter', '2026-11-23', 'Blue metro transit card with student concession pass stored in a brown plastic pouch.', NULL, 'AVAILABLE', '2026-11-23 08:45:00'),

-- Wallets & Bags
(10, 5, 'Wildcraft Trailhead 30L Black Backpack', 'Wallets & Bags', 'FOUND', 'Seminar Hall 1 Ground Floor', '2026-11-21', 'Black and charcoal gray laptop backpack containing thermodynamics notebook and stationery kit.', NULL, 'AVAILABLE', '2026-11-21 15:30:00'),
(11, 7, 'Tommy Hilfiger Tan Leather Bifold Wallet', 'Wallets & Bags', 'LOST', 'Student Activity Center Canteen', '2026-11-22', 'Light brown genuine leather wallet with driving license, hostel mess pass, and cash.', NULL, 'AVAILABLE', '2026-11-22 13:40:00'),

-- Keys
(12, 3, 'Honda Activa Bike Key with Iron Man Keychain', 'Keys', 'FOUND', 'Student Two-Wheeler Parking Bay 4', '2026-11-23', 'Black scooter ignition key attached to a metallic Marvel Iron Man helmet keychain.', NULL, 'AVAILABLE', '2026-11-23 10:00:00'),
(13, 2, 'Hostel Block C Room 312 Brass Keys (Set of 2)', 'Keys', 'LOST', 'Football Ground Pavillion Steps', '2026-11-22', 'Two Godrej brass door keys on a braided red nylon cord lanyard.', NULL, 'PENDING', '2026-11-22 18:15:00'),

-- Books & Stationery
(14, 6, 'CLRS Introduction to Algorithms 4th Edition', 'Books & Stationery', 'FOUND', 'Main Library Reference Section', '2026-11-20', 'Hardcover MIT Press algorithms textbook with yellow highlighter notes in Chapter 6.', NULL, 'AVAILABLE', '2026-11-20 12:00:00'),

-- Bottles & Accessories
(15, 5, 'Hydro Flask 32oz Insulated Stainless Steel Bottle', 'Bottles & Containers', 'FOUND', 'Badminton Court Bleachers', '2026-11-21', 'Matte black wide mouth flask with college sports club sticker on side.', NULL, 'AVAILABLE', '2026-11-21 19:00:00'),
(16, 7, 'Titan Neo Silver Chronograph Wristwatch', 'Other', 'FOUND', 'Auditorium Green Room', '2026-11-18', 'Stainless steel analog wrist watch with blue dial and mineral glass. Handed over to security desk.', NULL, 'RETURNED', '2026-11-18 16:00:00');

-- ==========================================================
-- 4. Sample Ownership Claims
-- ==========================================================
INSERT INTO claims (claim_id, item_id, user_id, proof_description, claim_status, claim_date, reviewed_by, admin_remarks) VALUES
-- Claim 1: Rahul claims Casio Calculator (Pending verification)
(1, 4, 2, 'I lost my Casio 991CW calculator in Physics Lab on bench 6. My student ID CS2024001 is written in permanent black marker inside the battery lid.', 'PENDING', '2026-11-20 10:00:00', NULL, NULL),

-- Claim 2: Shubham claims Apple Pencil (Under review)
(2, 2, 3, 'My 2nd Gen Apple Pencil was left in LHC 204. It has serial number ending in 84N2 and matches my iPad Bluetooth history.', 'PENDING', '2026-11-21 14:00:00', NULL, 'Proof under review by campus security.'),

-- Claim 3: Priya claims ID Card (Approved)
(3, 8, 4, 'The student ID card has my name Priya Verma, photo, and roll number EC2023018 clearly printed on the front.', 'APPROVED', '2026-11-21 09:30:00', 1, 'Physical identity confirmed at admin desk. Ready for collection at Room 102.'),

-- Claim 4: Rohan claims Titan Watch (Approved & Handed Over)
(4, 16, 7, 'Submitted purchase invoice and warranty certificate matching watch model 1805SL02 with blue sunray dial.', 'APPROVED', '2026-11-19 11:00:00', 1, 'Ownership verified against invoice. Handover completed against physical signature in registry.');

-- ==========================================================
-- 5. Audit Trail & Item History Log
-- ==========================================================
INSERT INTO item_history (item_id, admin_id, action, remarks, action_date) VALUES
(1, 1, 'REPORT_SUBMITTED', 'Lost MacBook Air report registered by student Rahul Sharma.', '2026-11-20 10:15:00'),
(2, 1, 'FOUND_LOGGED', 'Found Apple Pencil handed in by campus security staff.', '2026-11-21 11:30:00'),
(3, 1, 'MATCH_ENGINE_TRIGGERED', 'Smart Match Engine flagged potential 88% similarity match with Case #LF-002.', '2026-11-21 13:05:00'),
(4, 1, 'FOUND_LOGGED', 'Found Casio calculator placed in Vault Bin B-04.', '2026-11-19 16:45:00'),
(8, 1, 'CLAIM_APPROVED', 'Ownership claim approved for Priya Verma. Card ready at security room.', '2026-11-21 09:30:00'),
(16, 1, 'CLAIM_APPROVED', 'Ownership claim approved for Rohan Mehta after invoice check.', '2026-11-19 11:00:00'),
(16, 1, 'ITEM_RETURNED', 'Physical handover completed at Campus Security Desk (Room 102). Case closed.', '2026-11-19 14:30:00');
