package guiRequests;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import entityClasses.User;
import entityClasses.Request;

public class ViewRole2CreateRequest {

    protected static Stage theStage;
    protected static User theUser;
    private static Pane theRootPane;
    private static Scene theScene;

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    private static Label label_PageTitle = new Label("Create Request");
    private static Label label_Desc = new Label("Description:");
    private static TextArea text_Desc = new TextArea();
    private static Button button_Submit = new Button("Submit");
    private static Button button_Back = new Button("Back");

    public static void displayRole2CreateRequest(Stage ps, User user) {
        theStage = ps;
        theUser = user;
        if (theRootPane == null) setupPage();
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

        label_Desc.setFont(Font.font("Dialog", 18));
        label_Desc.setLayoutX(20);
        label_Desc.setLayoutY(90);

        text_Desc.setLayoutX(20);
        text_Desc.setLayoutY(130);
        text_Desc.setPrefWidth(400);
        text_Desc.setPrefHeight(200);

        button_Submit.setFont(Font.font("Dialog", 18));
        button_Submit.setMinWidth(200);
        button_Submit.setAlignment(Pos.CENTER);
        button_Submit.setLayoutX(20);
        button_Submit.setLayoutY(360);

        button_Back.setFont(Font.font("Dialog", 18));
        button_Back.setMinWidth(200);
        button_Back.setAlignment(Pos.CENTER);
        button_Back.setLayoutX(230);
        button_Back.setLayoutY(360);
        button_Back.setOnAction(e -> ViewRole2Requests.displayRole2Requests(theStage, theUser));

        button_Submit.setOnAction(e -> {
            String desc = text_Desc.getText().trim();
            if (desc.length() == 0) return;

            int id = applicationMain.FoundationsMain.database.getNextRequestID();

            Request r = new Request(
                id,
                theUser.getUserName(),
                desc,
                "OPEN"
            );

            applicationMain.FoundationsMain.database.insertRequest(r);

            text_Desc.clear();
            ViewRole2Requests.displayRole2Requests(theStage, theUser);
        });

        theRootPane.getChildren().addAll(
            label_PageTitle,
            label_Desc,
            text_Desc,
            button_Submit,
            button_Back
        );
    }
}
