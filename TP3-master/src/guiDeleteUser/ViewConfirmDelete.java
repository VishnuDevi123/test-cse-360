package guiDeleteUser;

import entityClasses.User;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Font;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class ViewConfirmDelete {

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	protected static Stage theStage;
	protected static User theAdminUser;
	protected static String theTargetUsername;

	private static Pane theRootPane;
	private static Scene theConfirmScene;

	private static Label label_Title = new Label("Confirm Deletion");
	private static Label label_Info = new Label();
	private static Label label_Prompt = new Label("Type \"Yes\" to confirm, then click Confirm.");
	private static TextField text_Confirm = new TextField();
	private static Button button_Confirm = new Button("Confirm");
	private static Button button_Cancel = new Button("Cancel");

	private static ViewConfirmDelete theView;

	public static void displayConfirmDelete(Stage ps, User adminUser, String targetUsername) {
		theStage = ps;
		theAdminUser = adminUser;
		theTargetUsername = targetUsername;

		if (theView == null) theView = new ViewConfirmDelete();

		label_Info.setText("Are you sure you want to delete user: " + theTargetUsername + " ?");
		text_Confirm.setText("");

		theStage.setTitle("CSE 360: Confirm Delete");
		theStage.setScene(theConfirmScene);
		theStage.show();
	}

	private ViewConfirmDelete() {
		theRootPane = new Pane();
		theConfirmScene = new Scene(theRootPane, width, height);

		setupLabelUI(label_Title, "Arial", 28, width, Pos.CENTER, 0, 30);
		setupLabelUI(label_Info, "Arial", 18, width, Pos.CENTER, 0, 80);
		setupLabelUI(label_Prompt, "Arial", 16, width, Pos.CENTER, 0, 130);

		text_Confirm.setPromptText("Type Yes");
		text_Confirm.setLayoutX(width/2 - 150);
		text_Confirm.setLayoutY(165);
		text_Confirm.setPrefWidth(300);

		button_Confirm.setFont(Font.font("Dialog", 18));
		button_Confirm.setMinWidth(150);
		button_Confirm.setLayoutX(width/2 - 170);
		button_Confirm.setLayoutY(220);
		button_Confirm.setOnAction(e -> {
			if ("Yes".equals(text_Confirm.getText())) {
				ControllerDeleteUser.performDeleteAndReturn(theStage, theAdminUser, theTargetUsername);
			} else {
				// back to select page if not "Yes"
				ControllerDeleteUser.cancelAndBackToSelect(theStage, theAdminUser);
			}
		});

		button_Cancel.setFont(Font.font("Dialog", 18));
		button_Cancel.setMinWidth(150);
		button_Cancel.setLayoutX(width/2 + 20);
		button_Cancel.setLayoutY(220);
		button_Cancel.setOnAction(e -> {
			ControllerDeleteUser.cancelAndBackToSelect(theStage, theAdminUser);
		});

		theRootPane.getChildren().addAll(
			label_Title,
			label_Info,
			label_Prompt,
			text_Confirm,
			button_Confirm,
			button_Cancel
		);
	}

	private void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}
}
