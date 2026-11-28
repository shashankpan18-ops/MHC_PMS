package com.mhcpms.ui;

import com.mhcpms.model.*;
import com.mhcpms.util.RoundedPanel;
import com.mhcpms.util.Theme;
import com.mhcpms.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class ReceptionistDashboardFrame extends BaseDashboardFrame {
    private final Receptionist receptionist;

    // Patient Registration
    private JTextField regNameField, regEmailField, regPhoneField, regDobField, regBloodField, regEmergencyField;
    private DefaultTableModel patientsModel;

    // Appointment Desk
    private JComboBox<Patient> deskPatientCombo;
    private JComboBox<Doctor> deskDoctorCombo;
    private JTextField deskDateField, deskReasonField;
    private JComboBox<String> deskSlotCombo;
    private DefaultTableModel deskAptModel;
    private JTable deskAptTable;

    // Check-In & Billing Queue
    private DefaultTableModel queueModel;
    private JTable queueTable;
    private DefaultTableModel receiptsModel;

    public ReceptionistDashboardFrame(Receptionist receptionist) {
        super(receptionist);
        this.receptionist = receptionist;

        addNavSection("REGISTER", "Patient Registration", buildRegistrationPanel(), this::refreshPatientsTable);
        addNavSection("APPOINTMENT_DESK", "Appointment Desk", buildAppointmentDeskPanel(), this::refreshAppointmentDesk);
        addNavSection("CHECKIN_BILLING", "Check-In & Billing Queue", buildCheckInBillingPanel(), this::refreshCheckInQueue);

        switchToSection("REGISTER", "Front Desk — Walk-In & Patient Registration");
        refreshPatientsTable();
    }

    private JPanel buildRegistrationPanel() {
        JPanel split = new JPanel(new GridLayout(1, 2, 18, 0));
        split.setOpaque(false);

        // Left: Registration Form
        RoundedPanel formCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Register New / Walk-In Patient");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.PRIMARY_TEAL);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        regNameField = Theme.createTextField(20);
        regEmailField = Theme.createTextField(20);
        regPhoneField = Theme.createTextField(20);
        regDobField = Theme.createTextField(20);
        regDobField.setText("1995-06-15");
        regBloodField = Theme.createTextField(20);
        regBloodField.setText("O+");
        regEmergencyField = Theme.createTextField(20);

        JTextField[] fields = {regNameField, regEmailField, regPhoneField, regDobField, regBloodField, regEmergencyField};
        for (JTextField f : fields) {
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            f.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JButton registerBtn = Theme.createPrimaryButton("Register Patient & Generate MHC ID");
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        registerBtn.addActionListener(e -> registerPatient());

        formCard.add(title);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(Theme.createLabel("Full Name *"));
        formCard.add(regNameField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Email Address *"));
        formCard.add(regEmailField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Phone Number *"));
        formCard.add(regPhoneField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Date of Birth (YYYY-MM-DD) *"));
        formCard.add(regDobField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Blood Group"));
        formCard.add(regBloodField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Emergency Contact (Name & Phone) *"));
        formCard.add(regEmergencyField);
        formCard.add(Box.createVerticalStrut(16));
        formCard.add(registerBtn);

        // Right: Registered Patients Directory
        RoundedPanel listCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        listCard.setLayout(new BorderLayout(0, 10));
        listCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel listTitle = new JLabel("Registered Patients (MHC Directory)");
        listTitle.setFont(Theme.FONT_SUBTITLE);
        listTitle.setForeground(Theme.TEXT_SLATE);

        String[] cols = {"Patient ID", "Name", "Phone", "DOB", "Blood Group"};
        patientsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable patientsTable = new JTable(patientsModel);
        Theme.styleTable(patientsTable);

        listCard.add(listTitle, BorderLayout.NORTH);
        listCard.add(new JScrollPane(patientsTable), BorderLayout.CENTER);

        split.add(formCard);
        split.add(listCard);
        return split;
    }

    private void registerPatient() {
        String name = regNameField.getText().trim();
        String email = regEmailField.getText().trim();
        String phone = regPhoneField.getText().trim();
        String dob = regDobField.getText().trim();
        String blood = regBloodField.getText().trim();
        String emergency = regEmergencyField.getText().trim();

        if (ValidationUtil.isBlank(name) || !ValidationUtil.isValidEmail(email)
                || !ValidationUtil.isValidPhone(phone) || !ValidationUtil.isValidDate(dob)
                || ValidationUtil.isBlank(emergency)) {
            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields with valid email, phone, and YYYY-MM-DD date of birth.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (db.isEmailTaken(email)) {
            JOptionPane.showMessageDialog(this,
                    "A user with this email already exists in the system.",
                    "Duplicate Email", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String mhcId = db.generatePatientId();
        String defaultPass = "pat123";
        Patient p = new Patient(mhcId, name, email, defaultPass, phone, dob, blood, emergency);
        db.save(p);

        JOptionPane.showMessageDialog(this,
                "Patient registered successfully!\n" +
                "Generated Patient ID: " + mhcId + "\n" +
                "Portal Login Email: " + email + "\n" +
                "Temporary Password: " + defaultPass,
                "Registration Complete", JOptionPane.INFORMATION_MESSAGE);

        regNameField.setText("");
        regEmailField.setText("");
        regPhoneField.setText("");
        regEmergencyField.setText("");
        refreshPatientsTable();
    }

    private void refreshPatientsTable() {
        patientsModel.setRowCount(0);
        for (Patient p : db.getAllPatients()) {
            patientsModel.addRow(new Object[]{
                    p.getUserId(), p.getName(), p.getPhone(), p.getDateOfBirth(), p.getBloodGroup()
            });
        }
    }

    private JPanel buildAppointmentDeskPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        // Top Schedule Form Card
        RoundedPanel formCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        deskPatientCombo = Theme.createComboBox();
        deskDoctorCombo = Theme.createComboBox();
        deskDateField = Theme.createTextField(12);
        deskDateField.setText(LocalDate.now().toString());
        deskSlotCombo = Theme.createComboBox();
        deskReasonField = Theme.createTextField(18);
        deskReasonField.setText("Scheduled via Front Desk");

        deskDoctorCombo.addActionListener(e -> updateDeskDoctorSlots());

        JButton scheduleBtn = Theme.createPrimaryButton("Schedule Appointment");
        scheduleBtn.addActionListener(e -> scheduleFromDesk());

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(Theme.createLabel("Patient:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; formCard.add(deskPatientCombo, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(Theme.createLabel("Assign Doctor:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; formCard.add(deskDoctorCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; formCard.add(Theme.createLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; formCard.add(deskDateField, gbc);
        gbc.gridx = 2; gbc.weightx = 0; formCard.add(Theme.createLabel("Time Slot:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1.0; formCard.add(deskSlotCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; formCard.add(Theme.createLabel("Visit Reason:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1.0; formCard.add(deskReasonField, gbc);
        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0; formCard.add(scheduleBtn, gbc);

        // Bottom Master Appointments Table + Reschedule / Cancel Actions
        RoundedPanel tableCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JLabel tblTitle = new JLabel("Master Appointment Desk");
        tblTitle.setFont(Theme.FONT_SUBTITLE);
        tblTitle.setForeground(Theme.TEXT_SLATE);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        JButton rescheduleBtn = Theme.createTealButton("Reschedule Selected");
        rescheduleBtn.addActionListener(e -> rescheduleSelected());
        JButton cancelBtn = Theme.createDangerButton("Cancel Selected");
        cancelBtn.addActionListener(e -> cancelSelectedDeskApt());
        btns.add(rescheduleBtn);
        btns.add(cancelBtn);

        bar.add(tblTitle, BorderLayout.WEST);
        bar.add(btns, BorderLayout.EAST);

        String[] cols = {"Apt ID", "Patient", "Doctor", "Department", "Date", "Time", "Status", "Fee (₹)"};
        deskAptModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        deskAptTable = new JTable(deskAptModel);
        Theme.styleTable(deskAptTable);

        tableCard.add(bar, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(deskAptTable), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void refreshAppointmentDesk() {
        deskPatientCombo.removeAllItems();
        for (Patient p : db.getAllPatients()) {
            deskPatientCombo.addItem(p);
        }
        deskDoctorCombo.removeAllItems();
        for (Doctor d : db.getAllDoctors()) {
            deskDoctorCombo.addItem(d);
        }
        updateDeskDoctorSlots();

        deskAptModel.setRowCount(0);
        for (Appointment a : db.getAppointmentRepository().findAll()) {
            deskAptModel.addRow(new Object[]{
                    a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                    a.getDepartment(), a.getDate(), a.getTimeSlot(),
                    a.getStatus().getLabel(), String.format("%.0f", a.getFee())
            });
        }
    }

    private void updateDeskDoctorSlots() {
        deskSlotCombo.removeAllItems();
        Doctor doc = (Doctor) deskDoctorCombo.getSelectedItem();
        if (doc != null) {
            for (String s : doc.getAvailableSlots()) {
                deskSlotCombo.addItem(s);
            }
        }
    }

    private void scheduleFromDesk() {
        Patient p = (Patient) deskPatientCombo.getSelectedItem();
        Doctor d = (Doctor) deskDoctorCombo.getSelectedItem();
        String date = deskDateField.getText().trim();
        String slot = (String) deskSlotCombo.getSelectedItem();
        String reason = deskReasonField.getText().trim();

        if (p == null || d == null || slot == null || !ValidationUtil.isValidDate(date)) {
            JOptionPane.showMessageDialog(this, "Select patient, doctor, time slot, and valid YYYY-MM-DD date.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!d.isAvailable()) {
            JOptionPane.showMessageDialog(this, d.getName() + " is currently marked Unavailable.",
                    "Doctor Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Appointment apt = new Appointment(
                db.generateAppointmentId(), p.getUserId(), p.getName(),
                d.getUserId(), d.getName(), d.getDepartment(),
                date, slot, AppointmentStatus.SCHEDULED, reason, d.getConsultationFee()
        );
        db.getAppointmentRepository().save(apt);
        refreshAppointmentDesk();

        JOptionPane.showMessageDialog(this,
                "Scheduled " + apt.getAppointmentId() + " for " + p.getName() + " with " + d.getName() + ".",
                "Appointment Scheduled", JOptionPane.INFORMATION_MESSAGE);
    }

    private void rescheduleSelected() {
        int row = deskAptTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an appointment to reschedule.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String aptId = (String) deskAptModel.getValueAt(row, 0);
        Appointment apt = db.getAppointmentRepository().findById(aptId).orElse(null);
        if (apt == null || apt.getStatus() == AppointmentStatus.COMPLETED || apt.getStatus() == AppointmentStatus.CANCELLED) {
            JOptionPane.showMessageDialog(this, "Completed or cancelled appointments cannot be rescheduled.",
                    "Cannot Reschedule", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField newDate = Theme.createTextField(12);
        newDate.setText(apt.getDate());
        JComboBox<String> newSlot = new JComboBox<>(new String[]{
                "09:30 AM", "10:30 AM", "11:30 AM", "02:00 PM", "03:30 PM", "05:00 PM"
        });
        newSlot.setSelectedItem(apt.getTimeSlot());

        JPanel dlg = new JPanel(new GridLayout(2, 2, 8, 8));
        dlg.add(new JLabel("New Date (YYYY-MM-DD):"));
        dlg.add(newDate);
        dlg.add(new JLabel("New Time Slot:"));
        dlg.add(newSlot);

        int res = JOptionPane.showConfirmDialog(this, dlg, "Reschedule " + aptId, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            if (!ValidationUtil.isValidDate(newDate.getText())) {
                JOptionPane.showMessageDialog(this, "Invalid date format.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            apt.setDate(newDate.getText().trim());
            apt.setTimeSlot((String) newSlot.getSelectedItem());
            db.getAppointmentRepository().update(apt);
            refreshAppointmentDesk();
        }
    }

    private void cancelSelectedDeskApt() {
        int row = deskAptTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an appointment to cancel.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String aptId = (String) deskAptModel.getValueAt(row, 0);
        Appointment apt = db.getAppointmentRepository().findById(aptId).orElse(null);
        if (apt == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Cancel appointment " + aptId + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            apt.setStatus(AppointmentStatus.CANCELLED);
            db.getAppointmentRepository().update(apt);
            refreshAppointmentDesk();
        }
    }

    private JPanel buildCheckInBillingPanel() {
        JPanel split = new JPanel(new GridLayout(2, 1, 0, 16));
        split.setOpaque(false);

        // Top: Check-In Queue
        RoundedPanel queueCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        queueCard.setLayout(new BorderLayout(0, 10));
        queueCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel title = new JLabel("Patient Arrival Check-In & Consultation Billing");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.TEXT_SLATE);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton checkInBtn = Theme.createTealButton("Mark Checked-In");
        checkInBtn.addActionListener(e -> markSelectedCheckedIn());
        JButton receiptBtn = Theme.createPrimaryButton("Generate Fee Receipt");
        receiptBtn.addActionListener(e -> generateReceiptForSelected());
        actions.add(checkInBtn);
        actions.add(receiptBtn);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        String[] qCols = {"Apt ID", "Patient ID", "Patient Name", "Doctor", "Date", "Slot", "Status", "Fee (₹)"};
        queueModel = new DefaultTableModel(qCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        queueTable = new JTable(queueModel);
        Theme.styleTable(queueTable);

        queueCard.add(topBar, BorderLayout.NORTH);
        queueCard.add(new JScrollPane(queueTable), BorderLayout.CENTER);

        // Bottom: Issued Receipts Log
        RoundedPanel receiptsCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        receiptsCard.setLayout(new BorderLayout(0, 10));
        receiptsCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel recTitle = new JLabel("Generated Consultation Fee Receipts");
        recTitle.setFont(Theme.FONT_SUBTITLE);
        recTitle.setForeground(Theme.PRIMARY_TEAL);

        String[] rCols = {"Receipt ID", "Apt ID", "Patient", "Doctor", "Amount (₹)", "Issued At", "Issued By"};
        receiptsModel = new DefaultTableModel(rCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable receiptsTable = new JTable(receiptsModel);
        Theme.styleTable(receiptsTable);

        receiptsCard.add(recTitle, BorderLayout.NORTH);
        receiptsCard.add(new JScrollPane(receiptsTable), BorderLayout.CENTER);

        split.add(queueCard);
        split.add(receiptsCard);
        return split;
    }

    private void refreshCheckInQueue() {
        queueModel.setRowCount(0);
        for (Appointment a : db.getAppointmentRepository().findAll()) {
            if (a.getStatus() != AppointmentStatus.CANCELLED) {
                queueModel.addRow(new Object[]{
                        a.getAppointmentId(), a.getPatientId(), a.getPatientName(),
                        a.getDoctorName(), a.getDate(), a.getTimeSlot(),
                        a.getStatus().getLabel(), String.format("%.0f", a.getFee())
                });
            }
        }

        receiptsModel.setRowCount(0);
        for (Receipt r : db.getAllReceipts()) {
            receiptsModel.addRow(new Object[]{
                    r.getReceiptId(), r.getAppointmentId(), r.getPatientName(),
                    r.getDoctorName(), String.format("%.0f", r.getAmount()),
                    r.getIssuedAt(), r.getIssuedBy()
            });
        }
    }

    private void markSelectedCheckedIn() {
        int row = queueTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an appointment to check in.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String aptId = (String) queueModel.getValueAt(row, 0);
        Appointment apt = db.getAppointmentRepository().findById(aptId).orElse(null);
        if (apt == null) {
            return;
        }
        if (apt.getStatus() != AppointmentStatus.SCHEDULED) {
            JOptionPane.showMessageDialog(this, "Only Scheduled appointments can be marked Checked-In.",
                    "Invalid Status", JOptionPane.WARNING_MESSAGE);
            return;
        }
        apt.setStatus(AppointmentStatus.CHECKED_IN);
        db.getAppointmentRepository().update(apt);
        refreshCheckInQueue();
        JOptionPane.showMessageDialog(this,
                apt.getPatientName() + " marked as Checked-In for " + apt.getDoctorName() + ".",
                "Checked-In", JOptionPane.INFORMATION_MESSAGE);
    }

    private void generateReceiptForSelected() {
        int row = queueTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an appointment to generate a billing receipt.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String aptId = (String) queueModel.getValueAt(row, 0);
        Appointment apt = db.getAppointmentRepository().findById(aptId).orElse(null);
        if (apt == null) {
            return;
        }

        Receipt receipt = new Receipt(
                db.generateReceiptId(),
                apt.getAppointmentId(),
                apt.getPatientId(),
                apt.getPatientName(),
                apt.getDoctorName(),
                apt.getFee(),
                db.nowTimestamp(),
                receptionist.getName()
        );
        db.addReceipt(receipt);
        refreshCheckInQueue();

        String receiptText =
                "========================================\n" +
                "     APOLLO MINDCARE — FEE RECEIPT      \n" +
                "========================================\n" +
                "Receipt No   : " + receipt.getReceiptId() + "\n" +
                "Date & Time  : " + receipt.getIssuedAt() + "\n" +
                "Patient      : " + receipt.getPatientName() + " (" + receipt.getPatientId() + ")\n" +
                "Appointment  : " + receipt.getAppointmentId() + "\n" +
                "Clinician    : " + receipt.getDoctorName() + "\n" +
                "Amount Paid  : INR " + String.format("%.2f", receipt.getAmount()) + "\n" +
                "Issued By    : " + receipt.getIssuedBy() + " (" + receptionist.getDeskNumber() + ")\n" +
                "========================================";

        JOptionPane.showMessageDialog(this, receiptText, "Consultation Fee Receipt", JOptionPane.INFORMATION_MESSAGE);
    }
}
