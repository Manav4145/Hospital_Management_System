-- Create Database
DROP DATABASE IF EXISTS hms_db;
CREATE DATABASE hms_db;
USE hms_db;

-- 1. Departments Table
CREATE TABLE IF NOT EXISTS departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
) ENGINE=InnoDB;

-- 2. Users Table (Authentication)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role ENUM('ADMIN', 'DOCTOR', 'RECEPTIONIST') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. Doctors Table
CREATE TABLE IF NOT EXISTS doctors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE,
    department_id INT,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100) UNIQUE,
    consultation_fee DECIMAL(10,2) NOT NULL DEFAULT 500.00,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL,
    CONSTRAINT chk_consultation_fee CHECK (consultation_fee >= 0)
) ENGINE=InnoDB;

-- 4. Patients Table
CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100) UNIQUE,
    address TEXT,
    medical_history TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 5. Appointments Table
CREATE TABLE IF NOT EXISTS appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATETIME NOT NULL,
    status ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    symptoms TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. Prescriptions Table
CREATE TABLE IF NOT EXISTS prescriptions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_id INT UNIQUE NOT NULL,
    doctor_id INT NOT NULL,
    patient_id INT NOT NULL,
    prescription_date DATE NOT NULL,
    diagnosis TEXT,
    instructions TEXT,
    FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Medicines Table (Inventory)
CREATE TABLE IF NOT EXISTS medicines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    unit_price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL,
    CONSTRAINT chk_unit_price CHECK (unit_price >= 0),
    CONSTRAINT chk_stock_quantity CHECK (stock_quantity >= 0)
) ENGINE=InnoDB;

-- 8. Prescription Details Table (Junction for many-to-many relationship)
CREATE TABLE IF NOT EXISTS prescription_details (
    prescription_id INT NOT NULL,
    medicine_id INT NOT NULL,
    dosage VARCHAR(50) NOT NULL,
    frequency VARCHAR(50) NOT NULL,
    duration VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (prescription_id, medicine_id),
    FOREIGN KEY (prescription_id) REFERENCES prescriptions(id) ON DELETE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE,
    CONSTRAINT chk_detail_quantity CHECK (quantity > 0)
) ENGINE=InnoDB;

-- 9. Bills Table
CREATE TABLE IF NOT EXISTS bills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_id INT UNIQUE NOT NULL,
    consultation_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    medicine_charges DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    other_charges DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    billing_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PAID', 'UNPAID') NOT NULL DEFAULT 'UNPAID',
    FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE,
    CONSTRAINT chk_consultation_charge CHECK (consultation_fee >= 0),
    CONSTRAINT chk_medicine_charge CHECK (medicine_charges >= 0),
    CONSTRAINT chk_other_charge CHECK (other_charges >= 0),
    CONSTRAINT chk_total_amount CHECK (total_amount >= 0)
) ENGINE=InnoDB;

-- 10. Payments Table
CREATE TABLE IF NOT EXISTS payments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    amount_paid DECIMAL(10,2) NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_method ENUM('CASH', 'CARD', 'INSURANCE', 'UPI') NOT NULL,
    transaction_id VARCHAR(100) UNIQUE,
    FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE,
    CONSTRAINT chk_amount_paid CHECK (amount_paid > 0)
) ENGINE=InnoDB;


-- Indexes for Performance
CREATE INDEX idx_appointment_date ON appointments(appointment_date);
CREATE INDEX idx_patient_name ON patients(name);
CREATE INDEX idx_doctor_email ON doctors(email);
CREATE INDEX idx_bill_status ON bills(status);
CREATE INDEX idx_medicine_name ON medicines(name);


-- Database Views
-- View 1: Active Appointments (Patient, Doctor, Department names)
CREATE OR REPLACE VIEW active_appointments_view AS
SELECT 
    a.id AS appointment_id,
    a.appointment_date,
    p.name AS patient_name,
    p.phone AS patient_phone,
    d.name AS doctor_name,
    dept.name AS department_name,
    a.status
FROM appointments a
JOIN patients p ON a.patient_id = p.id
JOIN doctors d ON a.doctor_id = d.id
LEFT JOIN departments dept ON d.department_id = dept.id
WHERE a.status = 'SCHEDULED'
ORDER BY a.appointment_date ASC;

-- View 2: Financial Revenue Summaries
CREATE OR REPLACE VIEW revenue_summary_view AS
SELECT 
    DATE(b.billing_date) AS billing_date,
    COUNT(b.id) AS total_bills_generated,
    SUM(b.total_amount) AS total_revenue,
    SUM(CASE WHEN b.status = 'PAID' THEN b.total_amount ELSE 0.00 END) AS collected_revenue,
    SUM(CASE WHEN b.status = 'UNPAID' THEN b.total_amount ELSE 0.00 END) AS outstanding_revenue
FROM bills b
GROUP BY DATE(b.billing_date)
ORDER BY billing_date DESC;


-- Database Triggers

