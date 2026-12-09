// doctorCard.js
// Builds one doctor card for the admin and patient dashboards.
// The buttons on the card depend on the user's role.

import { showBookingOverlay } from "../loggedPatient.js";
import { deleteDoctor } from "../services/doctorServices.js";
import { getPatientData } from "../services/patientServices.js";

export function createDoctorCard(doctor) {
  // Main card container
  const card = document.createElement("div");
  card.classList.add("doctor-card");

  // Current role decides which buttons to show
  const role = localStorage.getItem("userRole");

  // ---------- Doctor information ----------
  const infoDiv = document.createElement("div");
  infoDiv.classList.add("doctor-info");

  const name = document.createElement("h3");
  name.textContent = doctor.name;

  const specialization = document.createElement("p");
  specialization.textContent = `Specialty: ${doctor.specialty}`;

  const email = document.createElement("p");
  email.textContent = `Email: ${doctor.email}`;

  const availability = document.createElement("p");
  const times = doctor.availableTimes || [];
  availability.textContent = `Available: ${times.length ? times.join(", ") : "Not available"}`;

  infoDiv.appendChild(name);
  infoDiv.appendChild(specialization);
  infoDiv.appendChild(email);
  infoDiv.appendChild(availability);

  // ---------- Action buttons ----------
  const actionsDiv = document.createElement("div");
  actionsDiv.classList.add("card-actions");

  if (role === "admin") {
    // Admin: delete the doctor
    const removeBtn = document.createElement("button");
    removeBtn.textContent = "Delete";

    removeBtn.addEventListener("click", async () => {
      if (!confirm(`Delete ${doctor.name}?`)) return;

      const token = localStorage.getItem("token");
      if (!token) {
        alert("Session expired. Please log in again.");
        window.location.href = "/";
        return;
      }

      const { success, message } = await deleteDoctor(doctor.id, token);
      alert(message || (success ? "Doctor deleted." : "Could not delete doctor."));
      if (success) card.remove();
    });

    actionsDiv.appendChild(removeBtn);

  } else if (role === "patient") {
    // Patient who is not logged in: must log in first
    const bookNow = document.createElement("button");
    bookNow.textContent = "Book Now";
    bookNow.addEventListener("click", () => {
      alert("Patient needs to login first.");
    });
    actionsDiv.appendChild(bookNow);

  } else if (role === "loggedPatient") {
    // Logged-in patient: open the booking overlay
    const bookNow = document.createElement("button");
    bookNow.textContent = "Book Now";
    bookNow.addEventListener("click", async (e) => {
      const token = localStorage.getItem("token");
      if (!token) {
        window.location.href = "/pages/patientDashboard.html";
        return;
      }
      const patientData = await getPatientData(token);
      showBookingOverlay(e, doctor, patientData);
    });
    actionsDiv.appendChild(bookNow);
  }

  // ---------- Final assembly ----------
  card.appendChild(infoDiv);
  card.appendChild(actionsDiv);
  return card;
}
