import javax.swing.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;

public class LoginApp extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private final String FILE_NAME = "usuarios.txt";
    private final String DEMO_PASSWORD = "admin123";

    public LoginApp() {
        setTitle("Login Seguro");
        setSize(350, 200);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);

        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setBounds(30, 20, 80, 25);
        add(lblUser);

        txtUser = new JTextField();
        txtUser.setBounds(120, 20, 150, 25);
        add(txtUser);

        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setBounds(30, 60, 80, 25);
        add(lblPass);

        txtPass = new JPasswordField();
        txtPass.setBounds(120, 60, 150, 25);
        add(txtPass);

        JButton btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setBounds(30, 100, 130, 25);
        add(btnLogin);

        JButton btnRegister = new JButton("Registrarse");
        btnRegister.setBounds(170, 100, 120, 25);
        add(btnRegister);

        btnLogin.addActionListener(e -> login());
        btnRegister.addActionListener(e -> register());
    }

    private void login() {
        String usuario = txtUser.getText();
        String pass = new String(txtPass.getPassword());

        if (usuario.equals("demo") && pass.equals(DEMO_PASSWORD)) {
            JOptionPane.showMessageDialog(this, "Demo iniciada correctamente 🌟");
            return;
        }

        try {
            if (!Files.exists(Paths.get(FILE_NAME))) {
                JOptionPane.showMessageDialog(this, "Base vacía. Registra primero.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String hashedInput = sha256(pass);
            BufferedReader br = new BufferedReader(new FileReader(FILE_NAME));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts[0].equals(usuario) && parts[1].equals(hashedInput)) {
                    JOptionPane.showMessageDialog(this, "Bienvenido 💡");
                    br.close();
                    return;
                }
            }
            br.close();
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas 😞", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void register() {
        String usuario = txtUser.getText();
        String pass = new String(txtPass.getPassword());
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true));
            bw.write(usuario + ":" + sha256(pass));
            bw.newLine();
            bw.close();
            JOptionPane.showMessageDialog(this, "Usuario registrado correctamente ✔️");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private String sha256(String base) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(base.getBytes("UTF-8"));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginApp().setVisible(true);
        });
    }
}
