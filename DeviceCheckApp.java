import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import javax.sound.sampled.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

// Giao diện máy chủ
public class DeviceCheckApp extends JFrame {
    public DeviceCheckApp() {
        setTitle("Kiểm Tra Nhanh Thiết Bị (Windows)");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridLayout(4, 1));
        JButton btnChangeName = new JButton("Đổi Tên Máy Tính");
        btnChangeName.addActionListener(e -> openChangeNamePage());
        JButton btnCheckSound = new JButton("Kiểm Tra Âm Thanh");
        btnCheckSound.addActionListener(e -> openCheckSoundPage());
        JButton btnCheckKeyboard = new JButton("Kiểm Tra Bàn Phím");
        btnCheckKeyboard.addActionListener(e -> openCheckKeyboardPage());
        JButton btnCheckMouse = new JButton("Kiểm Tra Chuột");
        btnCheckMouse.addActionListener(e -> openCheckMousePage());
        panel.add(btnChangeName);
        panel.add(btnCheckSound);
        panel.add(btnCheckKeyboard);
        panel.add(btnCheckMouse);
        add(panel);
    }

    private void openChangeNamePage() {
        new ChangeNamePage().setVisible(true);
        this.dispose();
    }

    private void openCheckSoundPage() {
        new CheckSoundPage().setVisible(true);
        this.dispose();
    }

    private void openCheckKeyboardPage() {
        new CheckKeyboardPage().setVisible(true);
        this.dispose();
    }

    private void openCheckMousePage() {
        new CheckMousePage().setVisible(true);
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DeviceCheckApp app = new DeviceCheckApp();
            app.setVisible(true);
        });
    }
}

// Chức năng thay đổi tên máy tính
class ChangeNamePage extends JFrame {
    private JTextField txtNewName;
    private JLabel lblCurrentName;
    private JComboBox<String> nameChangeOption;

    public ChangeNamePage() {
        setTitle("Đổi Tên Máy Tính");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JLabel lblCurrent = new JLabel("Tên máy tính hiện tại:");
        lblCurrentName = new JLabel(getCurrentComputerName());
        JLabel lblNewName = new JLabel("Tên máy tính mới:");
        txtNewName = new JTextField(20);
        JLabel lblNameChangeOption = new JLabel("Tùy chọn đổi tên:");
        String[] nameChangeOptions = { "Giữ lại phần số ở cuối", "Thay đổi theo tên mới hoàn toàn" };
        nameChangeOption = new JComboBox<>(nameChangeOptions);
        JButton btnChange = new JButton("Thay Đổi");
        btnChange.addActionListener(e -> changeComputerName());
        JButton btnBack = new JButton("Quay Lại");
        btnBack.addActionListener(e -> {
            new DeviceCheckApp().setVisible(true);
            this.dispose();
        });
        JPanel panel = new JPanel(new GridLayout(6, 1));
        panel.add(lblCurrent);
        panel.add(lblCurrentName);
        panel.add(lblNewName);
        panel.add(txtNewName);
        panel.add(lblNameChangeOption);
        panel.add(nameChangeOption);
        panel.add(btnChange);
        panel.add(btnBack);
        add(panel);
    }

