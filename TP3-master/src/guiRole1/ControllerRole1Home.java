package guiRole1;

/*******
 * <p> Title: ControllerRole1Home Class. </p>
 *
 * <p> Description: The Role1 Home Page Controller. This controller is not a class that gets
 * instantiated. Rather, it is a collection of protected static methods that can be called by
 * the View (which is a singleton instantiated object) and the Model is often just a stub,
 * or will be a singleton instantiated object. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Lynn Robert Carter
 *
 * @version 1.10        2025-08-20 Delegate discussion board to guiDiscussion
 */
public class ControllerRole1Home {

    /*-*******************************************************************************************

    User Interface Actions for this page

    **********************************************************************************************/

    /**********
     * <p> Method: openDiscussionBoard() </p>
     *
     * <p> Description: This method dispatches the user to the Discussion Board page implemented
     * in the guiDiscussion package (ViewDiscussionBoard). </p>
     */
    protected static void openDiscussionBoard() {
        guiDiscussions.ViewDiscussionBoard.displayDiscussion(
                ViewRole1Home.theStage,
                ViewRole1Home.theUser
        );
    }

    /**********
     * <p> Method: performLogout() </p>
     *
     * <p> Description: This method logs out the current user and proceeds to the normal login
     * page where existing users can log in or potential new users with an invitation code can
     * start the process of setting up an account. </p>
     */
    protected static void performLogout() {
        guiUserLogin.ViewUserLogin.displayUserLogin(ViewRole1Home.theStage);
    }

    /**********
     * <p> Method: performQuit() </p>
     *
     * <p> Description: This method terminates the execution of the program.  It leaves the
     * database in a state where the normal login page will be displayed when the application is
     * restarted.</p>
     */
    protected static void performQuit() {
        System.exit(0);
    }
}