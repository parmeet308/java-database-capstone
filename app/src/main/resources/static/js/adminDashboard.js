// adminDashboard.js
// Admin dashboard: list doctors, search/filter them, and add new doctors.

import { openModal } from "./components/modals.js";
import { getDoctors, filterDoctors, saveDoctor } from "./services/doctorServices.js";
import { createDoctorCard } from "./components/doctorCard.js";

// "Add Doctor" button (created by header.js) opens the modal
const addDocBtn = document.getElementById("addDocBtn");
if (addDocBtn) {
  addDocBtn.addEventListener("click", () => openModal("addDoctor"));
}

// Load all doctors when the page opens
document.addEventListener("DOMContentLoaded", loadDoctorCards);

// Search and filters
document.getElementById("searchBar").addEventListener("input", filterDoctorsOnChange);
document.getElementById("filterTime").addEventListener("change", filterDoctorsOnChange);
document.getElementById("filterSpecialty").addEventListener("change", filterDoctorsOnChange);

// Fetch every doctor and show them as cards
async function loadDoctorCards() {
  try {
    const doctors = await getDoctors();
    renderDoctorCards(doctors);
  } catch (error) {
    console.error("Error :: loadDoctorCards ::", error);
  }
}

// Read the search bar and dropdowns, then ask the backend for matching doctors
async function filterDoctorsOnChange() {
  const name = document.getElementById("searchBar").value.trim() || null;
  const time = document.getElementById("filterTime").value || null;
  const specialty = document.getElementById("filterSpecialty").value || null;

  try {
    const { doctors } = await filterDoctors(name, time, specialty);
    if (doctors.length > 0) {
      renderDoctorCards(doctors);
    } else {
      document.getElementById("content").innerHTML =
        "<p class='noPatientRecord'>No doctors found with the given filters.</p>";
    }
  } catch (error) {
    console.error("Error :: filterDoctorsOnChange ::", error);
    alert("An error occurred while filtering doctors.");
  }
}

// Helper: clear the content area and add one card per doctor
export function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");
  contentDiv.innerHTML = "";
  doctors.forEach((doctor) => contentDiv.appendChild(createDoctorCard(doctor)));
}

// Called by the "Save" button in the Add Doctor modal (see modals.js)
window.adminAddDoctor = async function () {
  const name = document.getElementById("doctorName").value.trim();
  const specialty = document.getElementById("specialization").value;
  const email = document.getElementById("doctorEmail").value.trim();
  const password = document.getElementById("doctorPassword").value;
  const phone = document.getElementById("doctorPhone").value.trim();
  const availableTimes = Array.from(
    document.querySelectorAll("input[name='availability']:checked")
  ).map((checkbox) => checkbox.value);

  if (!name || !specialty || !email || !password || !phone) {
    alert("Please fill in all fields.");
    return;
  }

  const token = localStorage.getItem("token");
  if (!token) {
    alert("Session expired. Please log in again.");
    window.location.href = "/";
    return;
  }

  const doctor = { name, specialty, email, password, phone, availableTimes };
  const { success, message } = await saveDoctor(doctor, token);

  if (success) {
    alert(message || "Doctor added successfully!");
    document.getElementById("modal").style.display = "none";
    loadDoctorCards(); // refresh the list
  } else {
    alert(message || "Could not add the doctor.");
  }
};