-- Trigger 1: Auto generate bill when an appointment status is updated to 'COMPLETED'
DELIMITER $$
CREATE TRIGGER after_appointment_completed
AFTER UPDATE ON appointments
FOR EACH ROW
BEGIN
    DECLARE doc_fee DECIMAL(10,2);
    IF NEW.status = 'COMPLETED' AND OLD.status != 'COMPLETED' THEN
        -- Get the consultation fee of the doctor
        SELECT consultation_fee INTO doc_fee FROM doctors WHERE id = NEW.doctor_id;
        
        -- Generate the initial bill
        INSERT INTO bills (appointment_id, consultation_fee, medicine_charges, other_charges, total_amount, status)
        VALUES (NEW.id, doc_fee, 0.00, 0.00, doc_fee, 'UNPAID');
    END IF;
END$$
DELIMITER ;

-- Trigger 2: Recalculate bill amount and deduct stock on adding prescribed medicines
DELIMITER $$
CREATE TRIGGER after_prescription_detail_insert
AFTER INSERT ON prescription_details
FOR EACH ROW
BEGIN
    DECLARE appt_id INT;
    DECLARE med_price DECIMAL(10,2);
    DECLARE total_med_cost DECIMAL(10,2);
    
    -- Retrieve appointment ID linked to this prescription
    SELECT appointment_id INTO appt_id FROM prescriptions WHERE id = NEW.prescription_id;
    
    -- Retrieve unit price of the medicine
    SELECT unit_price INTO med_price FROM medicines WHERE id = NEW.medicine_id;
    
    SET total_med_cost = med_price * NEW.quantity;
    
    -- Update the billing values
    UPDATE bills 
    SET medicine_charges = medicine_charges + total_med_cost,
        total_amount = total_amount + total_med_cost
    WHERE appointment_id = appt_id;
    
    -- Deduct stock from medicines inventory
    UPDATE medicines 
    SET stock_quantity = stock_quantity - NEW.quantity
    WHERE id = NEW.medicine_id;
END$$
DELIMITER ;

-- Trigger 3: Recalculate bill amount and return stock on deleting prescribed medicines
DELIMITER $$
CREATE TRIGGER after_prescription_detail_delete
AFTER DELETE ON prescription_details
FOR EACH ROW
BEGIN
    DECLARE appt_id INT;
    DECLARE med_price DECIMAL(10,2);
    DECLARE total_med_cost DECIMAL(10,2);
    
    SELECT appointment_id INTO appt_id FROM prescriptions WHERE id = OLD.prescription_id;
    SELECT unit_price INTO med_price FROM medicines WHERE id = OLD.medicine_id;
    
    SET total_med_cost = med_price * OLD.quantity;
    
    -- Adjust the bill
    UPDATE bills 
    SET medicine_charges = medicine_charges - total_med_cost,
        total_amount = total_amount - total_med_cost
    WHERE appointment_id = appt_id;
    
    -- Put stock back into inventory
    UPDATE medicines 
    SET stock_quantity = stock_quantity + OLD.quantity
    WHERE id = OLD.medicine_id;
END$$
DELIMITER ;


-- Stored Procedure: Patient History Retrieval (multi-resultSet query)
DELIMITER $$
CREATE PROCEDURE get_patient_medical_history(IN p_id INT)
BEGIN
    -- Result 1: Patient Details
    SELECT name, date_of_birth, gender, phone, email, address, medical_history
    FROM patients
    WHERE id = p_id;

    -- Result 2: Appointment History
    SELECT a.id, a.appointment_date, d.name AS doctor_name, a.status, a.symptoms
    FROM appointments a
    JOIN doctors d ON a.doctor_id = d.id
    WHERE a.patient_id = p_id
    ORDER BY a.appointment_date DESC;

    -- Result 3: Prescription Records
    SELECT pr.id, pr.prescription_date, d.name AS doctor_name, pr.diagnosis, pr.instructions
    FROM prescriptions pr
    JOIN doctors d ON pr.doctor_id = d.id
    WHERE pr.patient_id = p_id
    ORDER BY pr.prescription_date DESC;

    -- Result 4: Detailed Medicines Prescribed
    SELECT pr.id AS prescription_id, m.name AS medicine_name, pd.dosage, pd.frequency, pd.duration, pd.quantity
    FROM prescription_details pd
    JOIN prescriptions pr ON pd.prescription_id = pr.id
    JOIN medicines m ON pd.medicine_id = m.id
    WHERE pr.patient_id = p_id
    ORDER BY pr.prescription_date DESC;

    -- Result 5: Bills & Payments History
    SELECT b.id AS bill_id, a.appointment_date, b.consultation_fee, b.medicine_charges, b.other_charges, b.total_amount, b.status AS bill_status
    FROM bills b
    JOIN appointments a ON b.appointment_id = a.id
    WHERE a.patient_id = p_id
    ORDER BY a.appointment_date DESC;
END$$
DELIMITER ;
