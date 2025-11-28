package guiAdminHome;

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
import entityClasses.Request;
import entityClasses.User;
import guiRequests.ViewOriginalRequest;

public class ViewAdminRequests {

    protected static Stage theStage;
    protected static User theUser;

    private static Pane theRootPane;
    private static Scene theScene;

    private static double width = FoundationsMain.WINDOW_WIDTH;
    private static double height = FoundationsMain.WINDOW_HEIGHT;

    private static Label label_PageTitle = new Label("Manage Requests");
    private static ListView<String> list_Reqs = new ListView<>();
    private static TextArea text_AdminNotes = new TextArea();
    private static Button button_Close = new Button("Close Request");
    private static Button button_Back = new Button("Back");

    // NEW — Admin button to view original request
    private static Button button_ViewOriginal = new Button("View Original Request");


    public static void displayAdminRequests(Stage ps, User user) {
        theStage = ps;
        theUser = user;

        setupPage();
        loadAllRequests();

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

        list_Reqs.setLayoutX(20);
        list_Reqs.setLayoutY(100);
        list_Reqs.setPrefWidth(400);
        list_Reqs.setPrefHeight(300);

        text_AdminNotes.setLayoutX(450);
        text_AdminNotes.setLayoutY(100);
        text_AdminNotes.setPrefWidth(350);
        text_AdminNotes.setPrefHeight(200);

        button_Close.setFont(Font.font("Dialog", 18));
        button_Close.setMinWidth(200);
        button_Close.setLayoutX(450);
        button_Close.setLayoutY(320);
        button_Close.setOnAction(e -> closeSelectedRequest());

        // NEW — View Original button
        button_ViewOriginal.setFont(Font.font("Dialog", 18));
        button_ViewOriginal.setMinWidth(200);
        button_ViewOriginal.setLayoutX(450);
        button_ViewOriginal.setLayoutY(380);
        button_ViewOriginal.setOnAction(e -> openOriginalPopup());

        button_Back.setFont(Font.font("Dialog", 18));
        button_Back.setMinWidth(200);
        button_Back.setLayoutX(20);
        button_Back.setLayoutY(420);
        button_Back.setOnAction(e -> guiAdminHome.ViewAdminHome.displayAdminHome(theStage, theUser));

        theRootPane.getChildren().addAll(
                label_PageTitle,
                list_Reqs,
                text_AdminNotes,
                button_Close,
                button_ViewOriginal,   // NEW
                button_Back
        );
    }

    private static void loadAllRequests() {
        list_Reqs.getItems().clear();

        for (Request r : FoundationsMain.database.requestList.getOpenRequests()) {
            list_Reqs.getItems().add("[" + r.getRequestID() + "] " + r.getDescription());
        }
    }

    private static void closeSelectedRequest() {
        String selected = list_Reqs.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        int id = Integer.parseInt(selected.substring(1, selected.indexOf("]")));
        String notes = text_AdminNotes.getText().trim();

        FoundationsMain.database.requestList.closeRequest(id, notes);

        text_AdminNotes.clear();
        loadAllRequests();
    }

    // NEW — Popup launcher
    private static void openOriginalPopup() {
        String selected = list_Reqs.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        int id = Integer.parseInt(selected.substring(1, selected.indexOf("]")));
        Request req = FoundationsMain.database.requestList.getRequestByID(id);

        if (req == null) return;

        ViewOriginalRequest.displayOriginalRequest(theStage, req);
    }
}
