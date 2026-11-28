package com.mhcpms;

import com.mhcpms.service.HospitalDatabase;
import com.mhcpms.ui.PortalLauncherFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize singleton database before launching UI
        HospitalDatabase.getInstance();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback to default Look and Feel
            }
            new PortalLauncherFrame().setVisible(true);
        });
    }
}
