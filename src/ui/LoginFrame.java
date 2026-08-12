package ui;

import model.Staff;
import dao.StaffDAO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private JTextField     tfUsername;
    private JPasswordField pfPassword;
    private JLabel         lblError;
    private int            attempts = 0;
    private StaffDAO       staffDAO;

    public LoginFrame() {
        setTitle("QuanCafe Manager - Đăng nhập");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
        staffDAO = new StaffDAO();  // thay vì DataStore
        buildUI();
    }

    private void buildUI() {
        // Left panel branding (giữ nguyên)
        // ... (code giống như cũ, không thay đổi)
        // ====== LEFT PANEL (không thay đổi) ======
        JPanel left = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0, UITheme.SIDEBAR_BG, 0, getHeight(), new Color(44,62,90));
                g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        left.setLayout(new GridBagLayout());
        left.setPreferredSize(new Dimension(380, 0));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel("", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("QuanCafe Manager", SwingConstants.CENTER);
        appName.setFont(new Font("Segoe UI", Font.BOLD, 26));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appSub = new JLabel("Hệ thống quản lý quán cafe", SwingConstants.CENTER);
        appSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        appSub.setForeground(new Color(180, 195, 220));
        appSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel features = new JPanel();
        features.setOpaque(false);
        features.setLayout(new BoxLayout(features, BoxLayout.Y_AXIS));
        String[] feats = {"-Quản lý bán hàng & Order","-Nhân sự & Ca làm việc",
                "-Kho nguyên vật liệu","-Tài chính thu chi","-Báo cáo kinh doanh"};
        for (String f : feats) {
            JLabel fl = new JLabel(f);
            fl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            fl.setForeground(new Color(160, 180, 210));
            fl.setAlignmentX(Component.CENTER_ALIGNMENT);
            fl.setBorder(new EmptyBorder(3, 0, 3, 0));
            features.add(fl);
        }

        brandPanel.add(iconLabel);
        brandPanel.add(Box.createVerticalStrut(12));
        brandPanel.add(appName);
        brandPanel.add(Box.createVerticalStrut(6));
        brandPanel.add(appSub);
        brandPanel.add(Box.createVerticalStrut(28));
        brandPanel.add(features);

        left.add(brandPanel);

        // Right panel login form (giữ nguyên giao diện)
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UITheme.CONTENT_BG);

        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(UITheme.BORDER_COLOR, 1, true),
                new EmptyBorder(36, 40, 36, 40)));
        form.setMaximumSize(new Dimension(380, 440));

        JLabel title = new JLabel("Đăng nhập");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Nhập tài khoản và mật khẩu của bạn");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lUser = new JLabel("Tài khoản");
        lUser.setFont(UITheme.FONT_BOLD); lUser.setForeground(UITheme.TEXT_PRIMARY);
        lUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfUsername = UITheme.styledField(22);
        tfUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lPass = new JLabel("Mật khẩu");
        lPass.setFont(UITheme.FONT_BOLD); lPass.setForeground(UITheme.TEXT_PRIMARY);
        lPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        pfPassword = UITheme.styledPassword(22);
        pfPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_SMALL);
        lblError.setForeground(UITheme.DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogin = UITheme.primaryButton("ĐĂNG NHẬP  ");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(28));
        form.add(lUser);
        form.add(Box.createVerticalStrut(6));
        form.add(tfUsername);
        form.add(Box.createVerticalStrut(16));
        form.add(lPass);
        form.add(Box.createVerticalStrut(6));
        form.add(pfPassword);
        form.add(Box.createVerticalStrut(8));
        form.add(lblError);
        form.add(Box.createVerticalStrut(16));
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(16));

        right.add(form);

        // Actions
        ActionListener doLogin = e -> performLogin();
        btnLogin.addActionListener(doLogin);
        pfPassword.addActionListener(doLogin);
        tfUsername.addActionListener(e -> pfPassword.requestFocus());

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> tfUsername.requestFocus());
    }

    private void performLogin() {
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        // Sử dụng StaffDAO
        Staff staff = staffDAO.getStaffByUsername(username);
        if (staff != null && staff.isActive() && staff.checkPassword(password)) {
            lblError.setText(" ");
            dispose();
            SwingUtilities.invokeLater(() -> {
                MainFrame frame = new MainFrame(staff);
                frame.setVisible(true);
            });
        } else {
            attempts++;
            lblError.setText("Sai tài khoản hoặc mật khẩu! (" + attempts + "/3)");
            pfPassword.setText("");
            pfPassword.requestFocus();
            if (attempts >= 3) {
                JOptionPane.showMessageDialog(this,
                        "Đăng nhập sai quá 3 lần. Chương trình sẽ thoát.",
                        "Cảnh báo", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
        }
    }
}