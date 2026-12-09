// index.js
// Role selection page: opens the Admin/Doctor login modals and sends the login requests.

import { openModal } from "../components/modals.js";
import { API_BASE_URL } from "../config/config.js";

const ADMIN_API = API_BASE_URL + "/admin";
const DOCTOR_API = API_BASE_URL + "/doctor/login";

// Attach the role buttons once the page has loaded
window.onload = function () {
  const adminBtn = document.getElementById("adminLogin");
  if (adminBtn) {
    adminBtn.addEventListener("click", () => openModal("adminLogin"));
  }

  const doctorBtn = document.getElementById("doctorLogin");
  if (doctorBtn) {
    doctorBtn.addEventListener("click", () => openModal("doctorLogin"));
  }
};

// Called by the "Login" button in the Admin login modal (see modals.js)
window.adminLoginHandler = async function () {
  try {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;
    if (!username || !password) {
      alert("Please enter your username and password.");
      return;
    }

    const admin = { username, password };
    const response = await fetch(ADMIN_API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(admin),
    });

    if (response.ok) {
      const result = await response.json();
      localStorage.setItem("token", result.token);
      selectRole("admin"); // saves the role and opens /adminDashboard/{token}
    } else {
      alert("Invalid credentials!");
    }
  } catch (error) {
    console.error("Error :: adminLoginHandler ::", error);
    alert("Something went wrong. Please try again.");
  }
};

// Called by the "Login" button in the Doctor login modal (see modals.js)
window.doctorLoginHandler = async function () {
  try {
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    if (!email || !password) {
      alert("Please enter your email and password.");
      return;
    }

    const doctor = { email, password };
    const response = await fetch(DOCTOR_API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(doctor),
    });

    if (response.ok) {
      const result = await response.json();
      localStorage.setItem("token", result.token);
      selectRole("doctor"); // saves the role and opens /doctorDashboard/{token}
    } else {
      alert("Invalid credentials!");
    }
  } catch (error) {
    console.error("Error :: doctorLoginHandler ::", error);
    alert("Something went wrong. Please try again.");
  }
};
