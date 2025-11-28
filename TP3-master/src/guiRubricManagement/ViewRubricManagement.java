package guiRubricManagement;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import database.Database;
import entityClasses.User;
import entityClasses.RubricItem;

public class ViewRubricManagement {

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	protected static Label label_PageTitle = new Label();
	protected static Label label_UserDetails = new Label();
	protected static Button button_UpdateThisUser = new Button("Account Update");

	private static Line line_Separator1 = new Line(20, 95, width - 20, 95);

	protected static TableView<RubricItem> table_RubricItems = new TableView<>();
	protected static TableColumn<RubricItem, Integer> column_Id = new TableColumn<>("ID");
	protected static TableColumn<RubricItem, String> column_Description = new TableColumn<>("Description");
	protected static TableColumn<RubricItem, Integer> column_MaxScore = new TableColumn<>("Max Score");
	protected static TableColumn<RubricItem, Double> column_Weight = new TableColumn<>("Weight");

	protected static Label label_FormTitle = new Label("Add/Edit Rubric Item");
	protected static Label label_Description = new Label("Description:");
	protected static TextField text_Description = new TextField();
	protected static Label label_MaxScore = new Label("Max Score:");
	protected static TextField text_MaxScore = new TextField();
	protected static Label label_Weight = new Label("Weight:");
	protected static TextField text_Weight = new TextField();

	protected static Button button_Add = new Button("Add");
	protected static Button button_Update = new Button("Update");
	protected static Button button_Delete = new Button("Delete");
	protected static Button button_Clear = new Button("Clear");

	private static Line line_Separator2 = new Line(20, 525, width - 20, 525);

	protected static Button button_Return = new Button("Return");
	protected static Button button_Logout = new Button("Logout");
	protected static Button button_Quit = new Button("Quit");

	protected static Alert alert_Error = new Alert(Alert.AlertType.ERROR);
	protected static Alert alert_Success = new Alert(Alert.AlertType.INFORMATION);

	private static ViewRubricManagement theView;
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	protected static Stage theStage;
	private static Pane theRootPane;
	protected static User theUser;

	private static Scene theRubricManagementScene;

	// shows the rubric management page for allowed users
	public static void displayRubricManagement(Stage ps, User user) {
		if (!user.getAdminRole() && !user.getNewRole2()) {
			Alert alert = new Alert(Alert.AlertType.ERROR);
			alert.setTitle("Access Denied");
			alert.setHeaderText("Unauthorized Access");
			alert.setContentText("Only staff or admin users can access the Rubric Management page.");
			alert.showAndWait();
			return;
		}

		theStage = ps;
		theUser = user;

		if (theView == null)
			theView = new ViewRubricManagement();

		theDatabase.getUserAccountDetails(user.getUserName());
		label_UserDetails.setText("User: " + theUser.getUserName());

		ControllerRubricManagement.refreshTable();

		theStage.setTitle("CSE 360 Foundation Code: Rubric Management");
		theStage.setScene(theRubricManagementScene);
		theStage.show();
	}

	// builds the rubric management ui once
	private ViewRubricManagement() {
		theRootPane = new Pane();
		theRubricManagementScene = new Scene(theRootPane, width, height);

		label_PageTitle.setText("Rubric Management");
		setupLabelUI(label_PageTitle, "Arial", 28, width, Pos.CENTER, 0, 5);

		label_UserDetails.setText("User: " + theUser.getUserName());
		setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);

		setupButtonUI(button_UpdateThisUser, "Dialog", 18, 170, Pos.CENTER, 610, 45);
		button_UpdateThisUser.setOnAction(event -> guiUserUpdate.ViewUserUpdate.displayUserUpdate(theStage, theUser));

		setupTableView();

		setupLabelUI(label_FormTitle, "Arial", 20, 300, Pos.BASELINE_LEFT, 20, 380);

		setupLabelUI(label_Description, "Arial", 16, 150, Pos.BASELINE_LEFT, 20, 410);
		setupTextUI(text_Description, "Arial", 16, 300, Pos.BASELINE_LEFT, 180, 405, true);

