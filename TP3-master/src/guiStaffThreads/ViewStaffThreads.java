package guiStaffThreads;

import java.util.ArrayList;
import java.util.Optional;

import entityClasses.User;
import guiDiscussions.ViewDiscussionBoard;
import guiRole2.ViewRole2Home;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewStaffThreads Class. </p>
 * 
 * <p> Description: The Java/FX-based Staff Thread Management Page.  This page enables a Staff
 * user (Role2) to create new discussion threads, rename existing threads, delete threads that
 * do not yet have posts, and view the discussions associated with a selected thread.  The
 * underlying thread names are shared with the student discussion board so that any changes
 * made here are immediately reflected when students view or create posts. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.00		2025-11-27 Initial version
 *  
 */

public class ViewStaffThreads {

	/*-********************************************************************************************

	Attributes
	
	 */
	
	// These are the application values required by the user interface
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;
	
	// GUI Area 1: Title and user details
	private static Label label_PageTitle = new Label("Staff Thread Management");
	private static Label label_UserDetails = new Label();
	
	// GUI Area 2: Thread list and operations
	private static ListView<String> list_Threads = new ListView<String>();
	private static Button button_CreateThread = new Button("Create Thread");
	private static Button button_EditThread = new Button("Edit Thread Name");
	private static Button button_DeleteThread = new Button("Delete Thread");
	private static Button button_ViewDiscussion = new Button("View Discussion");
	
	// GUI Area 3: Navigation back to Staff Home
	private static Button button_Back = new Button("Back to Staff Home");
	
	// Scene plumbing
	protected static Stage theStage;
	private static Pane theRootPane;
	private static Scene theScene;
	protected static User theUser;
	
	private static ViewStaffThreads theView;	// Singleton pattern instance
	
	// Alerts reused across actions
	private static Alert alertNoSelection = new Alert(AlertType.INFORMATION);
	private static Alert alertInvalidName = new Alert(AlertType.INFORMATION);
	private static Alert alertDuplicateName = new Alert(AlertType.INFORMATION);
	private static Alert alertDeleteBlocked = new Alert(AlertType.INFORMATION);
	
	
	/*-********************************************************************************************

	Constructors
	
	 */
	
	/**********
	 * <p> Method: displayStaffThreads(Stage ps, User user) </p>
	 * 
	 * <p> Description: Single entry point to display the Staff Thread Management page.  This
	 * method establishes shared attributes, instantiates the GUI if needed, populates dynamic
	 * fields, and then shows the Scene. </p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the Staff User for this GUI and it's methods
	 * 
	 */
	public static void displayStaffThreads(Stage ps, User user) {
		
		theStage = ps;
		theUser = user;
		
		if (theView == null) theView = new ViewStaffThreads();
		
		label_UserDetails.setText("User: " + theUser.getUserName());
		
		refreshThreadList();
		
		theStage.setTitle("CSE 360 Foundations: Staff Thread Management");
		theStage.setScene(theScene);
		theStage.show();
	}
	
	
	/**********
	 * <p> Constructor: ViewStaffThreads() </p>
	 * 
	 * <p> Description: This constructor is called just once to establish all of the static GUI
	 * widgets for the Staff Thread Management page.  Subsequent uses only update the dynamic
	 * content via the displayStaffThreads method. </p>
	 * 
	 */
	private ViewStaffThreads() {
		
		theRootPane = new Pane();
		theScene = new Scene(theRootPane, width, height);
		
		// GUI Area 1: Title and user details
		setupLabelUI(label_PageTitle, "Arial", 28, width, Pos.CENTER, 0, 5);
		
		label_UserDetails.setText("User: " + (theUser == null ? "" : theUser.getUserName()));
		setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);
		
		// Thread list
		list_Threads.setLayoutX(20);
		list_Threads.setLayoutY(110);
		list_Threads.setPrefWidth(400);
		list_Threads.setPrefHeight(350);
		
		// Buttons for CRUD operations
		setupButtonUI(button_CreateThread, "Dialog", 18, 250, Pos.CENTER, 450, 130);
		button_CreateThread.setOnAction((event) -> { doCreateThread(); });
		
		setupButtonUI(button_EditThread, "Dialog", 18, 250, Pos.CENTER, 450, 190);
		button_EditThread.setOnAction((event) -> { doEditThread(); });
		
		setupButtonUI(button_DeleteThread, "Dialog", 18, 250, Pos.CENTER, 450, 250);
		button_DeleteThread.setOnAction((event) -> { doDeleteThread(); });
		
		setupButtonUI(button_ViewDiscussion, "Dialog", 18, 250, Pos.CENTER, 450, 310);
		button_ViewDiscussion.setOnAction((event) -> { doViewDiscussion(); });
		
		// Back button
		setupButtonUI(button_Back, "Dialog", 18, 300, Pos.CENTER, width/2 - 150, 500);
		button_Back.setOnAction((event) -> {
			ViewRole2Home.displayRole2Home(theStage, theUser);
		});
		
		// Alerts configuration
		alertNoSelection.setTitle("No Thread Selected");
		alertNoSelection.setHeaderText(null);
		alertNoSelection.setContentText("Please select a thread from the list first.");
		
