import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.*;
import java.util.List;
import java.io.*;

public class Test extends JFrame{
    private JPanel LevelUP;
    private JPanel Start;
    private JPanel CreateAcc;
    private JPanel SignIn;
    private JPanel ForgotPass;
    private JPanel HomePage;
    private JPanel StreakPage;
    private JPanel ChallPage;
    private JPanel LogPage;
    private JPanel AccPage;
    private JButton SignInPageBT;
    private JButton CreateAccPageBT;
    private JTextField CreateUserTextField;
    private JTextField CreatePassTextField;
    private JButton CreateAccountBT;
    private JTextField CheckUsernameField;
    private JButton SignInBT;
    private JTextField CheckPassField;
    private JTextField EnterUsernameTextField;
    private JTextField EnterNewPasswordTextField;
    private JButton ChangePasswordButton;
    private JLabel STKBTNHomePage;
    private JLabel CHALBTNHomePage;
    private JLabel LOGBTNHomePage;
    private JLabel ACCBTNHomePage;
    private JLabel HMBTNStreakPage;
    private JLabel CHALBTNStreakPage;
    private JLabel LOGBTNStreakPage;
    private JLabel ACCBTNStreakPage;
    private JLabel HMBTNChallPage;
    private JLabel STKBTNChallPage;
    private JLabel LOGBTNChallPage;
    private JLabel ACCBTNChallPage;
    private JLabel HMBTNLogPage;
    private JLabel STKBTNLogPage;
    private JLabel CHALBTNLogPage;
    private JLabel ACCBTNLogPage;
    private JLabel HMBTNAccPage;
    private JLabel STKBTNAccPage;
    private JLabel CHALBTNAccPage;
    private JLabel LOGBTNAccPage;
    private JLabel SignInForgotPassword;
    private JLabel FIRESTREAK;
    private JLabel USERNAME;
    private JLabel ACCOUNTID;
    private JProgressBar HMPageProgressBar;
    private JLabel HMPageStreakCount;
    private JLabel HMPageEXPCount;
    private JLabel StreakCount;
    private JLabel SDay;
    private JLabel MDay;
    private JLabel TDay;
    private JLabel WDay;
    private JLabel ThDay;
    private JLabel FDay;
    private JLabel StDay;
    private JProgressBar ChallPageProgressBar;
    private JPanel TimerJPanel;
    private JButton CompleteChallengeButton;
    private JLabel RewardLabel;
    private JLabel RewardCount;
    private JButton LogWorkoutButton;
    private JCheckBox checkBox1;
    private JCheckBox checkBox2;
    private JCheckBox checkBox3;
    private JCheckBox checkBox4;
    private JCheckBox checkBox5;
    private JCheckBox checkBox6;
    private JCheckBox checkBox7;
    private JCheckBox checkBox8;
    private JCheckBox checkBox9;
    private JCheckBox checkBox10;
    private JCheckBox checkBox11;
    private JCheckBox checkBox12;
    private JCheckBox checkBox13;
    private JCheckBox checkBox14;
    private JCheckBox checkBox15;
    private JCheckBox checkBox16;
    private JComboBox ProteinComboBox;
    private JComboBox CarbohydratesComboBox;
    private JButton LogMealButton;
    private JLabel HomePageDisplayName;
    private JLabel HomePageDisplayDate;
    private JButton SignOutButton;
    private JLabel CPassAccPage;
    private JLabel AppFBAccPage;
    private JLabel CheckLogAccPage;
    private JPanel Days;
    private JCheckBox Chall1;
    private JCheckBox Chall2;
    private JCheckBox Chall3;
    private JCheckBox Chall4;
    private JLabel ChallCount1;
    private JLabel ChallCount2;
    private JLabel ChallCount3;
    private JLabel ChallCount4;
    private JPanel Challenge;

    // Current logged-in user
    private static User currentUser = null;

    // User credentials storage
    private static Map<String, String> users = new HashMap<>();

