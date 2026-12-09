// doctorDashboard.js
// Doctor dashboard: show the doctor's appointments for a date, with search by patient name.

import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";

const tableBody = document.getElementById("patientTableBody");

// Today's date in YYYY-MM-DD (local time, not UTC)
function today() {
  const d = new Date();
  const pad = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

let selectedDate = today();
const token = localStorage.getItem("token");
let patientName = null;

// Search by patient name ("null" tells the backend "no name filter")
document.getElementById("searchBar").addEventListener("input", (e) => {
  const value = e.target.value.trim();
  patientName = value.length > 0 ? value : "null";
  loadAppointments();
});

// "Today's Appointments" button
document.getElementById("todayButton").addEventListener("click", () => {
  selectedDate = today();
  document.getElementById("datePicker").value = selectedDate;
  loadAppointments();
});

// Date picker
document.getElementById("datePicker").addEventListener("change", (e) => {
  selectedDate = e.target.value;
  loadAppointments();
});

// Show a single message row across all 5 columns
function showMessageRow(text) {
  tableBody.innerHTML = `<tr><td colspan="5" class="noPatientRecord">${text}</td></tr>`;
}

// Fetch appointments for selectedDate (+ optional name) and fill the table
async function loadAppointments() {
  try {
    const response = await getAllAppointments(selectedDate, patientName ?? "null", token);
    const appointments = (response && response.appointments) || [];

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
      tableBody.appendChild(createPatientRow(patient, appointment.id, appointment.doctorId));
    });
  } catch (error) {
    console.error("Error :: loadAppointments ::", error);
    showMessageRow("Error loading appointments. Try again later.");
  }
}

// First load: today's appointments
document.addEventListener("DOMContentLoaded", () => {
  if (typeof renderContent === "function") renderContent();
  document.getElementById("datePicker").value = selectedDate;
  loadAppointments();
});
