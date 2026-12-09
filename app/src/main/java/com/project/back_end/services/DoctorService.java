package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;

/** Business logic for doctors: availability, CRUD, login and filtering. */
@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    public DoctorService(DoctorRepository doctorRepository,
                         AppointmentRepository appointmentRepository,
                         TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    // ------------------------------------------------------------------ availability

    /** The doctor's time slots on a date that are not booked yet, e.g. ["09:00-10:00", "14:00-15:00"]. */
    @Transactional(readOnly = true)
    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {
        Optional<Doctor> doctor = doctorRepository.findById(doctorId);
        if (doctor.isEmpty() || doctor.get().getAvailableTimes() == null) {
            return new ArrayList<>();
        }

        // Start times already booked that day, e.g. "09:00"
        Set<String> booked = appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(doctorId, date.atStartOfDay(), date.atTime(LocalTime.MAX))
                .stream()
                .map(a -> a.getAppointmentTimeOnly().toString())
                .collect(Collectors.toSet());

        return doctor.get().getAvailableTimes().stream()
                .filter(slot -> !booked.contains(slotStart(slot)))
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ CRUD

    /** 1 = saved, -1 = a doctor with this email already exists, 0 = error. */
    public int saveDoctor(Doctor doctor) {
        try {
            if (doctorRepository.findByEmail(doctor.getEmail()) != null) {
                return -1;
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /** 1 = updated, -1 = doctor not found, 0 = error. */
    public int updateDoctor(Doctor doctor) {
        try {
            if (doctor.getId() == null || !doctorRepository.existsById(doctor.getId())) {
                return -1;
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    /** All doctors. */
    @Transactional(readOnly = true)
    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }

    /** 1 = deleted (with their appointments), -1 = not found, 0 = error. */
    @Transactional
    public int deleteDoctor(long id) {
        try {
            if (!doctorRepository.existsById(id)) {
                return -1;
            }
            appointmentRepository.deleteAllByDoctorId(id);
            doctorRepository.deleteById(id);
            return 1;
        } catch (Exception e) {
            return 0;
        }
    }

    // ------------------------------------------------------------------ login

    /** 200 + {"token"} if email and password match, otherwise 401 + {"error"}. */
    public ResponseEntity<Map<String, String>> validateDoctor(Login login) {
        Map<String, String> response = new HashMap<>();
        try {
            Doctor doctor = doctorRepository.findByEmail(login.getIdentifier());
            if (doctor == null || !doctor.getPassword().equals(login.getPassword())) {
                response.put("error", "Invalid email or password");
                return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
            }
            response.put("token", tokenService.generateToken(doctor.getEmail()));
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("error", "Some internal error occurred");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ------------------------------------------------------------------ search and filters

    @Transactional(readOnly = true)
    public Map<String, Object> findDoctorByName(String name) {
        return wrap(doctorRepository.findByNameLike(name));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorsByNameSpecilityandTime(String name, String specialty, String amOrPm) {
        return wrap(filterDoctorByTime(
                doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty), amOrPm));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByNameAndTime(String name, String amOrPm) {
        return wrap(filterDoctorByTime(doctorRepository.findByNameLike(name), amOrPm));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByNameAndSpecility(String name, String specilty) {
        return wrap(doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specilty));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorByTimeAndSpecility(String specilty, String amOrPm) {
        return wrap(filterDoctorByTime(doctorRepository.findBySpecialtyIgnoreCase(specilty), amOrPm));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorBySpecility(String specilty) {
        return wrap(doctorRepository.findBySpecialtyIgnoreCase(specilty));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> filterDoctorsByTime(String amOrPm) {
        return wrap(filterDoctorByTime(doctorRepository.findAll(), amOrPm));
    }

    /**
     * Keep doctors that have at least one slot matching the time filter.
     * Accepts "AM" / "PM" (the frontend dropdown) or an exact slot like "09:00-10:00".
     */
    private List<Doctor> filterDoctorByTime(List<Doctor> doctors, String amOrPm) {
        return doctors.stream()
                .filter(d -> d.getAvailableTimes() != null
                        && d.getAvailableTimes().stream().anyMatch(slot -> slotMatches(slot, amOrPm)))
                .collect(Collectors.toList());
    }

    private static boolean slotMatches(String slot, String time) {
        if (time.equalsIgnoreCase("AM") || time.equalsIgnoreCase("PM")) {
            int hour = Integer.parseInt(slotStart(slot).substring(0, 2));
            return time.equalsIgnoreCase("AM") ? hour < 12 : hour >= 12;
        }
        return slot.replace(" ", "").equals(time.replace(" ", ""));
    }

    /** "09:00-10:00" → "09:00" */
    private static String slotStart(String slot) {
        return slot.split("-")[0].trim();
    }

    private static Map<String, Object> wrap(List<Doctor> doctors) {
        Map<String, Object> map = new HashMap<>();
        map.put("doctors", doctors);
        return map;
    }
}
