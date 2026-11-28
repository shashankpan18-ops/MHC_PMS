package com.mhcpms.ui;

import com.mhcpms.model.*;
import com.mhcpms.service.HospitalDatabase;
import com.mhcpms.util.RoundedPanel;
import com.mhcpms.util.Theme;
import com.mhcpms.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class RoleLoginFrame extends JFrame {
    private final Role role;
    private final JTextField emailField;
    private final JPasswordField passwordField;

    public RoleLoginFrame(Role role) {
        this.role = role;

        setTitle("Apollo MindCare — " + role.getDisplayName() + " Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(540, 540);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_SOFT_GRAY);

        // Top Teal Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY_TEAL);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel headerTitle = new JLabel("APOLLO MINDCARE  •  " + role.getDisplayName().toUpperCase() + " PORTAL");
        headerTitle.setFont(Theme.FONT_SUBTITLE);
        headerTitle.setForeground(Color.WHITE);

        JButton backBtn = Theme.createOutlineButton("← All Portals");
        backBtn.addActionListener(e -> {
            dispose();
            new PortalLauncherFrame().setVisible(true);
        });

        header.add(headerTitle, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        // Login Card Container
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setBackground(Theme.BG_SOFT_GRAY);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        RoundedPanel card = new RoundedPanel(16, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));
        card.setPreferredSize(new Dimension(440, 390));

        JLabel titleLabel = new JLabel("Sign in as " + role.getDisplayName());
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.TEXT_SLATE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLabel = new JLabel("Enter your Apollo MindCare credentials to access your workspace.");
        subLabel.setFont(Theme.FONT_SMALL);
        subLabel.setForeground(Theme.TEXT_MUTED);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Pre-filled demo credentials based on role
        String demoEmail = getDemoEmail(role);
        String demoPassword = getDemoPassword(role);

        JLabel emailLabel = Theme.createLabel("Email Address");
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailField = Theme.createTextField(24);
        emailField.setText(demoEmail);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLabel = Theme.createLabel("Password");
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField = Theme.createPasswordField(24);
        passwordField.setText(demoPassword);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Demo Credentials Banner
        RoundedPanel demoBox = new RoundedPanel(10, Theme.PRIMARY_TEAL_LIGHT, Theme.PRIMARY_TEAL);
        demoBox.setLayout(new BoxLayout(demoBox, BoxLayout.Y_AXIS));
        demoBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        demoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel demoHeader = new JLabel("Pre-filled Demo Credentials (" + role.getDisplayName() + ")");
        demoHeader.setFont(Theme.FONT_BOLD);
        demoHeader.setForeground(Theme.PRIMARY_TEAL_DARK);

        JLabel demoDetails = new JLabel("Email: " + demoEmail + "   |   Password: " + demoPassword);
        demoDetails.setFont(Theme.FONT_SMALL);
        demoDetails.setForeground(Theme.TEXT_SLATE);

        demoBox.add(demoHeader);
        demoBox.add(Box.createVerticalStrut(3));
        demoBox.add(demoDetails);

        JButton loginBtn = Theme.createPrimaryButton("Sign In to " + role.getDisplayName() + " Dashboard");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.addActionListener(e -> handleLogin());

        // Support pressing Enter inside password field
        passwordField.addActionListener(e -> handleLogin());

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subLabel);
        card.add(Box.createVerticalStrut(18));
        card.add(emailLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(emailField);
        card.add(Box.createVerticalStrut(12));
        card.add(passLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(16));
        card.add(demoBox);
        card.add(Box.createVerticalStrut(18));
        card.add(loginBtn);

        centerWrap.add(card);
        root.add(centerWrap, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ValidationUtil.isBlank(password)) {
            JOptionPane.showMessageDialog(this,
                    "Password cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Optional<User> result = HospitalDatabase.getInstance().authenticate(email, password, role);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Invalid email or password for the " + role.getDisplayName() + " portal.",
                    "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User user = result.get();
        dispose();
        switch (role) {
            case PATIENT -> new PatientDashboardFrame((Patient) user).setVisible(true);
            case DOCTOR -> new DoctorDashboardFrame((Doctor) user).setVisible(true);
            case RECEPTIONIST -> new ReceptionistDashboardFrame((Receptionist) user).setVisible(true);
            case ADMIN -> new AdminDashboardFrame((Admin) user).setVisible(true);
        }
    }

    private static String getDemoEmail(Role role) {
        return switch (role) {
            case PATIENT -> "aarav.sharma@patient.org";
            case DOCTOR -> "kavita.rao@apollo-mhc.org";
            case RECEPTIONIST -> "sneha.desk@apollo-mhc.org";
            case ADMIN -> "admin@apollo-mhc.org";
        };
    }

    private static String getDemoPassword(Role role) {
        return switch (role) {
            case PATIENT -> "pat123";
            case DOCTOR -> "doc123";
            case RECEPTIONIST -> "rec123";
            case ADMIN -> "admin123";
        };
    }
}
