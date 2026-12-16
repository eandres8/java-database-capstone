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
