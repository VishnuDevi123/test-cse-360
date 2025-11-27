package guiDeleteUser;

import database.Database;
import entityClasses.User;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class ControllerDeleteUser {

	// Reference to DB
	protected static Database theDatabase = applicationMain.FoundationsMain.database;

	// Guard: an admin cannot delete their own account; there must always be at least one admin
	protected static boolean canDeleteUser(User currentAdmin, String targetUsername) {

		// 1) Block self-deletion for the current admin
		if (currentAdmin != null
				&& currentAdmin.getAdminRole()
				&& currentAdmin.getUserName().equals(targetUsername)) {
			Alert a = new Alert(AlertType.INFORMATION);
			a.setTitle("Delete User");
			a.setHeaderText("Operation Not Allowed");
			a.setContentText("An admin cannot delete their own account.");
			a.showAndWait();
			return false;
		}

		// 2) If the user is an admin AND is the only admin, block deletion
		boolean targetIsAdmin = theDatabase.isAdmin(targetUsername);
		if (targetIsAdmin && theDatabase.getNumberOfAdmins() <= 1) {
			Alert a = new Alert(AlertType.INFORMATION);
			a.setTitle("Delete User");
			a.setHeaderText("Operation Not Allowed");
			a.setContentText("There must always be at least one admin. You cannot delete the only admin.");
			a.showAndWait();
			return false;
		}

		return true;
	}

	// Start delete flow -> go to confirmation page
	protected static void startDeleteFlow(Stage ps, User currentAdmin, String targetUsername) {
		if (targetUsername == null || targetUsername.equals("<Select a User>") || targetUsername.isEmpty()) {
			Alert a = new Alert(AlertType.INFORMATION);
			a.setTitle("Delete User");
			a.setHeaderText("No User Selected");
			a.setContentText("Please select a user to delete.");
			a.showAndWait();
			return;
		}

		if (!canDeleteUser(currentAdmin, targetUsername)) {
			return;
		}

		ViewConfirmDelete.displayConfirmDelete(ps, currentAdmin, targetUsername);
	}

	// Finalize deletion after typing "Yes"
	protected static void performDeleteAndReturn(Stage ps, User currentAdmin, String targetUsername) {
		if (!canDeleteUser(currentAdmin, targetUsername)) {
			return;
		}

		boolean ok = theDatabase.deleteUser(targetUsername);
		Alert a = new Alert(AlertType.INFORMATION);
		a.setTitle("Delete User");
		if (ok) {
			a.setHeaderText("User Deleted");
			a.setContentText("User '" + targetUsername + "' has been deleted.");
			a.showAndWait();
			// Return to Admin Home
			guiAdminHome.ViewAdminHome.displayAdminHome(ps, currentAdmin);
		} else {
			a.setHeaderText("Delete Failed");
			a.setContentText("Unable to delete user '" + targetUsername + "'.");
			a.showAndWait();
		}
	}

	// Cancel confirmation -> back to selection page
	protected static void cancelAndBackToSelect(Stage ps, User currentAdmin) {
		ViewDeleteUser.displayDeleteUser(ps, currentAdmin);
	}
}
