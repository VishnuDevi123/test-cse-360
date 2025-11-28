package guiStaffThreads;

import java.util.ArrayList;
import java.util.Optional;

import entityClasses.User;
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
 * user (Role2) to create new discussion threads, rename existing threads, soft-delete threads
 * (even when posts exist), and view the discussions associated with a selected thread.  Threads
 * that are soft-deleted are hidden from students but can be restored later. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.03        2025-11-27 Allow delete when posts exist (soft delete)
 *  
 */

public class ViewStaffThreads {

    /*-********************************************************************************************

    Attributes
    
     */
    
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
    private static Button button_ViewDeletedThreads = new Button("View Deleted Threads");
    
    // GUI Area 3: Navigation back to Staff Home
    private static Button button_Back = new Button("Back to Staff Home");
    
    // Scene plumbing
    protected static Stage theStage;
    private static Pane theRootPane;
    private static Scene theScene;
    protected static User theUser;
    
    private static ViewStaffThreads theView;    // Singleton pattern instance
    
    // Alerts reused across actions
    private static Alert alertNoSelection   = new Alert(AlertType.INFORMATION);
    private static Alert alertInvalidName   = new Alert(AlertType.INFORMATION);
    private static Alert alertDuplicateName = new Alert(AlertType.INFORMATION);
    private static Alert alertDeleteDBError = new Alert(AlertType.INFORMATION);
    
    
    /*-********************************************************************************************

    Constructors
    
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

        setupButtonUI(button_ViewDeletedThreads, "Dialog", 18, 250, Pos.CENTER, 450, 370);
        button_ViewDeletedThreads.setOnAction((event) -> {
            ViewStaffDeletedThreads.displayDeletedThreads(theStage, theUser);
        });
        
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
        
        alertDeleteDBError.setTitle("Cannot Delete Thread");
        alertDeleteDBError.setHeaderText(null);
        alertDeleteDBError.setContentText("The thread could not be deleted due to a database error.");
        
        theRootPane.getChildren().addAll(
                label_PageTitle,
                label_UserDetails,
                list_Threads,
                button_CreateThread,
                button_EditThread,
                button_DeleteThread,
                button_ViewDiscussion,
                button_ViewDeletedThreads,
                button_Back);
    }
    
    
    /*-********************************************************************************************

    Page actions
    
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
     * requesting the controller to soft-delete the thread.  Deletion is allowed even when
     * posts exist; posts remain in the database and will become visible again if the thread
     * is restored. </p>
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
        confirm.setContentText("This is a soft delete: students will no longer see this thread, "
                + "but Staff can still view its posts or restore it later.");
        
        Optional<ButtonType> answer = confirm.showAndWait();
        if (!answer.isPresent() || answer.get() != ButtonType.OK) return;
        
        boolean ok = ControllerStaffThreads.deleteThread(selected);
        if (!ok) {
            alertDeleteDBError.showAndWait();
            return;
        }
        refreshThreadList();
    }
    
    
    private static void doViewDiscussion() {
        String selected = list_Threads.getSelectionModel().getSelectedItem();
        if (selected == null || selected.equals("No threads defined.")) {
            alertNoSelection.showAndWait();
            return;
        }
        
        // Show the staff-only discussion view for this thread
        ViewStaffThreadDiscussion.displayThreadDiscussion(theStage, theUser, selected);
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
