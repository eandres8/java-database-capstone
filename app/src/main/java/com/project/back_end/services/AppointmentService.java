package com.project.back_end.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

// 1. **Add @Service Annotation**:
//    - Indicates that this class is a service layer component managed by Spring.
//    Note: the annotation is fully qualified because this package already contains a class named `Service`.
@org.springframework.stereotype.Service
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final Service service;
    private final TokenService tokenService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    // 2. **Constructor Injection for Dependencies**:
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

    // 4. **Book Appointment Method**:
    @Transactional
    public int bookAppointment(Appointment appointment) {
        try {
            appointmentRepository.save(appointment);
            return 1;
        } catch (Exception e) {
            logger.error("Error booking appointment", e);
            return 0;
        }
    }

    // 5. **Update Appointment Method**:
    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment appointment) {
        Map<String, String> response = new HashMap<>();

        if (appointment == null || appointment.getId() == null) {
            response.put("message", "No appointment available with id: "
                    + (appointment == null ? null : appointment.getId()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Optional<Appointment> result = appointmentRepository.findById(appointment.getId());
        if (result.isEmpty()) {
            response.put("message", "No appointment available with id: " + appointment.getId());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Appointment existing = result.get();
        Long existingPatientId = existing.getPatient() != null ? existing.getPatient().getId() : null;
        Long requestedPatientId = appointment.getPatient() != null ? appointment.getPatient().getId() : null;
        if (!Objects.equals(existingPatientId, requestedPatientId)) {
            response.put("message", "Patient Id mismatch");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        int out;
        try {
            out = service.validateAppointment(appointment);
        } catch (Exception e) {
            logger.error("Error validating appointment {}", appointment.getId(), e);
            response.put("message", "Internal Server Error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

        boolean sameSlot = existing.getAppointmentTime() != null
                && existing.getAppointmentTime().equals(appointment.getAppointmentTime())
                && existing.getDoctor() != null
                && appointment.getDoctor() != null
                && Objects.equals(existing.getDoctor().getId(), appointment.getDoctor().getId());

        if (out == 1 || (out == 0 && sameSlot)) {
            try {
                appointmentRepository.save(appointment);
                response.put("message", "Appointment Updated Successfully");
                return ResponseEntity.status(HttpStatus.OK).body(response);
            } catch (Exception e) {
                logger.error("Error updating appointment {}", appointment.getId(), e);
                response.put("message", "Internal Server Error");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } else if (out == -1) {
            response.put("message", "Invalid doctor id");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        response.put("message", "Appointment already booked for given time or Doctor not available");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    /**
     * Overload that additionally verifies that the token belongs to the patient
     * owning the appointment.
     */
    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment appointment, String token) {
        Map<String, String> response = new HashMap<>();
        try {
            String email = tokenService.extractEmail(token);
            Patient patient = patientRepository.findByEmail(email);
            Long patientId = appointment != null && appointment.getPatient() != null
                    ? appointment.getPatient().getId()
                    : null;
            if (patient == null || patient.getId() == null || !Objects.equals(patient.getId(), patientId)) {
                response.put("message", "Patient Id mismatch");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            logger.error("Error validating patient token when updating appointment", e);
            response.put("message", "Patient Id mismatch");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        return updateAppointment(appointment);
    }

    // 6. **Cancel Appointment Method**:
    @Transactional
    public ResponseEntity<Map<String, String>> cancelAppointment(long id, String token) {
        Map<String, String> response = new HashMap<>();

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isEmpty()) {
            response.put("message", "No appointment for given id: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Appointment appointment = appointmentOpt.get();

        try {
            String extractedToken = tokenService.extractEmail(token);
            Patient patient = patientRepository.findByEmail(extractedToken);
            Long appointmentPatientId = appointment.getPatient() != null
                    ? appointment.getPatient().getId()
                    : null;

            if (patient == null || patient.getId() == null
                    || !Objects.equals(patient.getId(), appointmentPatientId)) {
                response.put("message", "Patient Id mismatch");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            appointmentRepository.delete(appointment);
            response.put("message", "Appointment Deleted Successfully");
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            logger.error("Error cancelling appointment {}", id, e);
            response.put("message", "Internal Server Error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 7. **Get Appointments Method**:
    @Transactional
    public Map<String, Object> getAppointment(String pname, LocalDate date, String token) {
        Map<String, Object> map = new HashMap<>();

        try {
            String extractedEmail = tokenService.extractEmail(token);
            Doctor doctor = doctorRepository.findByEmail(extractedEmail);

            if (doctor == null || doctor.getId() == null || date == null) {
                map.put("appointments", Collections.emptyList());
                return map;
            }

            Long doctorId = doctor.getId();
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

            List<Appointment> appointments;
            if (pname == null || pname.isBlank() || "null".equalsIgnoreCase(pname.trim())) {
                appointments = appointmentRepository
                        .findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);
            } else {
                appointments = appointmentRepository
                        .findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                                doctorId, pname, startOfDay, endOfDay);
            }

            List<AppointmentDTO> appointmentDTOs = (appointments == null ? Collections.<Appointment>emptyList()
                    : appointments).stream()
                    .map(this::toAppointmentDTO)
                    .collect(Collectors.toList());

            map.put("appointments", appointmentDTOs);
        } catch (Exception e) {
            logger.error("Error fetching appointments", e);
            map.put("appointments", Collections.emptyList());
        }

        return map;
    }

    /**
     * Convenience alias matching the method name used by the controller.
     */
    @Transactional
    public Map<String, Object> getAppointments(String pname, LocalDate date, String token) {
        return getAppointment(pname, date, token);
    }

    // 8. **Change Status Method**:
    @Transactional
    public void changeStatus(long appointmentId) {
        appointmentRepository.updateStatus(1, appointmentId);
    }

    @Transactional
    public void changeStatus(int status, long appointmentId) {
        appointmentRepository.updateStatus(status, appointmentId);
    }

    private AppointmentDTO toAppointmentDTO(Appointment app) {
        if (app == null) {
            return null;
        }
        Doctor doctor = app.getDoctor();
        Patient patient = app.getPatient();
        return new AppointmentDTO(
                app.getId(),
                doctor != null ? doctor.getId() : null,
                doctor != null ? doctor.getName() : null,
                patient != null ? patient.getId() : null,
                patient != null ? patient.getName() : null,
                patient != null ? patient.getEmail() : null,
                patient != null ? patient.getPhone() : null,
                patient != null ? patient.getAddress() : null,
                app.getAppointmentTime(),
                app.getStatus());
    }
}
