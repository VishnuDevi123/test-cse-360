package guiRequests;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import applicationMain.FoundationsMain;
import entityClasses.User;
import entityClasses.Request;

public class ViewRole2ClosedRequests {

    protected static Stage theStage;
    protected static User theUser;
    private static Pane theRootPane;
    private static Scene theScene;

    private static double width = FoundationsMain.WINDOW_WIDTH;
    private static double height = FoundationsMain.WINDOW_HEIGHT;

    private static Label label_PageTitle = new Label("Closed Requests");
    private static ListView<String> list_ClosedRequests = new ListView<>();
    private static Button button_Back = new Button("Back");

    // Staff-only widgets
    private static Label label_NewDesc = new Label("Updated Description:");
    private static TextArea text_NewDesc = new TextArea();
    private static Button button_Reopen = new Button("Reopen Request");

    // NEW — Staff-only "View Original Request"
    private static Button button_ViewOriginal = new Button("View Original Request");


    public static void displayRole2ClosedRequests(Stage ps, User user) {
        theStage = ps;
        theUser = user;

        setupPage();
        loadClosedRequests();

        theStage.setScene(theScene);
        theStage.show();
    }

    private static void setupPage() {
        theRootPane = new Pane();
        theScene = new Scene(theRootPane, width, height);

        label_PageTitle.setFont(Font.font("Arial", 28));
        label_PageTitle.setMinWidth(width);
        label_PageTitle.setAlignment(Pos.CENTER);
        label_PageTitle.setLayoutX(0);
        label_PageTitle.setLayoutY(20);

        list_ClosedRequests.setLayoutX(20);
        list_ClosedRequests.setLayoutY(100);
        list_ClosedRequests.setPrefWidth(450);
        list_ClosedRequests.setPrefHeight(350);

        button_Back.setFont(Font.font("Dialog", 18));
        button_Back.setMinWidth(200);
        button_Back.setLayoutX(20);
        button_Back.setLayoutY(470);
        button_Back.setOnAction(ev -> {
            if (theUser.getAdminRole()) {
                guiAdminHome.ViewAdminRequests.displayAdminRequests(theStage, theUser);
            } else {
                ViewRole2Requests.displayRole2Requests(theStage, theUser);
            }
        });

        theRootPane.getChildren().addAll(
                label_PageTitle,
                list_ClosedRequests,
                button_Back
        );

        // STAFF ONLY — show reopen + original request UI
        if (!theUser.getAdminRole()) {

            label_NewDesc.setFont(Font.font("Dialog", 16));
            label_NewDesc.setLayoutX(500);
            label_NewDesc.setLayoutY(100);

            text_NewDesc.setLayoutX(500);
            text_NewDesc.setLayoutY(130);
            text_NewDesc.setPrefWidth(300);
            text_NewDesc.setPrefHeight(150);

            button_Reopen.setFont(Font.font("Dialog", 18));
            button_Reopen.setMinWidth(200);
            button_Reopen.setLayoutX(500);
            button_Reopen.setLayoutY(300);
            button_Reopen.setOnAction(ev -> reopenSelectedRequest());

            // NEW BUTTON - View original request
            button_ViewOriginal.setFont(Font.font("Dialog", 18));
            button_ViewOriginal.setMinWidth(200);
            button_ViewOriginal.setLayoutX(500);
            button_ViewOriginal.setLayoutY(360);

            button_ViewOriginal.setOnAction(ev -> openOriginalPopup());

            theRootPane.getChildren().addAll(
                    label_NewDesc,
                    text_NewDesc,
                    button_Reopen,
                    button_ViewOriginal
            );
        }
    }

    private static void loadClosedRequests() {
        list_ClosedRequests.getItems().clear();

        java.util.List<Request> closed;

        if (theUser.getAdminRole())
            closed = FoundationsMain.database.requestList.getAllClosedRequests();
        else
            closed = FoundationsMain.database.requestList.getClosedRequestsForStaff(theUser.getUserName());

        for (Request r : closed) {
            list_ClosedRequests.getItems().add(
                    "[" + r.getRequestID() + "] " + r.getDescription()
                            + " (Closed / by " + r.getStaffUserName() + ")"
            );
        }

        if (closed.size() == 0)
            list_ClosedRequests.getItems().add("No closed requests.");
    }

    private static void reopenSelectedRequest() {
        String selected = list_ClosedRequests.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String newDescription = text_NewDesc.getText().trim();
        if (newDescription.isEmpty()) return;

        int id = Integer.parseInt(selected.substring(1, selected.indexOf("]")));

        FoundationsMain.database.requestList.reopenRequest(id, newDescription, id);

        text_NewDesc.clear();
        loadClosedRequests();
    }

    // NEW — Popup launcher
    private static void openOriginalPopup() {
        String selected = list_ClosedRequests.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        int id = Integer.parseInt(selected.substring(1, selected.indexOf("]")));
        Request req = FoundationsMain.database.requestList.getRequestByID(id);

        if (req == null) return;

        ViewOriginalRequest.displayOriginalRequest(theStage, req);
    }
}
