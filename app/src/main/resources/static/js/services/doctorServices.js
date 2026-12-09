// doctorServices.js
// All API calls related to doctors. Pages import these functions instead of calling fetch() themselves.

import { API_BASE_URL } from "../config/config.js";

const DOCTOR_API = API_BASE_URL + "/doctor";

// GET /doctor → list of all doctors
export async function getDoctors() {
  try {
    const response = await fetch(DOCTOR_API);
    const data = await response.json();
    return data.doctors || [];
  } catch (error) {
    console.error("Error :: getDoctors ::", error);
    return []; // never break the page
  }
}

// DELETE /doctor/{id}/{token} → remove a doctor (admin only)
export async function deleteDoctor(id, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${id}/${token}`, { method: "DELETE" });
    const data = await response.json();
    return { success: response.ok, message: data.message || "" };
  } catch (error) {
    console.error("Error :: deleteDoctor ::", error);
    return { success: false, message: "Could not delete the doctor. Please try again." };
  }
}

// POST /doctor/{token} → add a new doctor (admin only)
export async function saveDoctor(doctor, token) {
  try {
    const response = await fetch(`${DOCTOR_API}/${token}`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(doctor),
    });
    const data = await response.json();
    return { success: response.ok, message: data.message || "" };
  } catch (error) {
    console.error("Error :: saveDoctor ::", error);
    return { success: false, message: "Could not save the doctor. Please try again." };
  }
}

// GET /doctor/filter/{name}/{time}/{specialty} → doctors matching the filters.
// Empty filters are sent as "null" so the URL always has three parts.
export async function filterDoctors(name, time, specialty) {
  const part = (value) => encodeURIComponent(value && String(value).trim() ? value : "null");
  try {
    const response = await fetch(`${DOCTOR_API}/filter/${part(name)}/${part(time)}/${part(specialty)}`);
    if (response.ok) {
      const data = await response.json();
      return { doctors: data.doctors || [] };
    }
    console.error("Error :: filterDoctors ::", response.status, response.statusText);
    return { doctors: [] };
  } catch (error) {
    console.error("Error :: filterDoctors ::", error);
    alert("Something went wrong while filtering doctors.");
    return { doctors: [] };
  }
}
