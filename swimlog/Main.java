package swimlog;

import javax.swing.SwingUtilities;
import swimlog.controller.SessionController;
import swimlog.model.SessionModel;
import swimlog.view.SessionView;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SessionView view = new SessionView();
            new SessionController(new SessionModel(), view);
            view.setVisible(true);
        });
    }
}
