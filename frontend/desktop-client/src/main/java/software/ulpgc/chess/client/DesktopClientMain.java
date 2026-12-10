package software.ulpgc.chess.client;

import software.ulpgc.chess.client.architecture.usecases.ChessClientService;
import software.ulpgc.chess.client.infrastructure.adapters.out.HttpChessServerAdapter;
import software.ulpgc.chess.client.infrastructure.adapters.in.ChessRoomWindow;

import javax.swing.*;

/** Starts the desktop client and connects the UI to the HTTP adapter. */
public final class DesktopClientMain {
    private DesktopClientMain() {}
    public static void main(String[] args) {
        String serverUrl = System.getProperty("chess.api",
                System.getenv().getOrDefault("CHESS_API", "http://localhost:8080/api"));
        SwingUtilities.invokeLater(() -> {
            setSystemLookAndFeel();
            openWindow(serverUrl);
        });
    }

    private static void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Swing keeps its default look and feel if the system theme is unavailable.
        }
    }

    private static void openWindow(String serverUrl) {
        ChessClientService service = new ChessClientService(
                new HttpChessServerAdapter(serverUrl));
        String playerName=authenticate(service);
        if(playerName==null) return;
        System.setProperty("chess.player",playerName);
        ChessRoomWindow window = new ChessRoomWindow(service);
        window.setVisible(true);
    }

    private static String authenticate(ChessClientService service) {
        while(true) {
            JComboBox<String> mode=new JComboBox<>(new String[]{"Iniciar sesión","Crear cuenta"});
            JTextField username=new JTextField(16); JPasswordField password=new JPasswordField(16);
            JPanel form=new JPanel(new java.awt.GridLayout(0,2,6,6));
            form.add(new JLabel("Acción"));form.add(mode);form.add(new JLabel("Usuario"));form.add(username);form.add(new JLabel("Contraseña"));form.add(password);
            int choice=JOptionPane.showConfirmDialog(null,form,"Chess Rooms · Acceso",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
            if(choice!=JOptionPane.OK_OPTION) return null;
            try { return service.authenticate(username.getText(),new String(password.getPassword()),mode.getSelectedIndex()==1); }
            catch(RuntimeException error) { JOptionPane.showMessageDialog(null,error.getMessage(),"No se pudo acceder",JOptionPane.ERROR_MESSAGE); }
        }
    }
}
