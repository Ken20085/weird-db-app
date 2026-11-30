import controller.AppController;
import view.CliView;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        CliView view = new CliView();
        AppController appController = new AppController(view);
        appController.runProgram();
    }
}
