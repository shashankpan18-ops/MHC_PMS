package com.mhcpms.ui;

import com.mhcpms.model.Role;
import com.mhcpms.util.RoundedPanel;
import com.mhcpms.util.Theme;

import javax.swing.*;
import java.awt.*;

public class PortalLauncherFrame extends JFrame {

    public PortalLauncherFrame() {
        setTitle("Apollo MindCare — MHC-PMS Health Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_SOFT_GRAY);

        // Top Apollo Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY_TEAL);
        header.setBorder(BorderFactory.createEmptyBorder(20, 32, 20, 32));

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("APOLLO MINDCARE  |  MHC-PMS HEALTH PORTAL");
        title.setFont(Theme.FONT_HERO);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Mental Health Care — Patient Management System  •  Compassionate, Confidential & Clinical Excellence");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(new Color(0xD9, 0xF2, 0xF7));

        brandBox.add(title);
        brandBox.add(Box.createVerticalStrut(4));
        brandBox.add(subtitle);
        header.add(brandBox, BorderLayout.WEST);

        // Helpline Badge in Header
        RoundedPanel helplineBadge = new RoundedPanel(12, Theme.PRIMARY_TEAL_DARK, Theme.ACCENT_GOLD);
        helplineBadge.setLayout(new BoxLayout(helplineBadge, BoxLayout.Y_AXIS));
        helplineBadge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        JLabel helplineTitle = new JLabel("24/7 CRISIS HELPLINE");
        helplineTitle.setFont(Theme.FONT_SMALL);
        helplineTitle.setForeground(Theme.ACCENT_GOLD);

        JLabel helplineNumber = new JLabel("1800-599-0019  |  Ext. 911");
        helplineNumber.setFont(Theme.FONT_SUBTITLE);
        helplineNumber.setForeground(Color.WHITE);

        helplineBadge.add(helplineTitle);
        helplineBadge.add(helplineNumber);
        header.add(helplineBadge, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // Center Content
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(Theme.BG_SOFT_GRAY);
        center.setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));

        JPanel introPanel = new JPanel(new BorderLayout());
        introPanel.setOpaque(false);
        JLabel selectTitle = new JLabel("Select Your Portal to Sign In");
        selectTitle.setFont(Theme.FONT_TITLE);
        selectTitle.setForeground(Theme.TEXT_SLATE);
        JLabel selectSub = new JLabel("Choose a dedicated role portal below. Demo credentials are pre-filled on each login screen.");
        selectSub.setFont(Theme.FONT_BODY);
        selectSub.setForeground(Theme.TEXT_MUTED);
        introPanel.add(selectTitle, BorderLayout.NORTH);
        introPanel.add(selectSub, BorderLayout.SOUTH);
        center.add(introPanel, BorderLayout.NORTH);

        // 2x2 Role Cards Grid
        JPanel cardsGrid = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsGrid.setOpaque(false);

        cardsGrid.add(createRoleCard(
                Role.PATIENT,
                "Patient Portal",
                "Book psychiatry & therapy appointments, view upcoming visits, inspect medical history, prescriptions, and wellness tips.",
                "aarav.sharma@patient.org"
        ));
        cardsGrid.add(createRoleCard(
                Role.DOCTOR,
                "Doctor Portal",
                "Review today's clinical schedule, evaluate patient EHR history, assign mental health risk levels, and issue prescriptions.",
                "kavita.rao@apollo-mhc.org"
        ));
        cardsGrid.add(createRoleCard(
                Role.RECEPTIONIST,
                "Receptionist Portal",
                "Register walk-in patients (MHC-XXXX), coordinate appointment desk bookings, check-in arrivals, and issue billing receipts.",
                "sneha.desk@apollo-mhc.org"
        ));
        cardsGrid.add(createRoleCard(
                Role.ADMIN,
                "Admin Portal",
                "Monitor hospital KPIs & high-risk follow-ups, manage doctors and receptionists, and audit system-wide directories.",
                "admin@apollo-mhc.org"
        ));

        center.add(cardsGrid, BorderLayout.CENTER);

        // Emergency & Clinical Safety Footer Strip
        RoundedPanel emergencyStrip = new RoundedPanel(12, new Color(0xFF, 0xFB, 0xEB), Theme.ACCENT_GOLD);
        emergencyStrip.setLayout(new BorderLayout(16, 0));
        emergencyStrip.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel emergencyText = new JLabel(
                "<html><b>Mental Health Emergency Notice:</b> If you or someone you care for is experiencing an acute psychiatric crisis, " +
                "call our 24/7 Tele-MANAS / Apollo MindCare Helpline at <b>1800-599-0019</b> or visit the nearest Emergency Triage Desk immediately.</html>"
        );
        emergencyText.setFont(Theme.FONT_BODY);
        emergencyText.setForeground(Theme.TEXT_SLATE);
        emergencyStrip.add(emergencyText, BorderLayout.CENTER);

        center.add(emergencyStrip, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createRoleCard(Role role, String heading, String description, String demoEmail) {
        RoundedPanel card = new RoundedPanel(14, Theme.BG_WHITE, Theme.BORDER_LIGHT);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel badge = new JLabel(role.getDisplayName().toUpperCase());
        badge.setFont(Theme.FONT_SMALL);
        badge.setForeground(Theme.PRIMARY_TEAL);
        badge.setOpaque(true);
        badge.setBackground(Theme.PRIMARY_TEAL_LIGHT);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JLabel demoTag = new JLabel("Demo: " + demoEmail);
        demoTag.setFont(Theme.FONT_SMALL);
        demoTag.setForeground(Theme.TEXT_MUTED);

        top.add(badge, BorderLayout.WEST);
        top.add(demoTag, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(heading);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_SLATE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea desc = new JTextArea(description);
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(Theme.TEXT_MUTED);
        desc.setOpaque(false);
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(title);
        body.add(Box.createVerticalStrut(6));
        body.add(desc);

        JButton enterBtn = Theme.createPrimaryButton("Open " + heading + "  →");
        enterBtn.addActionListener(e -> openLoginForRole(role));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(enterBtn);

        card.add(top, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private void openLoginForRole(Role role) {
        dispose();
        new RoleLoginFrame(role).setVisible(true);
    }
}
