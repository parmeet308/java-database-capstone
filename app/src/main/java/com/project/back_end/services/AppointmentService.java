package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

/** Business logic for appointments: book, update, cancel, list and change status. */
@org.springframework.stereotype.Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final Service service;
    private final TokenService tokenService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              Service service,
                              TokenService tokenService,
                              PatientRepository patientRepository,
                              DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.service = service;
        this.tokenService = tokenService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    /** 1 = booked, 0 = error. The doctor and patient are loaded from the database by their ids. */
    @Transactional
    public int bookAppointment(Appointment appointment) {
        try {
            Optional<Doctor> doctor = doctorRepository.findById(appointment.getDoctor().getId());
            Optional<Patient> patient = patientRepository.findById(appointment.getPatient().getId());
            if (doctor.isEmpty() || patient.isEmpty()) {
                return 0;
            }
            appointment.setDoctor(doctor.get());
            appointment.setPatient(patient.get());
            appointmentRepository.save(appointment);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /** Change the date/time of an existing appointment (only by the patient who booked it). */
    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment appointment) {
        Map<String, String> response = new HashMap<>();

        Optional<Appointment> existing = appointment.getId() == null
                ? Optional.empty()
                : appointmentRepository.findById(appointment.getId());
        if (existing.isEmpty()) {
            response.put("message", "Appointment not found");
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        Appointment current = existing.get();
        if (appointment.getPatient() == null
                || !current.getPatient().getId().equals(appointment.getPatient().getId())) {
            response.put("message", "Patient does not match this appointment");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }

        // Keeping the same doctor and time is always allowed (that slot is "booked" by this appointment itself)
        boolean unchanged = current.getDoctor().getId().equals(appointment.getDoctor().getId())
                && current.getAppointmentTime().equals(appointment.getAppointmentTime());
        int check = unchanged ? 1 : service.validateAppointment(appointment);
        if (check == -1) {
            response.put("message", "Invalid doctor id");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        if (check == 0) {
            response.put("message", "Appointment already booked for the given time or doctor not available");
            return new ResponseEntity<>(response, HttpStatus.CONFLICT);
        }

        current.setDoctor(doctorRepository.findById(appointment.getDoctor().getId()).orElse(current.getDoctor()));
        current.setAppointmentTime(appointment.getAppointmentTime());
        current.setStatus(appointment.getStatus());
        appointmentRepository.save(current);

        response.put("message", "Appointment updated successfully");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /** Delete an appointment, only if it belongs to the patient in the token. */
    @Transactional
    public ResponseEntity<Map<String, String>> cancelAppointment(long id, String token) {
        Map<String, String> response = new HashMap<>();

        Optional<Appointment> appointment = appointmentRepository.findById(id);
        if (appointment.isEmpty()) {
            response.put("message", "Appointment not found");
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        String email = tokenService.extractIdentifier(token);
        if (!appointment.get().getPatient().getEmail().equals(email)) {
            response.put("message", "You can only cancel your own appointments");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }

        appointmentRepository.delete(appointment.get());
        response.put("message", "Appointment cancelled successfully");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * The logged-in doctor's appointments on a date, optionally filtered by patient name.
     * pname "null" (or empty) means no name filter. Returns {"appointments": [AppointmentDTO]}.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAppointment(String pname, LocalDate date, String token) {
        Map<String, Object> result = new HashMap<>();

        Doctor doctor = doctorRepository.findByEmail(tokenService.extractIdentifier(token));
        if (doctor == null) {
            result.put("appointments", List.of());
            return result;
        }

        var start = date.atStartOfDay();
        var end = date.atTime(LocalTime.MAX);
        boolean noName = pname == null || pname.isBlank() || pname.equalsIgnoreCase("null");

        List<Appointment> appointments = noName
                ? appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctor.getId(), start, end)
                : appointmentRepository.findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                        doctor.getId(), pname, start, end);

        result.put("appointments", PatientService.toDTOs(appointments));
        return result;
    }

    /** Set an appointment's status (0 = scheduled, 1 = completed). */
    @Transactional
    public void changeStatus(long appointmentId, int status) {
        appointmentRepository.updateStatus(status, appointmentId);
    }
}
