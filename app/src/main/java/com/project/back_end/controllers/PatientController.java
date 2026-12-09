package com.project.back_end.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Patient;
import com.project.back_end.services.PatientService;
import com.project.back_end.services.Service;

import jakarta.validation.Valid;

/** Patient REST API. Base path: /patient */
@RestController
@RequestMapping("/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private Service service;

    /** GET /patient/{token} → {"patient": {...}} */
    @GetMapping("/{token}")
    public ResponseEntity<Map<String, Object>> getPatient(@PathVariable String token) {
        ResponseEntity<Map<String, Object>> denied = checkToken(token, "patient");
        if (denied != null) return denied;
        return patientService.getPatientDetails(token);
    }

    /** POST /patient (signup) → 201 / 409 / 500 with {"message"} */
    @PostMapping
    public ResponseEntity<Map<String, String>> createPatient(@Valid @RequestBody Patient patient) {
        Map<String, String> response = new HashMap<>();
        if (!service.validatePatient(patient)) {
            response.put("message", "Patient with email id or phone no already exist");
            return new ResponseEntity<>(response, HttpStatus.CONFLICT);
        }
        if (patientService.createPatient(patient) == 1) {
            response.put("message", "Signup successful");
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }
        response.put("message", "Internal server error");
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /** POST /patient/login  {email|identifier, password} → 200 {"token"} or 401 */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Login login) {
        return service.validatePatientLogin(login);
    }

    /**
     * GET /patient/{id}/{user}/{token} → {"appointments": [...]}
     * user = "patient" (own appointments) or "doctor" (viewing a patient's record).
     */
    @GetMapping("/{id}/{user}/{token}")
    public ResponseEntity<Map<String, Object>> getPatientAppointment(@PathVariable Long id,
                                                                     @PathVariable String user,
                                                                     @PathVariable String token) {
        ResponseEntity<Map<String, Object>> denied = checkToken(token, user);
        if (denied != null) return denied;
        if ("doctor".equals(user)) {
            return patientService.getAppointmentsForDoctorView(id);
        }
        return patientService.getPatientAppointment(id, token);
    }

    /** GET /patient/filter/{condition}/{name}/{token} → {"appointments": [...]} ("null" = no filter) */
    @GetMapping("/filter/{condition}/{name}/{token}")
    public ResponseEntity<Map<String, Object>> filterPatientAppointment(@PathVariable String condition,
                                                                        @PathVariable String name,
                                                                        @PathVariable String token) {
        ResponseEntity<Map<String, Object>> denied = checkToken(token, "patient");
        if (denied != null) return denied;
        return service.filterPatient(condition, name, token);
    }

    /** null if the token is valid; otherwise the 401 response to return. */
    private ResponseEntity<Map<String, Object>> checkToken(String token, String user) {
        ResponseEntity<Map<String, String>> check = service.validateToken(token, user);
        if (check.getBody().isEmpty()) return null;
        return new ResponseEntity<>(new HashMap<>(check.getBody()), check.getStatusCode());
    }
}
