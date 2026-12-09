package com.project.back_end.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.PatientRepository;

/** Business logic for patients: signup, details and appointment history. */
@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public PatientService(PatientRepository patientRepository,
                          AppointmentRepository appointmentRepository,
                          TokenService tokenService) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    /** 1 = saved, 0 = error. */
    public int createPatient(Patient patient) {
        try {
            patientRepository.save(patient);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * The logged-in patient's own appointments.
     * Returns 401 if the id in the URL is not the patient in the token.
     */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getPatientAppointment(Long id, String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            Patient patient = patientRepository.findByEmail(tokenService.extractIdentifier(token));
            if (patient == null || !patient.getId().equals(id)) {
                response.put("error", "Unauthorized");
                return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
            }
            response.put("appointments", toDTOs(appointmentRepository.findByPatientId(id)));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("error", "Internal server error");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /** A patient's appointment history, for a doctor viewing the patient record (token checked by the controller). */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> getAppointmentsForDoctorView(Long patientId) {
        Map<String, Object> response = new HashMap<>();
        response.put("appointments", toDTOs(appointmentRepository.findByPatientId(patientId)));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** "past" → completed (status 1), "future" → scheduled (status 0). */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByCondition(String condition, Long id) {
        Map<String, Object> response = new HashMap<>();
        Integer status = statusFor(condition);
        if (status == null) {
            response.put("error", "Condition must be 'past' or 'future'");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        response.put("appointments",
                toDTOs(appointmentRepository.findByPatient_IdAndStatusOrderByAppointmentTimeAsc(id, status)));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** Appointments with doctors whose name contains the text. */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByDoctor(String name, Long patientId) {
        Map<String, Object> response = new HashMap<>();
        response.put("appointments", toDTOs(appointmentRepository.filterByDoctorNameAndPatientId(name, patientId)));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** Doctor name + past/future together. */
    @Transactional(readOnly = true)
    public ResponseEntity<Map<String, Object>> filterByDoctorAndCondition(String condition, String name, long patientId) {
        Map<String, Object> response = new HashMap<>();
        Integer status = statusFor(condition);
        if (status == null) {
            response.put("error", "Condition must be 'past' or 'future'");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        response.put("appointments",
                toDTOs(appointmentRepository.filterByDoctorNameAndPatientIdAndStatus(name, patientId, status)));
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** The patient in the token: {"patient": {...}} (password is hidden by @JsonProperty WRITE_ONLY). */
    public ResponseEntity<Map<String, Object>> getPatientDetails(String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            Patient patient = patientRepository.findByEmail(tokenService.extractIdentifier(token));
            if (patient == null) {
                response.put("error", "Patient not found");
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
            response.put("patient", patient);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("error", "Internal server error");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ------------------------------------------------------------------ helpers

    private static Integer statusFor(String condition) {
        if ("past".equalsIgnoreCase(condition)) return 1;
        if ("future".equalsIgnoreCase(condition)) return 0;
        return null;
    }

    /** Entity → DTO (flattens doctor/patient, leaves out passwords). Shared with AppointmentService. */
    static AppointmentDTO toDTO(Appointment a) {
        return new AppointmentDTO(
                a.getId(),
                a.getDoctor().getId(), a.getDoctor().getName(),
                a.getPatient().getId(), a.getPatient().getName(), a.getPatient().getEmail(),
                a.getPatient().getPhone(), a.getPatient().getAddress(),
                a.getAppointmentTime(), a.getStatus());
    }

    static List<AppointmentDTO> toDTOs(List<Appointment> appointments) {
        return appointments.stream().map(PatientService::toDTO).collect(Collectors.toList());
    }
}
