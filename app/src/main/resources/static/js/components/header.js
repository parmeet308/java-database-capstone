// header.js
// Renders the header at the top of every page. What it shows depends on
// the user's role (admin, doctor, patient, loggedPatient) stored in localStorage.

function renderHeader() {
  const headerDiv = document.getElementById("header");
  if (!headerDiv) return; // page has no header placeholder

  const logoHtml = `
    <div class="logo-section">
      <img src="../assets/images/logo/logo.png" alt="Hospital CMS Logo" class="logo-img">
      <span class="logo-title">Hospital CMS</span>
    </div>`;

  // 1. On the home page (role selection) start a fresh session: logo only.
  if (window.location.pathname.endsWith("/")) {
    localStorage.removeItem("userRole");
    localStorage.removeItem("token");
    headerDiv.innerHTML = `<header class="header">${logoHtml}</header>`;
    return;
  }

  // 2. Read the current session.
  const role = localStorage.getItem("userRole");
  const token = localStorage.getItem("token");

  // 3. Roles that need a login must have a token.
  if ((role === "loggedPatient" || role === "admin" || role === "doctor") && !token) {
    localStorage.removeItem("userRole");
    alert("Session expired or invalid login. Please log in again.");
    window.location.href = "/";
    return;
  }

  // 4. Build the role-specific navigation.
  let headerContent = `<header class="header">${logoHtml}<nav>`;

  if (role === "admin") {
    headerContent += `
      <button id="addDocBtn" class="adminBtn">Add Doctor</button>
      <a href="#" onclick="logout()">Logout</a>`;
  } else if (role === "doctor") {
    headerContent += `
      <button id="doctorHome" class="adminBtn" onclick="selectRole('doctor')">Home</button>
      <a href="#" onclick="logout()">Logout</a>`;
  } else if (role === "patient") {
    headerContent += `
      <button id="patientLogin" class="adminBtn">Login</button>
      <button id="patientSignup" class="adminBtn">Sign Up</button>`;
  } else if (role === "loggedPatient") {
    headerContent += `
      <button id="home" class="adminBtn" onclick="window.location.href='/pages/loggedPatientDashboard.html'">Home</button>
      <button id="patientAppointments" class="adminBtn" onclick="window.location.href='/pages/patientAppointments.html'">Appointments</button>
      <a href="#" onclick="logoutPatient()">Logout</a>`;
  }

  // 5. Close the header and insert it into the page.
  headerContent += `</nav></header>`;
  headerDiv.innerHTML = headerContent;

  // 6. The buttons were just created, so attach their click handlers now.
  attachHeaderButtonListeners();
}

// Attach click handlers to header buttons that exist for the current role.
// openModal lives in components/modals.js (an ES module). Pages that import it
// (adminDashboard.js, patientDashboard.js) also attach their own handlers;
// this only adds one when openModal has been made global.
function attachHeaderButtonListeners() {
  const open = (type) => {
    if (typeof window.openModal === "function") window.openModal(type);
  };

  const buttons = {
    addDocBtn: "addDoctor",
    patientLogin: "patientLogin",
    patientSignup: "patientSignup",
  };

  Object.entries(buttons).forEach(([id, modalType]) => {
    const btn = document.getElementById(id);
    if (btn) btn.addEventListener("click", () => open(modalType));
  });
}

// Admin / doctor logout: clear the session and go back to role selection.
function logout() {
  localStorage.removeItem("token");
  localStorage.removeItem("userRole");
  window.location.href = "/";
}

// Patient logout: keep the "patient" role so Login / Sign Up show again.
function logoutPatient() {
  localStorage.removeItem("token");
  localStorage.setItem("userRole", "patient");
  window.location.href = "/pages/patientDashboard.html";
}

renderHeader();
