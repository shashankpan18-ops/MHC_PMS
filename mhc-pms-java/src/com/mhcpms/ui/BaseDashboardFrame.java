package com.mhcpms.ui;

import com.mhcpms.model.User;
import com.mhcpms.service.HospitalDatabase;
import com.mhcpms.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public abstract class BaseDashboardFrame extends JFrame {
    protected final User currentUser;
    protected final HospitalDatabase db = HospitalDatabase.getInstance();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentDeck = new JPanel(cardLayout);
    private final JPanel navContainer = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final JLabel pageHeadingLabel = new JLabel();

    protected BaseDashboardFrame(User currentUser) {
        this.currentUser = currentUser;

        setTitle(currentUser.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_SOFT_GRAY);

        // Left Sidebar (Apollo Deep Teal)
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(255, getHeight()));
        sidebar.setBackground(Theme.PRIMARY_TEAL);
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));

        // Brand & User Identity
        JPanel topSidebar = new JPanel();
        topSidebar.setOpaque(false);
        topSidebar.setLayout(new BoxLayout(topSidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("APOLLO MINDCARE");
        brand.setFont(Theme.FONT_TITLE);
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel systemTag = new JLabel("MHC-PMS  •  " + currentUser.getRole().getDisplayName() + " Portal");
        systemTag.setFont(Theme.FONT_SMALL);
        systemTag.setForeground(Theme.ACCENT_GOLD);
        systemTag.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel userBox = new JPanel();
        userBox.setBackground(Theme.PRIMARY_TEAL_DARK);
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        userBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        userBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userName = new JLabel(currentUser.getName());
        userName.setFont(Theme.FONT_BOLD);
        userName.setForeground(Color.WHITE);

        JLabel userId = new JLabel("ID: " + currentUser.getUserId());
        userId.setFont(Theme.FONT_SMALL);
        userId.setForeground(new Color(0xCB, 0xEC, 0xF5));

        userBox.add(userName);
        userBox.add(Box.createVerticalStrut(3));
        userBox.add(userId);

        topSidebar.add(brand);
        topSidebar.add(Box.createVerticalStrut(2));
        topSidebar.add(systemTag);
        topSidebar.add(Box.createVerticalStrut(18));
        topSidebar.add(userBox);
        topSidebar.add(Box.createVerticalStrut(20));

        navContainer.setOpaque(false);
        navContainer.setLayout(new BoxLayout(navContainer, BoxLayout.Y_AXIS));
        navContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSidebar.add(navContainer);

        sidebar.add(topSidebar, BorderLayout.NORTH);

        // Logout Button at Bottom of Sidebar
        JButton logoutBtn = Theme.createPrimaryButton("Logout to Portal");
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.addActionListener(e -> performLogout());
        sidebar.add(logoutBtn, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);

        // Main Right Area (Top Bar + Content Deck)
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(Theme.BG_SOFT_GRAY);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.BG_WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(14, 26, 14, 26)
        ));

        pageHeadingLabel.setFont(Theme.FONT_TITLE);
        pageHeadingLabel.setForeground(Theme.TEXT_SLATE);

        JLabel dateBadge = new JLabel("Clinical Date: " + LocalDate.now() + "   |   24/7 Crisis Line: 1800-599-0019");
        dateBadge.setFont(Theme.FONT_SMALL);
        dateBadge.setForeground(Theme.TEXT_MUTED);

        topBar.add(pageHeadingLabel, BorderLayout.WEST);
        topBar.add(dateBadge, BorderLayout.EAST);

        contentDeck.setBackground(Theme.BG_SOFT_GRAY);
        contentDeck.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        mainArea.add(topBar, BorderLayout.NORTH);
        mainArea.add(contentDeck, BorderLayout.CENTER);

        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    protected void addNavSection(String key, String label, JComponent panel, Runnable onSelect) {
        contentDeck.add(panel, key);

        JButton btn = new JButton(label);
        btn.setFont(Theme.FONT_BOLD);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setOpaque(true);

        btn.addActionListener(e -> {
            switchToSection(key, label);
            if (onSelect != null) {
                onSelect.run();
            }
        });

        navButtons.put(key, btn);
        navContainer.add(btn);
        navContainer.add(Box.createVerticalStrut(6));
    }

    protected void switchToSection(String key, String heading) {
        cardLayout.show(contentDeck, key);
        pageHeadingLabel.setText(heading);

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton b = entry.getValue();
            if (entry.getKey().equals(key)) {
                b.setBackground(Theme.ACCENT_GOLD);
                b.setForeground(Theme.TEXT_SLATE);
            } else {
                b.setBackground(Theme.PRIMARY_TEAL_DARK);
                b.setForeground(Color.WHITE);
            }
        }
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Sign out of " + currentUser.getName() + "'s session?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            db.logout();
            dispose();
            new PortalLauncherFrame().setVisible(true);
        }
    }
}