    private String getCurrentComputerName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "Không xác định";
        }
    }

    private void changeComputerName() {
        String newName = txtNewName.getText().trim();

        if (newName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên mới.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!isRunningAsAdmin()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chạy phần mềm với quyền quản trị (Run as Administrator).",
                    "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String finalName;
        String currentName = getCurrentComputerName();
        String suffix = "";
        if (nameChangeOption.getSelectedItem().equals("Giữ lại phần số ở cuối")) {
            int lastDashIndex = currentName.lastIndexOf("-");
            if (lastDashIndex != -1 && lastDashIndex < currentName.length() - 1) {
                suffix = currentName.substring(lastDashIndex);
            }
            finalName = newName + suffix;
        } else {
            finalName = newName;
        }
        try {
            String command = "powershell.exe -Command \"Rename-Computer -NewName '" + finalName + "' -Force\"";
            Process process = Runtime.getRuntime().exec(command);
            BufferedReader stdInput = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader stdError = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String s;
            StringBuilder output = new StringBuilder();
            while ((s = stdInput.readLine()) != null) {
                output.append(s).append("\n");
            }
            StringBuilder error = new StringBuilder();
            while ((s = stdError.readLine()) != null) {
                error.append(s).append("\n");
            }
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                JOptionPane.showMessageDialog(this, "Đổi tên máy tính thành công.");
            } else {
                JOptionPane.showMessageDialog(this, "Lỗi khi đổi tên máy tính: " + error.toString(), "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi chạy lệnh: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isRunningAsAdmin() {
        try {
            String[] command = { "net", "session" };
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }
}

// Chức năng kiểm tra âm thanh
class CheckSoundPage extends JFrame {
    private Clip clip;
    private JButton btnPlay;
    private JButton btnStop;
    private boolean isPlaying = false;

    public CheckSoundPage() {
        setTitle("Kiểm Tra Âm Thanh");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        btnPlay = new JButton("Kiểm Tra Âm Thanh");
        btnPlay.addActionListener(e -> checkSound());
        btnStop = new JButton("Dừng");
        btnStop.addActionListener(e -> stopSound());
        btnStop.setEnabled(false);
        JButton btnBack = new JButton("Quay Lại");
        btnBack.addActionListener(e -> {
            new DeviceCheckApp().setVisible(true);
            stopSound();
            this.dispose();
        });
        JPanel panel = new JPanel();
        panel.add(btnPlay);
        panel.add(btnStop);
        panel.add(btnBack);
        add(panel);
    }

    private void checkSound() {
        try {
            clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(getClass().getResource("test.wav")));
            clip.start();
            isPlaying = true;
            btnPlay.setEnabled(false);
            btnStop.setEnabled(true);
            JOptionPane.showMessageDialog(this, "Âm thanh đang phát.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Không thấy thiết bị phát âm thanh: " + e.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            btnStop.setEnabled(false);
        }
    }

    private void stopSound() {
        if (isPlaying && clip != null) {
            clip.stop();
            isPlaying = false;
            btnPlay.setEnabled(true);
            btnStop.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Âm thanh đã dừng.");
        }
    }
}

// Chức năng kiểm tra bàn phím
class CheckKeyboardPage extends JFrame {
    private JTextArea textArea;
    private ArrayList<String> pressedKeys;
    private Map<Integer, String> keyCodeToText;

    public CheckKeyboardPage() {
        setTitle("Kiểm Tra Bàn Phím");
        setSize(1000, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pressedKeys = new ArrayList<>();
        keyCodeToText = new HashMap<>();
        initKeyCodeMapping();
        initUI();
    }

    private void initKeyCodeMapping() {
        // Vì gặp vài sự cố nên phải sử dụng mapping keyCode vì cacis phím ký tự có tên
        // tiếng anh của phím
        keyCodeToText.put(KeyEvent.VK_SLASH, "/");
        keyCodeToText.put(KeyEvent.VK_PERIOD, ".");
        keyCodeToText.put(KeyEvent.VK_COMMA, ",");
        keyCodeToText.put(KeyEvent.VK_SEMICOLON, ";");
        keyCodeToText.put(KeyEvent.VK_QUOTE, "'");
        keyCodeToText.put(KeyEvent.VK_OPEN_BRACKET, "[");
        keyCodeToText.put(KeyEvent.VK_CLOSE_BRACKET, "]");
        keyCodeToText.put(KeyEvent.VK_EQUALS, "=");
        keyCodeToText.put(KeyEvent.VK_MINUS, "-");
        keyCodeToText.put(KeyEvent.VK_BACK_SLASH, "\\");
        keyCodeToText.put(KeyEvent.VK_ESCAPE, "Esc");
        keyCodeToText.put(KeyEvent.VK_WINDOWS, "Win");
        keyCodeToText.put(KeyEvent.VK_DELETE, "Delete");
        keyCodeToText.put(KeyEvent.VK_PRINTSCREEN, "Print");
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridLayout(6, 14));

        String[] keysRow1 = { "Esc", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12",
        };
        String[] keysRow2 = { "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "Backspace", };
        String[] keysRow3 = { "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\" };
        String[] keysRow4 = { "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "Enter" };
        String[] keysRow5 = { "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "Shift", "Ctrl", "Win", "Alt",
                "Space" };
        String[] keysRow6 = { "Page Up", "Page Down", "End", "Alt", "Ctrl", "Print", "Delete", "Caps Lock" };
        addRowToPanel(panel, keysRow1);
        addRowToPanel(panel, keysRow2);
        addRowToPanel(panel, keysRow3);
        addRowToPanel(panel, keysRow4);
        addRowToPanel(panel, keysRow5);
        addRowToPanel(panel, keysRow6);

        // Khi đã nhấn phím thì sẽ xuất hiện ở đây
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("Arial", Font.PLAIN, 14));
        textArea.setBorder(BorderFactory.createTitledBorder("Ký Tự Đã Nhấn"));
        // Thêm KeyListener cho JFrame
        this.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                handleKeyRelease(e);
            }
        });
        this.setFocusable(true);
        this.requestFocusInWindow();

        JButton btnBack = new JButton("Quay Lại");
        btnBack.addActionListener(e -> {
            new DeviceCheckApp().setVisible(true);
            this.dispose();
        });

        this.add(panel, BorderLayout.CENTER);
        this.add(new JScrollPane(textArea), BorderLayout.SOUTH);
        this.add(btnBack, BorderLayout.NORTH);
    }

    private void addRowToPanel(JPanel panel, String[] keys) {
        for (String key : keys) {
            JButton button = new JButton(key);
            button.setBackground(Color.WHITE);
            button.setFocusable(false);
            button.setOpaque(true);
            button.setBorderPainted(false);
            panel.add(button);
        }
    }

    private void handleKeyPress(KeyEvent e) {
        String keyPressed = getKeyText(e);
        if (keyPressed != null) {
            pressedKeys.add(keyPressed); // Thêm danh sách các phím ảo
            textArea.setText(String.join(" ", pressedKeys)); // Hiển thị các phím đã nhấn

            // Đổi màu nút tương ứng
            updateButtonColor(keyPressed, true);
        }
    }

    private void handleKeyRelease(KeyEvent e) {
        String keyReleased = getKeyText(e);
        if (keyReleased != null) {
            // Đổi lại màu nút khi phím được thả
            updateButtonColor(keyReleased, false);
        }
    }

    private String getKeyText(KeyEvent e) {
        // Kiểm tra mapping trước
        if (keyCodeToText.containsKey(e.getKeyCode())) {
            return keyCodeToText.get(e.getKeyCode());
        }
        return KeyEvent.getKeyText(e.getKeyCode());
    }

    private void updateButtonColor(String key, boolean isPressed) {
        for (Component component : getContentPane().getComponents()) {
            if (component instanceof JPanel) {
                for (Component button : ((JPanel) component).getComponents()) {
                    if (button instanceof JButton) {
                        JButton jButton = (JButton) button;
                        if (jButton.getText().equals(key)) {
                            if (isPressed) {
                                // Nếu phím đã được nhấn, kiểm tra màu hiện tại
                                if (jButton.getBackground().equals(Color.BLACK)) {
                                    // Nếu màu hiện tại là đen, chuyển sang vàng nhạt
                                    jButton.setBackground(Color.blue);
                                    jButton.setForeground(Color.BLACK);
                                } else {
                                    // Nếu không, chuyển sang đen
                                    jButton.setBackground(Color.BLACK);
                                    jButton.setForeground(Color.WHITE); // Đổi màu chữ thành trắng
                                }
                            } else {
                                // Khi nhả phím, trở về màu đen
                                jButton.setBackground(Color.BLACK);
                                jButton.setForeground(Color.WHITE); // Đổi màu chữ thành trắng
                            }
                        }
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CheckKeyboardPage page = new CheckKeyboardPage();
            page.setVisible(true);
        });
    }
}

// Kiểm tra chuột máy tính
class CheckMousePage extends JFrame {
    private DefaultTableModel tableModel;

    public CheckMousePage() {
        setTitle("Kiểm Tra Chuột");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel actionPanel = new JPanel();
        actionPanel.setBorder(BorderFactory.createTitledBorder("Vùng Kiểm Tra Chuột"));
        actionPanel.setPreferredSize(new Dimension(300, 300));
        actionPanel.setBackground(Color.LIGHT_GRAY);

        String[] columnNames = { "Thao Tác" };
        tableModel = new DefaultTableModel(columnNames, 0);
        JTable actionTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(actionTable);

        actionPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String action = getMouseAction(e);
                if (action != null) {
                    recordMouseAction(action);
                }
            }
        });

        actionPanel.addMouseWheelListener(e -> recordMouseAction("Cuộn chuột"));

        JButton btnBack = new JButton("Quay Lại");
        btnBack.addActionListener(e -> {
            new DeviceCheckApp().setVisible(true);
            this.dispose();
        });

        mainPanel.add(actionPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.EAST);
        mainPanel.add(btnBack, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private String getMouseAction(MouseEvent e) {
        String action = null;
        if (e.getClickCount() == 2) {
            action = (e.getButton() == MouseEvent.BUTTON1) ? "Double click chuột trái"
                    : (e.getButton() == MouseEvent.BUTTON3) ? "Double click chuột phải" : null;
        } else {
            action = (e.getButton() == MouseEvent.BUTTON1) ? "Click chuột trái"
                    : (e.getButton() == MouseEvent.BUTTON3) ? "Click chuột phải" : null;
        }
        return action;
    }

    private void recordMouseAction(String action) {
        SwingUtilities.invokeLater(() -> tableModel.addRow(new Object[] { action }));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CheckMousePage frame = new CheckMousePage();
            frame.setVisible(true);
        });
    }
}
