import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class SimpleMenuApp {

    private JFrame frame;
    private JTextArea textArea;

    // One random "green" color for the whole run (initial hue)
    private final Color initialGreen;
    private final String initialGreenHex;

    public SimpleMenuApp() {
        // Pick a green-ish hue once, keep it for the entire execution
        // Hue range near green: ~0.28–0.42 (HSB hue is 0.0–1.0)
        float hue = 0.28f + new Random().nextFloat() * (0.42f - 0.28f);
        float saturation = 0.9f;   // vivid
        float brightness = 0.9f;   // bright
        initialGreen = Color.getHSBColor(hue, saturation, brightness);
        initialGreenHex = toHex(initialGreen);

        makeUI();
    }

    private void makeUI() {
        frame = new JFrame("Simple Menu App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(520, 360);
        frame.setLocationRelativeTo(null);

        // Text area (the "text box")
        textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(textArea);

        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Menu");

        // 1) Show date/time in the text box
        JMenuItem showTime = new JMenuItem(new AbstractAction("Show Date & Time") {
            @Override
            public void actionPerformed(ActionEvent e) {
                String now = LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                textArea.append("Now: " + now + "\n");
            }
        });

        // 2) Save text box contents to log.txt
        JMenuItem saveLog = new JMenuItem(new AbstractAction("Save to log.txt") {
            @Override
            public void actionPerformed(ActionEvent e) {
                String content = textArea.getText();
                Path file = Path.of("log.txt");
                try {
                    Files.write(file,
                            content.getBytes(),
                            StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING);
                    JOptionPane.showMessageDialog(frame,
                            "Saved to " + file.toAbsolutePath(),
                            "Saved", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(frame,
                            "Error: " + ex.getMessage(),
                            "Save Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 3) Change frame background to the initial random green
        //    Also show that exact color in the menu text (keeps same hue every time)
        JMenuItem greenify = new JMenuItem(new AbstractAction("Green Hue: " + initialGreenHex) {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Change the background of the content area
                frame.getContentPane().setBackground(initialGreen);
                // Log what happened in the text box
                textArea.append("Applied green: " + initialGreenHex + "\n");
                // Repaint to ensure color shows immediately
                frame.getContentPane().repaint();
            }
        });

        // 4) Exit program
        JMenuItem exit = new JMenuItem(new AbstractAction("Exit") {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        menu.add(showTime);
        menu.add(saveLog);
        menu.add(greenify);
        menu.add(exit);
        menuBar.add(menu);

        frame.setJMenuBar(menuBar);
        frame.add(scroll, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private static String toHex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SimpleMenuApp::new);
    }
}

