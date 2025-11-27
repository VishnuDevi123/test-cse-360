package guiDeleteUser;

import java.util.List;

import database.Database;
import entityClasses.User;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ViewDeleteUser {

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	private static Database theDatabase = applicationMain.FoundationsMain.database;

	protected static Stage theStage;
	protected static User theAdminUser;

	private static Pane theRootPane;
	private static Scene theDeleteUserScene;

	private static Label label_Title = new Label("Delete a User");
	private static Label label_Instructions = new Label("Select a user to delete, then click Delete User.");
	private static ComboBox<String> combo_Users = new ComboBox<>();
	private static Button button_Delete = new Button("Delete User");
	private static Button button_Back = new Button("Back to Admin Home");

	private static ViewDeleteUser theView;

	public static void displayDeleteUser(Stage ps, User adminUser) {
		theStage = ps;
		theAdminUser = adminUser;

		if (theView == null) theView = new ViewDeleteUser();

		// repopulate user list each time
		List<String> users = theDatabase.getUserList();
		combo_Users.setItems(FXCollections.observableArrayList(users));
		combo_Users.getSelectionModel().select(0);

		theStage.setTitle("CSE 360: Delete User");
		theStage.setScene(theDeleteUserScene);
		theStage.show();
	}

	private ViewDeleteUser() {
		theRootPane = new Pane();
		theDeleteUserScene = new Scene(theRootPane, width, height);

		setupLabelUI(label_Title, "Arial", 28, width, Pos.CENTER, 0, 30);
		setupLabelUI(label_Instructions, "Arial", 18, width, Pos.CENTER, 0, 80);

		setupComboBoxUI(combo_Users, "Dialog", 16, 300, width/2 - 150, 130);

		setupButtonUI(button_Delete, "Dialog", 18, 180, Pos.CENTER, width/2 - 200, 190);
		button_Delete.setOnAction(e -> {
			String target = combo_Users.getValue();
			ControllerDeleteUser.startDeleteFlow(theStage, theAdminUser, target);
		});

		setupButtonUI(button_Back, "Dialog", 18, 220, Pos.CENTER, width/2 + 20, 190);
		button_Back.setOnAction(e -> {
			guiAdminHome.ViewAdminHome.displayAdminHome(theStage, theAdminUser);
		});

		theRootPane.getChildren().addAll(
			label_Title,
			label_Instructions,
			combo_Users,
			button_Delete,
			button_Back
		);
	}

	private void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	private void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}

	private void setupComboBoxUI(ComboBox<String> c, String ff, double f, double w, double x, double y){
		c.setStyle("-fx-font: " + f + " " + ff + ";");
		c.setMinWidth(w);
		c.setLayoutX(x);
		c.setLayoutY(y);
	}
}
