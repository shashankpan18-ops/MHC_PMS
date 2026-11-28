package com.mhcpms.ui;

import com.mhcpms.model.*;
import com.mhcpms.util.RoundedPanel;
import com.mhcpms.util.Theme;
import com.mhcpms.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class PatientDashboardFrame extends BaseDashboardFrame {
    private final Patient patient;

    // Book Appointment UI state
    private JComboBox<String> specialtyCombo;
    private JPanel doctorCardsPanel;
    private Doctor selectedDoctor;
    private JComboBox<String> timeSlotCombo;
    private JTextField dateField;
    private JTextField reasonField;
    private JLabel selectedDoctorLabel;

    // My Appointments Table
    private DefaultTableModel appointmentsModel;
    private JTable appointmentsTable;

    // Medical History Table & Details
    private DefaultTableModel recordsModel;
    private JTable recordsTable;
    private JTextArea recordDetailArea;

    // Profile Fields
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField bloodGroupField;
    private JTextField emergencyField;
    private JTextArea wellnessGoalArea;

    public PatientDashboardFrame(Patient patient) {
        super(patient);
        this.patient = patient;

        addNavSection("BOOK", "Book Appointment", buildBookAppointmentPanel(), this::refreshDoctorCards);
        addNavSection("APPOINTMENTS", "My Appointments", buildMyAppointmentsPanel(), this::refreshAppointmentsTable);
        addNavSection("HISTORY", "Medical History & Rx", buildMedicalHistoryPanel(), this::refreshMedicalHistoryTable);
        addNavSection("PROFILE", "Self-Assessment & Profile", buildProfilePanel(), this::loadProfileFields);

        switchToSection("BOOK", "Book a Mental Health Consultation");
        refreshDoctorCards();
    }

    private JPanel buildBookAppointmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setOpaque(false);

        // Top Specialty Filter Card
        RoundedPanel filterCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 14));

        filterCard.add(Theme.createLabel("Mental Health Specialty:"));
        specialtyCombo = Theme.createComboBox();
        for (Department dept : db.getDepartmentRepository().findAll()) {
            specialtyCombo.addItem(dept.getName());
        }
        specialtyCombo.setPreferredSize(new Dimension(240, 34));
        specialtyCombo.addActionListener(e -> refreshDoctorCards());
        filterCard.add(specialtyCombo);

        JLabel hint = Theme.createMutedLabel("Select a specialty to browse available Apollo MindCare specialists.");
        filterCard.add(hint);

        panel.add(filterCard, BorderLayout.NORTH);

        // Center Split: Doctor Cards on Left, Booking Confirmation Form on Right
        JPanel split = new JPanel(new GridLayout(1, 2, 18, 0));
        split.setOpaque(false);

        // Left: Doctor Cards Scroll Pane
        RoundedPanel doctorsContainer = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        doctorsContainer.setLayout(new BorderLayout(0, 10));
        doctorsContainer.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel docHeading = new JLabel("Available Specialists");
        docHeading.setFont(Theme.FONT_SUBTITLE);
        docHeading.setForeground(Theme.TEXT_SLATE);
        doctorsContainer.add(docHeading, BorderLayout.NORTH);

        doctorCardsPanel = new JPanel();
        doctorCardsPanel.setLayout(new BoxLayout(doctorCardsPanel, BoxLayout.Y_AXIS));
        doctorCardsPanel.setBackground(Theme.BG_WHITE);

        JScrollPane docScroll = new JScrollPane(doctorCardsPanel);
        docScroll.setBorder(null);
        docScroll.getVerticalScrollBar().setUnitIncrement(14);
        doctorsContainer.add(docScroll, BorderLayout.CENTER);

        // Right: Booking Details Form
        RoundedPanel formCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel formHeading = new JLabel("Confirm Consultation Slot");
        formHeading.setFont(Theme.FONT_SUBTITLE);
        formHeading.setForeground(Theme.TEXT_SLATE);
        formHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        selectedDoctorLabel = new JLabel("Selected Doctor: None");
        selectedDoctorLabel.setFont(Theme.FONT_BOLD);
        selectedDoctorLabel.setForeground(Theme.PRIMARY_TEAL);
        selectedDoctorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        dateField = Theme.createTextField(20);
        dateField.setText(LocalDate.now().plusDays(1).toString());
        dateField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        dateField.setAlignmentX(Component.LEFT_ALIGNMENT);

        timeSlotCombo = Theme.createComboBox();
        timeSlotCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        timeSlotCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        reasonField = Theme.createTextField(20);
        reasonField.setText("Routine mental wellness consultation");
        reasonField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        reasonField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton confirmBtn = Theme.createPrimaryButton("Confirm Appointment Booking");
        confirmBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        confirmBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        confirmBtn.addActionListener(e -> confirmBooking());

        formCard.add(formHeading);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(selectedDoctorLabel);
        formCard.add(Box.createVerticalStrut(18));
        formCard.add(Theme.createLabel("Preferred Date (YYYY-MM-DD)"));
        formCard.add(Box.createVerticalStrut(5));
        formCard.add(dateField);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(Theme.createLabel("Available Time Slot"));
        formCard.add(Box.createVerticalStrut(5));
        formCard.add(timeSlotCombo);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(Theme.createLabel("Consultation Reason / Notes"));
        formCard.add(Box.createVerticalStrut(5));
        formCard.add(reasonField);
        formCard.add(Box.createVerticalStrut(22));
        formCard.add(confirmBtn);

        split.add(doctorsContainer);
        split.add(formCard);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void refreshDoctorCards() {
        doctorCardsPanel.removeAll();
        selectedDoctor = null;
        timeSlotCombo.removeAllItems();
        selectedDoctorLabel.setText("Selected Doctor: None");

        String dept = (String) specialtyCombo.getSelectedItem();
        if (dept == null) {
            return;
        }
        List<Doctor> docs = db.getDoctorsByDepartment(dept);

        if (docs.isEmpty()) {
            JLabel empty = Theme.createMutedLabel("No doctors currently registered under " + dept + ".");
            doctorCardsPanel.add(empty);
        } else {
            for (Doctor doc : docs) {
                RoundedPanel card = new RoundedPanel(12,
                        doc.isAvailable() ? Theme.BG_SOFT_GRAY : new Color(0xF1, 0xF5, 0xF9),
                        Theme.BORDER_LIGHT);
                card.setLayout(new BorderLayout(12, 6));
                card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

                JPanel info = new JPanel();
                info.setOpaque(false);
                info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

                JLabel nameLbl = new JLabel(doc.getName() + "  (" + doc.getUserId() + ")");
                nameLbl.setFont(Theme.FONT_SUBTITLE);
                nameLbl.setForeground(Theme.TEXT_SLATE);

                JLabel specLbl = new JLabel(doc.getSpecialization());
                specLbl.setFont(Theme.FONT_SMALL);
                specLbl.setForeground(Theme.TEXT_MUTED);

                JLabel feeLbl = new JLabel(String.format("Consultation Fee: ₹%.0f  •  Status: %s",
                        doc.getConsultationFee(), doc.isAvailable() ? "Available" : "Unavailable"));
                feeLbl.setFont(Theme.FONT_BOLD);
                feeLbl.setForeground(doc.isAvailable() ? Theme.STATUS_SUCCESS : Theme.STATUS_DANGER);

                info.add(nameLbl);
                info.add(Box.createVerticalStrut(3));
                info.add(specLbl);
                info.add(Box.createVerticalStrut(6));
                info.add(feeLbl);

                JButton selectBtn = doc.isAvailable()
                        ? Theme.createTealButton("Select")
                        : Theme.createOutlineButton("Unavailable");
                selectBtn.setEnabled(doc.isAvailable());
                selectBtn.addActionListener(e -> selectDoctorForBooking(doc));

                card.add(info, BorderLayout.CENTER);
                card.add(selectBtn, BorderLayout.EAST);

                doctorCardsPanel.add(card);
                doctorCardsPanel.add(Box.createVerticalStrut(10));

                if (selectedDoctor == null && doc.isAvailable()) {
                    selectDoctorForBooking(doc);
                }
            }
        }
        doctorCardsPanel.revalidate();
        doctorCardsPanel.repaint();
    }

    private void selectDoctorForBooking(Doctor doc) {
        this.selectedDoctor = doc;
        selectedDoctorLabel.setText("Selected: " + doc.getName() + "  •  ₹" + String.format("%.0f", doc.getConsultationFee()));
        timeSlotCombo.removeAllItems();
        for (String slot : doc.getAvailableSlots()) {
            timeSlotCombo.addItem(slot);
        }
    }

    private void confirmBooking() {
        if (selectedDoctor == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an available specialist first.",
                    "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String date = dateField.getText().trim();
        if (!ValidationUtil.isValidDate(date)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid date in YYYY-MM-DD format.",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (LocalDate.parse(date).isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this,
                    "Appointment date cannot be in the past.",
                    "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String slot = (String) timeSlotCombo.getSelectedItem();
        if (slot == null) {
            JOptionPane.showMessageDialog(this,
                    "No time slot available for this specialist.",
                    "Slot Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String reason = reasonField.getText().trim();
        if (ValidationUtil.isBlank(reason)) {
            JOptionPane.showMessageDialog(this,
                    "Please provide a brief consultation reason.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Appointment apt = new Appointment(
                db.generateAppointmentId(),
                patient.getUserId(),
                patient.getName(),
                selectedDoctor.getUserId(),
                selectedDoctor.getName(),
                selectedDoctor.getDepartment(),
                date,
                slot,
                AppointmentStatus.SCHEDULED,
                reason,
                selectedDoctor.getConsultationFee()
        );
        db.getAppointmentRepository().save(apt);

        JOptionPane.showMessageDialog(this,
                "Appointment confirmed!\n" +
                "Booking ID: " + apt.getAppointmentId() + "\n" +
                "Doctor: " + apt.getDoctorName() + " (" + apt.getDepartment() + ")\n" +
                "Date & Time: " + apt.getDate() + " at " + apt.getTimeSlot(),
                "Apollo MindCare — Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);

        switchToSection("APPOINTMENTS", "My Appointments");
        refreshAppointmentsTable();
    }

    private JPanel buildMyAppointmentsPanel() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel heading = new JLabel("Upcoming & Past Consultations");
        heading.setFont(Theme.FONT_SUBTITLE);
        heading.setForeground(Theme.TEXT_SLATE);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton refreshBtn = Theme.createOutlineButton("Refresh");
        refreshBtn.addActionListener(e -> refreshAppointmentsTable());
        JButton cancelBtn = Theme.createDangerButton("Cancel Selected Appointment");
        cancelBtn.addActionListener(e -> cancelSelectedAppointment());
        actions.add(refreshBtn);
        actions.add(cancelBtn);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        String[] cols = {"Appointment ID", "Doctor", "Department", "Date", "Time Slot", "Status", "Fee (₹)", "Reason"};
        appointmentsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appointmentsTable = new JTable(appointmentsModel);
        Theme.styleTable(appointmentsTable);

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(appointmentsTable), BorderLayout.CENTER);
        return card;
    }

    private void refreshAppointmentsTable() {
        appointmentsModel.setRowCount(0);
        for (Appointment apt : db.getAppointmentsByPatient(patient.getUserId())) {
            appointmentsModel.addRow(new Object[]{
                    apt.getAppointmentId(),
                    apt.getDoctorName(),
                    apt.getDepartment(),
                    apt.getDate(),
                    apt.getTimeSlot(),
                    apt.getStatus().getLabel(),
                    String.format("%.0f", apt.getFee()),
                    apt.getReason()
            });
        }
    }

    private void cancelSelectedAppointment() {
        int row = appointmentsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to cancel.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String aptId = (String) appointmentsModel.getValueAt(row, 0);
        Appointment apt = db.getAppointmentRepository().findById(aptId).orElse(null);
        if (apt == null) {
            return;
        }
        if (apt.getStatus() == AppointmentStatus.COMPLETED || apt.getStatus() == AppointmentStatus.CANCELLED) {
            JOptionPane.showMessageDialog(this,
                    "Only Scheduled or Checked-In appointments can be cancelled.",
                    "Cannot Cancel", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel appointment " + aptId + " with " + apt.getDoctorName() + " on " + apt.getDate() + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            apt.setStatus(AppointmentStatus.CANCELLED);
            db.getAppointmentRepository().update(apt);
            refreshAppointmentsTable();
            JOptionPane.showMessageDialog(this, "Appointment cancelled successfully.",
                    "Cancelled", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private JPanel buildMedicalHistoryPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 16));
        panel.setOpaque(false);

        RoundedPanel tableCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Read-Only Electronic Health Records (EHR)");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.TEXT_SLATE);

        String[] cols = {"Record ID", "Date", "Clinician", "Diagnosis", "Assessment Score", "Risk Level"};
        recordsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        recordsTable = new JTable(recordsModel);
        Theme.styleTable(recordsTable);
        recordsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedRecordDetails();
            }
        });

        tableCard.add(title, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(recordsTable), BorderLayout.CENTER);

        RoundedPanel detailCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        detailCard.setLayout(new BorderLayout(0, 10));
        detailCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel detailTitle = new JLabel("Clinical Summary, Therapy Notes & Digital Prescription");
        detailTitle.setFont(Theme.FONT_SUBTITLE);
        detailTitle.setForeground(Theme.PRIMARY_TEAL);

        recordDetailArea = Theme.createTextArea(6, 40);
        recordDetailArea.setEditable(false);
        recordDetailArea.setBackground(Theme.BG_SOFT_GRAY);
        recordDetailArea.setText("Select a medical record above to view full therapy notes and prescribed medications.");

        detailCard.add(detailTitle, BorderLayout.NORTH);
        detailCard.add(new JScrollPane(recordDetailArea), BorderLayout.CENTER);

        panel.add(tableCard);
        panel.add(detailCard);
        return panel;
    }

    private void refreshMedicalHistoryTable() {
        recordsModel.setRowCount(0);
        List<MedicalRecord> recs = db.getRecordsByPatient(patient.getUserId());
        for (MedicalRecord r : recs) {
            recordsModel.addRow(new Object[]{
                    r.getRecordId(),
                    r.getDate(),
                    r.getDoctorName(),
                    r.getDiagnosis(),
                    r.getAssessmentScore() + " / 27",
                    r.getRiskLevel().getLabel()
            });
        }
        if (!recs.isEmpty()) {
            recordsTable.setRowSelectionInterval(0, 0);
            displaySelectedRecordDetails();
        }
    }

    private void displaySelectedRecordDetails() {
        int row = recordsTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String recId = (String) recordsModel.getValueAt(row, 0);
        db.getMedicalRecordRepository().findById(recId).ifPresent(r -> recordDetailArea.setText(
                "Record ID: " + r.getRecordId() + "   |   Date: " + r.getDate() + "\n" +
                "Attending Clinician: " + r.getDoctorName() + "\n" +
                "Diagnosis: " + r.getDiagnosis() + "\n" +
                "Mental Health Assessment Score (PHQ-9 / GAD-7): " + r.getAssessmentScore() + " / 27   |   Risk Level: " + r.getRiskLevel() + "\n\n" +
                "Clinical Observations & Therapy Notes:\n" + r.getClinicalNotes() + "\n\n" +
                "Prescribed Medications / Care Plan:\n" + r.getPrescription()
        ));
    }

    private JPanel buildProfilePanel() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 18, 0));
        grid.setOpaque(false);

        // Left: Personal Details Editor
        RoundedPanel profileCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        profileCard.setLayout(new BoxLayout(profileCard, BoxLayout.Y_AXIS));
        profileCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel title = new JLabel("Personal Details & Emergency Contact");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.TEXT_SLATE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = Theme.createTextField(20);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        phoneField = Theme.createTextField(20);
        phoneField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        phoneField.setAlignmentX(Component.LEFT_ALIGNMENT);

        bloodGroupField = Theme.createTextField(20);
        bloodGroupField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        bloodGroupField.setAlignmentX(Component.LEFT_ALIGNMENT);

        emergencyField = Theme.createTextField(20);
        emergencyField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        emergencyField.setAlignmentX(Component.LEFT_ALIGNMENT);

        wellnessGoalArea = Theme.createTextArea(3, 20);
        JScrollPane goalScroll = new JScrollPane(wellnessGoalArea);
        goalScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        goalScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton saveBtn = Theme.createPrimaryButton("Save Profile Updates");
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtn.addActionListener(e -> saveProfile());

        profileCard.add(title);
        profileCard.add(Box.createVerticalStrut(14));
        profileCard.add(Theme.createLabel("Full Name"));
        profileCard.add(Box.createVerticalStrut(4));
        profileCard.add(nameField);
        profileCard.add(Box.createVerticalStrut(10));
        profileCard.add(Theme.createLabel("Phone Number"));
        profileCard.add(Box.createVerticalStrut(4));
        profileCard.add(phoneField);
        profileCard.add(Box.createVerticalStrut(10));
        profileCard.add(Theme.createLabel("Blood Group"));
        profileCard.add(Box.createVerticalStrut(4));
        profileCard.add(bloodGroupField);
        profileCard.add(Box.createVerticalStrut(10));
        profileCard.add(Theme.createLabel("Emergency Contact"));
        profileCard.add(Box.createVerticalStrut(4));
        profileCard.add(emergencyField);
        profileCard.add(Box.createVerticalStrut(10));
        profileCard.add(Theme.createLabel("Personal Wellness Goal"));
        profileCard.add(Box.createVerticalStrut(4));
        profileCard.add(goalScroll);
        profileCard.add(Box.createVerticalStrut(16));
        profileCard.add(saveBtn);

        // Right: Self-Assessment & Wellness Tips
        RoundedPanel wellnessCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        wellnessCard.setLayout(new BoxLayout(wellnessCard, BoxLayout.Y_AXIS));
        wellnessCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel wTitle = new JLabel("Daily Mental Wellness Check-In & Tips");
        wTitle.setFont(Theme.FONT_SUBTITLE);
        wTitle.setForeground(Theme.PRIMARY_TEAL);
        wTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel q1Label = Theme.createLabel("1. Today's Stress / Anxiety Level (1 = Calm, 5 = Overwhelmed):");
        q1Label.setAlignmentX(Component.LEFT_ALIGNMENT);
        JSlider stressSlider = new JSlider(1, 5, 2);
        stressSlider.setMajorTickSpacing(1);
        stressSlider.setPaintTicks(true);
        stressSlider.setPaintLabels(true);
        stressSlider.setBackground(Theme.BG_WHITE);
        stressSlider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        stressSlider.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel q2Label = Theme.createLabel("2. Hours of Restorative Sleep Last Night:");
        q2Label.setAlignmentX(Component.LEFT_ALIGNMENT);
        JComboBox<String> sleepCombo = Theme.createComboBox();
        sleepCombo.addItem("Less than 5 hours");
        sleepCombo.addItem("5 - 6 hours");
        sleepCombo.addItem("7 - 8 hours (Optimal)");
        sleepCombo.addItem("More than 8 hours");
        sleepCombo.setSelectedIndex(2);
        sleepCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        sleepCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton checkBtn = Theme.createTealButton("Evaluate Wellness Guidance");
        checkBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea tipsArea = Theme.createTextArea(8, 24);
        tipsArea.setEditable(false);
        tipsArea.setBackground(Theme.BG_SOFT_GRAY);
        tipsArea.setText(
                "Apollo MindCare Evidence-Based Wellness Tips:\n" +
                "• Maintain a consistent sleep/wake window (7–8 hrs).\n" +
                "• Practice 4-7-8 diaphragmatic breathing during acute stress.\n" +
                "• Limit caffeine after 2:00 PM and reduce screen exposure 45 mins before bed.\n" +
                "• Stay connected with your care team and never stop prescribed medication abruptly."
        );
        JScrollPane tipsScroll = new JScrollPane(tipsArea);
        tipsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        checkBtn.addActionListener(e -> {
            int stress = stressSlider.getValue();
            String sleep = (String) sleepCombo.getSelectedItem();
            String guidance = (stress >= 4)
                    ? "Elevated stress detected (" + stress + "/5). Please book a Psychiatry or Counseling follow-up, practice grounding exercises, or call 1800-599-0019 if overwhelmed."
                    : "Steady check-in (" + stress + "/5, Sleep: " + sleep + "). Keep up your daily mindfulness routine and scheduled therapy sessions!";
            JOptionPane.showMessageDialog(this, guidance, "Wellness Check-In Summary", JOptionPane.INFORMATION_MESSAGE);
        });

        wellnessCard.add(wTitle);
        wellnessCard.add(Box.createVerticalStrut(16));
        wellnessCard.add(q1Label);
        wellnessCard.add(Box.createVerticalStrut(6));
        wellnessCard.add(stressSlider);
        wellnessCard.add(Box.createVerticalStrut(14));
        wellnessCard.add(q2Label);
        wellnessCard.add(Box.createVerticalStrut(6));
        wellnessCard.add(sleepCombo);
        wellnessCard.add(Box.createVerticalStrut(14));
        wellnessCard.add(checkBtn);
        wellnessCard.add(Box.createVerticalStrut(16));
        wellnessCard.add(tipsScroll);

        grid.add(profileCard);
        grid.add(wellnessCard);
        return grid;
    }

    private void loadProfileFields() {
        nameField.setText(patient.getName());
        phoneField.setText(patient.getPhone());
        bloodGroupField.setText(patient.getBloodGroup());
        emergencyField.setText(patient.getEmergencyContact());
        wellnessGoalArea.setText(patient.getWellnessGoal());
    }

    private void saveProfile() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        if (ValidationUtil.isBlank(name) || !ValidationUtil.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid full name and phone number.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        patient.setName(name);
        patient.setPhone(phone);
        patient.setBloodGroup(bloodGroupField.getText());
        patient.setEmergencyContact(emergencyField.getText());
        patient.setWellnessGoal(wellnessGoalArea.getText());
        db.update(patient);

        JOptionPane.showMessageDialog(this, "Profile updated successfully.",
                "Saved", JOptionPane.INFORMATION_MESSAGE);
    }
}
