package guiDiscussions;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import database.Database;
import entityClasses.PostList;
import entityClasses.Reply;
import entityClasses.ReplyList;
import entityClasses.User;
import entityClasses.ThreadList;

import java.util.ArrayList;
import java.util.Optional;

/*******
 * <p> Title: ViewDiscussionBoard Class. </p>
 *
 * <p> Description: The Java/FX-based Discussion Board page for Role1 users. This page was
 * extracted from the Role1 Home view and now follows its own MVC under guiDiscussion.
 * It enables viewing, searching, posting, and replying to discussion posts. If a deleted post has replies, keep the post visible and display
 * a placeholder title/body. If it has no replies, hide it as before. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Akash Reddy
 *
 * @version 1.02        2025-11-27 Use shared Staff-defined threads and add displayDiscussionForThread
 * 
 * @see guiDiscussions.ControllerDiscussion
 * @see guiDiscussions.ModelDiscussion
 * 
 */

public class ViewDiscussionBoard {

    /*-*******************************************************************************************

    Attributes

     *********************************************************************************************/

    // Application window size
    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    // Area 1: Title and user info
    protected static Label label_PageTitle = new Label();
    protected static Label label_UserDetails = new Label();
    protected static Button button_BackToHome = new Button("Back to Home");

    // Separator lines
    protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);
    protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);

    // Discussion UI widgets
    protected static Label discussionLabel = new Label();
    protected static ScrollPane scrollPane_Posts = new ScrollPane();
    protected static VBox postBox = new VBox();

    protected static TextField textField_Search = new TextField();
    protected static Button button_Search = new Button("Search");
    protected static Button button_ViewMyPosts = new Button("View My Posts");
    protected static Button button_ViewAllPosts = new Button("View All Posts");
    protected static Button button_AddPost = new Button("Add Post");

    protected static Label searchLabel = new Label("Search Posts: ");
    protected static Label threadLabel = new Label("Thread:");
    protected static ComboBox<String> comboBox_Thread = new ComboBox<String>();

    // Database reference
    private static Database theDatabase = applicationMain.FoundationsMain.database;

    // Scene plumbing
    protected static Stage theStage;              // The Stage for this view
    protected static Pane theRootPane;            // Root pane
    protected static User theUser;                // Current user

    private static Scene theDiscussionScene;      // Scene for this discussion page

    // For reply sync within this page (mirrors prior pattern)
    private static ReplyList replyList = new ReplyList(theDatabase);
    
    // Shared thread list with Staff Thread Management
    private static ThreadList threadList = new ThreadList();
    
    
    
    

    /*-*******************************************************************************************

    Helper data

     *********************************************************************************************/

    /**********
     * <p> Method: ReplyStats(int t, int u, int r) </p>
     *
     * <p> Description: A simple container for reply totals. </p>
     *
     */
    
    public static class ReplyStats {
        public int total;
        public int unread;
        public int read;
        

        /**********
         * <p> Method: ReplyStats(int t, int u, int r) </p>
         *
         * <p> Description: Construct a simple container for reply totals. </p>
         *
         * @param t Total number of replies for the post
         * @param u Number of unread replies
         * @param r Number of read replies
         */

        public ReplyStats(int t, int u, int r) {
            total = t;
            unread = u;
            read = r;
        }
    }

    /*-*******************************************************************************************

    Entry point

     *********************************************************************************************/

    /**********
     * <p> Method: displayDiscussion(Stage ps, User user) </p>
     *
     * <p> Description: Single entry point to display the Discussion Board page. </p>
     *
     * @param ps   JavaFX Stage to use for this GUI and its methods
     * @param user The current user
     */
    public static void displayDiscussion(Stage ps, User user) {

        theStage = ps;
        theUser = user;

        if (theDiscussionScene == null) new ViewDiscussionBoard();

        // Populate dynamic text
        label_UserDetails.setText("User: " + theUser.getUserName());

        // Refresh thread choices from shared thread list
        reloadThreadFilterComboBox();

        theStage.setTitle("CSE 360 Foundations: Student Discussion Board");
        theStage.setScene(theDiscussionScene);
        theStage.show();

        // Initial load
        refreshPosts();
    }
    
    
    /**********
     * <p> Method: displayDiscussionForThread(Stage ps, User user, String threadName) </p>
     * 
     * <p> Description: Convenience entry point used by Staff Thread Management to display the
     * Discussion Board filtered on a particular thread.  The method first displays the normal
     * discussion page and then selects the requested thread in the thread ComboBox and refreshes
     * the posts list to only show posts for that thread. </p>
     * 
     * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
     * 
     * @param user specifies the User for this GUI and it's methods
     * 
     * @param threadName specifies the name of the thread whose discussions are to be viewed
     * 
     */
    public static void displayDiscussionForThread(Stage ps, User user, String threadName) {
    	displayDiscussion(ps, user);
    	
    	if (threadName == null || threadName.trim().length() == 0) return;
    	
    	// Ensure the combo box reflects the current thread list
    	reloadThreadFilterComboBox();
    	
    	if (comboBox_Thread.getItems().contains(threadName)) {
    		comboBox_Thread.setValue(threadName);
    		ArrayList<PostList.Post> list = ControllerDiscussion.threadPost(threadName);
    		refreshPosts(list);
    	}
    }

    /**********
     * <p> Method: ViewDiscussionBoard() </p>
     *
     * <p> Description: Initializes the discussion board UI. </p>
     */
    private ViewDiscussionBoard() {

        // Root and scene
        theRootPane = new Pane();
        theDiscussionScene = new Scene(theRootPane, width, height);

        // Area 1: Title and user
        label_PageTitle.setText("Student Discussion Board");
        setupLabelUI(label_PageTitle, "Arial", 28, width, Pos.CENTER, 0, 5);

        label_UserDetails.setText("User: " + (theUser == null ? "" : theUser.getUserName()));
        setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);

        setupButtonUI(button_BackToHome, "Dialog", 18, 170, Pos.CENTER, 610, 45);
        button_BackToHome.setOnAction(e -> guiRole1.ViewRole1Home.displayRole1Home(theStage, theUser));

        // Area 2: Discussion controls
        discussionLabel.setText("Discussion");
        setupLabelUI(discussionLabel, "Arial", 22, width, Pos.CENTER, 0, 100);

        setupLabelUI(searchLabel, "Arial", 18, width, Pos.BASELINE_LEFT, 30, 130);

        textField_Search.setLayoutX(160);
        textField_Search.setLayoutY(131);
        textField_Search.setPrefWidth(500);

        // Buttons
        setupButtonUI(button_Search, "Dialog", 16, 100, Pos.CENTER, 670, 129);
        button_Search.setOnAction(e -> {
            String keyWord = textField_Search.getText();
            String threadName = comboBox_Thread.getValue();
            ArrayList<PostList.Post> list = ControllerDiscussion.searchPost(keyWord, threadName);
            refreshPosts(list);
        });

        setupButtonUI(button_ViewMyPosts, "Dialog", 16, 140, Pos.CENTER, 20, 170);
        button_ViewMyPosts.setOnAction(e -> {
            ArrayList<PostList.Post> list = ControllerDiscussion.myPost(theUser.getUserName());
            refreshPosts(list);
        });

        setupButtonUI(button_ViewAllPosts, "Dialog", 16, 140, Pos.CENTER, 20, 210);
        button_ViewAllPosts.setOnAction(e -> refreshPosts());

        setupButtonUI(button_AddPost, "Dialog", 16, 140, Pos.CENTER, 20, 250);
        button_AddPost.setOnAction(e -> addPostGUI());

        // Posts container (moved down so thread filter can sit above it)
        scrollPane_Posts.setLayoutX(170);
        scrollPane_Posts.setLayoutY(210);
        scrollPane_Posts.setPrefSize(width - 175, 290);
        scrollPane_Posts.setFitToWidth(true);
        scrollPane_Posts.setContent(postBox);

        // Thread filter aligned under the search box, inside main content column
        setupLabelUI(threadLabel, "Arial", 17, 100, Pos.BASELINE_LEFT, 190, 170);
        comboBox_Thread.setLayoutX(270);
        comboBox_Thread.setLayoutY(170);
        
        // Populate threads from shared ThreadList
        reloadThreadFilterComboBox();
        
        comboBox_Thread.setOnAction(e -> {
            String selected = comboBox_Thread.getValue();
            if (selected != null && selected.trim().length() > 0) {
                ArrayList<PostList.Post> list = ControllerDiscussion.threadPost(selected);
                refreshPosts(list);
            }
        });

        // Compose
        theRootPane.getChildren().addAll(
                label_PageTitle, label_UserDetails, button_BackToHome, line_Separator1,
                discussionLabel, searchLabel, textField_Search, button_Search,
                button_ViewMyPosts, button_ViewAllPosts, button_AddPost,
                scrollPane_Posts, threadLabel, comboBox_Thread,
                line_Separator4
        );
    }

    /*-*******************************************************************************************

    Public page operations

     *********************************************************************************************/

    /**
     * <p> Method: refreshPosts() </p>
     *
     * <p> Description: Refresh the posts list to show all current posts. Deleted posts are:
     * (a) hidden if they have no replies, or (b) shown with a placeholder title/body if they
     * have one or more replies. </p>
     */
    public static void refreshPosts() {
        postBox.getChildren().clear();
        replyList.syncMem();

        ArrayList<PostList.Post> all = ControllerDiscussion.getAllPosts();

        if (all.isEmpty()) {
            Label empty = new Label(" No Posts yet.");
            empty.setFont(Font.font("Arial", 16));
            empty.setStyle("-fx-text-fill: #777;");
            empty.setAlignment(Pos.CENTER);
            postBox.getChildren().add(empty);
            return;
        }

        for (PostList.Post post : all) {
            ReplyStats stats = ControllerDiscussion.getReplyStatsForPost(post.getPostID());
            boolean hasReplies = (stats.total > 0);

            // Hide posts deleted with no replies; show placeholder if deleted but has replies
            if (post.isDeleted() && !hasReplies) continue;

            addPostCardToBox(post, stats);
        }
    }

    /**
     * <p> Method: refreshPosts(ArrayList) </p>
     *
     * <p> Description: Refresh the posts list using the provided list. Deleted posts are rendered
     * with the same rules as refreshPosts(). </p>
     *
     * @param list the list of posts to show
     */
    public static void refreshPosts(ArrayList<PostList.Post> list) {
        postBox.getChildren().clear();
        replyList.syncMem();

        if (list == null || list.isEmpty()) {
            Label empty = new Label("No Posts yet.");
            empty.setFont(Font.font("Arial", 16));
            empty.setStyle("-fx-text-fill: #777;");
            empty.setAlignment(Pos.CENTER);
            postBox.getChildren().add(empty);
            return;
        }

        for (PostList.Post post : list) {
            ReplyStats stats = ControllerDiscussion.getReplyStatsForPost(post.getPostID());
            boolean hasReplies = (stats.total > 0);

            if (post.isDeleted() && !hasReplies) continue;

            addPostCardToBox(post, stats);
        }
    }

    /*-*******************************************************************************************

    Private UI helpers

     *********************************************************************************************/

    /**
     * <p> Method: reloadThreadFilterComboBox() </p>
     *
     * <p> Description: Populate the thread ComboBox from the shared ThreadList.  If there are
     * no threads, the ComboBox is disabled and cleared. </p>
     */
    /**
     * <p> Method: reloadThreadFilterComboBox() </p>
     *
     * <p> Description: Populate the thread ComboBox from the shared ThreadList.  If there are
     * no threads, the ComboBox is disabled and cleared. </p>
     */
    private static void reloadThreadFilterComboBox() {
        if (comboBox_Thread == null) return;

        // Always refresh from the database so new Staff-created threads appear
        threadList.syncMem();

        comboBox_Thread.getItems().clear();
        ArrayList<String> threads = threadList.getAllThreads();

        if (threads == null || threads.size() == 0) {
            comboBox_Thread.setPromptText("No threads");
            comboBox_Thread.setDisable(true);
        } else {
            comboBox_Thread.setPromptText(null);
            comboBox_Thread.getItems().addAll(threads);
            comboBox_Thread.setDisable(false);
            // Do not force a selection; let the user choose
        }
    }
    /**
     * <p> Method: addPostCardToBox(PostList.Post, ReplyStats) </p>
     *
     * <p> Description: Create and render a post card in the list with reply stats. If the post
     * has been deleted and has replies, render the placeholder title/body. </p>
     *
     * @param post  the post
     * @param stats the reply statistics for the post
     */
    private static void addPostCardToBox(PostList.Post post, ReplyStats stats) {
        boolean isDeleted = post.isDeleted();
        boolean hasReplies = (stats != null && stats.total > 0);

        // === Reply stats label ===
        Label replyCount = new Label("Replies: " + stats.total + " | Unread: " + stats.unread + " | Read: " + stats.read);
        replyCount.setStyle("-fx-text-fill: #555; -fx-font-size: 13;");

        // === Thread ===
        Label thread = new Label("Thread: " + post.getThreadName());
        thread.setFont(Font.font("Arial", 13));
        thread.setStyle("-fx-text-fill: #444; -fx-font-weight: bold;");

        // === Title (placeholder if deleted+hasReplies) ===
        String titleText = isDeleted && hasReplies ? "Title: Post deleted" : "Title: " + post.getTitle();
        Label title = new Label(titleText);
        title.setFont(Font.font("Arial", 14));
        title.setStyle("-fx-text-fill: #444; -fx-font-weight: bold;");

        // === Author & content (placeholder body if deleted+hasReplies) ===
        Label author = new Label("Author: " + post.getAuthorName());
        author.setFont(Font.font("Arial", 13));

        Label content;
        if (isDeleted && hasReplies) {
            content = new Label("The author of the post has deleted their post.");
        } else if (isDeleted) {
            // This branch should be filtered out earlier (no replies -> hidden),
            // but keep a safe fallback.
            content = new Label("The original post has been deleted");
        } else {
            content = new Label(post.getContent());
        }
        content.setWrapText(true);
        content.setFont(Font.font("Arial", 13));

        // === Buttons ===
        Button btnReply = new Button("Reply");
        btnReply.setStyle("-fx-background-color: #4287f5; -fx-text-fill: white;");

        Button btnDelete = null;
        // Do not show "Delete" again for an already-deleted post
        if (!isDeleted && post.getAuthorName().equals(theUser.getUserName())) {
            btnDelete = new Button("Delete");
            btnDelete.setStyle("-fx-background-color: #FF0000; -fx-text-fill: white;");
        }

        // Card container
        VBox card = new VBox(5);
        card.setStyle("-fx-border-color: gray; -fx-background-color: #f8f8f8; -fx-padding: 8;" +
                "-fx-border-radius: 6; -fx-background-radius: 6;");

        card.getChildren().addAll(thread, title, author, content, btnReply, replyCount);
        if (btnDelete != null) card.getChildren().add(btnDelete);

        // Events
        card.setOnMouseClicked(e -> postAndReplied_Enhanced(post));
        btnReply.setOnAction(e -> postAndReplied_Enhanced(post));

        if (btnDelete != null) {
            btnDelete.setOnAction(e -> {
                boolean selection = confirmDeleteGUI();
                if (selection) {
                    if (ControllerDiscussion.deletePost(post.getPostID())) {
                        Alert confirm = new Alert(Alert.AlertType.INFORMATION);
                        confirm.setTitle("Delete");
                        confirm.setHeaderText("Success!");
                        confirm.setContentText("Your post has been successfully deleted");
                        confirm.showAndWait();
                        refreshPosts();
                    } else {
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("Cannot delete post");
                        alert.setHeaderText("Cannot delete post");
                        alert.setContentText("Cannot delete post because it has already been deleted\n" +
                                "or there is a database problem.");
                        alert.showAndWait();
                        refreshPosts();
                    }
                }
            });
        }

        postBox.getChildren().add(card);
    }

    /**
     * <p> Method: postAndReplied_Enhanced(PostList.Post) </p>
     *
     * <p> Description: Open a popup with full post content and its replies. Allows adding replies.
     * If the post has been deleted and has replies, show the placeholder title/body. </p>
     *
     * @param post the selected post
     */
    public static void postAndReplied_Enhanced(PostList.Post post) {
        Stage discussionStage = new Stage();
        discussionStage.setTitle("Discussion: " + post.getThreadName());

        ViewDiscussionBoard.ReplyStats stats = ControllerDiscussion.getReplyStatsForPost(post.getPostID());
        boolean hasReplies = (stats.total > 0);
        boolean isDeleted = post.isDeleted();

        VBox root = new VBox(10);
        root.setPadding(new javafx.geometry.Insets(15));

        Label postThreadLabel = new Label("Thread: " + post.getThreadName());
        postThreadLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        postThreadLabel.setStyle("-fx-text-fill: #2c3e50;");

        // Placeholder title if deleted + has replies
        String popupTitleText = isDeleted && hasReplies ? "Title: Post deleted" : "Title: " + post.getTitle();
        Label postTitleLabel = new Label(popupTitleText);
        postTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        postTitleLabel.setStyle("-fx-text-fill: #1a1a1a; -fx-underline: true;");

        Label postAuthorLabel = new Label("Author: " + post.getAuthorName());
        postAuthorLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16;");

        Label postContentLabel;
        if (isDeleted && hasReplies) {
            postContentLabel = new Label("The author of the post has deleted their post.");
        } else if (isDeleted) {
            postContentLabel = new Label("The original post has been deleted");
        } else {
            postContentLabel = new Label(post.getContent());
            postContentLabel.setWrapText(true);
            postContentLabel.setStyle("-fx-font-size: 15; -fx-text-fill: #333;");
        }

        Separator sep = new Separator();

        // Replies section
        Label repliesLabel = new Label("Replies:");
        repliesLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        CheckBox hideReadCheck = new CheckBox("Hide Read Replies");
        hideReadCheck.setStyle("-fx-font-size: 13; -fx-text-fill: #333;");

        VBox replyBox = new VBox(8);
        replyBox.setPadding(new javafx.geometry.Insets(10, 0, 10, 10));

        ScrollPane replyScroll = new ScrollPane(replyBox);
        replyScroll.setFitToWidth(true);
        replyScroll.setPrefHeight(250);

        Runnable refreshReplies = () -> {
            replyBox.getChildren().clear();
            ControllerDiscussion.syncReplies();

            ArrayList<Reply> replies = ControllerDiscussion.getRepliesForPost(post.getPostID());

            if (replies.isEmpty()) {
                Label emptyLabel = new Label("No replies yet.");
                emptyLabel.setStyle("-fx-text-fill: #777;");
                replyBox.getChildren().add(emptyLabel);
            } else {
                for (Reply r : replies) {
                    if (hideReadCheck.isSelected() && r.isRead()) continue;

                    Label replyLabel = new Label(r.getAuthorUsername() + ": " + r.getContent());
                    replyLabel.setWrapText(true);
                    replyLabel.setStyle("-fx-background-color: #f4f4f4; -fx-padding: 5; -fx-background-radius: 5;");
                    replyBox.getChildren().add(replyLabel);

                    if (!r.isRead()) {
                        Button markRead = new Button("Mark as Read");
                        markRead.setOnAction(e -> {
                            boolean updated = ControllerDiscussion.markReplyAsRead(r.getReplyId());
                            if (updated) {
                                markRead.setDisable(true);
                                r.setRead(true);
                            }
                        });
                        replyBox.getChildren().add(markRead);
                    }
                }
            }
        };

        hideReadCheck.setOnAction(e -> refreshReplies.run());

        // Add reply
        TextField replyField = new TextField();
        replyField.setPromptText("Write your reply here...");
        Button btnAddReply = new Button("Add Reply");

        btnAddReply.setOnAction(e -> {
            String replyText = replyField.getText().trim();
            if (!replyText.isEmpty()) {
                ControllerDiscussion.addReply(post.getPostID(), theUser.getUserName(), replyText);
                replyField.clear();

                // Close and refresh main list (keeps "View All Posts" consistent)
                discussionStage.close();
                refreshPosts();
            } else {
                Alert alert = new Alert(AlertType.WARNING);
                alert.setHeaderText("Empty Reply");
                alert.setContentText("Please enter some text before submitting your reply.");
                alert.showAndWait();
            }
        });

        Button btnCancel = new Button("Return");
        btnCancel.setOnAction(e -> {
            replyList.syncMem();
            discussionStage.close();
        });

        HBox addReplyBox = new HBox(10, replyField, btnAddReply, btnCancel);
        addReplyBox.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(
                postTitleLabel, postThreadLabel, postAuthorLabel, postContentLabel,
                sep, repliesLabel, replyScroll, addReplyBox, hideReadCheck
        );

        refreshReplies.run();

        Scene scene = new Scene(root, 600, 500);
        discussionStage.setScene(scene);
        discussionStage.show();
    }

    /**
     * <p> Method: addPostGUI() </p>
     *
     * <p> Description: Pop-up to create a new post.  The list of threads is obtained from the
     * shared ThreadList so that only Staff-created threads are available.  If there are no
     * threads defined, the student is informed that Staff must create the threads first. </p>
     */
    public static void addPostGUI() {
        Stage addPostStage = new Stage();
        addPostStage.setTitle("Create New Post");

        VBox root = new VBox(12);
        root.setPadding(new javafx.geometry.Insets(15));
        root.setAlignment(Pos.TOP_LEFT);

        Label threadSelect = new Label("Select Thread:");
        ComboBox<String> threadBox = new ComboBox<String>();

     
        threadList.syncMem();
        ArrayList<String> threads = threadList.getAllThreads();
        if (threads != null && threads.size() > 0) {
            threadBox.getItems().addAll(threads);
            threadBox.setValue(threads.get(0));
        }

        Label titleLabel = new Label("Post title:");
        TextField titleTextBox = new TextField();
        titleTextBox.setPromptText("Enter your title...");
        titleTextBox.setPrefWidth(100);

        Label contentLabel = new Label("Write your post:");
        TextArea contentTextbox = new TextArea();
        contentTextbox.setPromptText("Enter your post content here...");
        contentTextbox.setWrapText(true);
        contentTextbox.setPrefSize(400, 120);

        Button btnSubmit = new Button("Post");
        Button btnCancel = new Button("Cancel");
        HBox buttonBox = new HBox(10, btnSubmit, btnCancel);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().addAll(threadSelect, threadBox, titleLabel, titleTextBox, contentLabel, contentTextbox, buttonBox);

        btnCancel.setOnAction(e -> addPostStage.close());

        btnSubmit.setOnAction(e -> {
        	
        	if (threads == null || threads.size() == 0 || threadBox.getValue() == null) {
        		Alert noThreads = new Alert(AlertType.INFORMATION);
        		noThreads.setTitle("No Threads Available");
        		noThreads.setHeaderText("Cannot create post");
        		noThreads.setContentText("No discussion threads have been created yet.\n"
        				+ "Please contact a Staff member to create one or more threads.");
        		noThreads.showAndWait();
        		addPostStage.close();
        		return;
        	}
        	
            String author = theUser.getUserName();
            String thread = threadBox.getValue();
            String title = titleTextBox.getText().trim();
            String content = contentTextbox.getText().trim();

            if (content.isEmpty()) {
                Alert alert = new Alert(AlertType.WARNING);
                alert.setTitle("Empty Post");
                alert.setHeaderText("Cannot create empty post");
                alert.setContentText("Please enter content before submitting.");
                alert.showAndWait();
                return;
            }

            boolean success = ControllerDiscussion.addPost(author, thread, title, content);

            if (success) {
                addPostStage.close();
                refreshPosts();
                Alert confirm = new Alert(AlertType.INFORMATION);
                confirm.setTitle("Post Added");
                confirm.setHeaderText("Success!");
                confirm.setContentText("Your post has been added to the discussion.");
                confirm.showAndWait();
            } else {
                Alert error = new Alert(AlertType.ERROR);
                error.setTitle("Invalid Post");
                error.setHeaderText("Post failed validation");
                error.setContentText("Please make sure your post content is valid.");
                error.showAndWait();
            }
        });

        Scene scene = new Scene(root, 500, 250);
        addPostStage.setScene(scene);
        addPostStage.show();
    }

    /**
     * <p> Method: confirmDeleteGUI() </p>
     *
     * <p> Description: Pop up a screen to ask for confirmation before deleting a post. </p>
     *
     * @return true if Yes, false otherwise
     */
    public static boolean confirmDeleteGUI() {
        Alert confirmDialog = new Alert(AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Deletion");
        confirmDialog.setHeaderText("Are you sure you want to delete this post");
        confirmDialog.setContentText("This action can't be undone");

        ButtonType btnYes = new ButtonType("Yes");
        ButtonType btnNo = new ButtonType("No");

        confirmDialog.getButtonTypes().setAll(btnYes, btnNo);
        Optional<ButtonType> result = confirmDialog.showAndWait();

        return result.isPresent() && result.get() == btnYes;
    }

    
    
    
    /*-********************************************************************************************

    Helper methods to reduce code length

     *********************************************************************************************/
    
    /**********
     * <p> Method: setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) </p>
     *
     * <p> Description: Private local method to initialize the standard fields for a label. </p>
     *
     * @param l  The Label object to be initialized
     * @param ff The font family to be used
     * @param f  The size of the font to be used
     * @param w  The minimum width of the label
     * @param p  The alignment (e.g., left, centered, or right)
     * @param x  The location from the left edge (x axis)
     * @param y  The location from the top (y axis)
     */
    
    
    private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y) {
        l.setFont(Font.font(ff, f));
        l.setMinWidth(w);
        l.setAlignment(p);
        l.setLayoutX(x);
        l.setLayoutY(y);
    }

    
    /**********
     * <p> Method: setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) </p>
     *
     * <p> Description: Private local method to initialize the standard fields for a button. </p>
     *
     * @param b  The Button object to be initialized
     * @param ff The font family to be used 
     * @param f  The size of the font to be used
     * @param w  The minimum width of the button
     * @param p  The alignment
     * @param x  The location from the left edge 
     * @param y  The location from the top 
     */
    
    private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y) {
        b.setFont(Font.font(ff, f));
        b.setMinWidth(w);
        b.setAlignment(p);
        b.setLayoutX(x);
        b.setLayoutY(y);
    }
}
