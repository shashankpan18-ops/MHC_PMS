package com.mhcpms.ui;

import com.mhcpms.model.*;
import com.mhcpms.util.RoundedPanel;
import com.mhcpms.util.Theme;
import com.mhcpms.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboardFrame extends BaseDashboardFrame {
    // Analytics KPI Labels
    private JLabel totalPatientsVal, activeDoctorsVal, todayAptsVal, highRiskVal;
    private DefaultTableModel highRiskModel;

    // Staff Management
    private DefaultTableModel staffModel;
    private JTable staffTable;
    private JComboBox<String> staffRoleCombo;
    private JTextField staffNameField, staffEmailField, staffPhoneField, staffSpecOrDeskField, staffFeeOrShiftField;
    private JComboBox<String> staffDeptCombo;

    // Audit & Directory
    private JTextField dirSearchField;
    private JComboBox<String> dirRoleFilter;
    private DefaultTableModel dirModel;
    private DefaultTableModel auditAptModel;

    public AdminDashboardFrame(Admin admin) {
        super(admin);

        addNavSection("ANALYTICS", "System Analytics", buildAnalyticsPanel(), this::refreshAnalytics);
        addNavSection("STAFF", "Staff Management", buildStaffPanel(), this::refreshStaffTable);
        addNavSection("DIRECTORY", "Audit & Directory", buildDirectoryPanel(), this::refreshDirectoryAndLogs);

        switchToSection("ANALYTICS", "Executive Analytics & Safety Overview");
        refreshAnalytics();
    }

    private JPanel buildAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setOpaque(false);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(0, 124));

        totalPatientsVal = new JLabel("0");
        activeDoctorsVal = new JLabel("0");
        todayAptsVal = new JLabel("0");
        highRiskVal = new JLabel("0");

        kpiGrid.add(createKpiCard("Total Patients", totalPatientsVal, Theme.PRIMARY_TEAL));
        kpiGrid.add(createKpiCard("Active Doctors", activeDoctorsVal, Theme.STATUS_SUCCESS));
        kpiGrid.add(createKpiCard("Today's Appointments", todayAptsVal, Theme.ACCENT_GOLD_DARK));
        kpiGrid.add(createKpiCard("High-Risk Follow-Ups", highRiskVal, Theme.STATUS_DANGER));

        RoundedPanel tableCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel title = new JLabel("Clinical Risk Monitoring & Recent EHR Assessments");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.TEXT_SLATE);

        String[] cols = {"Record ID", "Patient ID", "Clinician", "Date", "Diagnosis", "Score", "Risk Level"};
        highRiskModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable riskTable = new JTable(highRiskModel);
        Theme.styleTable(riskTable);

        tableCard.add(title, BorderLayout.NORTH);
        tableCard.add(new JScrollPane(riskTable), BorderLayout.CENTER);

        panel.add(kpiGrid, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color accent) {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel strip = new JPanel();
        strip.setBackground(accent);
        strip.setPreferredSize(new Dimension(0, 5));

        JLabel titleLbl = new JLabel(label.toUpperCase());
        titleLbl.setFont(Theme.FONT_SMALL);
        titleLbl.setForeground(Theme.TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(accent);

        card.add(strip, BorderLayout.NORTH);
        card.add(titleLbl, BorderLayout.CENTER);
        card.add(valueLabel, BorderLayout.SOUTH);
        return card;
    }

    private void refreshAnalytics() {
        long activeDocs = db.getAllDoctors().stream().filter(Doctor::isAvailable).count();
        totalPatientsVal.setText(String.valueOf(db.getAllPatients().size()));
        activeDoctorsVal.setText(activeDocs + " / " + db.getAllDoctors().size());
        todayAptsVal.setText(String.valueOf(db.countTodayAppointments()));
        highRiskVal.setText(String.valueOf(db.countHighRiskPatients()));

        highRiskModel.setRowCount(0);
        for (MedicalRecord r : db.getMedicalRecordRepository().findAll()) {
            highRiskModel.addRow(new Object[]{
                    r.getRecordId(), r.getPatientId(), r.getDoctorName(), r.getDate(),
                    r.getDiagnosis(), r.getAssessmentScore() + "/27", r.getRiskLevel().getLabel()
            });
        }
    }

    private JPanel buildStaffPanel() {
        JPanel split = new JPanel(new GridLayout(1, 2, 18, 0));
        split.setOpaque(false);

        // Left: Add / Update Staff Form
        RoundedPanel formCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel("Add or Update Clinical / Front-Desk Staff");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.PRIMARY_TEAL);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        staffRoleCombo = Theme.createComboBox();
        staffRoleCombo.addItem("Doctor");
        staffRoleCombo.addItem("Receptionist");
        staffRoleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        staffRoleCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        staffNameField = Theme.createTextField(20);
        staffEmailField = Theme.createTextField(20);
        staffPhoneField = Theme.createTextField(20);
        staffDeptCombo = Theme.createComboBox();
        for (Department dept : db.getDepartmentRepository().findAll()) {
            staffDeptCombo.addItem(dept.getName());
        }
        staffDeptCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        staffDeptCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        staffSpecOrDeskField = Theme.createTextField(20);
        staffSpecOrDeskField.setText("MD Psychiatry");
        staffFeeOrShiftField = Theme.createTextField(20);
        staffFeeOrShiftField.setText("1000");

        JTextField[] fields = {staffNameField, staffEmailField, staffPhoneField, staffSpecOrDeskField, staffFeeOrShiftField};
        for (JTextField f : fields) {
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            f.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton addBtn = Theme.createPrimaryButton("Add Staff Member");
        addBtn.addActionListener(e -> addStaffMember());
        JButton updateBtn = Theme.createTealButton("Update Selected Staff");
        updateBtn.addActionListener(e -> updateSelectedStaff());
        btnRow.add(addBtn);
        btnRow.add(updateBtn);

        formCard.add(title);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(Theme.createLabel("Staff Role"));
        formCard.add(staffRoleCombo);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Full Name *"));
        formCard.add(staffNameField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Email Address *"));
        formCard.add(staffEmailField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Phone Number *"));
        formCard.add(staffPhoneField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Department (for Doctors)"));
        formCard.add(staffDeptCombo);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Specialization (Doctor) / Desk # (Receptionist)"));
        formCard.add(staffSpecOrDeskField);
        formCard.add(Box.createVerticalStrut(8));
        formCard.add(Theme.createLabel("Consultation Fee ₹ (Doctor) / Shift (Receptionist)"));
        formCard.add(staffFeeOrShiftField);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(btnRow);

        // Right: Staff Table + Remove Action
        RoundedPanel listCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        listCard.setLayout(new BorderLayout(0, 10));
        listCard.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JLabel tblTitle = new JLabel("Doctors & Receptionists Directory");
        tblTitle.setFont(Theme.FONT_SUBTITLE);
        tblTitle.setForeground(Theme.TEXT_SLATE);

        JButton removeBtn = Theme.createDangerButton("Remove Selected");
        removeBtn.addActionListener(e -> removeSelectedStaff());
        bar.add(tblTitle, BorderLayout.WEST);
        bar.add(removeBtn, BorderLayout.EAST);

        String[] cols = {"Staff ID", "Name", "Role", "Dept / Desk", "Fee / Shift", "Email"};
        staffModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        staffTable = new JTable(staffModel);
        Theme.styleTable(staffTable);
        staffTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedStaff();
            }
        });

        listCard.add(bar, BorderLayout.NORTH);
        listCard.add(new JScrollPane(staffTable), BorderLayout.CENTER);

        split.add(formCard);
        split.add(listCard);
        return split;
    }

    private void refreshStaffTable() {
        staffModel.setRowCount(0);
        for (Doctor d : db.getAllDoctors()) {
            staffModel.addRow(new Object[]{
                    d.getUserId(), d.getName(), "Doctor", d.getDepartment(),
                    "₹" + String.format("%.0f", d.getConsultationFee()), d.getEmail()
            });
        }
        for (Receptionist r : db.getAllReceptionists()) {
            staffModel.addRow(new Object[]{
                    r.getUserId(), r.getName(), "Receptionist", r.getDeskNumber(),
                    r.getShift(), r.getEmail()
            });
        }
    }

    private void populateFormFromSelectedStaff() {
        int row = staffTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String id = (String) staffModel.getValueAt(row, 0);
        db.findById(id).ifPresent(u -> {
            staffNameField.setText(u.getName());
            staffEmailField.setText(u.getEmail());
            staffPhoneField.setText(u.getPhone());
            if (u instanceof Doctor d) {
                staffRoleCombo.setSelectedItem("Doctor");
                staffDeptCombo.setSelectedItem(d.getDepartment());
                staffSpecOrDeskField.setText(d.getSpecialization());
                staffFeeOrShiftField.setText(String.format("%.0f", d.getConsultationFee()));
            } else if (u instanceof Receptionist r) {
                staffRoleCombo.setSelectedItem("Receptionist");
                staffSpecOrDeskField.setText(r.getDeskNumber());
                staffFeeOrShiftField.setText(r.getShift());
            }
        });
    }

    private void addStaffMember() {
        String roleChoice = (String) staffRoleCombo.getSelectedItem();
        String name = staffNameField.getText().trim();
        String email = staffEmailField.getText().trim();
        String phone = staffPhoneField.getText().trim();

        if (ValidationUtil.isBlank(name) || !ValidationUtil.isValidEmail(email) || !ValidationUtil.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Valid name, email, and phone are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (db.isEmailTaken(email)) {
            JOptionPane.showMessageDialog(this, "Email already exists in system.",
                    "Duplicate Email", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if ("Doctor".equals(roleChoice)) {
            Double fee = ValidationUtil.parsePositiveDouble(staffFeeOrShiftField.getText());
            if (fee == null) {
                JOptionPane.showMessageDialog(this, "Enter a valid numeric consultation fee.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Doctor d = new Doctor(
                    db.generateDoctorId(), name, email, "doc123", phone,
                    (String) staffDeptCombo.getSelectedItem(),
                    staffSpecOrDeskField.getText(), fee, true
            );
            db.save(d);
        } else {
            Receptionist r = new Receptionist(
                    db.generateReceptionistId(), name, email, "rec123", phone,
                    staffSpecOrDeskField.getText(), staffFeeOrShiftField.getText()
            );
            db.save(r);
        }

        refreshStaffTable();
        JOptionPane.showMessageDialog(this, roleChoice + " added successfully.",
                "Staff Added", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateSelectedStaff() {
        int row = staffTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a staff row from the table to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) staffModel.getValueAt(row, 0);
        User user = db.findById(id).orElse(null);
        if (user == null) {
            return;
        }

        String name = staffNameField.getText().trim();
        String phone = staffPhoneField.getText().trim();
        if (ValidationUtil.isBlank(name) || !ValidationUtil.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Valid name and phone are required.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        user.setName(name);
        user.setPhone(phone);

        if (user instanceof Doctor d) {
            Double fee = ValidationUtil.parsePositiveDouble(staffFeeOrShiftField.getText());
            if (fee == null) {
                JOptionPane.showMessageDialog(this, "Enter a valid numeric consultation fee.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            d.setDepartment((String) staffDeptCombo.getSelectedItem());
            d.setSpecialization(staffSpecOrDeskField.getText());
            d.setConsultationFee(fee);
        } else if (user instanceof Receptionist r) {
            r.setDeskNumber(staffSpecOrDeskField.getText());
            r.setShift(staffFeeOrShiftField.getText());
        }
        db.update(user);
        refreshStaffTable();
        JOptionPane.showMessageDialog(this, "Staff record updated.", "Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void removeSelectedStaff() {
        int row = staffTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a staff member to remove.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) staffModel.getValueAt(row, 0);
        String name = (String) staffModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove staff member " + name + " (" + id + ")?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            db.deleteById(id);
            refreshStaffTable();
        }
    }

    private JPanel buildDirectoryPanel() {
        JPanel split = new JPanel(new GridLayout(2, 1, 0, 16));
        split.setOpaque(false);

        // Top: Searchable Master User Directory
        RoundedPanel dirCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        dirCard.setLayout(new BorderLayout(0, 10));
        dirCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchBar.setOpaque(false);
        searchBar.add(Theme.createLabel("Search Directory:"));
        dirSearchField = Theme.createTextField(22);
        dirRoleFilter = Theme.createComboBox();
        dirRoleFilter.addItem("All Roles");
        for (Role r : Role.values()) {
            dirRoleFilter.addItem(r.getDisplayName());
        }
        JButton searchBtn = Theme.createTealButton("Filter");
        searchBtn.addActionListener(e -> refreshDirectoryTable());
        dirRoleFilter.addActionListener(e -> refreshDirectoryTable());

        searchBar.add(dirSearchField);
        searchBar.add(dirRoleFilter);
        searchBar.add(searchBtn);

        String[] uCols = {"User ID", "Full Name", "Role", "Email", "Phone", "Permissions Summary"};
        dirModel = new DefaultTableModel(uCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable dirTable = new JTable(dirModel);
        Theme.styleTable(dirTable);

        dirCard.add(searchBar, BorderLayout.NORTH);
        dirCard.add(new JScrollPane(dirTable), BorderLayout.CENTER);

        // Bottom: System-Wide Appointment Audit Logs
        RoundedPanel auditCard = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        auditCard.setLayout(new BorderLayout(0, 10));
        auditCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel auditTitle = new JLabel("System-Wide Appointment Audit Log");
        auditTitle.setFont(Theme.FONT_SUBTITLE);
        auditTitle.setForeground(Theme.PRIMARY_TEAL);

        String[] aCols = {"Appointment ID", "Patient", "Doctor", "Department", "Date", "Time", "Status"};
        auditAptModel = new DefaultTableModel(aCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable auditTable = new JTable(auditAptModel);
        Theme.styleTable(auditTable);

        auditCard.add(auditTitle, BorderLayout.NORTH);
        auditCard.add(new JScrollPane(auditTable), BorderLayout.CENTER);

        split.add(dirCard);
        split.add(auditCard);
        return split;
    }

    private void refreshDirectoryAndLogs() {
        refreshDirectoryTable();
        auditAptModel.setRowCount(0);
        for (Appointment a : db.getAppointmentRepository().findAll()) {
            auditAptModel.addRow(new Object[]{
                    a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                    a.getDepartment(), a.getDate(), a.getTimeSlot(), a.getStatus().getLabel()
            });
        }
    }

    private void refreshDirectoryTable() {
        dirModel.setRowCount(0);
        String query = dirSearchField.getText().trim().toLowerCase();
        String roleFilter = (String) dirRoleFilter.getSelectedItem();

        List<User> all = db.findAll();
        for (User u : all) {
            if (roleFilter != null && !"All Roles".equals(roleFilter)
                    && !u.getRole().getDisplayName().equals(roleFilter)) {
                continue;
            }
            if (!query.isEmpty()
                    && !u.getName().toLowerCase().contains(query)
                    && !u.getUserId().toLowerCase().contains(query)
                    && !u.getEmail().toLowerCase().contains(query)) {
                continue;
            }
            dirModel.addRow(new Object[]{
                    u.getUserId(), u.getName(), u.getRole().getDisplayName(),
                    u.getEmail(), u.getPhone(), String.join(", ", u.getPermissions())
            });
        }
    }
}
