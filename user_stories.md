# User Stories – Smart Clinic Management System

## User Story Template

**Title:**
_As a [user role], I want [feature/goal], so that [reason]._

**Acceptance Criteria:**
1. [Criteria 1]
2. [Criteria 2]
3. [Criteria 3]

**Priority:** [High/Medium/Low]
**Story Points:** [Estimated Effort in Points]
**Notes:**
- [Additional information or edge cases]

---

# Admin User Stories

## Admin Story 1: Log in

**Title:**
_As an admin, I want to log into the portal with my username and password, so that I can manage the platform securely._

**Acceptance Criteria:**
1. The admin can enter a username and password on the login page.
2. Correct details take the admin to the Admin Dashboard.
3. Wrong details show an error message.

**Priority:** High
**Story Points:** 3
**Notes:**
- Login must issue a JWT token for secure access.

---

## Admin Story 2: Log out

**Title:**
_As an admin, I want to log out of the portal, so that the system stays protected when I'm not using it._

**Acceptance Criteria:**
1. A logout button is visible on the dashboard.
2. Clicking logout ends the session and removes the token.
3. The admin is taken back to the login page.

**Priority:** High
**Story Points:** 1
**Notes:**
- After logout, admin pages must not open without logging in again.

---

## Admin Story 3: Add a doctor

**Title:**
_As an admin, I want to add doctors to the portal, so that patients can find and book them._

**Acceptance Criteria:**
1. The admin can open an "Add Doctor" form.
2. The form takes name, specialty, email, phone, password and available times.
3. The new doctor appears in the doctor list after saving.

**Priority:** High
**Story Points:** 3
**Notes:**
- Email must be unique. Required fields must be validated.

---

## Admin Story 4: Delete a doctor

**Title:**
_As an admin, I want to delete a doctor's profile from the portal, so that only active doctors are shown._

**Acceptance Criteria:**
1. Each doctor card has a delete option.
2. The system asks for confirmation before deleting.
3. The doctor no longer appears in the list after deletion.

**Priority:** Medium
**Story Points:** 2
**Notes:**
- Decide what happens to the doctor's existing appointments.

---

## Admin Story 5: Monthly appointment report

**Title:**
_As an admin, I want to run a stored procedure in the MySQL CLI to get the number of appointments per month, so that I can track usage statistics._

**Acceptance Criteria:**
1. A stored procedure exists that returns appointment counts by month.
2. The admin can run it with a `CALL` statement.
3. The results show the month and the number of appointments.

**Priority:** Medium
**Story Points:** 2
**Notes:**
- Linked to the stored procedures task in Module 3.

---

# Patient User Stories

## Patient Story 1: Browse doctors without logging in

**Title:**
_As a patient, I want to view a list of doctors without logging in, so that I can explore my options before registering._

**Acceptance Criteria:**
1. The doctor list is visible on the home page without logging in.
2. Each doctor shows name, specialty and available times.
3. Trying to book asks the patient to log in or sign up.

**Priority:** High
**Story Points:** 2
**Notes:**
- Search and filter by name or specialty would be useful.

---

## Patient Story 2: Sign up

**Title:**
_As a patient, I want to sign up with my email and password, so that I can book appointments._

**Acceptance Criteria:**
1. The sign-up form takes name, email, password, phone and address.
2. Email must be unique and in a valid format.
3. A success message is shown after signing up.

**Priority:** High
**Story Points:** 3
**Notes:**
- Passwords must be stored securely.

---

## Patient Story 3: Log in

**Title:**
_As a patient, I want to log into the portal, so that I can manage my bookings._

**Acceptance Criteria:**
1. The patient can log in with email and password.
2. Correct details take the patient to the Patient Dashboard.
3. Wrong details show an error message.

**Priority:** High
**Story Points:** 2
**Notes:**
- Uses JWT authentication.

---

## Patient Story 4: Log out

**Title:**
_As a patient, I want to log out of the portal, so that my account stays secure._

**Acceptance Criteria:**
1. A logout button is available on the patient pages.
2. Logout removes the token and ends the session.
3. The patient is taken back to the home page.

**Priority:** High
**Story Points:** 1
**Notes:**
- Important on shared computers.

---

## Patient Story 5: Book an appointment

**Title:**
_As a patient, I want to log in and book an hour-long appointment, so that I can consult with a doctor._

**Acceptance Criteria:**
1. The patient can choose a doctor, a date and an available time slot.
2. The appointment lasts one hour.
3. The system blocks booking a slot that is already taken.

**Priority:** High
**Story Points:** 5
**Notes:**
- Appointment date must be in the future.

---

## Patient Story 6: View upcoming appointments

**Title:**
_As a patient, I want to view my upcoming appointments, so that I can prepare for them._

**Acceptance Criteria:**
1. The patient can see a list of their upcoming appointments.
2. Each shows the doctor's name, date and time.
3. Only the logged-in patient's appointments are shown.

**Priority:** Medium
**Story Points:** 2
**Notes:**
- Past appointments could be shown in a separate list.

---

# Doctor User Stories

## Doctor Story 1: Log in

**Title:**
_As a doctor, I want to log into the portal, so that I can manage my appointments._

**Acceptance Criteria:**
1. The doctor can log in with email and password.
2. Correct details take the doctor to the Doctor Dashboard.
3. Wrong details show an error message.

**Priority:** High
**Story Points:** 2
**Notes:**
- Uses JWT authentication with the doctor role.

---

## Doctor Story 2: Log out

**Title:**
_As a doctor, I want to log out of the portal, so that patient data stays protected._

**Acceptance Criteria:**
1. A logout button is visible on the Doctor Dashboard.
2. Logout removes the token and ends the session.
3. Doctor pages can't be opened again without logging in.

**Priority:** High
**Story Points:** 1
**Notes:**
- Protects sensitive patient information.

---

## Doctor Story 3: View appointment calendar

**Title:**
_As a doctor, I want to view my appointment calendar, so that I can stay organized._

**Acceptance Criteria:**
1. The doctor can see appointments for a chosen date.
2. Each appointment shows the patient's name and time.
3. The doctor only sees their own appointments.

**Priority:** High
**Story Points:** 3
**Notes:**
- Default view is today's appointments.

---

## Doctor Story 4: Mark unavailability

**Title:**
_As a doctor, I want to mark my unavailability, so that patients only see the time slots I'm free._

**Acceptance Criteria:**
1. The doctor can set or remove available time slots.
2. Unavailable slots are not shown to patients.
3. Changes are saved immediately.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Already-booked slots should not be removable without a warning.

---

## Doctor Story 5: Update profile

**Title:**
_As a doctor, I want to update my profile with my specialization and contact information, so that patients have up-to-date information._

**Acceptance Criteria:**
1. The doctor can edit specialty, phone and other profile details.
2. Changes are validated before saving.
3. The updated details appear in the doctor list.

**Priority:** Low
**Story Points:** 2
**Notes:**
- Email may be locked because it is used for login.

---

## Doctor Story 6: View patient details

**Title:**
_As a doctor, I want to view patient details for upcoming appointments, so that I can be prepared._

**Acceptance Criteria:**
1. The doctor can open a patient's details from an appointment.
2. Details include name, contact information and past prescriptions.
3. Only patients with appointments with that doctor can be viewed.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Prescriptions come from MongoDB.