    Test(){
        setTitle("LevelUP Fitness Tracker");
        setContentPane(LevelUP);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        // Initialize placeholder text for fields
        CheckUsernameField.setText("Username or Email");
        CheckUsernameField.setForeground(Color.GRAY);
        CheckPassField.setText("Password");
        CheckPassField.setForeground(Color.GRAY);
        EnterUsernameTextField.setText("Enter Username");
        EnterUsernameTextField.setForeground(Color.GRAY);
        EnterNewPasswordTextField.setText("Enter New Password");
        EnterNewPasswordTextField.setForeground(Color.GRAY);

        // Also set placeholder for Create Account fields
        CreateUserTextField.setText("");
        CreatePassTextField.setText("");

        // Initialize display labels
        if (HMPageEXPCount != null) {
            HMPageEXPCount.setText("XP: 0");
            HMPageEXPCount.setForeground(Color.BLACK);
        }
        if (HMPageStreakCount != null) {
            HMPageStreakCount.setText("Streak: 0 days");
            HMPageStreakCount.setForeground(Color.BLACK);
        }

        // Load existing users
        loadUsers();

        // Show Start page first
        CardLayout cl = (CardLayout) LevelUP.getLayout();
        cl.show(LevelUP, "Start");

        // Setup focus listeners
        setupFocusListeners();

        // Setup button listeners
        setupButtonListeners();

        // Setup navigation
        setupNavigation();

        // Setup label click listeners
        setupLabelClickListeners();

        // Setup live date display
        setupLiveDateDisplay();
    }

    // ========== AUTHENTICATION METHODS ==========

