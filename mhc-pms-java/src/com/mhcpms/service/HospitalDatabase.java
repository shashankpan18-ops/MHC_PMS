package com.mhcpms.service;

import com.mhcpms.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HospitalDatabase implements Authenticatable, DataRepository<User> {
    private static HospitalDatabase instance;

    private final List<User> users = new ArrayList<>();
    private final List<Department> departments = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<MedicalRecord> medicalRecords = new ArrayList<>();
    private final List<Receipt> receipts = new ArrayList<>();

    private final DataRepository<Appointment> appointmentRepository;
    private final DataRepository<MedicalRecord> medicalRecordRepository;
    private final DataRepository<Department> departmentRepository;

    private final AtomicInteger patientSeq = new AtomicInteger(1005);
    private final AtomicInteger staffSeq = new AtomicInteger(200);
    private final AtomicInteger appointmentSeq = new AtomicInteger(5005);
    private final AtomicInteger recordSeq = new AtomicInteger(7005);
    private final AtomicInteger receiptSeq = new AtomicInteger(9002);

    private User currentUser;

    private HospitalDatabase() {
        this.appointmentRepository = new ListRepository<>(appointments, Appointment::getAppointmentId);
        this.medicalRecordRepository = new ListRepository<>(medicalRecords, MedicalRecord::getRecordId);
        this.departmentRepository = new ListRepository<>(departments, Department::getDepartmentId);
        seedRealisticData();
    }

    public static synchronized HospitalDatabase getInstance() {
        if (instance == null) {
            instance = new HospitalDatabase();
        }
        return instance;
    }

    private static class ListRepository<T> implements DataRepository<T> {
        private final List<T> storage;
        private final Function<T, String> idExtractor;

        ListRepository(List<T> storage, Function<T, String> idExtractor) {
            this.storage = storage;
            this.idExtractor = idExtractor;
        }

        @Override
        public List<T> findAll() {
            return new ArrayList<>(storage);
        }

        @Override
        public Optional<T> findById(String id) {
            return storage.stream()
                    .filter(item -> idExtractor.apply(item).equalsIgnoreCase(id))
                    .findFirst();
        }

        @Override
        public void save(T entity) {
            storage.add(entity);
        }

        @Override
        public void update(T entity) {
            String targetId = idExtractor.apply(entity);
            for (int i = 0; i < storage.size(); i++) {
                if (idExtractor.apply(storage.get(i)).equalsIgnoreCase(targetId)) {
                    storage.set(i, entity);
                    return;
                }
            }
            storage.add(entity);
        }

        @Override
        public boolean deleteById(String id) {
            return storage.removeIf(item -> idExtractor.apply(item).equalsIgnoreCase(id));
        }
    }

    private void seedRealisticData() {
        // Departments
        departments.add(new Department("DEPT-01", "Psychiatry",
                "Medical psychiatric evaluation, mood & anxiety disorders, pharmacotherapy.", "Dr. Kavita Rao"));
        departments.add(new Department("DEPT-02", "Clinical Psychology",
                "Psychological assessments, CBT, trauma therapy, and behavioral interventions.", "Dr. Arjun Menon"));
        departments.add(new Department("DEPT-03", "Counseling",
                "Stress management, family & relationship counseling, career & life transitions.", "Dr. Meera Iyer"));
        departments.add(new Department("DEPT-04", "Addiction Therapy",
                "De-addiction recovery, relapse prevention, and dual-diagnosis support.", "Dr. Vikram Deshmukh"));

        // Doctors
        Doctor d1 = new Doctor("DOC-101", "Dr. Kavita Rao", "kavita.rao@apollo-mhc.org", "doc123",
                "9876501101", "Psychiatry", "MD Psychiatry, Mood & Sleep Disorders", 1200.0, true);
        Doctor d2 = new Doctor("DOC-102", "Dr. Arjun Menon", "arjun.menon@apollo-mhc.org", "doc123",
                "9876501102", "Clinical Psychology", "PhD Clinical Psychology, CBT & Trauma", 1000.0, true);
        Doctor d3 = new Doctor("DOC-103", "Dr. Meera Iyer", "meera.iyer@apollo-mhc.org", "doc123",
                "9876501103", "Counseling", "MPhil Counseling & Stress Wellness", 850.0, true);
        Doctor d4 = new Doctor("DOC-104", "Dr. Vikram Deshmukh", "vikram.d@apollo-mhc.org", "doc123",
                "9876501104", "Addiction Therapy", "MD Addiction Psychiatry & Rehab", 1100.0, true);
        Doctor d5 = new Doctor("DOC-105", "Mr Shashank Pandey", "shashank.pandey@apollo-mhc.org", "doc123",
                "9876501105", "Psychiatry", "MD Psychiatry, Neuro-Behavioral & Anxiety Care", 1300.0, true);
        Doctor d6 = new Doctor("DOC-106", "Dr. Nandini Chatterjee", "nandini.c@apollo-mhc.org", "doc123",
                "9876501106", "Clinical Psychology", "PhD Clinical Psychology, Adolescent & Family Therapy", 1050.0, true);
        Doctor d7 = new Doctor("DOC-107", "Dr. Rohan Kulkarni", "rohan.k@apollo-mhc.org", "doc123",
                "9876501107", "Counseling", "MSc Counseling Psychology, Mindfulness & Burnout", 900.0, true);
        Doctor d8 = new Doctor("DOC-108", "Dr. Farah Siddiqui", "farah.s@apollo-mhc.org", "doc123",
                "9876501108", "Addiction Therapy", "MD Dual-Diagnosis & Behavioral Recovery", 1150.0, true);

        // Patients
        Patient p1 = new Patient("MHC-1001", "Aarav Sharma", "aarav.sharma@patient.org", "pat123",
                "9811223344", "1994-05-14", "B+", "Priya Sharma (+91-9811223300)");
        Patient p2 = new Patient("MHC-1002", "Neha Verma", "neha.verma@patient.org", "pat123",
                "9822334455", "1991-11-22", "O+", "Rohan Verma (+91-9822334400)");
        Patient p3 = new Patient("MHC-1003", "Siddharth Nair", "siddharth.n@patient.org", "pat123",
                "9833445566", "1988-03-09", "A+", "Lakshmi Nair (+91-9833445500)");
        Patient p4 = new Patient("MHC-1004", "Ananya Kulkarni", "ananya.k@patient.org", "pat123",
                "9844556677", "1998-08-30", "AB+", "Suresh Kulkarni (+91-9844556600)");

        // Receptionists
        Receptionist r1 = new Receptionist("REC-101", "Sneha Kapoor", "sneha.desk@apollo-mhc.org", "rec123",
                "9855667788", "Front Desk-A", "Morning (08:00 - 16:00)");
        Receptionist r2 = new Receptionist("REC-102", "Rahul Joshi", "rahul.desk@apollo-mhc.org", "rec123",
                "9855667799", "Front Desk-B", "Evening (14:00 - 22:00)");

        // Admin
        Admin a1 = new Admin("ADM-001", "Dr. Rajeshwari Krishnan", "admin@apollo-mhc.org", "admin123",
                "9800011223", "Chief Medical Superintendent");

        users.addAll(List.of(d1, d2, d3, d4, d5, d6, d7, d8, p1, p2, p3, p4, r1, r2, a1));

        String today = LocalDate.now().toString();
        String yesterday = LocalDate.now().minusDays(1).toString();
        String tomorrow = LocalDate.now().plusDays(1).toString();

        // Appointments
        appointments.add(new Appointment("APT-5001", p1.getUserId(), p1.getName(),
                d1.getUserId(), d1.getName(), d1.getDepartment(), today, "10:30 AM",
                AppointmentStatus.SCHEDULED, "Follow-up for sleep & generalized anxiety", d1.getConsultationFee()));

        appointments.add(new Appointment("APT-5002", p2.getUserId(), p2.getName(),
                d2.getUserId(), d2.getName(), d2.getDepartment(), today, "11:30 AM",
                AppointmentStatus.CHECKED_IN, "CBT session #4 for workplace burnout", d2.getConsultationFee()));

        appointments.add(new Appointment("APT-5003", p3.getUserId(), p3.getName(),
                d1.getUserId(), d1.getName(), d1.getDepartment(), today, "02:00 PM",
                AppointmentStatus.SCHEDULED, "Urgent mood stabilization review", d1.getConsultationFee()));

        appointments.add(new Appointment("APT-5004", p1.getUserId(), p1.getName(),
                d3.getUserId(), d3.getName(), d3.getDepartment(), yesterday, "03:30 PM",
                AppointmentStatus.COMPLETED, "Mindfulness & stress coping consultation", d3.getConsultationFee()));

        appointments.add(new Appointment("APT-5005", p4.getUserId(), p4.getName(),
                d4.getUserId(), d4.getName(), d4.getDepartment(), tomorrow, "09:30 AM",
                AppointmentStatus.SCHEDULED, "Initial screening & motivational counseling", d4.getConsultationFee()));

        // Medical Records
        medicalRecords.add(new MedicalRecord("EHR-7001", p1.getUserId(), d1.getUserId(), d1.getName(),
                LocalDate.now().minusDays(14).toString(),
                "Generalized Anxiety Disorder (F41.1)",
                "Patient reports persistent worry and sleep onset insomnia. Responding well to sleep hygiene and CBT.",
                11, RiskLevel.LOW,
                "Escitalopram 10 mg once daily (Morning); Melatonin 3 mg HS PRN for 14 days"));

        medicalRecords.add(new MedicalRecord("EHR-7002", p1.getUserId(), d3.getUserId(), d3.getName(),
                yesterday,
                "Work-Related Stress & Mild Insomnia",
                "Completed breathing & progressive muscle relaxation session. Improved coping noted.",
                8, RiskLevel.LOW,
                "Continue CBT journaling; 15-min guided mindfulness daily"));

        medicalRecords.add(new MedicalRecord("EHR-7003", p2.getUserId(), d2.getUserId(), d2.getName(),
                LocalDate.now().minusDays(7).toString(),
                "Adjustment Disorder with Depressed Mood",
                "Moderate emotional fatigue following job transition. Structured weekly CBT scheduled.",
                14, RiskLevel.MODERATE,
                "Weekly Cognitive Behavioral Therapy; Behavioral activation plan"));

        medicalRecords.add(new MedicalRecord("EHR-7004", p3.getUserId(), d1.getUserId(), d1.getName(),
                LocalDate.now().minusDays(3).toString(),
                "Major Depressive Episode — Severe (F32.2)",
                "Elevated PHQ-9 score with passive hopelessness. Safety plan reviewed with family; close 72-hour follow-up.",
                21, RiskLevel.HIGH,
                "Sertraline 50 mg OD; Weekly psychiatric review; 24/7 crisis contact shared"));

        // Sample Receipt
        receipts.add(new Receipt("RCP-9001", "APT-5004", p1.getUserId(), p1.getName(),
                d3.getName(), d3.getConsultationFee(), yesterday + " 15:15", r1.getName()));
    }

    // Authenticatable implementation
    @Override
    public Optional<User> authenticate(String email, String password, Role expectedRole) {
        if (email == null || password == null || expectedRole == null) {
            return Optional.empty();
        }
        String normalizedEmail = email.trim().toLowerCase();
        Optional<User> match = users.stream()
                .filter(u -> u.getRole() == expectedRole
                        && u.getEmail().equalsIgnoreCase(normalizedEmail)
                        && u.getPassword().equals(password))
                .findFirst();
        match.ifPresent(user -> this.currentUser = user);
        return match;
    }

    @Override
    public User getAuthenticatedUser() {
        return currentUser;
    }

    @Override
    public Role getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }

    @Override
    public void logout() {
        this.currentUser = null;
    }

    // DataRepository<User> implementation
    @Override
    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    @Override
    public Optional<User> findById(String id) {
        return users.stream().filter(u -> u.getUserId().equalsIgnoreCase(id)).findFirst();
    }

    @Override
    public void save(User entity) {
        users.add(entity);
    }

    @Override
    public void update(User entity) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUserId().equalsIgnoreCase(entity.getUserId())) {
                users.set(i, entity);
                return;
            }
        }
        users.add(entity);
    }

    @Override
    public boolean deleteById(String id) {
        return users.removeIf(u -> u.getUserId().equalsIgnoreCase(id));
    }

    // Repository Accessors
    public DataRepository<Appointment> getAppointmentRepository() {
        return appointmentRepository;
    }

    public DataRepository<MedicalRecord> getMedicalRecordRepository() {
        return medicalRecordRepository;
    }

    public DataRepository<Department> getDepartmentRepository() {
        return departmentRepository;
    }

    // Specialized Queries
    public List<Patient> getAllPatients() {
        return users.stream()
                .filter(Patient.class::isInstance)
                .map(Patient.class::cast)
                .collect(Collectors.toList());
    }

    public List<Doctor> getAllDoctors() {
        return users.stream()
                .filter(Doctor.class::isInstance)
                .map(Doctor.class::cast)
                .collect(Collectors.toList());
    }

    public List<Receptionist> getAllReceptionists() {
        return users.stream()
                .filter(Receptionist.class::isInstance)
                .map(Receptionist.class::cast)
                .collect(Collectors.toList());
    }

    public List<Doctor> getDoctorsByDepartment(String departmentName) {
        return getAllDoctors().stream()
                .filter(d -> d.getDepartment().equalsIgnoreCase(departmentName))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointments.stream()
                .filter(a -> a.getPatientId().equalsIgnoreCase(patientId))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        return appointments.stream()
                .filter(a -> a.getDoctorId().equalsIgnoreCase(doctorId))
                .collect(Collectors.toList());
    }

    public List<MedicalRecord> getRecordsByPatient(String patientId) {
        return medicalRecords.stream()
                .filter(r -> r.getPatientId().equalsIgnoreCase(patientId))
                .collect(Collectors.toList());
    }

    public List<Receipt> getAllReceipts() {
        return new ArrayList<>(receipts);
    }

    public void addReceipt(Receipt receipt) {
        receipts.add(receipt);
    }

    public boolean isEmailTaken(String email) {
        return users.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email.trim()));
    }

    public long countHighRiskPatients() {
        Map<String, MedicalRecord> latestByPatient = new HashMap<>();
        for (MedicalRecord r : medicalRecords) {
            latestByPatient.put(r.getPatientId(), r);
        }
        return latestByPatient.values().stream()
                .filter(r -> r.getRiskLevel() == RiskLevel.HIGH)
                .count();
    }

    public long countTodayAppointments() {
        String today = LocalDate.now().toString();
        return appointments.stream()
                .filter(a -> a.getDate().equals(today) && a.getStatus() != AppointmentStatus.CANCELLED)
                .count();
    }

    // ID Generators
    public String generatePatientId() {
        return "MHC-" + patientSeq.getAndIncrement();
    }

    public String generateDoctorId() {
        return "DOC-" + staffSeq.getAndIncrement();
    }

    public String generateReceptionistId() {
        return "REC-" + staffSeq.getAndIncrement();
    }

    public String generateAppointmentId() {
        return "APT-" + appointmentSeq.getAndIncrement();
    }

    public String generateRecordId() {
        return "EHR-" + recordSeq.getAndIncrement();
    }

    public String generateReceiptId() {
        return "RCP-" + receiptSeq.getAndIncrement();
    }

    public String nowTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
