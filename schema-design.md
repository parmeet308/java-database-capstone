Smart Clinic Management System – Schema Design

This document describes how the Smart Clinic stores its data:

MySQL holds the core, structured data that has fixed fields and relationships (users and appointments).
MongoDB holds flexible data whose shape can change over time (prescriptions).
MySQL Database Design
Table: admin
id: INT, Primary Key, Auto Increment
username: VARCHAR(50), Not Null, Unique
password: VARCHAR(255), Not Null
<!-- Password is stored hashed, never as plain text. -->
Table: doctors
id: INT, Primary Key, Auto Increment
name: VARCHAR(100), Not Null
specialty: VARCHAR(50), Not Null
email: VARCHAR(100), Not Null, Unique
password: VARCHAR(255), Not Null
phone: VARCHAR(10), Not Null
<!-- Email is the doctor's login, so it must be unique. Email and phone formats (10-digit phone) are validated in code with @Email and @Pattern. -->
Table: doctor_available_times
doctor_id: INT, Foreign Key → doctors(id), Not Null, ON DELETE CASCADE
available_time: VARCHAR(20), Not Null (example: "09:00-10:00")
<!-- Each doctor has their own list of one-hour time slots. A separate table is used because one doctor has many slots (one-to-many). If a doctor is deleted, their slots are deleted too. -->
Table: patients
id: INT, Primary Key, Auto Increment
name: VARCHAR(100), Not Null
email: VARCHAR(100), Not Null, Unique
password: VARCHAR(255), Not Null
phone: VARCHAR(10), Not Null
address: VARCHAR(255), Not Null
<!-- Email is the patient's login, so it must be unique. -->
Table: appointments
id: INT, Primary Key, Auto Increment
doctor_id: INT, Foreign Key → doctors(id), Not Null, ON DELETE CASCADE
patient_id: INT, Foreign Key → patients(id), Not Null, ON DELETE CASCADE
appointment_time: DATETIME, Not Null
status: INT, Not Null, Default 0 (0 = Scheduled, 1 = Completed, 2 = Cancelled)
<!-- Every appointment lasts one hour, so the end time is appointment_time + 1 hour and is not stored. A new appointment must be in the future (validated in code with @Future). -->
Relationships
One doctor has many appointments (one-to-many).
One patient has many appointments (one-to-many).
One doctor has many available time slots (one-to-many).
Prescriptions are stored in MongoDB and link back to an appointment through appointmentId.
Design decisions
What happens if a patient or doctor is deleted? Their appointments are deleted too (ON DELETE CASCADE), so there are no appointments pointing to someone who no longer exists. In a real clinic, a "soft delete" (an active flag) would keep the history instead.
Can a doctor have overlapping appointments? No. Before booking, the service layer checks that the doctor has no other appointment at the same appointment_time and that the slot is in the doctor's available times.
Should each doctor have their own time slots? Yes, in doctor_available_times, so patients only see the slots a doctor is free.
Should past appointments be kept forever? Yes. Completed appointments are kept (status = 1) as the patient's medical history and for reports such as appointments per month.
Is a prescription tied to an appointment? Yes. Each prescription is written during a specific appointment, so it stores that appointmentId.
MongoDB Collection Design
Collection: prescriptions
json
{
  "_id": "ObjectId('64abc123456')",
  "patientName": "John Smith",
  "appointmentId": 51,
  "medication": "Paracetamol",
  "dosage": "500mg",
  "doctorNotes": "Take 1 tablet every 6 hours.",
  "refillCount": 2,
  "pharmacy": {
    "name": "Walgreens SF",
    "location": "Market Street"
  },
  "tags": ["fever", "short-term"],
  "createdAt": "2026-12-08T10:30:00Z"
}
Why MongoDB for prescriptions
Prescriptions vary a lot: some have one medicine, some have several, some have refill or pharmacy details and some don't. A flexible document handles this without changing a table.
Nested data (pharmacy) and lists (tags) fit naturally in one document.
Design decisions
Full patient object or just an ID? Just an ID (appointmentId) plus the patient's name for display. The full patient record stays in MySQL so it is stored in one place only and never goes out of date.
What if the schema needs to change? New fields (for example followUpDate) can be added to new documents without changing old ones, so the design can grow easily.
What would a chat message look like? A possible future messages collection:
json
{
  "_id": "ObjectId('64def789012')",
  "appointmentId": 51,
  "from": { "role": "patient", "id": 12 },
  "to": { "role": "doctor", "id": 3 },
  "text": "Can I take this medicine after meals?",
  "sentAt": "2026-12-08T11:00:00Z",
  "read": false
}
