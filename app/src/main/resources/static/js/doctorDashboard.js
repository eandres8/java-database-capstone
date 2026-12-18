// doctorDashboard.js
import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";

// Table body where patient rows will be added
const tableBody = document.getElementById("patientTableBody");

// Fecha local en formato YYYY-MM-DD (toISOString usaría UTC y puede desfasar el día)
function getToday() {
  const now = new Date();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  return `${now.getFullYear()}-${month}-${day}`;
}

let selectedDate = getToday();
const token = localStorage.getItem("token");
let patientName = null;

const searchBar = document.getElementById("searchBar");
const todayButton = document.getElementById("todayButton");
const datePicker = document.getElementById("datePicker");

// Filter by patient name on each keystroke
if (searchBar) {
  searchBar.addEventListener("input", () => {
    const value = searchBar.value.trim();
    // El backend espera la cadena "null" cuando no hay filtro
    patientName = value !== "" ? value : "null";
    loadAppointments();
  });
}

// "Today" button
if (todayButton) {
  todayButton.addEventListener("click", () => {
    selectedDate = getToday();
    if (datePicker) datePicker.value = selectedDate;
    loadAppointments();
  });
}

// Date picker
if (datePicker) {
  datePicker.value = selectedDate;
  datePicker.addEventListener("change", () => {
    if (!datePicker.value) return;
    selectedDate = datePicker.value;
    loadAppointments();
  });
}

function showMessageRow(message) {
  tableBody.innerHTML = "";
  const tr = document.createElement("tr");
  const td = document.createElement("td");
  td.colSpan = 5;
  td.className = "noPatientRecord";
  td.textContent = message;
  tr.appendChild(td);
  tableBody.appendChild(tr);
}

async function loadAppointments() {
  try {
    const response = await getAllAppointments(selectedDate, patientName ?? "null", token);
    // El backend devuelve { appointments: [...] }; se tolera también un arreglo directo
    const appointments = Array.isArray(response) ? response : response?.appointments ?? [];

    tableBody.innerHTML = "";

    if (appointments.length === 0) {
      showMessageRow("No Appointments found for today.");
      return;
    }

    appointments.forEach((appointment) => {
      const patient = {
        id: appointment.patientId,
        name: appointment.patientName,
        phone: appointment.patientPhone,
        email: appointment.patientEmail,
      };
      const row = createPatientRow(patient, appointment.id, appointment.doctorId);
      tableBody.appendChild(row);
    });
  } catch (error) {
    console.error("Error loading appointments:", error);
    showMessageRow("Error loading appointments. Try again later.");
  }
}

document.addEventListener("DOMContentLoaded", () => {
  if (typeof renderContent === "function") renderContent();
  loadAppointments();
});
