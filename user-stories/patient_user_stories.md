# Patient User Stories

## 1. Browse Doctors Without Logging In

**Title:**
_As a patient, I want to view a list of doctors without logging in, so that I can explore my options before registering._

**Acceptance Criteria:**
1. The doctor list is accessible without an account or session.
2. Each doctor entry shows the name, specialization, and available time slots.
3. Trying to book without being logged in prompts the visitor to sign up or log in.
4. A message is shown when there are no doctors to display.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Private data, such as doctor passwords or patient information, must never be exposed in this view.

---

## 2. Patient Sign Up

**Title:**
_As a patient, I want to sign up using my email and password, so that I can book appointments._

**Acceptance Criteria:**
1. The sign-up form requires at least an email and a password, plus the basic data needed for the patient profile.
2. The email format and the password rules are validated before creating the account.
3. An email that is already registered is rejected with a clear message.
4. On success, the patient receives a confirmation and can log in.

**Priority:** High
**Story Points:** 3
**Notes:**
- Passwords must not be stored or logged in plain text.
- Emails should be compared without case sensitivity.

---

## 3. Patient Login

**Title:**
_As a patient, I want to log into the portal, so that I can manage my bookings._

**Acceptance Criteria:**
1. Valid email and password give access to the patient dashboard.
2. Invalid credentials show a generic error message and do not grant access.
3. A logged-in patient can only see and manage their own appointments.

**Priority:** High
**Story Points:** 3
**Notes:**
- The error message must not reveal whether the email is registered.
- An expired session asks the patient to log in again.

---

## 4. Patient Logout

**Title:**
_As a patient, I want to log out of the portal, so that I can secure my account._

**Acceptance Criteria:**
1. A logout option is visible on every page of the logged-in patient area.
2. Logging out ends the session and removes the authentication token from the browser.
3. After logout, the patient is redirected to a public page.
4. Private pages are not accessible after logout, including through the back button.

**Priority:** High
**Story Points:** 1
**Notes:**
- This matters especially on shared or public devices.

---

## 5. Book an Appointment

**Title:**
_As a patient, I want to log in and book an hour-long appointment, so that I can consult with a doctor._

**Acceptance Criteria:**
1. Only logged-in patients can book an appointment.
2. The patient can choose a doctor, a date, and one of the doctor's available one-hour slots.
3. Past dates, unavailable slots, and already booked slots cannot be selected.
4. On success, a confirmation is shown, the appointment appears in the patient's upcoming list, and the slot is no longer available.

**Priority:** High
**Story Points:** 8
**Notes:**
- If two patients try to book the same slot at the same time, only one booking succeeds.
- A patient should not be able to hold two appointments that overlap.

---

## 6. View Upcoming Appointments

**Title:**
_As a patient, I want to view my upcoming appointments, so that I can prepare accordingly._

**Acceptance Criteria:**
1. The list shows only the logged-in patient's future appointments.
2. Each entry shows the doctor's name, specialization, date, and time.
3. Appointments are sorted from the nearest to the farthest date.
4. A message is shown when there are no upcoming appointments.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Past appointments are excluded from this view.
