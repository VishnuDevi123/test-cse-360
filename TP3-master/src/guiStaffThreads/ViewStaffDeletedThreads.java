package guiStaffThreads;

import java.util.ArrayList;
import java.util.Optional;

import entityClasses.User;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewStaffDeletedThreads Class. </p>
 * 
 * <p> Description: Staff-only page that lists all soft-deleted threads. From here a Staff
 * user can view the discussions for a deleted thread or restore the thread so that it
 * becomes visible again to students. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.00        2025-11-27 Initial version
 * 
 */

public class ViewStaffDeletedThreads {

    /*-*******************************************************************************************

    Attributes

     *********************************************************************************************/

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    private static Label label_PageTitle = new Label("Deleted Threads (Staff Only)");
    private static Label label_UserDetails = new Label();

    private static ListView<String> list_DeletedThreads = new ListView<String>();

    private static Button button_ViewDiscussion = new Button("View Discussion");
    private static Button button_RestoreThread = new Button("Restore Thread");
    private static Button button_Back = new Button("Back to Staff Threads");

    protected static Stage theStage;
    private static Pane theRootPane;
    private static Scene theScene;
    protected static User theUser;

    private static ViewStaffDeletedThreads theView;

    private static Alert alertNoSelection = new Alert(AlertType.INFORMATION);
    private static Alert alertRestoreFailed = new Alert(AlertType.INFORMATION);

    
    
    /*-*******************************************************************************************

    Constructors

     *********************************************************************************************/

    /**********
     * <p> Method: displayDeletedThreads(Stage, User) </p>
     * 
     * <p> Description: Entry point to display the Deleted Threads page. </p>
     */
    public static void displayDeletedThreads(Stage ps, User user) {

        theStage = ps;
        theUser = user;

        if (theView == null) theView = new ViewStaffDeletedThreads();

        label_UserDetails.setText("User: " + theUser.getUserName());

        refreshDeletedList();

        theStage.setTitle("CSE 360 Foundations: Deleted Threads (Staff)");
        theStage.setScene(theScene);
        theStage.show();
    }

    /**********
     * <p> Constructor: ViewStaffDeletedThreads() </p>
     * 
     * <p> Description: Build the static GUI widgets for the Deleted Threads page. </p>
     */
    private ViewStaffDeletedThreads() {

        theRootPane = new Pane();
        theScene = new Scene(theRootPane, width, height);

        setupLabelUI(label_PageTitle, "Arial", 26, width, Pos.CENTER, 0, 5);

        label_UserDetails.setText("User: " + (theUser == null ? "" : theUser.getUserName()));
        setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);

        list_DeletedThreads.setLayoutX(20);
        list_DeletedThreads.setLayoutY(110);
        list_DeletedThreads.setPrefWidth(400);
        list_DeletedThreads.setPrefHeight(350);

        setupButtonUI(button_ViewDiscussion, "Dialog", 18, 250, Pos.CENTER, 450, 150);
        button_ViewDiscussion.setOnAction(e -> doViewDiscussion());

        setupButtonUI(button_RestoreThread, "Dialog", 18, 250, Pos.CENTER, 450, 210);
        button_RestoreThread.setOnAction(e -> doRestoreThread());

        setupButtonUI(button_Back, "Dialog", 18, 300, Pos.CENTER, width / 2 - 150, 500);
        button_Back.setOnAction(e -> ViewStaffThreads.displayStaffThreads(theStage, theUser));

        alertNoSelection.setTitle("No Thread Selected");
        alertNoSelection.setHeaderText(null);
        alertNoSelection.setContentText("Please select a deleted thread from the list first.");

        alertRestoreFailed.setTitle("Restore Failed");
        alertRestoreFailed.setHeaderText(null);
        alertRestoreFailed.setContentText("The thread could not be restored due to a database error.");

        theRootPane.getChildren().addAll(
                label_PageTitle,
                label_UserDetails,
                list_DeletedThreads,
                button_ViewDiscussion,
                button_RestoreThread,
                button_Back);
    }

    
    
    /*-*******************************************************************************************

    Page actions

     *********************************************************************************************/

    /**********
     * <p> Method: refreshDeletedList() </p>
     * 
     * <p> Description: Refresh the ListView with the current set of soft-deleted threads. </p>
     */
    private static void refreshDeletedList() {
        list_DeletedThreads.getItems().clear();
        ArrayList<String> threads = ControllerStaffThreads.getDeletedThreads();
        if (threads == null || threads.size() == 0) {
            list_DeletedThreads.getItems().add("No deleted threads.");
            list_DeletedThreads.setDisable(true);
        } else {
            list_DeletedThreads.getItems().addAll(threads);
            list_DeletedThreads.setDisable(false);
        }
    }

    /**********
     * <p> Method: doViewDiscussion() </p>
     * 
     * <p> Description: Display all posts and replies for the selected deleted thread using the
     * Staff Thread Discussion view. </p>
     */
    private static void doViewDiscussion() {
        String selected = list_DeletedThreads.getSelectionModel().getSelectedItem();
        if (selected == null || selected.equals("No deleted threads.")) {
            alertNoSelection.showAndWait();
            return;
        }

        ViewStaffThreadDiscussion.displayThreadDiscussion(theStage, theUser, selected);
    }

    /**********
     * <p> Method: doRestoreThread() </p>
     * 
     * <p> Description: Restore the selected deleted thread so that it again appears in the
     * active thread list and becomes visible to students. </p>
     */
    private static void doRestoreThread() {
        String selected = list_DeletedThreads.getSelectionModel().getSelectedItem();
        if (selected == null || selected.equals("No deleted threads.")) {
            alertNoSelection.showAndWait();
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Restore Thread");
        confirm.setHeaderText("Restore the thread \"" + selected + "\"?");
        confirm.setContentText("The thread will become visible again to students.");

        Optional<ButtonType> answer = confirm.showAndWait();
        if (!answer.isPresent() || answer.get() != ButtonType.OK) return;

        boolean ok = ControllerStaffThreads.restoreThread(selected);
        if (!ok) {
            alertRestoreFailed.showAndWait();
            return;
        }

        refreshDeletedList();
    }

    
    
    /*-*******************************************************************************************

    Helper methods

     *********************************************************************************************/

    private void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
        l.setFont(Font.font(ff, f));
        l.setMinWidth(w);
        l.setAlignment(p);
        l.setLayoutX(x);
        l.setLayoutY(y);
    }

    private void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
        b.setFont(Font.font(ff, f));
        b.setMinWidth(w);
        b.setAlignment(p);
        b.setLayoutX(x);
        b.setLayoutY(y);
    }
}
