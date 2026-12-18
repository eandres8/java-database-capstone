import { openModal } from "../components/modals.js";
import { API_BASE_URL } from "../config/config.js";

const ADMIN_API = `${API_BASE_URL}/admin/login`;
const DOCTOR_API = `${API_BASE_URL}/doctor/login`;

function setupRoleButtons() {
  const adminLogin = document.getElementById("adminLogin");
  const doctorLogin = document.getElementById("doctorLogin");

  if (adminLogin) {
    adminLogin.addEventListener("click", () => openModal("adminLogin"));
  }

  if (doctorLogin) {
    doctorLogin.addEventListener("click", () => openModal("doctorLogin"));
  }
}

if (document.readyState === "loading") {
  document.addEventListener("DOMContentLoaded", setupRoleButtons);
} else {
  setupRoleButtons();
}

async function errorMessage(response) {
  try {
    const data = await response.json();
    if (data && data.message) return data.message;
  } catch (e) {
    // body was not JSON
  }
  return "Invalid credentials. Please try again.";
}

window.adminLoginHandler = async function () {
  // Step 1: Get the entered username and password from the input fields
  const username = document.getElementById("username").value;
  const password = document.getElementById("password").value;

  // Step 2: Create an admin object with these credentials
  const admin = { username, password };

  try {
    // Step 3: Send a POST request to the ADMIN_API endpoint
    const response = await fetch(ADMIN_API, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(admin),
    });

    // Step 4: If the response is successful, store the token and select the role
    if (response.ok) {
      const data = await response.json();
      localStorage.setItem("token", data.token);
      selectRole("admin");
    } else {
      // Step 5: Show an alert with an error message
      alert(await errorMessage(response));
    }
  } catch (error) {
    // Step 6: Handle network or server errors
    console.error("Error during admin login:", error);
    alert("Something went wrong. Please try again later.");
  }
};

window.doctorLoginHandler = async function () {
  // Step 1: Get the entered email and password from the input fields
  const email = document.getElementById("email").value;
  const password = document.getElementById("password").value;

  // Step 2: Create a doctor object with these credentials
  const doctor = { email, password };

  try {
    // Step 3: Send a POST request to the DOCTOR_API endpoint
    const response = await fetch(DOCTOR_API, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(doctor),
    });

    // Step 4: If login is successful, store the token and select the role
    if (response.ok) {
      const data = await response.json();
      localStorage.setItem("token", data.token);
      selectRole("doctor");
    } else {
      // Step 5: Show an alert for invalid credentials
      alert(await errorMessage(response));
    }
  } catch (error) {
    // Step 6: Handle errors gracefully
    console.error("Error during doctor login:", error);
    alert("Something went wrong. Please try again later.");
  }
};