		alertInvalidName.setTitle("Invalid Thread Name");
		alertInvalidName.setHeaderText(null);
		alertInvalidName.setContentText("The thread name must not be empty.");
		
		alertDuplicateName.setTitle("Thread Name In Use");
		alertDuplicateName.setHeaderText(null);
		alertDuplicateName.setContentText("A thread with that name already exists.");
		
		alertDeleteBlocked.setTitle("Cannot Delete Thread");
		alertDeleteBlocked.setHeaderText(null);
		alertDeleteBlocked.setContentText("This thread has one or more posts and cannot be deleted.");
		
		theRootPane.getChildren().addAll(
				label_PageTitle,
				label_UserDetails,
				list_Threads,
				button_CreateThread,
				button_EditThread,
				button_DeleteThread,
				button_ViewDiscussion,
				button_Back);
	}
	
	
	/*-********************************************************************************************

	Page actions
	
	 */
	
	/**********
	 * <p> Method: refreshThreadList() </p>
	 * 
	 * <p> Description: Refresh the ListView with the current set of thread names. </p>
	 */
	private static void refreshThreadList() {
		list_Threads.getItems().clear();
		ArrayList<String> threads = ControllerStaffThreads.getAllThreads();
		if (threads == null || threads.size() == 0) {
			list_Threads.getItems().add("No threads defined.");
			list_Threads.setDisable(true);
		} else {
			list_Threads.getItems().addAll(threads);
			list_Threads.setDisable(false);
		}
	}
	
	
	/**********
	 * <p> Method: doCreateThread() </p>
	 * 
	 * <p> Description: Handle the Create Thread button by prompting the Staff user for a new
	 * thread name and then asking the controller to create it. </p>
	 */
	private static void doCreateThread() {
		TextInputDialog dialog = new TextInputDialog("");
		dialog.setTitle("Create New Thread");
		dialog.setHeaderText("Enter the name of the new thread.");
		dialog.setContentText("Thread name:");
		
		Optional<String> result = dialog.showAndWait();
		if (!result.isPresent()) return;
		
		String name = result.get().trim();
		if (name.length() == 0) {
			alertInvalidName.showAndWait();
			return;
		}
		boolean ok = ControllerStaffThreads.createThread(name);
		if (!ok) {
			alertDuplicateName.showAndWait();
			return;
		}
		refreshThreadList();
	}
	
	
	/**********
	 * <p> Method: doEditThread() </p>
	 * 
	 * <p> Description: Handle the Edit Thread Name button by prompting for a new name.  The
	 * staff user must select a thread from the list first. </p>
	 */
	private static void doEditThread() {
		String selected = list_Threads.getSelectionModel().getSelectedItem();
		if (selected == null || selected.equals("No threads defined.")) {
			alertNoSelection.showAndWait();
			return;
		}
		
		TextInputDialog dialog = new TextInputDialog(selected);
		dialog.setTitle("Edit Thread Name");
		dialog.setHeaderText("Update the name of the selected thread.");
		dialog.setContentText("New thread name:");
		
		Optional<String> result = dialog.showAndWait();
		if (!result.isPresent()) return;
		
		String newName = result.get().trim();
		if (newName.length() == 0) {
			alertInvalidName.showAndWait();
			return;
		}
		
		boolean ok = ControllerStaffThreads.renameThread(selected, newName);
		if (!ok) {
			alertDuplicateName.showAndWait();
			return;
		}
		refreshThreadList();
	}
	
	
	/**********
	 * <p> Method: doDeleteThread() </p>
	 * 
	 * <p> Description: Handle the Delete Thread button by confirming the operation and then
	 * requesting the controller to delete the thread.  Deletion is blocked if posts exist. </p>
	 */
	private static void doDeleteThread() {
		String selected = list_Threads.getSelectionModel().getSelectedItem();
		if (selected == null || selected.equals("No threads defined.")) {
			alertNoSelection.showAndWait();
			return;
		}
		
		Alert confirm = new Alert(AlertType.CONFIRMATION);
		confirm.setTitle("Delete Thread");
		confirm.setHeaderText("Are you sure you want to delete the thread \"" + selected + "\"?");
		confirm.setContentText("This action cannot be undone and is only allowed if the thread has no posts.");
		
		Optional<ButtonType> answer = confirm.showAndWait();
		if (!answer.isPresent() || answer.get() != ButtonType.OK) return;
		
		boolean ok = ControllerStaffThreads.deleteThread(selected);
		if (!ok) {
			alertDeleteBlocked.showAndWait();
			return;
		}
		refreshThreadList();
	}
	
	
	/**********
	 * <p> Method: doViewDiscussion() </p>
	 * 
	 * <p> Description: Handle the View Discussion button by dispatching to the Student Discussion
	 * Board page for the selected thread.  This enables the Staff user to see all posts and
	 * replies for that thread. </p>
	 */
	private static void doViewDiscussion() {
		String selected = list_Threads.getSelectionModel().getSelectedItem();
		if (selected == null || selected.equals("No threads defined.")) {
			alertNoSelection.showAndWait();
			return;
		}
		
		// Dispatch to the discussion board filtered on this thread
		ViewDiscussionBoard.displayDiscussionForThread(theStage, theUser, selected);
	}
	
	
	/*-********************************************************************************************

	Helper methods to reduce code length

	 */
	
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
}
