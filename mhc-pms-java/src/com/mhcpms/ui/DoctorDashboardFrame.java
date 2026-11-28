package com.mhcpms.ui;

import com.mhcpms.model.*;
import com.mhcpms.util.RoundedPanel;
import com.mhcpms.util.Theme;
import com.mhcpms.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DoctorDashboardFrame extends BaseDashboardFrame {
    private final Doctor doctor;

    // Schedule Table
    private DefaultTableModel scheduleModel;
    private JTable scheduleTable;
    private JCheckBox todayOnlyCheck;

    // Consultation & EHR
    private JComboBox<Patient> patientCombo;
    private JComboBox<String> linkedAppointmentCombo;
    private DefaultTableModel priorEhrModel;
    private JTable priorEhrTable;
    private JTextArea priorDetailArea;
    private JTextField diagnosisField;
    private JTextField scoreField;
    private JComboBox<RiskLevel> riskCombo;
    private JTextArea notesArea;
    private JTextArea prescriptionArea;

    // Availability
    private JToggleButton availabilityToggle;
    private JLabel availabilityStatusLabel;
    private final List<JCheckBox> slotCheckBoxes = new ArrayList<>();

    public DoctorDashboardFrame(Doctor doctor) {
        super(doctor);
        this.doctor = doctor;

        addNavSection("SCHEDULE", "Today's Schedule", buildSchedulePanel(), this::refreshScheduleTable);
        addNavSection("EHR", "Consultation & EHR", buildConsultationPanel(), this::refreshConsultationWorkspace);
        addNavSection("AVAILABILITY", "Availability & Slots", buildAvailabilityPanel(), this::refreshAvailabilityState);

        switchToSection("SCHEDULE", "Clinician Schedule & Consultation Queue");
        refreshScheduleTable();
    }

    private JPanel buildSchedulePanel() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Assigned Patient Appointments — " + doctor.getDepartment());
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.TEXT_SLATE);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controls.setOpaque(false);

        todayOnlyCheck = new JCheckBox("Show Today Only (" + LocalDate.now() + ")");
        todayOnlyCheck.setFont(Theme.FONT_BODY);
        todayOnlyCheck.setOpaque(false);
        todayOnlyCheck.addActionListener(e -> refreshScheduleTable());

        JButton openConsultBtn = Theme.createPrimaryButton("Open Selected in Consultation");
        openConsultBtn.addActionListener(e -> openSelectedScheduleInConsult());

        controls.add(todayOnlyCheck);
        controls.add(openConsultBtn);

        top.add(title, BorderLayout.WEST);
        top.add(controls, BorderLayout.EAST);

        String[] cols = {"Appointment ID", "Patient ID", "Patient Name", "Date", "Time Slot", "Status", "Reason"};
        scheduleModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scheduleTable = new JTable(scheduleModel);
        Theme.styleTable(scheduleTable);

        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);
        return card;
    }

    private void refreshScheduleTable() {
        scheduleModel.setRowCount(0);
        String today = LocalDate.now().toString();
        for (Appointment apt : db.getAppointmentsByDoctor(doctor.getUserId())) {
            if (todayOnlyCheck.isSelected() && !apt.getDate().equals(today)) {
                continue;
            }
            scheduleModel.addRow(new Object[]{
                    apt.getAppointmentId(),
                    apt.getPatientId(),
                    apt.getPatientName(),
                    apt.getDate(),
                    apt.getTimeSlot(),
                    apt.getStatus().getLabel(),
                    apt.getReason()
            });
        }
    }

    private void openSelectedScheduleInConsult() {
        int row = scheduleTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Select an appointment row to begin consultation.",
                    "No Appointment Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String patientId = (String) scheduleModel.getValueAt(row, 1);
        String aptId = (String) scheduleModel.getValueAt(row, 0);

        switchToSection("EHR", "Patient Consultation & EHR");
        refreshConsultationWorkspace();

        for (int i = 0; i < patientCombo.getItemCount(); i++) {
            if (patientCombo.getItemAt(i).getUserId().equals(patientId)) {
                patientCombo.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < linkedAppointmentCombo.getItemCount(); i++) {
            if (linkedAppointmentCombo.getItemAt(i).startsWith(aptId)) {
                linkedAppointmentCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private JPanel buildConsultationPanel() {
        JPanel split = new JPanel(new GridLayout(1, 2, 18, 0));
        split.setOpaque(false);

        // Left: Patient Selector + Prior Mental Health History
        RoundedPanel leftCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        leftCard.setLayout(new BorderLayout(0, 12));
        leftCard.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel patientSelectBar = new JPanel(new GridLayout(2, 2, 8, 8));
        patientSelectBar.setOpaque(false);
        patientSelectBar.add(Theme.createLabel("Select Patient:"));
        patientCombo = Theme.createComboBox();
        patientCombo.addActionListener(e -> loadSelectedPatientHistory());
        patientSelectBar.add(patientCombo);

        patientSelectBar.add(Theme.createLabel("Active Appointment:"));
        linkedAppointmentCombo = Theme.createComboBox();
        patientSelectBar.add(linkedAppointmentCombo);

        String[] cols = {"Record ID", "Date", "Diagnosis", "Score", "Risk Level"};
        priorEhrModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        priorEhrTable = new JTable(priorEhrModel);
        Theme.styleTable(priorEhrTable);
        priorEhrTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showPriorRecordDetail();
            }
        });

        priorDetailArea = Theme.createTextArea(5, 30);
        priorDetailArea.setEditable(false);
        priorDetailArea.setBackground(Theme.BG_SOFT_GRAY);

        JPanel historyCenter = new JPanel(new GridLayout(2, 1, 0, 10));
        historyCenter.setOpaque(false);
        historyCenter.add(new JScrollPane(priorEhrTable));
        historyCenter.add(new JScrollPane(priorDetailArea));

        leftCard.add(patientSelectBar, BorderLayout.NORTH);
        leftCard.add(historyCenter, BorderLayout.CENTER);

        // Right: Record New Clinical Observation & Digital Prescription
        RoundedPanel rightCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));
        rightCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel formHeading = new JLabel("New Clinical Evaluation & Digital Prescription");
        formHeading.setFont(Theme.FONT_SUBTITLE);
        formHeading.setForeground(Theme.PRIMARY_TEAL);
        formHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        diagnosisField = Theme.createTextField(24);
        diagnosisField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        diagnosisField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel scoreRiskRow = new JPanel(new GridLayout(1, 2, 12, 0));
        scoreRiskRow.setOpaque(false);
        scoreRiskRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        scoreRiskRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel scoreWrap = new JPanel(new BorderLayout(0, 4));
        scoreWrap.setOpaque(false);
        scoreWrap.add(Theme.createLabel("PHQ-9 / GAD-7 Score (0-27)"), BorderLayout.NORTH);
        scoreField = Theme.createTextField(8);
        scoreField.setText("10");
        scoreWrap.add(scoreField, BorderLayout.CENTER);

        JPanel riskWrap = new JPanel(new BorderLayout(0, 4));
        riskWrap.setOpaque(false);
        riskWrap.add(Theme.createLabel("Safety Risk Level"), BorderLayout.NORTH);
        riskCombo = Theme.createComboBox();
        for (RiskLevel rl : RiskLevel.values()) {
            riskCombo.addItem(rl);
        }
        riskWrap.add(riskCombo, BorderLayout.CENTER);

        scoreRiskRow.add(scoreWrap);
        scoreRiskRow.add(riskWrap);

        notesArea = Theme.createTextArea(4, 24);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        prescriptionArea = Theme.createTextArea(3, 24);
        JScrollPane rxScroll = new JScrollPane(prescriptionArea);
        rxScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton saveRecordBtn = Theme.createPrimaryButton("Save Clinical Record & Issue Prescription");
        saveRecordBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveRecordBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        saveRecordBtn.addActionListener(e -> saveConsultationRecord());

        rightCard.add(formHeading);
        rightCard.add(Box.createVerticalStrut(12));
        rightCard.add(Theme.createLabel("Primary Diagnosis / Assessment"));
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(diagnosisField);
        rightCard.add(Box.createVerticalStrut(10));
        rightCard.add(scoreRiskRow);
        rightCard.add(Box.createVerticalStrut(10));
        rightCard.add(Theme.createLabel("Clinical Observations & Therapy Notes"));
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(notesScroll);
        rightCard.add(Box.createVerticalStrut(10));
        rightCard.add(Theme.createLabel("Digital Prescription / Care Plan"));
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(rxScroll);
        rightCard.add(Box.createVerticalStrut(14));
        rightCard.add(saveRecordBtn);

        split.add(leftCard);
        split.add(rightCard);
        return split;
    }

    private void refreshConsultationWorkspace() {
        patientCombo.removeAllItems();
        for (Patient p : db.getAllPatients()) {
            patientCombo.addItem(p);
        }
        loadSelectedPatientHistory();
    }

    private void loadSelectedPatientHistory() {
        Patient selected = (Patient) patientCombo.getSelectedItem();
        priorEhrModel.setRowCount(0);
        linkedAppointmentCombo.removeAllItems();
        linkedAppointmentCombo.addItem("None (Walk-in / Ad-hoc EHR Note)");
        priorDetailArea.setText("No prior record selected.");

        if (selected == null) {
            return;
        }

        for (Appointment a : db.getAppointmentsByDoctor(doctor.getUserId())) {
            if (a.getPatientId().equals(selected.getUserId())
                    && (a.getStatus() == AppointmentStatus.SCHEDULED || a.getStatus() == AppointmentStatus.CHECKED_IN)) {
                linkedAppointmentCombo.addItem(a.getAppointmentId() + " (" + a.getDate() + " " + a.getTimeSlot() + ")");
            }
        }

        List<MedicalRecord> recs = db.getRecordsByPatient(selected.getUserId());
        for (MedicalRecord r : recs) {
            priorEhrModel.addRow(new Object[]{
                    r.getRecordId(),
                    r.getDate(),
                    r.getDiagnosis(),
                    r.getAssessmentScore() + "/27",
                    r.getRiskLevel().getLabel()
            });
        }
        if (!recs.isEmpty()) {
            priorEhrTable.setRowSelectionInterval(0, 0);
            showPriorRecordDetail();
        }
    }

    private void showPriorRecordDetail() {
        int row = priorEhrTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String recId = (String) priorEhrModel.getValueAt(row, 0);
        db.getMedicalRecordRepository().findById(recId).ifPresent(r -> priorDetailArea.setText(
                "Clinician: " + r.getDoctorName() + "  |  Date: " + r.getDate() + "\n" +
                "Notes: " + r.getClinicalNotes() + "\n" +
                "Prescription: " + r.getPrescription()
        ));
    }

    private void saveConsultationRecord() {
        Patient selected = (Patient) patientCombo.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a patient.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String diagnosis = diagnosisField.getText().trim();
        String notes = notesArea.getText().trim();
        Integer score = ValidationUtil.parseAssessmentScore(scoreField.getText());
        RiskLevel risk = (RiskLevel) riskCombo.getSelectedItem();
        String rx = prescriptionArea.getText().trim();

        if (ValidationUtil.isBlank(diagnosis) || ValidationUtil.isBlank(notes)) {
            JOptionPane.showMessageDialog(this,
                    "Diagnosis and Clinical Observations are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (score == null) {
            JOptionPane.showMessageDialog(this,
                    "Assessment score must be a whole number between 0 and 27.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ValidationUtil.isBlank(rx)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a digital prescription or non-pharmacological care plan.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MedicalRecord record = new MedicalRecord(
                db.generateRecordId(),
                selected.getUserId(),
                doctor.getUserId(),
                doctor.getName(),
                LocalDate.now().toString(),
                diagnosis,
                notes,
                score,
                risk != null ? risk : RiskLevel.LOW,
                rx
        );
        db.getMedicalRecordRepository().save(record);

        // Complete linked appointment if chosen
        String linked = (String) linkedAppointmentCombo.getSelectedItem();
        if (linked != null && linked.startsWith("APT-")) {
            String aptId = linked.split("\\s+")[0];
            db.getAppointmentRepository().findById(aptId).ifPresent(apt -> {
                apt.setStatus(AppointmentStatus.COMPLETED);
                db.getAppointmentRepository().update(apt);
            });
        }

        String safetyAlert = (risk == RiskLevel.HIGH)
                ? "\n\nHIGH RISK ALERT: Patient flagged for priority 72-hour follow-up & safety monitoring."
                : "";

        JOptionPane.showMessageDialog(this,
                "EHR Record " + record.getRecordId() + " saved & digital prescription issued for " + selected.getName() + "." + safetyAlert,
                "Consultation Saved", JOptionPane.INFORMATION_MESSAGE);

        diagnosisField.setText("");
        notesArea.setText("");
        prescriptionArea.setText("");
        loadSelectedPatientHistory();
    }

    private JPanel buildAvailabilityPanel() {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        JLabel title = new JLabel("Clinician Consultation Availability & Time Slots");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_SLATE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        availabilityStatusLabel = new JLabel();
        availabilityStatusLabel.setFont(Theme.FONT_SUBTITLE);
        availabilityStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        availabilityToggle = new JToggleButton();
        availabilityToggle.setFont(Theme.FONT_BOLD);
        availabilityToggle.setFocusPainted(false);
        availabilityToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        availabilityToggle.addActionListener(e -> {
            doctor.setAvailable(availabilityToggle.isSelected());
            db.update(doctor);
            refreshAvailabilityState();
            JOptionPane.showMessageDialog(this,
                    "Consultation availability updated to: " + (doctor.isAvailable() ? "Available" : "Unavailable"),
                    "Availability Updated", JOptionPane.INFORMATION_MESSAGE);
        });

        JLabel slotsHeading = Theme.createLabel("Active Daily Consultation Slots:");
        slotsHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel slotsGrid = new JPanel(new GridLayout(2, 4, 12, 12));
        slotsGrid.setOpaque(false);
        slotsGrid.setMaximumSize(new Dimension(680, 90));
        slotsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] allSlots = {"09:30 AM", "10:30 AM", "11:30 AM", "12:30 PM", "02:00 PM", "03:30 PM", "05:00 PM", "06:30 PM"};
        for (String slot : allSlots) {
            JCheckBox cb = new JCheckBox(slot);
            cb.setFont(Theme.FONT_BODY);
            cb.setOpaque(false);
            slotCheckBoxes.add(cb);
            slotsGrid.add(cb);
        }

        JButton saveSlotsBtn = Theme.createPrimaryButton("Save Consultation Slots");
        saveSlotsBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveSlotsBtn.addActionListener(e -> {
            List<String> chosen = new ArrayList<>();
            for (JCheckBox cb : slotCheckBoxes) {
                if (cb.isSelected()) {
                    chosen.add(cb.getText());
                }
            }
            if (chosen.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select at least one consultation slot.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            doctor.setAvailableSlots(chosen);
            db.update(doctor);
            JOptionPane.showMessageDialog(this, "Time slots saved (" + chosen.size() + " active slots).",
                    "Slots Saved", JOptionPane.INFORMATION_MESSAGE);
        });

        card.add(title);
        card.add(Box.createVerticalStrut(14));
        card.add(availabilityStatusLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(availabilityToggle);
        card.add(Box.createVerticalStrut(24));
        card.add(slotsHeading);
        card.add(Box.createVerticalStrut(10));
        card.add(slotsGrid);
        card.add(Box.createVerticalStrut(18));
        card.add(saveSlotsBtn);

        refreshAvailabilityState();
        return card;
    }

    private void refreshAvailabilityState() {
        boolean avail = doctor.isAvailable();
        availabilityToggle.setSelected(avail);
        availabilityToggle.setText(avail ? "Status: AVAILABLE (Click to Pause Bookings)" : "Status: UNAVAILABLE (Click to Enable Bookings)");
        availabilityToggle.setBackground(avail ? Theme.STATUS_SUCCESS : Theme.STATUS_DANGER);
        availabilityToggle.setForeground(Color.WHITE);

        availabilityStatusLabel.setText(avail
                ? "You are currently accepting new appointments in " + doctor.getDepartment() + "."
                : "New patient bookings are currently paused.");
        availabilityStatusLabel.setForeground(avail ? Theme.STATUS_SUCCESS : Theme.STATUS_DANGER);

        for (JCheckBox cb : slotCheckBoxes) {
            cb.setSelected(doctor.getAvailableSlots().contains(cb.getText()));
        }
    }
}
