package guiRequests;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import entityClasses.User;
import guiRole2.ViewRole2Home;

public class ViewRole2Requests {

    protected static Stage theStage;
    protected static User theUser;
    private static Pane theRootPane;
    private static Scene theScene;

    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    private static Label label_PageTitle = new Label("Staff Requests");
    private static Button button_Create = new Button("Create Request");
    private static Button button_Open = new Button("Open Requests");
    private static Button button_Closed = new Button("Closed Requests");
    private static Button button_Back = new Button("Back");

    public static void displayRole2Requests(Stage ps, User user) {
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

        button_Create.setFont(Font.font("Dialog", 18));
        button_Create.setMinWidth(250);
        button_Create.setAlignment(Pos.CENTER);
        button_Create.setLayoutX(20);
        button_Create.setLayoutY(120);

        button_Open.setFont(Font.font("Dialog", 18));
        button_Open.setMinWidth(250);
        button_Open.setAlignment(Pos.CENTER);
        button_Open.setLayoutX(20);
        button_Open.setLayoutY(200);

        button_Closed.setFont(Font.font("Dialog", 18));
        button_Closed.setMinWidth(250);
        button_Closed.setAlignment(Pos.CENTER);
        button_Closed.setLayoutX(20);
        button_Closed.setLayoutY(280);

        button_Back.setFont(Font.font("Dialog", 18));
        button_Back.setMinWidth(250);
        button_Back.setAlignment(Pos.CENTER);
        button_Back.setLayoutX(20);
        button_Back.setLayoutY(360);

        button_Create.setOnAction(e -> ControllerRole2Requests.performCreateRequest());
        button_Open.setOnAction(e -> ControllerRole2Requests.performOpenRequests());
        button_Closed.setOnAction(e -> ControllerRole2Requests.performClosedRequests());
        button_Back.setOnAction(e -> ViewRole2Home.displayRole2Home(theStage, theUser));

        theRootPane.getChildren().addAll(label_PageTitle, button_Create, button_Open, button_Closed, button_Back);
    }
}