    private static String hashPassword(String password) {
        try {
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashedBytes = md.digest(password.getBytes());

            byte[] combined = new byte[salt.length + hashedBytes.length];
            System.arraycopy(salt, 0, combined, 0, salt.length);
            System.arraycopy(hashedBytes, 0, combined, salt.length, hashedBytes.length);

            return Base64.getEncoder().encodeToString(combined);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private static boolean verifyPassword(String password, String storedHash) {
        try {
            byte[] combined = Base64.getDecoder().decode(storedHash);
            byte[] salt = new byte[16];
            byte[] storedHashBytes = new byte[combined.length - 16];

            System.arraycopy(combined, 0, salt, 0, 16);
            System.arraycopy(combined, 16, storedHashBytes, 0, storedHashBytes.length);

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] testHash = md.digest(password.getBytes());

            return MessageDigest.isEqual(testHash, storedHashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private static void loadUsers() {
        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    String lowercaseUsername = parts[0].toLowerCase();
                    users.put(lowercaseUsername, parts[1]);
                }
            }
        } catch (FileNotFoundException e) {
            // File not found means no users yet
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading users: " + e.getMessage());
        }
    }

    private static void saveUserToFile(String username, String hashedPassword) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("users.txt", true))) {
            writer.write(username + "," + hashedPassword);
            writer.newLine();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving user: " + e.getMessage());
        }
    }

    private void updatePasswordInFile(String username, String newHashedPassword) {
        Map<String, String> tempUsers = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    tempUsers.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            // File might not exist yet
        }

        tempUsers.put(username, newHashedPassword);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("users.txt"))) {
            for (Map.Entry<String, String> entry : tempUsers.entrySet()) {
                writer.write(entry.getKey() + "," + entry.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error updating password in file: " + e.getMessage());
        }
    }

    // ========== FOCUS LISTENERS ==========

    private void setupFocusListeners() {
        CheckUsernameField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (CheckUsernameField.getText().equals("Username or Email")) {
                    CheckUsernameField.setText("");
                    CheckUsernameField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (CheckUsernameField.getText().isEmpty()) {
                    CheckUsernameField.setText("Username or Email");
                    CheckUsernameField.setForeground(Color.GRAY);
                }
            }
        });

        CheckPassField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (CheckPassField.getText().equals("Password")) {
                    CheckPassField.setText("");
                    CheckPassField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (CheckPassField.getText().isEmpty()) {
                    CheckPassField.setText("Password");
                    CheckPassField.setForeground(Color.GRAY);
                }
            }
        });

        EnterUsernameTextField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (EnterUsernameTextField.getText().equals("Enter Username")) {
                    EnterUsernameTextField.setText("");
                    EnterUsernameTextField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (EnterUsernameTextField.getText().isEmpty()) {
                    EnterUsernameTextField.setText("Enter Username");
                    EnterUsernameTextField.setForeground(Color.GRAY);
                }
            }
        });

        EnterNewPasswordTextField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (EnterNewPasswordTextField.getText().equals("Enter New Password")) {
                    EnterNewPasswordTextField.setText("");
                    EnterNewPasswordTextField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (EnterNewPasswordTextField.getText().isEmpty()) {
                    EnterNewPasswordTextField.setText("Enter New Password");
                    EnterNewPasswordTextField.setForeground(Color.GRAY);
                }
            }
        });
    }

    // ========== NAVIGATION SETUP ==========

    private void setupNavigation() {
        List<JLabel> STKBTNs = Arrays.asList(
                STKBTNHomePage, STKBTNChallPage, STKBTNLogPage, STKBTNAccPage
        );

        List<JLabel> CHALBTNs = Arrays.asList(
                CHALBTNHomePage, CHALBTNStreakPage, CHALBTNLogPage, CHALBTNAccPage
        );

        List<JLabel> LOGBTNs = Arrays.asList(
                LOGBTNHomePage, LOGBTNStreakPage, LOGBTNChallPage, LOGBTNAccPage
        );

        List<JLabel> HMBTNs = Arrays.asList(
                HMBTNStreakPage, HMBTNChallPage, HMBTNLogPage, HMBTNAccPage
        );

        List<JLabel> ACCBTNs = Arrays.asList(
                ACCBTNHomePage, ACCBTNStreakPage, ACCBTNChallPage, ACCBTNLogPage
        );

        List<JLabel> allButtons = new ArrayList<>();
        allButtons.addAll(STKBTNs);
        allButtons.addAll(CHALBTNs);
        allButtons.addAll(LOGBTNs);
        allButtons.addAll(HMBTNs);
        allButtons.addAll(ACCBTNs);

        MouseAdapter goToHomePage = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "HomePage");
                updateHomePage();
            }
        };

        MouseAdapter goToStreakPage = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "StreakPage");
            }
        };

        MouseAdapter goToChallengePage = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "ChallPage");
            }
        };

        MouseAdapter goToLogPage = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "LogPage");
            }
        };

        MouseAdapter goToAccountPage = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "AccPage");
            }
        };

        for (JLabel lbl : HMBTNs) {
            lbl.addMouseListener(goToHomePage);
        }

        for (JLabel lbl : STKBTNs) {
            lbl.addMouseListener(goToStreakPage);
        }

        for (JLabel lbl : CHALBTNs) {
            lbl.addMouseListener(goToChallengePage);
        }

        for (JLabel lbl : LOGBTNs) {
            lbl.addMouseListener(goToLogPage);
        }

        for (JLabel lbl : ACCBTNs) {
            lbl.addMouseListener(goToAccountPage);
        }

        for (JLabel lbl : allButtons) {
            lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        SignInPageBT.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "SignIn");
            }
        });

        CreateAccPageBT.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "CreateAcc");
            }
        });

        SignInForgotPassword.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "ForgotPass");
                SignInForgotPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });

        SignOutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentUser = null;
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "SignIn");
                updateHomePage();
            }
        });

        CPassAccPage.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CardLayout cl = (CardLayout) LevelUP.getLayout();
                cl.show(LevelUP, "ForgotPass");
                SignInForgotPassword.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        });
    }

    // ========== DATE DISPLAY ==========

    private void setupLiveDateDisplay() {
        // Update immediately
        updateDateDisplay();

        // Update every minute (60000 milliseconds)
        javax.swing.Timer timer = new javax.swing.Timer(60000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateDateDisplay();
            }
        });
        timer.start();
    }

    private void updateDateDisplay() {
        // Get current date
        java.time.LocalDate today = java.time.LocalDate.now();

        // Format: Month, day, and year (e.g., "January 15, 2024")
        String formattedDate = today.format(java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy"));

        // Set the text
        HomePageDisplayDate.setText(formattedDate);
    }

    // ========== BUTTON LISTENERS ==========

    private void setupButtonListeners() {
        SignInBT.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = CheckUsernameField.getText().trim();
                String password = CheckPassField.getText();

                boolean isUsernamePlaceholder = username.equals("Username or Email") || username.isEmpty();
                boolean isPasswordPlaceholder = password.equals("Password") || password.isEmpty();

                if (isUsernamePlaceholder || isPasswordPlaceholder) {
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Please enter both username and password",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                String lowercaseUsername = username.toLowerCase();

                if (users.containsKey(lowercaseUsername)) {
                    String storedHash = users.get(lowercaseUsername);

                    if (verifyPassword(password, storedHash)) {
                        String originalUsername = null;
                        for (String storedUsername : users.keySet()) {
                            if (storedUsername.toLowerCase().equals(lowercaseUsername)) {
                                originalUsername = storedUsername;
                                break;
                            }
                        }

                        if (originalUsername != null) {
                            currentUser = User.register(originalUsername, originalUsername, storedHash);

                            if (currentUser != null) {
                                CheckUsernameField.setText("");
                                CheckPassField.setText("");

                                CardLayout cl = (CardLayout) LevelUP.getLayout();
                                cl.show(LevelUP, "HomePage");

                                updateHomePage();
                                return;
                            }
                        }
                    }
                }

                JOptionPane.showMessageDialog(
                        Test.this,
                        "Invalid username or password",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                CheckPassField.setText("");
            }
        });

        CreateAccountBT.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = CreateUserTextField.getText().trim();
                String password = CreatePassTextField.getText();

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Please fill in all fields",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                String lowercaseUsername = username.toLowerCase();
                if (users.containsKey(lowercaseUsername)) {
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Username already taken",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                String hashedPassword = hashPassword(password);

                users.put(lowercaseUsername, hashedPassword);
                saveUserToFile(username, hashedPassword);

                currentUser = User.register(username, username, hashedPassword);

                if (currentUser != null) {
                    CreateUserTextField.setText("");
                    CreatePassTextField.setText("");

                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Account created successfully! Please sign in.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    CardLayout cl = (CardLayout) LevelUP.getLayout();
                    cl.show(LevelUP, "SignIn");

                    CheckUsernameField.setText("");
                    CheckPassField.setText("");

                } else {
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Registration failed",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        ChangePasswordButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = EnterUsernameTextField.getText().trim();
                String newPassword = EnterNewPasswordTextField.getText();

                boolean isUsernamePlaceholder = username.equals("Enter Username") || username.isEmpty();
                boolean isPasswordPlaceholder = newPassword.equals("Enter New Password") || newPassword.isEmpty();

                if (isUsernamePlaceholder || isPasswordPlaceholder) {
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Please enter both username and new password",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                if (username.isEmpty() || newPassword.isEmpty()) {
                    EnterUsernameTextField.setBackground(Color.PINK);
                    EnterNewPasswordTextField.setBackground(Color.PINK);
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Please fill in all fields",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                String lowercaseUsername = username.toLowerCase();

                if (!users.containsKey(lowercaseUsername)) {
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Username not found. Please check the username and try again.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    EnterUsernameTextField.setBackground(Color.PINK);
                    return;
                }

                if (newPassword.length() < 6) {
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Password must be at least 6 characters long",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    EnterNewPasswordTextField.setBackground(Color.PINK);
                    return;
                }

                try {
                    String newHashedPassword = hashPassword(newPassword);

                    String originalUsername = null;
                    for (String storedUsername : users.keySet()) {
                        if (storedUsername.toLowerCase().equals(lowercaseUsername)) {
                            originalUsername = storedUsername;
                            break;
                        }
                    }

                    if (originalUsername != null) {
                        users.put(lowercaseUsername, newHashedPassword);
                        updatePasswordInFile(originalUsername, newHashedPassword);

                        JOptionPane.showMessageDialog(
                                Test.this,
                                "Password has been reset successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        EnterUsernameTextField.setText("");
                        EnterNewPasswordTextField.setText("");

                        EnterUsernameTextField.setBackground(Color.WHITE);
                        EnterNewPasswordTextField.setBackground(Color.WHITE);

                        javax.swing.Timer timer = new javax.swing.Timer(200, new ActionListener() {
                            @Override
                            public void actionPerformed(ActionEvent evt) {
                                CardLayout cl = (CardLayout) LevelUP.getLayout();
                                cl.show(LevelUP, "SignIn");

                                EnterUsernameTextField.setText("Enter Username");
                                EnterUsernameTextField.setForeground(Color.GRAY);
                                EnterUsernameTextField.setBackground(Color.WHITE);

                                EnterNewPasswordTextField.setText("Enter New Password");
                                EnterNewPasswordTextField.setForeground(Color.GRAY);
                                EnterNewPasswordTextField.setBackground(Color.WHITE);
                            }
                        });
                        timer.setRepeats(false);
                        timer.start();

                    } else {
                        JOptionPane.showMessageDialog(
                                Test.this,
                                "Error: Could not find user data",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            Test.this,
                            "Error resetting password: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        // Add XP test button
        CompleteChallengeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentUser != null) {
                    // Add XP to user
                    int currentXP = currentUser.getXp();
                    currentUser.setXp(currentXP + 50); // Add 50 XP

                    // Update display
                    updateHomePage();

                    JOptionPane.showMessageDialog(Test.this,
                            "+50 XP!\nTotal XP: " + currentUser.getXp(),
                            "Challenge Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(Test.this,
                            "Please log in first!",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    // ========== LABEL CLICK LISTENERS ==========

    private void setupLabelClickListeners() {
        // No FIRESTREAK click listener - removed
    }

    // ========== USER CONTENT MANAGEMENT ==========

    private void updateHomePage() {
        if (currentUser != null) {
            HomePageDisplayName.setText("Welcome, " + currentUser.getName() + "!");
            USERNAME.setText("Username: " + currentUser.getUsername());
            ACCOUNTID.setText("ID: " + currentUser.getUserId());

            // Update date display
            updateDateDisplay();

            // Update progress bar and XP display
            if (HMPageProgressBar != null) {
                int progress = (int) ((currentUser.getXp() % 500) / 500.0 * 100);
                HMPageProgressBar.setValue(progress);
            }
            if (HMPageEXPCount != null) {
                HMPageEXPCount.setText(String.valueOf(currentUser.getXp()));
                HMPageEXPCount.setForeground(Color.BLACK);
            }

            // Update streak display
            if (HMPageStreakCount != null) {
                Streak streak = currentUser.getCurrentStreak();
                HMPageStreakCount.setText(streak.getCurrentStreak() + " days");
                HMPageStreakCount.setForeground(Color.BLACK);
            }

        } else {
            HomePageDisplayName.setText("Welcome to LevelUP!");
            USERNAME.setText("Not logged in");
            ACCOUNTID.setText("Please sign in");

            // Update date display
            updateDateDisplay();

            // Reset progress indicators
            if (HMPageProgressBar != null) {
                HMPageProgressBar.setValue(0);
            }
            if (HMPageEXPCount != null) {
                HMPageEXPCount.setText("XP: 0");
                HMPageEXPCount.setForeground(Color.BLACK);
            }
            if (HMPageStreakCount != null) {
                HMPageStreakCount.setText("Streak: 0 days");
                HMPageStreakCount.setForeground(Color.BLACK);
            }
        }
    }

    // ========== MAIN METHOD ==========

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
                JFrame.setDefaultLookAndFeelDecorated(true);

            } catch (Exception e) {
                System.err.println("Failed to set Look and Feel: " + e.getMessage());
            }

            Test frame = new Test();
            frame.setVisible(true);
        });
    }
}
