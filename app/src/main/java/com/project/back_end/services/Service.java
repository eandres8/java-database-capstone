package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Admin;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@org.springframework.stereotype.Service
public class Service {

    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public Service(TokenService tokenService,
                   AdminRepository adminRepository,
                   DoctorRepository doctorRepository,
                   PatientRepository patientRepository,
                   AppointmentRepository appointmentRepository,
                   DoctorService doctorService,
                   PatientService patientService) {
        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    /**
     * Checks if the JWT token is valid for the given user role.
     * Returns an empty map when valid, or a map with an error message.
     */
    public Map<String, String> validateToken(String token, String user) {
        Map<String, String> errors = new HashMap<>();
        if (!tokenService.validateToken(token, user)) {
            errors.put("message", "Invalid or expired token");
        }
        return errors;
    }

    /**
     * Validates admin credentials and returns a JWT token on success.
     */
    public ResponseEntity<Map<String, String>> validateAdmin(Admin admin) {
        Map<String, String> response = new HashMap<>();
        try {
            if (admin == null || admin.getUsername() == null) {
                response.put("message", "Invalid username or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            Admin existing = adminRepository.findByUsername(admin.getUsername());
            if (existing == null || !Objects.equals(existing.getPassword(), admin.getPassword())) {
                response.put("message", "Invalid username or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String token = tokenService.generateToken(existing.getUsername());
            response.put("token", token);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("message", "Internal server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Filters doctors based on name, available time (AM/PM) and specialty.
     * Supports any combination of the filters; with none it returns all doctors.
     */
    public List<Doctor> filterDoctor(String name, String time, String speciality) {
        String filterName = normalize(name);
        String filterTime = normalize(time);
        String filterSpeciality = normalize(speciality);

        if (filterName != null && filterTime != null && filterSpeciality != null) {
            return doctorService.filterDoctorsByNameSpecilityandTime(filterName, filterSpeciality, filterTime);
        }
        if (filterName != null && filterTime != null) {
            return doctorService.filterDoctorByNameAndTime(filterName, filterTime);
        }
        if (filterName != null && filterSpeciality != null) {
            return doctorService.filterDoctorByNameAndSpecility(filterName, filterSpeciality);
        }
        if (filterTime != null && filterSpeciality != null) {
            return doctorService.filterDoctorByTimeAndSpecility(filterTime, filterSpeciality);
        }
        if (filterName != null) {
            return doctorService.findDoctorByName(filterName);
        }
        if (filterSpeciality != null) {
            return doctorService.filterDoctorBySpecility(filterSpeciality);
        }
        if (filterTime != null) {
            return doctorService.filterDoctorsByTime(filterTime);
        }
        return doctorService.getDoctors();
    }

    /**
     * Validates whether the requested appointment time is one of the doctor's
     * available (and not already booked) start times.
     * Returns 1 if valid, 0 if the slot is not available and -1 if the doctor
     * doesn't exist.
     */
    public int validateAppointment(Appointment appointment) {
        if (appointment == null || appointment.getDoctor() == null
                || appointment.getDoctor().getId() == null
                || appointment.getAppointmentTime() == null) {
            return -1;
        }
        return validateAppointment(appointment.getDoctor().getId(), appointment.getAppointmentTime());
    }

    /**
     * Validates whether the requested appointment time is available for the
     * given doctor.
     */
    public int validateAppointment(Long doctorId, LocalDateTime appointmentTime) {
        if (doctorId == null || appointmentTime == null) {
            return -1;
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return -1;
        }

        List<String> slots = doctorService.getDoctorAvailability(doctorId, appointmentTime.toLocalDate());
        LocalTime requested = appointmentTime.toLocalTime().withSecond(0).withNano(0);

        for (String slot : slots) {
            LocalTime start = extractStartTime(slot);
            if (start != null && start.equals(requested)) {
                return 1;
            }
        }
        return 0;
    }

    /**
     * Checks whether a patient with the same email or phone already exists.
     * Returns false if a match is found, true otherwise.
     */
    public boolean validatePatient(Patient patient) {
        try {
            if (patient == null) {
                return false;
            }
            Patient existing = patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone());
            return existing == null;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Validates patient login credentials and returns a JWT token on success.
     */
    public ResponseEntity<Map<String, String>> validatePatientLogin(Login login) {
        Map<String, String> response = new HashMap<>();
        try {
            if (login == null || login.getEmail() == null) {
                response.put("message", "Invalid email or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            Patient patient = patientRepository.findByEmail(login.getEmail());
            if (patient == null || !Objects.equals(patient.getPassword(), login.getPassword())) {
                response.put("message", "Invalid email or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String token = tokenService.generateToken(patient.getEmail());
            response.put("token", token);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("message", "Internal server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Filters the authenticated patient's appointment history based on the
     * condition (past/future) and doctor's name, delegating to PatientService.
     */
    public ResponseEntity<Map<String, Object>> filterPatient(String condition, String name, String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            String email = tokenService.extractEmail(token);
            if (email == null) {
                response.put("message", "Invalid or expired token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            Patient patient = patientRepository.findByEmail(email);
            if (patient == null) {
                response.put("message", "Patient not found");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String filterCondition = normalize(condition);
            if (filterCondition != null && "allAppointments".equalsIgnoreCase(filterCondition)) {
                filterCondition = null;
            }
            String filterName = normalize(name);

            if (filterCondition != null && filterName != null) {
                return patientService.filterByDoctorAndCondition(filterCondition, filterName, patient.getId());
            }
            if (filterName != null) {
                return patientService.filterByDoctor(filterName, patient.getId());
            }
            if (filterCondition != null) {
                return patientService.filterByCondition(filterCondition, patient.getId());
            }
            return patientService.getPatientAppointment(patient.getId());
        } catch (Exception e) {
            e.printStackTrace();
            response.put("message", "Internal server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed)) {
            return null;
        }
        return trimmed;
    }

    private LocalTime extractStartTime(String slot) {
        if (slot == null) {
            return null;
        }
        try {
            String start = slot.trim();
            int dash = start.indexOf('-');
            if (dash >= 0) {
                start = start.substring(0, dash);
            }
            return LocalTime.parse(start.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
