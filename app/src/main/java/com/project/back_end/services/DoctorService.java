package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    /**
     * Retrieves the available time slots for a doctor on a specific date,
     * filtering out slots that are already booked.
     */
    @Transactional(readOnly = true)
    public List<String> getDoctorAvailability(Long doctorId, String date) {
        if (doctorId == null || date == null || date.isBlank() || "null".equalsIgnoreCase(date)) {
            return new ArrayList<>();
        }
        try {
            return getDoctorAvailability(doctorId, LocalDate.parse(date.trim()));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * Retrieves the available time slots for a doctor on a specific date,
     * filtering out slots that are already booked.
     */
    @Transactional(readOnly = true)
    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {
        List<String> availableSlots = new ArrayList<>();
        if (doctorId == null || date == null) {
            return availableSlots;
        }

        Doctor doctor = doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null || doctor.getAvailableTimes() == null) {
            return availableSlots;
        }

        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Appointment> appointments = appointmentRepository
                .findByDoctorIdAndAppointmentTimeBetween(doctorId, startOfDay, endOfDay);

        Set<LocalTime> bookedStarts = appointments.stream()
                .filter(a -> a.getAppointmentTime() != null)
                .map(a -> a.getAppointmentTime().toLocalTime().withSecond(0).withNano(0))
                .collect(Collectors.toSet());

        for (String slot : doctor.getAvailableTimes()) {
            if (slot == null || slot.isBlank()) {
                continue;
            }
            LocalTime start = extractStartTime(slot);
            if (start == null || !bookedStarts.contains(start)) {
                availableSlots.add(slot);
            }
        }

        return availableSlots;
    }

    /**
     * Saves a new doctor after checking that the email is not already used.
     * Returns -1 if the doctor already exists, 1 on success and 0 on error.
     */
    @Transactional
    public int saveDoctor(Doctor doctor) {
        try {
            if (doctor == null) {
                return 0;
            }
            if (doctor.getEmail() != null && doctorRepository.findByEmail(doctor.getEmail()) != null) {
                return -1;
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Updates an existing doctor. Returns -1 if the doctor doesn't exist,
     * 1 on success and 0 on error.
     */
    @Transactional
    public int updateDoctor(Doctor doctor) {
        try {
            if (doctor == null || doctor.getId() == null) {
                return -1;
            }
            Optional<Doctor> existing = doctorRepository.findById(doctor.getId());
            if (existing.isEmpty()) {
                return -1;
            }
            doctorRepository.save(doctor);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Fetches all doctors, making sure their available times are initialized.
     */
    @Transactional(readOnly = true)
    public List<Doctor> getDoctors() {
        List<Doctor> doctors = doctorRepository.findAll();
        loadAvailableTimes(doctors);
        return doctors;
    }

    /**
     * Deletes a doctor and all appointments associated with that doctor.
     * Returns -1 if the doctor doesn't exist, 1 on success and 0 on error.
     */
    @Transactional
    public int deleteDoctor(Long doctorId) {
        try {
            if (doctorId == null || !doctorRepository.existsById(doctorId)) {
                return -1;
            }
            appointmentRepository.deleteAllByDoctorId(doctorId);
            doctorRepository.deleteById(doctorId);
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Validates a doctor's login credentials and returns a JWT token.
     */
    public ResponseEntity<Map<String, String>> validateDoctor(Login login) {
        Map<String, String> response = new HashMap<>();
        try {
            if (login == null || login.getEmail() == null) {
                response.put("message", "Invalid email or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            Doctor doctor = doctorRepository.findByEmail(login.getEmail());
            if (doctor == null || !Objects.equals(doctor.getPassword(), login.getPassword())) {
                response.put("message", "Invalid email or password");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String token = tokenService.generateToken(doctor.getEmail());
            response.put("token", token);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("message", "Internal server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Finds doctors by partial name matching.
     */
    @Transactional(readOnly = true)
    public List<Doctor> findDoctorByName(String name) {
        if (name == null) {
            return new ArrayList<>();
        }
        List<Doctor> doctors = doctorRepository.findByNameLike(name);
        loadAvailableTimes(doctors);
        return doctors;
    }

    /**
     * Filters doctors by name, specialty and AM/PM availability.
     */
    @Transactional(readOnly = true)
    public List<Doctor> filterDoctorsByNameSpecilityandTime(String name, String specialty, String time) {
        if (name == null || specialty == null) {
            return new ArrayList<>();
        }
        List<Doctor> doctors = doctorRepository
                .findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty);
        loadAvailableTimes(doctors);
        return filterDoctorByTime(doctors, time);
    }

    /**
     * Filters a list of doctors based on whether their available times match
     * the specified time period (AM/PM).
     */
    public List<Doctor> filterDoctorByTime(List<Doctor> doctors, String time) {
        if (doctors == null) {
            return new ArrayList<>();
        }
        if (time == null || time.isBlank() || "null".equalsIgnoreCase(time)) {
            return doctors;
        }

        boolean am = time.equalsIgnoreCase("AM");
        boolean pm = time.equalsIgnoreCase("PM");
        if (!am && !pm) {
            return doctors;
        }

        return doctors.stream()
                .filter(doctor -> doctor.getAvailableTimes() != null && doctor.getAvailableTimes().stream()
                        .anyMatch(slot -> {
                            LocalTime start = extractStartTime(slot);
                            if (start == null) {
                                return false;
                            }
                            return am ? start.getHour() < 12 : start.getHour() >= 12;
                        }))
                .collect(Collectors.toList());
    }

    /**
     * Filters doctors by name and AM/PM availability.
     */
    @Transactional(readOnly = true)
    public List<Doctor> filterDoctorByNameAndTime(String name, String time) {
        if (name == null) {
            return new ArrayList<>();
        }
        List<Doctor> doctors = doctorRepository.findByNameLike(name);
        loadAvailableTimes(doctors);
        return filterDoctorByTime(doctors, time);
    }

    /**
     * Filters doctors by name and specialty.
     */
    @Transactional(readOnly = true)
    public List<Doctor> filterDoctorByNameAndSpecility(String name, String specialty) {
        if (name == null || specialty == null) {
            return new ArrayList<>();
        }
        List<Doctor> doctors = doctorRepository
                .findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name, specialty);
        loadAvailableTimes(doctors);
        return doctors;
    }

    /**
     * Filters doctors based on their specialty and AM/PM availability.
     */
    @Transactional(readOnly = true)
    public List<Doctor> filterDoctorByTimeAndSpecility(String time, String specialty) {
        if (specialty == null) {
            return new ArrayList<>();
        }
        List<Doctor> doctors = doctorRepository.findBySpecialtyIgnoreCase(specialty);
        loadAvailableTimes(doctors);
        return filterDoctorByTime(doctors, time);
    }

    /**
     * Filters doctors based on their specialty (case-insensitive).
     */
    @Transactional(readOnly = true)
    public List<Doctor> filterDoctorBySpecility(String specialty) {
        if (specialty == null) {
            return new ArrayList<>();
        }
        List<Doctor> doctors = doctorRepository.findBySpecialtyIgnoreCase(specialty);
        loadAvailableTimes(doctors);
        return doctors;
    }

    /**
     * Filters all doctors based on their AM/PM availability.
     */
    @Transactional(readOnly = true)
    public List<Doctor> filterDoctorsByTime(String time) {
        List<Doctor> doctors = doctorRepository.findAll();
        loadAvailableTimes(doctors);
        return filterDoctorByTime(doctors, time);
    }

    /**
     * Forces initialization of the lazy availableTimes collection while the
     * transaction/session is still open.
     */
    private void loadAvailableTimes(List<Doctor> doctors) {
        if (doctors == null) {
            return;
        }
        for (Doctor doctor : doctors) {
            if (doctor.getAvailableTimes() != null) {
                doctor.getAvailableTimes().size();
            }
        }
    }

    /**
     * Extracts the start time from a slot string such as "09:00-10:00".
     */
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
