package guiRole1;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.stage.Stage;          // <-- make sure this is here
import database.Database;
import entityClasses.User;         // <-- and this if not already imported
import guiUserUpdate.ViewUserUpdate;


/*******
 * <p> Title: ViewRole1Home Class. </p>
 *
 * <p> Description: The Java/FX-based Role1 (Student) Home Page.  This page provides account
 * update, navigation to the Discussion Board, and the standard Logout/Quit functions. The
 * Discussion Board GUI has been moved to the guiDiscussion package and is launched from
 * this page. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Lynn Robert Carter
 *
 * @version 1.10        2025-08-20 Delegate discussion board to guiDiscussion
 */
public class ViewRole1Home {

    /*-*******************************************************************************************

    Attributes

     *********************************************************************************************/

    // These are the application values required by the user interface
    private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
    private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

    // These are the widget attributes for the GUI. There are 3 areas for this GUI.
    
    // GUI Area 1: Title, user details, account update
    protected static Label label_PageTitle = new Label();
    protected static Label label_UserDetails = new Label();
    protected static Button button_UpdateThisUser = new Button("Account Update");

    // Divider lines
    protected static Line line_Separator1 = new Line(20, 95, width - 20, 95);
    protected static Line line_Separator4 = new Line(20, 525, width - 20, 525);

    // GUI Area 2: Navigation to Discussion Board (now in guiDiscussion)
    protected static Button button_OpenDiscussion = new Button("Open Discussion Board");

    // GUI Area 3: Logout / Quit
    protected static Button button_Logout = new Button("Logout");
    protected static Button button_Quit = new Button("Quit");

    
    
 // This is the end of the GUI objects for the page.
	
 	// These attributes are used to configure the page and populate it with this user's information
 	private static ViewRole1Home theView;		// Used to determine if instantiation of the class
 												// is needed

 	// Reference for the in-memory database so this package has access
 	private static Database theDatabase = applicationMain.FoundationsMain.database;

 	protected static Stage theStage;			// The Stage that JavaFX has established for us	
 	protected static Pane theRootPane;			// The Pane that holds all the GUI widgets
 	protected static User theUser;				// The current logged in User
 	

 	private static Scene theViewRole1HomeScene;	// The shared Scene each invocation populates
 	protected static final int theRole = 2;		// Admin: 1; Role1: 2; Role2: 3

    /*-*******************************************************************************************

    Constructors

     *********************************************************************************************/

    /**********
     * <p> Method: displayRole1Home(Stage ps, User user) </p>
     *
     * <p> Description: Single entry point to display the Role1 Home page.  It sets shared
     * references, initializes the singleton on first use, populates dynamic fields from the
     * database, and shows the scene. </p>
     *
     * @param ps   specifies the JavaFX Stage to be used for this GUI and it's methods
     *
     * @param user specifies the User for this GUI and it's methods
     */
    public static void displayRole1Home(Stage ps, User user) {

        // Establish the references to the GUI and the current user
        theStage = ps;
        theUser = user;

        // Instantiate singleton view if needed
        if (theView == null) theView = new ViewRole1Home();

        // Populate dynamic content
        theDatabase.getUserAccountDetails(user.getUserName());
        applicationMain.FoundationsMain.activeHomePage = theRole;

        label_UserDetails.setText("User: " + theUser.getUserName());

        // Configure and show
        theStage.setTitle("CSE 360 Foundations: Student Home Page");
        theStage.setScene(theViewRole1HomeScene);
        theStage.show();
    }

    /**********
     * <p> Method: ViewRole1Home() </p>
     *
     * <p> Description: This method initializes all the elements of the graphical user interface.
     * This method determines the location, size, font, color, and change and event handlers for
     * each GUI object.</p>
     *
     * This is a singleton and is only performed once. Subsequent uses fill in the changeable
     * fields using the displayRole1Home method. </p>
     */
    private ViewRole1Home() {

    	// Create the Pane for the list of widgets and the Scene for the window
        theRootPane = new Pane();
        theViewRole1HomeScene = new Scene(theRootPane, width, height);

        // Set the title for the window
		
     	// Populate the window with the title and other common widgets and set their static state
        
        // GUI Area 1
        label_PageTitle.setText("Student Home Page");
        setupLabelUI(label_PageTitle, "Arial", 28, width, Pos.CENTER, 0, 5);

        label_UserDetails.setText("User: " + (theUser == null ? "" : theUser.getUserName()));
        setupLabelUI(label_UserDetails, "Arial", 20, width, Pos.BASELINE_LEFT, 20, 55);

        setupButtonUI(button_UpdateThisUser, "Dialog", 18, 170, Pos.CENTER, 610, 45);
        button_UpdateThisUser.setOnAction((event) ->
                { ViewUserUpdate.displayUserUpdate(theStage, theUser); });

        // GUI Area 2: Navigation button to guiDiscussion.ViewDiscussionBoard
        setupButtonUI(button_OpenDiscussion, "Dialog", 18, 260, Pos.CENTER, 40, 160);
        button_OpenDiscussion.setOnAction((event) -> { ControllerRole1Home.openDiscussionBoard(); });


		// GUI Area 3
        setupButtonUI(button_Logout, "Dialog", 18, 250, Pos.CENTER, 20, 540);
        button_Logout.setOnAction((event) -> {ControllerRole1Home.performLogout(); });
        
        setupButtonUI(button_Quit, "Dialog", 18, 250, Pos.CENTER, 300, 540);
        button_Quit.setOnAction((event) -> {ControllerRole1Home.performQuit(); });

		// This is the end of the GUI initialization code
		
		// Place all of the widget items into the Root Pane's list of children
         theRootPane.getChildren().addAll(
		label_PageTitle, label_UserDetails, button_UpdateThisUser, line_Separator1,button_OpenDiscussion,
	    line_Separator4, button_Logout, button_Quit);
    }

    /*-********************************************************************************************

    Helper methods to reduce code length

     *********************************************************************************************/

    /**********
     * Private local method to initialize the standard fields for a label
     *
     * @param l  The Label object to be initialized
     * @param ff The font to be used
     * @param f  The size of the font to be used
     * @param w  The width of the Button
     * @param p  The alignment (e.g. left, centered, or right)
     * @param x  The location from the left edge (x axis)
     * @param y  The location from the top (y axis)
     */
    private static void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x,
                                     double y) {
        l.setFont(Font.font(ff, f));
        l.setMinWidth(w);
        l.setAlignment(p);
        l.setLayoutX(x);
        l.setLayoutY(y);
    }

    /**********
     * Private local method to initialize the standard fields for a button
     *
     * @param b  The Button object to be initialized
     * @param ff The font to be used
     * @param f  The size of the font to be used
     * @param w  The width of the Button
     * @param p  The alignment (e.g. left, centered, or right)
     * @param x  The location from the left edge (x axis)
     * @param y  The location from the top (y axis)
     */
    private static void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x,
                                      double y) {
        b.setFont(Font.font(ff, f));
        b.setMinWidth(w);
        b.setAlignment(p);
        b.setLayoutX(x);
        b.setLayoutY(y);
    }
}