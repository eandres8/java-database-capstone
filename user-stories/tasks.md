# Exercise

## Define Admin User Stories

1. Add the following admin user stories as issues using the template:

As an admin, you can:

* Log into the portal with your username and password to manage the platform securely
* Log out of the portal to protect system access
* Add doctors to the portal
* Delete doctor's profile from the portal
* Run a stored procedure in MySQL CLI to get the number of appointments per month and track usage statistics

## Define Patient User Stories

Patients interact with the portal to find doctors and manage appointments. Add the following patient user stories as issues using the template:

As a patient, you can:

* View a list of doctors without logging in to explore options before registering
* Sign up using your email and password to book appointments
* Log into the portal to manage your bookings
* Log out of the portal to secure your account
* Log in and book an hour-long appointment to consult with a doctor
* View my upcoming appointments so that I can prepare accordingly

## Define Doctor User Stories

Doctors manage their availability and appointments. Add the following doctor user stories:

As a doctor, you can:

* Log into the portal to manage your appointments
* Log out of the portal to protect my data
* View my appointment calendar to stay organized
* Mark your unavailability to inform patients only the available slots
* Update your profile with specialization and contact information so that patients have up-to-date information
* View the patient details for upcoming appointments so that I can be prepared

## Define DB for SQL and NoSQL

# Task db
Think critically about what data a Smart Clinic System must manage.

Define a MySQL database design section:
* Include at least 4 tables (e.g., patients, doctors, appointments, and admin)
* For each table, specify column names, data types, primary and foreign keys, and constraints (e.g., NOT NULL, UNIQUE)

Define a MongoDB collection design section:
* Choose a suitable document collection (e.g., prescriptions, feedback, and logs)
* Provide a realistic JSON example of a document with nested fields or arrays.

Justify your design decisions using inline comments if needed.

```sql
CREATE TABLE admin (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    username VARCHAR(50)  NOT NULL,
    password VARCHAR(255) NOT NULL,          -- sized for a password hash, never plain text
    PRIMARY KEY (id),
    CONSTRAINT uk_admin_username UNIQUE (username)
);

CREATE TABLE doctors (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    name      VARCHAR(100) NOT NULL,
    specialty VARCHAR(50)  NOT NULL,         -- called "specialization" in the user stories
    email     VARCHAR(254) NOT NULL,         -- login identifier
    password  VARCHAR(255) NOT NULL,
    phone     CHAR(10)     NOT NULL,         -- text, so leading zeros survive
    PRIMARY KEY (id),
    CONSTRAINT uk_doctors_email UNIQUE (email),
    CONSTRAINT ck_doctors_name CHECK (CHAR_LENGTH(name) >= 3),
    CONSTRAINT ck_doctors_specialty CHECK (CHAR_LENGTH(specialty) >= 3),
    CONSTRAINT ck_doctors_phone CHECK (REGEXP_LIKE(phone, '^[0-9]{10}$'))
);

-- Backs the Doctor.availableTimes @ElementCollection: one row per daily slot.
CREATE TABLE doctor_available_times (
    doctor_id       BIGINT      NOT NULL,
    available_times VARCHAR(11) NOT NULL,    -- "09:00-10:00"
    PRIMARY KEY (doctor_id, available_times),
    CONSTRAINT fk_available_times_doctor FOREIGN KEY (doctor_id)
        REFERENCES doctors (id) ON DELETE CASCADE  -- a slot means nothing without its doctor
);

CREATE TABLE patients (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(254) NOT NULL,          -- a case-insensitive collation also blocks "A@x.com" vs "a@x.com"
    password VARCHAR(255) NOT NULL,
    phone    CHAR(10)     NOT NULL,
    address  VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_patients_email UNIQUE (email),
    CONSTRAINT uk_patients_phone UNIQUE (phone),  -- the repository looks patients up by email or phone
    CONSTRAINT ck_patients_name CHECK (CHAR_LENGTH(name) >= 3),
    CONSTRAINT ck_patients_phone CHECK (REGEXP_LIKE(phone, '^[0-9]{10}$'))
);

CREATE TABLE appointments (
    id               BIGINT   NOT NULL AUTO_INCREMENT,
    doctor_id        BIGINT   NOT NULL,
    patient_id       BIGINT   NOT NULL,
    appointment_time DATETIME NOT NULL,      -- start time; the end is start + 1 hour, so it is not stored
    status           INT      NOT NULL DEFAULT 0,  -- 0 = scheduled, 1 = completed
    PRIMARY KEY (id),
    -- RESTRICT: appointment history is never removed as a silent side effect
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id)
        REFERENCES doctors (id) ON DELETE RESTRICT,
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id)
        REFERENCES patients (id) ON DELETE RESTRICT,
    -- Of two simultaneous bookings for one slot, only one can be inserted
    CONSTRAINT uk_appointments_doctor_time UNIQUE (doctor_id, appointment_time),
    CONSTRAINT uk_appointments_patient_time UNIQUE (patient_id, appointment_time),
    CONSTRAINT ck_appointments_status CHECK (status IN (0, 1))
);
```
