# Smart Clinic System: Database Design

The system uses two databases:

| Database | Name | Holds | Why |
|---|---|---|---|
| MySQL | `cms` | Admins, doctors, patients, appointments | Related records that need referential integrity and uniqueness rules |
| MongoDB | `prescriptions` | Prescriptions, feedback | Self-contained documents whose optional content can vary |

This design covers what the Java models in `app/src/main/java/com/project/back_end/models/` describe. The one exception is the `feedback` collection, which is design only. User stories that need more than that are listed under [Open items](#open-items).

## MySQL Database Design

Column names follow Spring Boot's default naming strategy (`appointmentTime` becomes `appointment_time`).


```sql
## Table: admins
- id: BIGINT, Primary Key, Auto Increment
- username: VARCHAR(50), Not NULL 
- password: VARCHAR(255), Not NULL -- sized for a password hash, never plain text

## Table doctors
- id: INT, Primary Key, Auto Increment
- name: VARCHAR(100), Lenght >= 3, Not NULL,
- specialty: VARCHAR(50), Lenght >= 3, Not NULL -- called "specialization" in the user stories
- email: VARCHAR(254), Unique, Not NULL -- login identifier
- password: VARCHAR(255), Not NULL,
- phone: CHAR(10), Not NULL -- text, so leading zeros survive

-- Backs the Doctor.availableTimes @ElementCollection: one row per daily slot.
## Table doctor_available_times
- doctor_id: BIGINT, Foreign Key -> doctors(id) 
- available_times: VARCHAR(11), Not NULL -- "09:00-10:00"
- Primary Key -> (doctor_id, available_times)

## Table patients
- id: INT, Primary Key, Auto Increment
- name: VARCHAR(100), Lenght >= 3, Not NULL
- email: VARCHAR(254), Not NULL -- a case-insensitive collation also blocks "A@x.com" vs "a@x.com"
- password: VARCHAR(255), Not NULL
- phone: CHAR(10), Not NULL
- address: VARCHAR(255), Not NULL

## Table appointments
- id: INT, Primary Key, Auto Increment
- doctor_id: BIGINT, Foreign Key -> doctors(id)
- patient_id: BIGINT, Foreign Key -> patients(id)
- appointment_time: DATETIME, Not NULL -- start time; the end is start + 1 hour, so it is not stored
- status: INT, Not NULL, DEFAULT 0, (0 = Scheduled, 1 = Completed, 2 = Cancelled)
```

### Relationships

- One doctor has many available time slots.
- One doctor has many appointments, and one patient has many appointments.
- `admin` is independent of the other tables.

### Rules enforced by the application

- Email format, and a minimum password length of 6 (the database only sees the hash).
- A new appointment must be in the future. A `CHECK` cannot compare against the current time.
- Deleting a doctor requires deleting their appointments first (`deleteAllByDoctorId`), in the same transaction.

The application currently sets `spring.jpa.hibernate.ddl-auto=update`, so Hibernate creates the tables from the entities. To match this design, the entities need the corresponding `@Table`, `@Column` and unique constraint settings, or the script above has to be run first.

## MongoDB Collection Design

### Collection: `prescriptions`

Matches the `Prescription` model.

```json
{
  "_id": "67a1f3c29b4e8d2a5c7f9e10",
  "patientName": "Maria Gomez",
  "appointmentId": 42,
  "medication": "Amoxicillin 500 mg",
  "dosage": "1 capsule every 8 hours for 7 days",
  "doctorNotes": "Take with food. Return if the fever lasts more than 3 days."
}
```

- `appointmentId` points to `appointments.id` in MySQL. No foreign key can span the two databases, so the service layer must check that the appointment exists.
- `patientName` is copied into the document so a prescription can be shown without a MySQL query.
- `patientName` and `medication` are 3 to 100 characters; `doctorNotes` is at most 200.
- Index: `{ "appointmentId": 1 }`, used by `findByAppointmentId`.

### Collection: `feedback` (design only, not implemented)

The `Prescription` model is flat, so this collection shows where nested objects and arrays fit: patient feedback about a visit.

```json
{
  "_id": "67a2b8d19b4e8d2a5c7f9e55",
  "appointmentId": 42,
  "patientId": 7,
  "doctorId": 3,
  "ratings": {
    "overall": 5,
    "punctuality": 4,
    "communication": 5
  },
  "comment": "The doctor explained the treatment clearly.",
  "tags": ["clear-explanation", "friendly"],
  "replies": [
    {
      "authorRole": "doctor",
      "message": "Thank you. I hope you feel better soon.",
      "createdAt": "2026-12-11T09:15:00Z"
    }
  ],
  "createdAt": "2026-12-10T18:30:00Z"
}
```

- `ratings` is embedded because it is always read with its feedback, and new criteria can be added without a schema migration.
- `tags` and `replies` are arrays because their size varies and stays small.
- Only IDs are stored for the appointment, patient and doctor, to avoid copying personal data.
- Indexes: unique on `{ "appointmentId": 1 }` (one feedback per visit), and `{ "doctorId": 1 }`.
- Dates appear as ISO 8601 strings here; store them as BSON `Date`.

## Open items

These user stories are not fully covered by the current models:

| User story | Gap |
|---|---|
| Doctor: Mark Unavailability | Only recurring daily slots exist; specific dates cannot be blocked |
| Doctor: View Appointment Calendar | Cancelled bookings have no `status` value |
| Admin: Monthly Appointment Statistics | The stored procedure is not defined yet |
| Admin: Delete Doctor Profile | Warning about upcoming appointments is application logic still to be written |
| Patient: Book an Appointment | The unique constraints only catch identical start times, not partial overlaps such as 09:00 and 09:30 |
