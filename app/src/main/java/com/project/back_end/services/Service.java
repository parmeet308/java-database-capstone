package com.project.back_end.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Admin;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

/**
 * Shared service: token checks, admin/patient login, doctor filtering,
 * appointment-time validation and patient appointment filtering.
 * (Annotation is fully qualified because this class is itself named "Service".)
 */
@org.springframework.stereotype.Service
public class Service {

    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public Service(TokenService tokenService,
                   AdminRepository adminRepository,
                   DoctorRepository doctorRepository,
                   PatientRepository patientRepository,
                   DoctorService doctorService,
                   PatientService patientService) {
        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    /**
     * Check that a token is valid for a role ("admin", "doctor" or "patient").
     * @return 200 + EMPTY map if valid, 401 + {"error": ...} if invalid or expired.
     */
    public ResponseEntity<Map<String, String>> validateToken(String token, String user) {
        Map<String, String> response = new HashMap<>();
        if (!tokenService.validateToken(token, user)) {
            response.put("error", "Invalid or expired token");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** Admin login: 200 + {"token"} if username and password match, else 401. */
    public ResponseEntity<Map<String, String>> validateAdmin(Admin receivedAdmin) {
        Map<String, String> response = new HashMap<>();
        try {
            Admin admin = adminRepository.findByUsername(receivedAdmin.getUsername());
            if (admin == null || !admin.getPassword().equals(receivedAdmin.getPassword())) {
                response.put("error", "Invalid username or password");
                return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
            }
            response.put("token", tokenService.generateToken(admin.getUsername()));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("error", "Some internal error occurred");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Filter doctors by any combination of name, specialty and time.
     * A value of null, empty or "null" means "no filter". No filters → all doctors.
     */
    public Map<String, Object> filterDoctor(String name, String specialty, String time) {
        boolean n = has(name), s = has(specialty), t = has(time);

        if (n && s && t) return doctorService.filterDoctorsByNameSpecilityandTime(name, specialty, time);
        if (n && s)      return doctorService.filterDoctorByNameAndSpecility(name, specialty);
        if (n && t)      return doctorService.filterDoctorByNameAndTime(name, time);
        if (s && t)      return doctorService.filterDoctorByTimeAndSpecility(specialty, time);
        if (n)           return doctorService.findDoctorByName(name);
        if (s)           return doctorService.filterDoctorBySpecility(specialty);
        if (t)           return doctorService.filterDoctorsByTime(time);

        Map<String, Object> all = new HashMap<>();
        all.put("doctors", doctorService.getDoctors());
        return all;
    }

    /**
     * Is the requested appointment time one of the doctor's free slots on that day?
     * @return 1 = valid, 0 = time not available, -1 = doctor does not exist
     */
    public int validateAppointment(Appointment appointment) {
        if (appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            return -1;
        }
        Optional<Doctor> doctor = doctorRepository.findById(appointment.getDoctor().getId());
        if (doctor.isEmpty()) {
            return -1;
        }
        if (appointment.getAppointmentTime() == null) {
            return 0;
        }

        List<String> freeSlots = doctorService.getDoctorAvailability(
                doctor.get().getId(), appointment.getAppointmentTime().toLocalDate());
        String requestedStart = appointment.getAppointmentTimeOnly().toString(); // e.g. "09:00"

        boolean available = freeSlots.stream()
                .anyMatch(slot -> slot.split("-")[0].trim().equals(requestedStart));
        return available ? 1 : 0;
    }

    /** true if no patient already uses this email or phone (OK to register). */
    public boolean validatePatient(Patient patient) {
        return patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone()) == null;
    }

    /** Patient login: 200 + {"token"} if email and password match, else 401. */
    public ResponseEntity<Map<String, String>> validatePatientLogin(Login login) {
        Map<String, String> response = new HashMap<>();
        try {
            Patient patient = patientRepository.findByEmail(login.getIdentifier());
            if (patient == null || !patient.getPassword().equals(login.getPassword())) {
                response.put("error", "Invalid email or password");
                return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
            }
            response.put("token", tokenService.generateToken(patient.getEmail()));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("error", "Some internal error occurred");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Filter the logged-in patient's appointments by condition ("past"/"future") and/or doctor name.
     * "null" means no filter for either value.
     */
    public ResponseEntity<Map<String, Object>> filterPatient(String condition, String name, String token) {
        Patient patient = patientRepository.findByEmail(tokenService.extractIdentifier(token));
        if (patient == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Patient not found");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }

        boolean c = has(condition), n = has(name);
        if (c && n) return patientService.filterByDoctorAndCondition(condition, name, patient.getId());
        if (c)      return patientService.filterByCondition(condition, patient.getId());
        if (n)      return patientService.filterByDoctor(name, patient.getId());
        return patientService.getPatientAppointment(patient.getId(), token);
    }

    /** True if the value is a real filter (not null, empty or the string "null"). */
    private static boolean has(String value) {
        return value != null && !value.isBlank() && !value.equalsIgnoreCase("null");
    }
}