		setupLabelUI(label_MaxScore, "Arial", 16, 150, Pos.BASELINE_LEFT, 20, 440);
		setupTextUI(text_MaxScore, "Arial", 16, 100, Pos.BASELINE_LEFT, 180, 435, true);

		setupLabelUI(label_Weight, "Arial", 16, 150, Pos.BASELINE_LEFT, 20, 470);
		setupTextUI(text_Weight, "Arial", 16, 100, Pos.BASELINE_LEFT, 180, 465, true);

		setupButtonUI(button_Add, "Dialog", 16, 100, Pos.CENTER, 500, 410);
		button_Add.setOnAction(event -> ControllerRubricManagement.performAdd());

		setupButtonUI(button_Update, "Dialog", 16, 100, Pos.CENTER, 500, 440);
		button_Update.setOnAction(event -> ControllerRubricManagement.performUpdate());

		setupButtonUI(button_Delete, "Dialog", 16, 100, Pos.CENTER, 500, 470);
		button_Delete.setOnAction(event -> ControllerRubricManagement.performDelete());

		setupButtonUI(button_Clear, "Dialog", 16, 100, Pos.CENTER, 620, 410);
		button_Clear.setOnAction(event -> ControllerRubricManagement.performClear());

		setupButtonUI(button_Return, "Dialog", 18, 210, Pos.CENTER, 20, 540);
		button_Return.setOnAction(event -> ControllerRubricManagement.performReturn());

		setupButtonUI(button_Logout, "Dialog", 18, 210, Pos.CENTER, 300, 540);
		button_Logout.setOnAction(event -> ControllerRubricManagement.performLogout());

		setupButtonUI(button_Quit, "Dialog", 18, 210, Pos.CENTER, 570, 540);
		button_Quit.setOnAction(event -> ControllerRubricManagement.performQuit());

		theRootPane.getChildren().addAll(label_PageTitle, label_UserDetails, button_UpdateThisUser, line_Separator1,
				table_RubricItems, label_FormTitle, label_Description, text_Description, label_MaxScore, text_MaxScore,
				label_Weight, text_Weight, button_Add, button_Update, button_Delete, button_Clear, line_Separator2,
				button_Return, button_Logout, button_Quit);
	}

	// configures the table to show rubric items clearly
	private void setupTableView() {
		table_RubricItems.setLayoutX(20);
		table_RubricItems.setLayoutY(110);
		table_RubricItems.setPrefWidth(width - 40);
		table_RubricItems.setPrefHeight(250);
		table_RubricItems.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

		column_Id.setCellValueFactory(new PropertyValueFactory<>("id"));
		column_Description.setCellValueFactory(new PropertyValueFactory<>("description"));
		column_MaxScore.setCellValueFactory(new PropertyValueFactory<>("maxScore"));
		column_Weight.setCellValueFactory(new PropertyValueFactory<>("weight"));

		applyCellStyle(column_Id);
		applyCellStyle(column_Description);
		applyCellStyle(column_MaxScore);
		applyCellStyle(column_Weight);

		table_RubricItems.getColumns().addAll(column_Id, column_Description, column_MaxScore, column_Weight);

		table_RubricItems.getSelectionModel().selectedItemProperty()
				.addListener((obs, oldSelection, newSelection) -> {
					if (newSelection != null) {
						ControllerRubricManagement.populateForm(newSelection);
					}
				});
	}

	// keeps table cells readable regardless of focus state
	private <T> void applyCellStyle(TableColumn<RubricItem, T> column) {
		column.setCellFactory(col -> new TableCell<RubricItem, T>() {
			@Override
			protected void updateItem(T item, boolean empty) {
				super.updateItem(item, empty);
				if (empty || item == null) {
					setText(null);
				} else {
					setText(item.toString());
					setTextFill(Color.BLACK);
				}
			}
		});
	}

	// styles a label control
	private void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);
	}

	// styles a button control
	private void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);
	}

	// styles a text field control
	private void setupTextUI(TextField t, String ff, double f, double w, Pos p, double x, double y, boolean e) {
		t.setFont(Font.font(ff, f));
		t.setMinWidth(w);
		t.setMaxWidth(w);
		t.setAlignment(p);
		t.setLayoutX(x);
		t.setLayoutY(y);
		t.setEditable(e);
	}
}

