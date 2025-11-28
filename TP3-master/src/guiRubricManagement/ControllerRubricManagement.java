package guiRubricManagement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import database.Database;
import entityClasses.RubricItem;

public class ControllerRubricManagement {

	private static Database theDatabase = applicationMain.FoundationsMain.database;

	// reloads the table with current rubric items
	protected static void refreshTable() {
		ObservableList<RubricItem> items = FXCollections.observableArrayList(theDatabase.getAllRubricItems());
		ViewRubricManagement.table_RubricItems.setItems(items);
		ViewRubricManagement.table_RubricItems.refresh();
	}

	// copies the selected table row into the form
	protected static void populateForm(RubricItem item) {
		if (item != null) {
			ViewRubricManagement.text_Description.setText(item.getDescription());
			ViewRubricManagement.text_MaxScore.setText(String.valueOf(item.getMaxScore()));
			ViewRubricManagement.text_Weight.setText(String.valueOf(item.getWeight()));
		}
	}

	// adds a new rubric entry after simple validation
	protected static void performAdd() {
		String description = ViewRubricManagement.text_Description.getText().trim();
		if (description.isEmpty()) {
			showError("Validation Error", "Description cannot be empty.");
			return;
		}

		int maxScore;
		try {
			maxScore = Integer.parseInt(ViewRubricManagement.text_MaxScore.getText().trim());
			if (maxScore <= 0) {
				showError("Validation Error", "Max Score must be greater than 0.");
				return;
			}
		} catch (NumberFormatException e) {
			showError("Validation Error", "Max Score must be a valid integer.");
			return;
		}

		double weight;
		try {
			weight = Double.parseDouble(ViewRubricManagement.text_Weight.getText().trim());
			if (weight < 0 || weight > 1) {
				showError("Validation Error", "Weight must be between 0 and 1.");
				return;
			}
		} catch (NumberFormatException e) {
			showError("Validation Error", "Weight must be a valid number.");
			return;
		}

		RubricItem item = new RubricItem(description, maxScore, weight);
		if (theDatabase.addRubricItem(item)) {
			showSuccess("Success", "Rubric item added successfully.");
			performClear();
			refreshTable();
		} else {
			showError("Database Error", "Failed to add rubric item. Please try again.");
		}
	}

	// updates the selected rubric entry
	protected static void performUpdate() {
		RubricItem selectedItem = ViewRubricManagement.table_RubricItems.getSelectionModel().getSelectedItem();
		if (selectedItem == null) {
			showError("Selection Error", "Please select a rubric item to update.");
			return;
		}

		String description = ViewRubricManagement.text_Description.getText().trim();
		if (description.isEmpty()) {
			showError("Validation Error", "Description cannot be empty.");
			return;
		}

		int maxScore;
		try {
			maxScore = Integer.parseInt(ViewRubricManagement.text_MaxScore.getText().trim());
			if (maxScore <= 0) {
				showError("Validation Error", "Max Score must be greater than 0.");
				return;
			}
		} catch (NumberFormatException e) {
			showError("Validation Error", "Max Score must be a valid integer.");
			return;
		}

		double weight;
		try {
			weight = Double.parseDouble(ViewRubricManagement.text_Weight.getText().trim());
			if (weight < 0 || weight > 1) {
				showError("Validation Error", "Weight must be between 0 and 1.");
				return;
			}
		} catch (NumberFormatException e) {
			showError("Validation Error", "Weight must be a valid number.");
			return;
		}

		selectedItem.setDescription(description);
		selectedItem.setMaxScore(maxScore);
		selectedItem.setWeight(weight);

		if (theDatabase.updateRubricItem(selectedItem)) {
			showSuccess("Success", "Rubric item updated successfully.");
			performClear();
			refreshTable();
		} else {
			showError("Database Error", "Failed to update rubric item. Please try again.");
		}
	}

	// deletes the chosen rubric entry
	protected static void performDelete() {
		RubricItem selectedItem = ViewRubricManagement.table_RubricItems.getSelectionModel().getSelectedItem();
		if (selectedItem == null) {
			showError("Selection Error", "Please select a rubric item to delete.");
			return;
		}

		Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
		confirmAlert.setTitle("Confirm Deletion");
		confirmAlert.setHeaderText("Delete Rubric Item");
		confirmAlert.setContentText(
				"Are you sure you want to delete this rubric item?\n\n" + "ID: " + selectedItem.getId() + "\n"
						+ "Description: " + selectedItem.getDescription());
		confirmAlert.showAndWait().ifPresent(response -> {
			if (response == ButtonType.OK) {
				if (theDatabase.deleteRubricItem(selectedItem.getId())) {
					showSuccess("Success", "Rubric item deleted successfully.");
					performClear();
					refreshTable();
				} else {
					showError("Database Error", "Failed to delete rubric item. Please try again.");
				}
			}
		});
	}

	// clears the form and resets selection
	protected static void performClear() {
		ViewRubricManagement.text_Description.clear();
		ViewRubricManagement.text_MaxScore.clear();
		ViewRubricManagement.text_Weight.clear();
		ViewRubricManagement.table_RubricItems.getSelectionModel().clearSelection();
		ViewRubricManagement.table_RubricItems.refresh();
	}

	// routes back to the correct home page
	protected static void performReturn() {
		if (ViewRubricManagement.theUser.getAdminRole()) {
			guiAdminHome.ViewAdminHome.displayAdminHome(ViewRubricManagement.theStage,
					ViewRubricManagement.theUser);
		} else if (ViewRubricManagement.theUser.getNewRole2()) {
			guiRole2.ViewRole2Home.displayRole2Home(ViewRubricManagement.theStage,
					ViewRubricManagement.theUser);
		}
	}

	// logs the user out to the login page
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewRubricManagement.theStage);
	}

	// quits the entire application
	protected static void performQuit() {
		System.exit(0);
	}

	// shows an error dialog with the given text
	private static void showError(String title, String message) {
		ViewRubricManagement.alert_Error.setTitle(title);
		ViewRubricManagement.alert_Error.setHeaderText(null);
		ViewRubricManagement.alert_Error.setContentText(message);
		ViewRubricManagement.alert_Error.showAndWait();
	}

	// shows a success dialog with the given text
	private static void showSuccess(String title, String message) {
		ViewRubricManagement.alert_Success.setTitle(title);
		ViewRubricManagement.alert_Success.setHeaderText(null);
		ViewRubricManagement.alert_Success.setContentText(message);
		ViewRubricManagement.alert_Success.showAndWait();
	}
}

