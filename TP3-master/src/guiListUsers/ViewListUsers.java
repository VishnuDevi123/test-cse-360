package guiListUsers;

import java.util.ArrayList;
import java.util.List;

import database.Database;
import entityClasses.User;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ViewListUsers {

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    private static Database theDatabase = applicationMain.FoundationsMain.database;

    private static Stage theStage;
    private static Pane theRootPane;
    private static Scene theListUsersScene;

    private static Label label_Title = new Label("All Users");
    private static TableView<Row> table = new TableView<>();
    private static Button button_Back = new Button("Back");

    public static void displayListUsers(Stage ps) {
        theStage = ps;

        if (theListUsersScene == null) initUI();

        refreshTable();

        theStage.setTitle("CSE 360 Foundation Code: List Users");
        theStage.setScene(theListUsersScene);
        theStage.show();
    }

    /* ---------- UI setup ---------- */
    @SuppressWarnings("unchecked")
	private static void initUI() {
        theRootPane = new Pane();
        theListUsersScene = new Scene(theRootPane, width, height);

        label_Title.setFont(Font.font("Arial", 28));
        label_Title.setMinWidth(width);
        label_Title.setAlignment(Pos.CENTER);
        label_Title.setLayoutX(0);
        label_Title.setLayoutY(10);

        // Table columns (no reflection; module-safe)
        TableColumn<Row, String> colUser = new TableColumn<>("Username");
        colUser.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().getUser()));
        colUser.setPrefWidth(200);

        TableColumn<Row, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().getName()));
        colName.setPrefWidth(260);

        TableColumn<Row, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().getEmail()));
        colEmail.setPrefWidth(280);

        TableColumn<Row, String> colRoles = new TableColumn<>("Roles");
        colRoles.setCellValueFactory(cd -> new ReadOnlyStringWrapper(cd.getValue().getRoles()));
        colRoles.setPrefWidth(200);

        table.getColumns().addAll(colUser, colName, colEmail, colRoles);
        table.setLayoutX(20);
        table.setLayoutY(70);
        table.setPrefWidth(width - 40);
        table.setPrefHeight(height - 160);

        button_Back.setFont(Font.font("Dialog", 18));
        button_Back.setMinWidth(250);
        button_Back.setLayoutX(20);
        button_Back.setLayoutY(height - 70);
        button_Back.setOnAction(ev -> {
            // Rebuild current user from database's current* fields and go back to Admin Home
            User current = new User(
                theDatabase.getCurrentUsername(),
                theDatabase.getCurrentPassword(),
                theDatabase.getCurrentFirstName(),
                theDatabase.getCurrentMiddleName(),
                theDatabase.getCurrentLastName(),
                theDatabase.getCurrentPreferredFirstName(),
                theDatabase.getCurrentEmailAddress(),
                theDatabase.getCurrentAdminRole(),
                theDatabase.getCurrentNewRole1(),
                theDatabase.getCurrentNewRole2()
            );
            guiAdminHome.ViewAdminHome.displayAdminHome(theStage, current);
        });

        theRootPane.getChildren().addAll(label_Title, table, button_Back);
    }

    /* ---------- Data wiring ---------- */
    private static void refreshTable() {
        // Use your detailed fetch
        List<User> users = theDatabase.getAllUsersDetailed();
        ObservableList<Row> rows = FXCollections.observableArrayList();

        for (User u : users) {
            String name = buildDisplayName(u);
            String roles = buildRoles(u);
            rows.add(new Row(u.getUserName(), name, safe(u.getEmailAddress()), roles));
        }
        table.setItems(rows);
    }

    private static String buildDisplayName(User u) {
        String preferred = safe(u.getPreferredFirstName());
        String first = safe(u.getFirstName());
        String middle = safe(u.getMiddleName());
        String last = safe(u.getLastName());

        if (!preferred.isEmpty()) {
            return (preferred + " " + last).trim();
        }
        String composite = (first + " " + middle + " " + last).trim();
        return composite.replaceAll("\\s+", " ");
    }

    private static String buildRoles(User u) {
        List<String> r = new ArrayList<>();
        if (u.getAdminRole()) r.add("Admin");
        if (u.getNewRole1()) r.add("Student");
        if (u.getNewRole2()) r.add("Staff");
        return String.join(", ", r);
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    /* ---------- Row DTO ---------- */
    public static class Row {
        private final String user;
        private final String name;
        private final String email;
        private final String roles;

        public Row(String user, String name, String email, String roles) {
            this.user = user;
            this.name = name;
            this.email = email;
            this.roles = roles;
        }

        public String getUser()  { return user; }
        public String getName()  { return name; }
        public String getEmail() { return email; }
        public String getRoles() { return roles; }
    }
}
