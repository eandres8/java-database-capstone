# Admin User Stories

## 1. Admin Login

**Title:**
_As an admin, I want to log into the portal with my username and password, so that I can manage the platform securely._

**Acceptance Criteria:**
1. The login form requires both a username and a password.
2. Valid credentials redirect the admin to the Admin Dashboard.
3. Invalid credentials show a generic error message and do not grant access.
4. Admin pages and actions are rejected for users without a valid admin session.

**Priority:** High
**Story Points:** 3
**Notes:**
- The error message must not reveal whether the username or the password was wrong.
- Passwords must not be stored or logged in plain text.

---

## 2. Admin Logout

**Title:**
_As an admin, I want to log out of the portal, so that I can protect system access._

**Acceptance Criteria:**
1. A logout option is visible on every admin page.
2. Logging out ends the session and removes the authentication token from the browser.
3. After logout, the admin is redirected to the home page.
4. Using the back button or a direct URL after logout does not give access to admin pages.

**Priority:** High
**Story Points:** 1
**Notes:**
- An expired session should behave the same way as a logout and ask the admin to log in again.

---

## 3. Add Doctor

**Title:**
_As an admin, I want to add doctors to the portal, so that patients can find them and book appointments._

**Acceptance Criteria:**
1. The admin can enter the doctor's name, specialization, email, password, phone number, and available time slots.
2. Required fields and the email and phone formats are validated before saving.
3. A doctor with an email that is already registered cannot be added.
4. On success, a confirmation is shown and the new doctor appears in the doctor list.

**Priority:** High
**Story Points:** 5
**Notes:**
- Only authenticated admins can add doctors.
- If saving fails, the form keeps the entered data so it can be corrected.

---

## 4. Delete Doctor Profile

**Title:**
_As an admin, I want to delete a doctor's profile from the portal, so that patients only see doctors who are currently available._

**Acceptance Criteria:**
1. Each doctor in the admin list has a delete option.
2. The system asks for confirmation before deleting.
3. After deletion, the doctor no longer appears in any list or search and cannot log in.
4. A success or error message is shown after the action.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- If the doctor has upcoming appointments, the admin must be warned, and those appointments must not be left without a valid doctor.
- Deleting a doctor who no longer exists returns a clear "not found" message.

---

## 5. Monthly Appointment Statistics

**Title:**
_As an admin, I want to run a stored procedure in the MySQL CLI that returns the number of appointments per month, so that I can track usage statistics._

**Acceptance Criteria:**
1. A stored procedure exists in the MySQL database and can be executed with `CALL` from the MySQL CLI.
2. The result lists each month, including its year, with the total number of appointments.
3. Results are sorted chronologically.
4. The counts match the appointment records stored in the database.

**Priority:** Low
**Story Points:** 3
**Notes:**
- Grouping by year and month prevents mixing the same month from different years.
- Consider an optional year parameter to filter the report.
- Running it with no appointments returns an empty result, not an error.

# Doctor User Stories

## 1. Doctor Login

**Title:**
_As a doctor, I want to log into the portal, so that I can manage my appointments._

**Acceptance Criteria:**
1. Valid credentials give access to the Doctor Dashboard.
2. Invalid credentials show a generic error message and do not grant access.
3. A logged-in doctor can only access their own appointments and their own patients' information.

**Priority:** High
**Story Points:** 3
**Notes:**
- Doctor accounts are created by the admin, so there is no doctor self-registration.
- A deleted doctor account can no longer log in.

---

## 2. Doctor Logout

**Title:**
_As a doctor, I want to log out of the portal, so that I can protect my data._

**Acceptance Criteria:**
1. A logout option is visible on every doctor page.
2. Logging out ends the session and removes the authentication token from the browser.
3. After logout, doctor pages are not accessible through the back button or a direct URL.

**Priority:** High
**Story Points:** 1
**Notes:**
- An expired session asks the doctor to log in again.

---

## 3. View Appointment Calendar

**Title:**
_As a doctor, I want to view my appointment calendar, so that I can stay organized._

**Acceptance Criteria:**
1. The calendar shows only the logged-in doctor's appointments.
2. Each appointment shows the date, time, and patient name.
3. The doctor can select a date to see the appointments for that day.
4. A message is shown when there are no appointments for the selected date.

**Priority:** High
**Story Points:** 5
**Notes:**
- Today's appointments are shown by default.
- New and cancelled bookings are reflected when the calendar is reloaded.

---

## 4. Mark Unavailability

**Title:**
_As a doctor, I want to mark my unavailability, so that patients only see the available slots._

**Acceptance Criteria:**
1. The doctor can mark specific dates or time slots as unavailable.
2. Unavailable slots are not offered to patients for booking.
3. The doctor can remove an unavailability mark to make the slot available again.
4. A confirmation is shown when the changes are saved.

**Priority:** Medium
**Story Points:** 5
**Notes:**
- A slot with an existing appointment cannot be marked unavailable without warning the doctor first.
- Past dates cannot be modified.

---

## 5. Update Profile

**Title:**
_As a doctor, I want to update my profile with my specialization and contact information, so that patients have up-to-date information._

**Acceptance Criteria:**
1. The doctor can edit their specialization, email, and phone number.
2. Required fields and the email and phone formats are validated before saving.
3. An email that belongs to another account is rejected.
4. Saved changes are visible to patients in the doctor list.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- A doctor can only edit their own profile.

---

## 6. View Patient Details

**Title:**
_As a doctor, I want to view the patient details for my upcoming appointments, so that I can be prepared._

**Acceptance Criteria:**
1. Each upcoming appointment gives access to the patient's details.
2. The details include at least the patient's name and contact information.
3. A doctor can only see the details of patients who have an appointment with them.

**Priority:** Medium
**Story Points:** 3
**Notes:**
- Patient data is sensitive and must only be available to authenticated, authorized doctors.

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
