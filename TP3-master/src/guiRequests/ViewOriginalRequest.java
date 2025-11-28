package guiRequests;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

import applicationMain.FoundationsMain;
import entityClasses.Request;

/**
 * <p>Title: ViewOriginalRequest Class</p>
 * <p>Description: A popup window that shows the original
 * closed request so staff and admins can see actions already taken.</p>
 */
public class ViewOriginalRequest {

    private static final double WIDTH = 600;
    private static final double HEIGHT = 450;

    /**
     * Shows the original request for the given request object.
     *
     * If the request was reopened and has an originalRequestID,
     * we try to display that original request. Otherwise, we show
     * the current request itself.
     *
     * @param ownerStage The parent window
     * @param request    The selected request (open/closed/reopened)
     */
    public static void displayOriginalRequest(Stage ownerStage, Request request) {

        if (request == null) return;

        // Determine which request to show
        Request original;

        if (request.getOriginalRequestID() != null) {
            Request found =
                FoundationsMain.database.requestList.getRequestByID(request.getOriginalRequestID());
            original = (found != null) ? found : request;
        } else {
            original = request;
        }

        // Create a modal popup
        Stage dialog = new Stage();
        dialog.initOwner(ownerStage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Original Request Details");

        Pane root = new Pane();
        Scene scene = new Scene(root, WIDTH, HEIGHT);

        // Title
        Label labelTitle = new Label("Original Request Details");
        labelTitle.setFont(Font.font("Arial", 22));
        labelTitle.setMinWidth(WIDTH);
        labelTitle.setAlignment(Pos.CENTER);
        labelTitle.setLayoutX(0);
        labelTitle.setLayoutY(10);

        // Info line (basic metadata)
        String infoText =
                "Request ID: " + original.getRequestID() +
                "    User: " + original.getStaffUserName() +
                "    Status: " + original.getStatus();

        Label labelInfo = new Label(infoText);
        labelInfo.setFont(Font.font("Dialog", 14));
        labelInfo.setLayoutX(20);
        labelInfo.setLayoutY(60);

        // "History" label (multi-block style)
        Label labelHistory = new Label("Request History:");
        labelHistory.setFont(Font.font("Dialog", 16));
        labelHistory.setLayoutX(20);
        labelHistory.setLayoutY(95);

        // History text area (read-only, multi-line blocks)
        TextArea textHistory = new TextArea();
        textHistory.setFont(Font.font("Dialog", 14));
        textHistory.setLayoutX(20);
        textHistory.setLayoutY(125);
        textHistory.setPrefWidth(WIDTH - 40);
        textHistory.setPrefHeight(260);
        textHistory.setWrapText(true);
        textHistory.setEditable(false);

        // Build multi-block text (style 3)
        StringBuilder sb = new StringBuilder();

        // Block 1: Created description
        sb.append("CREATED by ")
          .append(original.getStaffUserName() == null ? "<unknown>" : original.getStaffUserName())
          .append(":\n");

        String desc = original.getDescription();
        if (desc == null || desc.trim().isEmpty()) {
            sb.append("(no description provided)\n\n");
        } else {
            sb.append("\"").append(desc).append("\"\n\n");
        }

        // Block 2: Admin notes (if any)
        String notes = original.getAdminNotes();
        if (notes != null && !notes.trim().isEmpty()) {
            sb.append("ADMIN NOTES (Status: ")
              .append(original.getStatus() == null ? "UNKNOWN" : original.getStatus())
              .append("):\n");
            sb.append("\"").append(notes).append("\"\n\n");
        } else {
            sb.append("ADMIN NOTES:\n(none yet)\n\n");
        }

        // In the future, if you add full history tracking,
        // more blocks (REOPENED, UPDATED, etc.) can be appended here.

        textHistory.setText(sb.toString());

        // Close button
        Button buttonClose = new Button("Close");
        buttonClose.setFont(Font.font("Dialog", 16));
        buttonClose.setMinWidth(120);
        buttonClose.setLayoutX(WIDTH / 2.0 - 60);
        buttonClose.setLayoutY(400);
        buttonClose.setOnAction(e -> dialog.close());

        root.getChildren().addAll(
                labelTitle,
                labelInfo,
                labelHistory,
                textHistory,
                buttonClose
        );

        dialog.setScene(scene);
        dialog.showAndWait();
    }
}
