package guiStaffThreads;

import java.util.ArrayList;

import entityClasses.PostList;
import entityClasses.Reply;
import entityClasses.User;
import guiDiscussions.ControllerDiscussion;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/*******
 * <p> Title: ViewStaffThreadDiscussion Class. </p>
 * 
 * <p> Description: Staff-only view of all posts and replies for a single discussion thread.
 * Each post appears as an item in a vertical list, with its replies shown directly underneath
 * it.  Deleted posts remain visible to staff and are clearly marked. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.02        2025-11-27 List-style layout of posts and replies
 *  
 */

public class ViewStaffThreadDiscussion {

	/*-********************************************************************************************

	Attributes
	
	 */

	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	private static Stage theStage;
	private static User theUser;
	private static String theThreadName;

	
	/*-********************************************************************************************

	Entry point
	
	 */

	/**********
	 * <p> Method: displayThreadDiscussion(Stage, User, String) </p>
	 * 
	 * <p> Description: Display all posts and replies for a single thread in a list layout.
	 * Each post is shown with its title, author, and content, followed by an indented list
	 * of replies. </p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the Staff user
	 * 
	 * @param threadName specifies the thread whose discussions should be displayed
	 * 
	 */
	public static void displayThreadDiscussion(Stage ps, User user, String threadName) {

		theStage = ps;
		theUser = user;
		theThreadName = threadName;

		// Root layout
		VBox root = new VBox(15);
		root.setPadding(new Insets(20));
		root.setFillWidth(true);

		// Header area
		Label titleLabel = new Label("Staff Thread Discussion");
		titleLabel.setFont(Font.font("Arial", 28));
		titleLabel.setAlignment(Pos.CENTER);
		titleLabel.setMinWidth(width);

		Label userLabel = new Label("User: " + theUser.getUserName());
		userLabel.setFont(Font.font("Arial", 18));

		Label threadLabel = new Label("Thread: " + theThreadName);
		threadLabel.setFont(Font.font("Arial", 20));

		Separator sep = new Separator();

		// Container for posts and replies
		VBox postsBox = new VBox(10);
		postsBox.setFillWidth(true);

		// Scroll pane so long threads remain usable
		ScrollPane scroll = new ScrollPane(postsBox);
		scroll.setFitToWidth(true);
		scroll.setPrefHeight(height - 180);

		// Load posts for this thread (include deleted; staff can see everything)
		ArrayList<PostList.Post> posts = ControllerDiscussion.threadPost(theThreadName);

		if (posts == null || posts.size() == 0) {
			Label none = new Label("No posts for this thread.");
			none.setFont(Font.font("Arial", 16));
			postsBox.getChildren().add(none);
		} else {
			for (PostList.Post p : posts) {
				postsBox.getChildren().add(buildPostWithReplies(p));
			}
		}

		// Back button to return to the Staff Thread list
		Button backButton = new Button("Back to Thread List");
		backButton.setFont(Font.font("Dialog", 18));
		backButton.setOnAction(e -> {
			ViewStaffThreads.displayStaffThreads(theStage, theUser);
		});
		HBox backBox = new HBox(backButton);
		backBox.setAlignment(Pos.CENTER);
		backBox.setPadding(new Insets(10, 0, 0, 0));

		root.getChildren().addAll(titleLabel, userLabel, threadLabel, sep, scroll, backBox);

		Scene scene = new Scene(root, width, height);
		theStage.setTitle("Staff Thread Discussion");
		theStage.setScene(scene);
		theStage.show();
	}


	/*-********************************************************************************************

	Private helpers
	
	 */

	/**********
	 * <p> Method: buildPostWithReplies(PostList.Post) </p>
	 * 
	 * <p> Description: Build a VBox representing a single post followed by its replies.
	 * The post appears first, then a "Replies:" label, then each reply on its own line
	 * indented under the post. </p>
	 * 
	 * @param post the post whose details and replies are to be shown
	 * @return VBox containing the post and its replies
	 */
	private static VBox buildPostWithReplies(PostList.Post post) {

		VBox postBox = new VBox(6);
		postBox.setPadding(new Insets(10));
		postBox.setStyle(
				"-fx-border-color: #cccccc; " +
				"-fx-border-radius: 6; " +
				"-fx-background-radius: 6; " +
				"-fx-background-color: #f8f8f8;");

		// Post header (title / author / content)
		String titleText = post.isDeleted()
				? "Title: (deleted post)"
				: "Title: " + post.getTitle();

		Label titleLabel = new Label(titleText);
		titleLabel.setFont(Font.font("Arial", 16));

		String authorText = "Author: " + post.getAuthorName();
		Label authorLabel = new Label(authorText);
		authorLabel.setFont(Font.font("Arial", 14));

		Label contentLabel;
		if (post.isDeleted()) {
			contentLabel = new Label("The author has deleted this post. Content may be unavailable.");
		} else {
			contentLabel = new Label(post.getContent());
		}
		contentLabel.setWrapText(true);
		contentLabel.setFont(Font.font("Arial", 14));

		Separator innerSep = new Separator();

		// Replies list
		Label repliesHeader = new Label("Replies:");
		repliesHeader.setFont(Font.font("Arial", 15));

		VBox repliesBox = new VBox(4);
		repliesBox.setPadding(new Insets(0, 0, 0, 15));	// indent replies slightly

		ArrayList<Reply> replies = ControllerDiscussion.getRepliesForPost(post.getPostID());
		if (replies == null || replies.size() == 0) {
			Label none = new Label("No replies yet.");
			none.setFont(Font.font("Arial", 13));
			repliesBox.getChildren().add(none);
		} else {
			for (Reply r : replies) {
				Label rl = new Label(r.getAuthorUsername() + ": " + r.getContent());
				rl.setWrapText(true);
				rl.setFont(Font.font("Arial", 13));
				repliesBox.getChildren().add(rl);
			}
		}

		postBox.getChildren().addAll(titleLabel, authorLabel, contentLabel, innerSep, repliesHeader, repliesBox);
		return postBox;
	}
}
