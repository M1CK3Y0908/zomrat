package arcadium.auth;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.CountDownLatch;

public class SwingAuthGUI extends JFrame {
    private final CountDownLatch latch;
    
    public SwingAuthGUI(CountDownLatch latch) {
        this.latch = latch;
        
        setTitle("Arcadium - Authentication");
        setSize(350, 220);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setResizable(false);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0); // Forcibly terminate if closed without login
            }
        });
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JLabel userLabel = new JLabel("Username:");
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(userLabel, gbc);
        
        JTextField userField = new JTextField(15);
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(userField, gbc);
        
        JLabel passLabel = new JLabel("Password:");
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(passLabel, gbc);
        
        JPasswordField passField = new JPasswordField(15);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(passField, gbc);
        
        JButton loginButton = new JButton("Login");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        panel.add(loginButton, gbc);
        
        JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        gbc.gridy = 3;
        panel.add(statusLabel, gbc);
        
        loginButton.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();
            
            if (user.isEmpty() || pass.isEmpty()) {
                statusLabel.setText("Please enter username and password.");
                return;
            }
            
            loginButton.setEnabled(false);
            statusLabel.setForeground(Color.BLUE);
            statusLabel.setText("Logging in...");
            
            new Thread(() -> {
                String result = WebClient.login(user, pass);
                SwingUtilities.invokeLater(() -> {
                    if ("SUCCESS".equals(result)) {
                        statusLabel.setForeground(new Color(0, 150, 0));
                        statusLabel.setText("Login successful! Starting game...");
                        // Give it half a second so user can see it's successful
                        new Timer(500, evt -> {
                            dispose();
                            latch.countDown();
                        }).start();
                    } else {
                        loginButton.setEnabled(true);
                        statusLabel.setForeground(Color.RED);
                        statusLabel.setText(result);
                    }
                });
            }).start();
        });
        
        add(panel);
    }
    
    public static void displayAndWait() {
        CountDownLatch latch = new CountDownLatch(1);
        SwingUtilities.invokeLater(() -> {
            SwingAuthGUI gui = new SwingAuthGUI(latch);
            gui.setVisible(true);
        });
        try {
            latch.await();
        } catch (InterruptedException e) {
            System.exit(0);
        }
    }
}
