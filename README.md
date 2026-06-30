# Hospital Management System (HMS)

A complete, production-quality Hospital Management System desktop application built using **Java (Swing GUI)**, **JDBC**, and **MySQL**. This application is structured following the **Model-View-Controller (MVC)** design pattern and demonstrates advanced database concepts (normalized database design, views, stored procedures, transaction management, and triggers) along with object-oriented programming principles.

---

## Architecture & Package Structure

The system uses a layered **MVC (Model-View-Controller)** pattern to separate concern, facilitate unit testing, and maintain high code quality:

```
d:\HMS\
├── bin\                              # Compiled Java class files
├── lib\                              # External dependencies
│   ├── mysql-connector-j-8.0.33.jar  # MySQL JDBC Driver
│   └── flatlaf-3.1.1.jar             # Premium Swing Look & Feel theme
├── src\
│   └── com\
│       └── hms\
│           ├── Main.java             # Entry point
│           ├── model\                # Data Structures (POJOs)
│           ├── dao\                  # Data Access Layer (JDBC Direct SQL queries)
│           ├── service\              # Business Logic & ACID Transactions
│           ├── util\                 # Validations, hashing & custom exceptions
│           └── ui\                   # View layer (Swing Frame and Panel layouts)
├── schema.sql                        # Database initialization script
└── sample_data.sql                   # Sample seed records
```

---

## Object-Oriented Programming (OOP) Principles Applied

1. **Encapsulation**: All data structures inside the `model/` package define attributes as `private`, protecting their internal state and exposing access solely through `public` getters and setters with validation.
2. **Abstraction**: The database connectivity details and individual SQL complexities are abstracted away from the GUI panels using the `service/` and `dao/` layers.
3. **Inheritance**: Dashboard panels (e.g. `AdminDashboardPanel`) inherit from `JPanel` to reuse Swing configurations. Custom UI elements (e.g. `CustomTable`) extend Java components to inject custom styling.
4. **Polymorphism**: Used dynamically in UI event triggers and data structures (such as lists handling base model interactions and result sets parsing).

---

## Advanced RDBMS Design (MySQL)

### Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    DEPARTMENTS ||--o{ DOCTORS : "belongs to"
    USERS ||--|| DOCTORS : "associated with user"
    USERS {
        int id PK
        string username UNIQUE
        string password_hash
        string email UNIQUE
        string role "ADMIN, DOCTOR, RECEPTIONIST"
        timestamp created_at
    }
    DEPARTMENTS {
        int id PK
        string name UNIQUE
        string description
    }
    DOCTORS {
        int id PK
        int user_id FK, UNIQUE
        int department_id FK
        string name
        string specialization
        string phone
        string email UNIQUE
        decimal consultation_fee
    }
    PATIENTS ||--o{ APPOINTMENTS : "schedules"
    PATIENTS {
        int id PK
        string name
        date date_of_birth
        string gender "MALE, FEMALE, OTHER"
        string phone
        string email UNIQUE
        text address
        text medical_history
    }
    DOCTORS ||--o{ APPOINTMENTS : "hosts"
    APPOINTMENTS {
        int id PK
        int patient_id FK
        int doctor_id FK
        datetime appointment_date
        string status "SCHEDULED, COMPLETED, CANCELLED"
        text symptoms
        timestamp created_at
    }
    APPOINTMENTS ||--o| PRESCRIPTIONS : "results in"
    PRESCRIPTIONS ||--o{ PRESCRIPTION_DETAILS : "contains"
    MEDICINES ||--o{ PRESCRIPTION_DETAILS : "prescribed in"
    PRESCRIPTIONS {
        int id PK
        int appointment_id FK, UNIQUE
        int doctor_id FK
        int patient_id FK
        date prescription_date
        text diagnosis
        text instructions
    }
    MEDICINES {
        int id PK
        string name UNIQUE
        string description
        decimal unit_price
        int stock_quantity
    }
    PRESCRIPTION_DETAILS {
        int prescription_id FK, PK
        int medicine_id FK, PK
        string dosage
        string frequency
        string duration
        int quantity
    }
    APPOINTMENTS ||--o| BILLS : "generates"
    BILLS ||--o{ PAYMENTS : "paid by"
    BILLS {
        int id PK
        int appointment_id FK, UNIQUE
        decimal consultation_fee
        decimal medicine_charges
        decimal other_charges
        decimal total_amount
        timestamp billing_date
        string status "PAID, UNPAID"
    }
    PAYMENTS {
        int id PK
        int bill_id FK
        decimal amount_paid
        timestamp payment_date
        string payment_method "CASH, CARD, INSURANCE, UPI"
        string transaction_id UNIQUE
    }
```

### Database Features Implemented

1. **3NF Normalization**: Tables are structured to eliminate redundancy. Many-to-many relationships (e.g. prescriptions to medicines) are resolved using junction tables (`prescription_details`).
2. **ACID Transactions**: Important state-altering operations (such as generating a prescription with multiple line items, or processing a payment and marking a bill PAID) disable auto-commit in JDBC, executing as single atomic transactions that roll back on failure.
3. **Database Views**:
   - `active_appointments_view`: Fetches only scheduled upcoming appointments along with resolved Patient, Doctor, and Department names.
   - `revenue_summary_view`: Aggregates all completed sales daily, breaking down totals, collected fees, and outstanding bills.
4. **Triggers**:
   - `after_appointment_completed`: Generates a bill immediately after a doctor marks an appointment status as `COMPLETED`, setting the base price as the doctor's consultation fee.
   - `after_prescription_detail_insert`: Adds the medicine price multiplied by the quantity directly to the bill's `medicine_charges` and decrements medicine inventory stock.
   - `after_prescription_detail_delete`: Deducts medicine charges from the invoice total and rolls back the inventory subtraction.
5. **Stored Procedure**:
   - `get_patient_medical_history(patient_id INT)`: Dynamically calls multiple select queries to retrieve patient profile details, appointment history, prescriptions, medicine breakdowns, and payment records in a single database request.

---

## UML Class Diagram

```mermaid
classDiagram
    class Main {
        +main(args: String[])
    }
    class User {
        -id: int
        -username: String
        -passwordHash: String
        -email: String
        -role: Role
        -createdAt: Timestamp
    }
    class Role {
        <<enumeration>>
        ADMIN
        DOCTOR
        RECEPTIONIST
    }
    class Doctor {
        -id: int
        -userId: Integer
        -departmentId: Integer
        -name: String
        -specialization: String
        -phone: String
        -email: String
        -consultationFee: double
    }
    class Patient {
        -id: int
        -name: String
        -dateOfBirth: LocalDate
        -gender: String
        -phone: String
        -email: String
        -address: String
        -medicalHistory: String
    }
    class Appointment {
        -id: int
        -patientId: int
        -doctorId: int
        -appointmentDate: LocalDateTime
        -status: String
        -symptoms: String
    }
    class Prescription {
        -id: int
        -appointmentId: int
        -doctorId: int
        -patientId: int
        -prescriptionDate: LocalDate
        -diagnosis: String
        -instructions: String
        -details: List<PrescriptionDetail>
    }
    class PrescriptionDetail {
        -prescriptionId: int
        -medicineId: int
        -dosage: String
        -frequency: String
        -duration: String
        -quantity: int
    }
    class Medicine {
        -id: int
        -name: String
        -description: String
        -unitPrice: double
        -stockQuantity: int
    }
    class Bill {
        -id: int
        -appointmentId: int
        -consultationFee: double
        -medicineCharges: double
        -otherCharges: double
        -totalAmount: double
        -billingDate: Timestamp
        -status: String
    }
    class Payment {
        -id: int
        -billId: int
        -amountPaid: double
        -paymentDate: Timestamp
        -paymentMethod: String
        -transactionId: String
    }

    User --> Role
    Doctor --> User
    Appointment --> Patient
    Appointment --> Doctor
    Prescription --> Appointment
    Prescription --> Doctor
    Prescription --> Patient
    Prescription *-- PrescriptionDetail
    PrescriptionDetail --> Medicine
    Bill --> Appointment
    Payment --> Bill
```

---

## Installation & Setup Guide

### Prerequisites
- **Java SE Development Kit (JDK 17 or higher)**
- **MySQL Server (8.0 or higher)**

### Step 1: Clone or Copy Project Files
Ensure the project files are located in your workspace directory (e.g. `D:\HMS`).

### Step 2: Initialize the MySQL Database
Open your MySQL terminal and run the database creation scripts:
```bash
# Set up tables, triggers, views, and stored procedures
mysql -u root -p < schema.sql

# Seed the database with sample data
mysql -u root -p < sample_data.sql
```
*(Make sure to replace the username/password with your local setup. The default settings in `DBConnection.java` are configured for user `root` with password `manav`).*

### Step 3: Compiling the Application
Compile all source files from the project root directory, adding the external library JAR files (MySQL connector and FlatLaf) to the classpath:
```bash
# Create bin directory for compiler output
mkdir bin

# Compile all modules
javac -d bin -cp "lib/*" src/Main.java src/model/*.java src/dao/*.java src/service/*.java src/util/*.java src/ui/*.java src/ui/components/*.java
```

### Step 4: Running the Application
Launch the compiled application:
```bash
java -cp "bin;lib/*" com.hms.Main
```

---

## Sample Credentials for testing

You can log into the system with the following seed accounts:

1. **Administrator Dashboard**:
   - Username: `admin`
   - Password: `admin123`
2. **Doctor Panel**:
   - Username: `dr_smith`
   - Password: `doctor123`
3. **Receptionist Desk**:
   - Username: `recep`
   - Password: `recep123`
