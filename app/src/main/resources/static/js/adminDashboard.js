// adminDashboard.js
import { getDoctors, filterDoctors, saveDoctor } from "./services/doctorServices.js";
import { openModal } from "./components/modals.js";
import { createDoctorCard } from "./components/doctorCard.js";

// Open the add doctor modal when the "Add Doctor" button is clicked
const addDoctorBtn = document.getElementById("addDocBtn");
if (addDoctorBtn) {
  addDoctorBtn.addEventListener("click", () => openModal("addDoctor"));
}

// Load all doctor cards once the DOM is ready
document.addEventListener("DOMContentLoaded", () => {
  loadDoctorCards();
});

// Fetch all doctors and display them as cards
function loadDoctorCards() {
  getDoctors()
    .then((doctors) => {
      renderDoctorCards(doctors);
    })
    .catch((error) => {
      console.error("Failed to load doctors:", error);
    });
}

// Attach listeners for filtering doctors
const searchBar = document.getElementById("searchBar");
const filterTime = document.getElementById("filterTime");
const filterSpecialty = document.getElementById("filterSpecialty");

if (searchBar) {
  searchBar.addEventListener("input", filterDoctorsOnChange);
}
if (filterTime) {
  filterTime.addEventListener("change", filterDoctorsOnChange);
}
if (filterSpecialty) {
  filterSpecialty.addEventListener("change", filterDoctorsOnChange);
}

// Filter doctors based on name, available time, and specialty
function filterDoctorsOnChange() {
  const searchValue = searchBar.value.trim();
  const timeValue = filterTime.value;
  const specialtyValue = filterSpecialty.value;

  const name = searchValue.length > 0 ? searchValue : null;
  const time = timeValue.length > 0 ? timeValue : null;
  const specialty = specialtyValue.length > 0 ? specialtyValue : null;

  filterDoctors(name, time, specialty)
    .then((response) => {
      const doctors = response.doctors || [];
      if (doctors.length > 0) {
        renderDoctorCards(doctors);
      } else {
        const contentDiv = document.getElementById("content");
        contentDiv.innerHTML = "";
        contentDiv.innerHTML = "<p>No doctors found with the given filters.</p>";
      }
    })
    .catch((error) => {
      console.error("Failed to filter doctors:", error);
      alert("Something went wrong while filtering doctors.");
    });
}

// Helper to render a list of doctors into the content area
function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");

  if (!contentDiv) {
    console.warn("adminDashboard: Content div not found");
    return;
  }

  contentDiv.innerHTML = "";

  doctors.forEach((doctor) => {
    const card = createDoctorCard(doctor);
    contentDiv.appendChild(card);
  });
}

// Collect modal form values and save a new doctor
window.adminAddDoctor = async function () {
  const name = document.getElementById("doctorName").value;
  const email = document.getElementById("doctorEmail").value;
  const phone = document.getElementById("doctorPhone").value;
  const password = document.getElementById("doctorPassword").value;
  const specialty = document.getElementById("specialization").value;
  const availableTimes = Array.from(
    document.querySelectorAll('input[name="availability"]:checked')
  ).map((checkbox) => checkbox.value);

  const token = localStorage.getItem("token");
  if (!token) {
    alert("Session expired. Please log in again.");
    return;
  }

  const doctor = {
    name,
    email,
    phone,
    password,
    specialty,
    availableTimes,
  };

  try {
    const result = await saveDoctor(doctor, token);
    if (result && result.success) {
      alert(result.message || "Doctor added successfully!");
      const modal = document.getElementById("modal");
      if (modal) modal.style.display = "none";
      window.location.reload();
    } else {
      alert((result && result.message) || "Failed to add doctor.");
    }
  } catch (error) {
    console.error("Error adding doctor:", error);
    alert("An error occurred while adding the doctor.");
  }
};
