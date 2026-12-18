import javax.swing.*;
import java.awt.*;

public final class DemoLauncher {
    private DemoLauncher() {}

    public static void main(String[] args) {
        System.setProperty("endmin.demo", "true");
        SwingUtilities.invokeLater(LoginWindow::new);
    }

    public static void showWelcome() {
        if (!Boolean.getBoolean("endmin.demo")) {
            throw new IllegalStateException("Demo mode is not enabled.");
        }
        JFrame window = new JFrame("Endmin Showdown - Portfolio Demo");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(17, 29, 39));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel title = new JLabel("ENDMIN SHOWDOWN", SwingConstants.CENTER);
        title.setForeground(new Color(163, 227, 203));
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        panel.add(title, c);
        c.gridy++;
        JLabel subtitle = new JLabel("Portfolio Demo", SwingConstants.CENTER);
        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(subtitle, c);
        c.gridy++;
        JLabel info = new JLabel("<html><center>Play with fictional local data.<br>No email or password required.<br>Progress resets when the application exits.</center></html>", SwingConstants.CENTER);
        info.setForeground(Color.WHITE);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(info, c);
        c.gridy++;
        JButton play = UIUtils.createRippleButton("Play Demo", new Color(0, 150, 136), new Color(0, 255, 200, 80));
        play.setForeground(Color.WHITE);
        play.setFont(new Font("Segoe UI", Font.BOLD, 16));
        play.setPreferredSize(new Dimension(260, 48));
        panel.add(play, c);
        window.getRootPane().setDefaultButton(play);
        play.addActionListener(event -> {
            try {
                Player player = DatabaseFactory.getDatabase().getPlayer("demo_player");
                if (player == null) {
                    throw new IllegalStateException("Demo player was not initialized.");
                }
                new MainGameWindow(player);
                window.dispose();
            } catch (RuntimeException ex) {
                System.err.println("Demo launch failed: " + ex.getClass().getSimpleName());
                JOptionPane.showMessageDialog(window, "Could not start the demo. Check the CMD output.", "Demo error", JOptionPane.ERROR_MESSAGE);
            }
        });
        window.setContentPane(panel);
        window.pack();
        window.setMinimumSize(new Dimension(480, 320));
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
