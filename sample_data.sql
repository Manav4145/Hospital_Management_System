USE hms_db;

-- Clear existing data (in correct order of dependencies)
DELETE FROM payments;
DELETE FROM bills;
DELETE FROM prescription_details;
DELETE FROM prescriptions;
DELETE FROM appointments;
DELETE FROM patients;
DELETE FROM doctors;
DELETE FROM users;
DELETE FROM departments;
DELETE FROM medicines;

-- Reset Auto Increments
ALTER TABLE departments AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;
ALTER TABLE doctors AUTO_INCREMENT = 1;
ALTER TABLE patients AUTO_INCREMENT = 1;
ALTER TABLE appointments AUTO_INCREMENT = 1;
ALTER TABLE prescriptions AUTO_INCREMENT = 1;
ALTER TABLE medicines AUTO_INCREMENT = 1;
ALTER TABLE bills AUTO_INCREMENT = 1;
ALTER TABLE payments AUTO_INCREMENT = 1;

-- 1. Insert Departments
INSERT INTO departments (name, description) VALUES
('Cardiology', 'Diagnosis and treatment of heart and vascular disorders'),
('Orthopedics', 'Treatment of musculoskeletal system disorders, bones, and joints'),
('Pediatrics', 'Medical care for infants, children, and adolescents'),
('Neurology', 'Diagnosis and treatment of nervous system disorders'),
('General Medicine', 'General primary care and internal medicine diagnostics');

-- 2. Insert Users (Passwords are pre-hashed using SHA-256)
-- admin -> admin123 (hash: c7ad44cbad762a5da0a452f9e854fdc1e0e7a52a38015f23f3eab1d80b931dd4)
-- dr_smith -> doctor123 (hash: 2bc05165979c5b61e2fe374e2dfc6600c3b0c2738914b439c2794c4897f1fdfb)
-- dr_jones -> doctor123 (hash: 2bc05165979c5b61e2fe374e2dfc6600c3b0c2738914b439c2794c4897f1fdfb)
-- recep -> recep123 (hash: 19f3900ca846dc483a9924de7bf1315b67b140b2b800ca8f4c770c0c66d216f4)
INSERT INTO users (username, password_hash, email, role) VALUES
('admin', 'c7ad44cbad762a5da0a452f9e854fdc1e0e7a52a38015f23f3eab1d80b931dd4', 'admin@hms.com', 'ADMIN'),
('dr_smith', '2bc05165979c5b61e2fe374e2dfc6600c3b0c2738914b439c2794c4897f1fdfb', 'smith@hms.com', 'DOCTOR'),
('dr_jones', '2bc05165979c5b61e2fe374e2dfc6600c3b0c2738914b439c2794c4897f1fdfb', 'jones@hms.com', 'DOCTOR'),
('recep', '19f3900ca846dc483a9924de7bf1315b67b140b2b800ca8f4c770c0c66d216f4', 'recep@hms.com', 'RECEPTIONIST');

-- 3. Insert Doctors (link to user accounts)
INSERT INTO doctors (user_id, department_id, name, specialization, phone, email, consultation_fee) VALUES
(2, 1, 'Dr. Alan Smith', 'Cardiologist', '9876543210', 'smith@hms.com', 800.00),
(3, 3, 'Dr. Sarah Jones', 'Pediatrician', '9876543211', 'jones@hms.com', 600.00);

-- 4. Insert Patients
INSERT INTO patients (name, date_of_birth, gender, phone, email, address, medical_history) VALUES
('John Doe', '1985-05-15', 'MALE', '9988776655', 'john.doe@gmail.com', '123 Main St, New York', 'Hypertension, Mild Arthritis'),
('Jane Miller', '1992-08-22', 'FEMALE', '9988776656', 'jane.miller@gmail.com', '456 Oak Ave, California', 'Asthma, Penicillin Allergy'),
('Bobby Smith', '2015-11-30', 'MALE', '9988776657', 'bobby.smith@gmail.com', '789 Pine Rd, Chicago', 'No chronic illnesses');

-- 5. Insert Medicines
INSERT INTO medicines (name, description, unit_price, stock_quantity) VALUES
('Paracetamol 500mg', 'Pain reliever and fever reducer', 5.00, 500),
('Amoxicillin 250mg', 'Antibiotic for bacterial infections', 12.50, 200),
('Ibuprofen 400mg', 'Nonsteroidal anti-inflammatory drug (NSAID)', 8.00, 300),
('Atorvastatin 10mg', 'Cholesterol-lowering medication', 25.00, 150),
('Metformin 500mg', 'Oral diabetes medicine for blood sugar control', 10.00, 400);

-- 6. Insert Appointments
-- Active appointment for tomorrow (Scheduled)
INSERT INTO appointments (patient_id, doctor_id, appointment_date, status, symptoms) VALUES
(2, 2, DATE_ADD(NOW(), INTERVAL 1 DAY), 'SCHEDULED', 'Scheduled child checkup and vaccination check');

-- Past appointment that is completed (triggers bill creation)
-- To execute trigger correctly, we insert it as SCHEDULED then update it to COMPLETED
INSERT INTO appointments (id, patient_id, doctor_id, appointment_date, status, symptoms) VALUES
(2, 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), 'SCHEDULED', 'Chest pain and shortness of breath');

-- Now update to COMPLETED to trigger bill generation (consultation fee 800)
UPDATE appointments SET status = 'COMPLETED' WHERE id = 2;

-- 7. Insert Prescription for Completed Appointment
INSERT INTO prescriptions (id, appointment_id, doctor_id, patient_id, prescription_date, diagnosis, instructions) VALUES
(1, 2, 1, 1, CURDATE(), 'Angina pectoris (stable)', 'Take medicines after food. Avoid heavy lifting and return if chest pain recurs.');

-- 8. Insert Prescription Details (triggers update of bill and deducts medicine stock)
-- Paracetamol 500mg (qty 10, cost = 10 * 5 = 50.00)
-- Atorvastatin 10mg (qty 30, cost = 30 * 25 = 750.00)
-- Total medicine charges should become 800.00. Total bill = 800 (consultation) + 800 (medicine) = 1600.00
INSERT INTO prescription_details (prescription_id, medicine_id, dosage, frequency, duration, quantity) VALUES
(1, 1, '500mg', 'Twice daily', '5 days', 10),
(1, 4, '10mg', 'Once daily at night', '30 days', 30);
