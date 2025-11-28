package guiRequests;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import entityClasses.User;
import entityClasses.Request;

public class ViewRole2OpenRequests {

    protected static Stage theStage;
    protected static User theUser;
    private static Pane theRootPane;
    private static Scene theScene;

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    private static Label label_PageTitle = new Label("Open Requests");
    private static ListView<String> list_OpenRequests = new ListView<>();
    private static Button button_Back = new Button("Back");

    public static void displayRole2OpenRequests(Stage ps, User user) {
        theStage = ps;
        theUser = user;

        if (theRootPane == null) setupPage();

        loadOpenRequests();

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

        list_OpenRequests.setLayoutX(20);
        list_OpenRequests.setLayoutY(100);
        list_OpenRequests.setPrefWidth(400);
        list_OpenRequests.setPrefHeight(300);

        button_Back.setFont(Font.font("Dialog", 18));
        button_Back.setMinWidth(200);
        button_Back.setAlignment(Pos.CENTER);
        button_Back.setLayoutX(20);
        button_Back.setLayoutY(420);
        button_Back.setOnAction(e -> ViewRole2Requests.displayRole2Requests(theStage, theUser));

        theRootPane.getChildren().addAll(
                label_PageTitle,
                list_OpenRequests,
                button_Back
        );
    }

    private static void loadOpenRequests() {
        list_OpenRequests.getItems().clear();

        java.util.List<Request> open =
            applicationMain.FoundationsMain.database.requestList
                .getOpenRequestsForStaff(theUser.getUserName());

        for (Request r : open) {
            list_OpenRequests.getItems().add(
                r.getRequestID() + " — " + r.getDescription() + " (by " + r.getStaffUserName() + ")"
            );
        }

        if (open.size() == 0) {
            list_OpenRequests.getItems().add("No open requests.");
        }
    }
}
