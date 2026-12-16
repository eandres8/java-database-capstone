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
