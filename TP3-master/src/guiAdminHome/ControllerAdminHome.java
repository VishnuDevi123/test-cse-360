package guiAdminHome;

import database.Database;
import inputValidator.emailValidator;





/*******
 * <p> Title: GUIAdminHomePage Class. </p>
 * 
 * <p> Description: The Java/FX-based Admin Home Page.  This class provides the controller actions
 * basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * This page contains a number of buttons that have not yet been implemented.  WHen those buttons
 * are pressed, an alert pops up to tell the user that the function associated with the button has
 * not been implemented. Also, be aware that What has been implemented may not work the way the
 * final product requires and there maybe defects in this code.
 * 
 * The class has been written assuming that the View or the Model are the only class methods that
 * can invoke these methods.  This is why each has been declared at "protected".  Do not change any
 * of these methods to public.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.00		2025-08-17 Initial version
 *  
 */

public class ControllerAdminHome {
	
	
	private static Database theDatabase = applicationMain.FoundationsMain.database;
	/*-*******************************************************************************************

	User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	*/

	// Reference for the in-memory database so this package has access
	

	/**********
	 * <p> 
	 * 
	 * Title: performInvitation () Method. </p>
	 * 
	 * <p> Description: Protected method to send an email inviting a potential user to establish
	 * an account and a specific role. </p>
	 */
	protected static void performInvitation () {
		
		
		// Read and normalize input
	    String emailAddress = ViewAdminHome.text_InvitationEmailAddress.getText();
	    if (emailAddress != null) emailAddress = emailAddress.trim();

	    // Validate email format
	    emailValidator ev = new emailValidator();
	    String err = ev.evaluateEmail(emailAddress);
	    if (!err.isEmpty()) {
	        ViewAdminHome.alertEmailError.setContentText(
	            "Invalid email address. Please enter a valid email."
	        );
	        ViewAdminHome.alertEmailError.showAndWait();
	        return;
	    }

	    // Prevent duplicate active invitations to the same address
	    if (theDatabase.emailaddressHasBeenUsed(emailAddress)) {
	        ViewAdminHome.alertEmailError.setContentText(
	            "An invitation has already been sent to this email address."
	        );
	        ViewAdminHome.alertEmailError.showAndWait();
	        return;
	    }

	    // Use the DB default (now fixed at 15 minutes and logged by Database.generateInvitationCode)
	    String theSelectedRole = (String) ViewAdminHome.combobox_SelectRole.getValue();
	    String invitationCode = theDatabase.generateInvitationCode(emailAddress, theSelectedRole);

	    String msg = "Code: " + invitationCode + " (expires in 15 minutes) for role "
	               + theSelectedRole + " was sent to: " + emailAddress;
	    System.out.println(msg);
	    ViewAdminHome.alertEmailSent.setContentText(msg);
	    ViewAdminHome.alertEmailSent.showAndWait();

	    // Update status on the Admin Home page
	    ViewAdminHome.text_InvitationEmailAddress.setText("");
	    ViewAdminHome.label_NumberOfInvitations.setText(
	        "Number of outstanding invitations: " + theDatabase.getNumberOfInvitations()
	    );
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: manageInvitations () Method. </p>
	 * 
	 * <p> Description: Protected method that is currently a stub informing the user that
	 * this function has not yet been implemented. </p>
	 */
	protected static void manageInvitations () {
		System.out.println("\n*** WARNING ***: Manage Invitations Not Yet Implemented");
		ViewAdminHome.alertNotImplemented.setTitle("*** WARNING ***");
		ViewAdminHome.alertNotImplemented.setHeaderText("Manage Invitations Issue");
		ViewAdminHome.alertNotImplemented.setContentText("Manage Invitations Not Yet Implemented");
		ViewAdminHome.alertNotImplemented.showAndWait();
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: setOnetimePassword () Method. </p>
	 * 
	 * <p> Description: Protected method that will send over the OTP  for the user to use that
	 *  				to login when they forgot their password and changed their password</p>
	 */
	protected static void setOnetimePassword () {
		 String selected = ViewAdminHome.combobox_Username.getValue();
		 if (selected == null || selected.trim().isEmpty() || selected.equals("<Select a User>")) {
			 ViewAdminHome.alertUserName.setTitle("No User Selected");
			 ViewAdminHome.alertUserName.setHeaderText(null);
			 ViewAdminHome.alertUserName.setContentText("Please select a user before setting a one-time password.");
			 ViewAdminHome.alertUserName.showAndWait();
	         return;
		 }
		 
		 // build the OTP with the password requirements
		 String OTP = theDatabase.generateOTPCode(selected);
		 
		 // last check if the password changed go through
		 boolean check = theDatabase.updatePassword(selected, OTP);
		
		 
		 ViewAdminHome.alertOTPWork.setTitle("One-Time Password");

		 if (check) {
		     ViewAdminHome.alertOTPWork.setHeaderText("One-time password created");
		     ViewAdminHome.alertOTPWork.setContentText(
		         "OTP for user '" + selected + "':\n\n" + OTP +
		         "\n\nShare this OTP with the user. They must use it to sign in and then change the password."
		     );
		     System.out.println(OTP);
		 } else {
		     ViewAdminHome.alertOTPWork.setHeaderText("Failed to create OTP");
		     ViewAdminHome.alertOTPWork.setContentText(
		         "An error occurred while updating the database. See console for details."
		     );
		 }

		 ViewAdminHome.alertOTPWork.showAndWait();
		 
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: deleteUser () Method. </p>
	 * 
	 * <p> Description:Protected method that opens the Delete User flow.. </p>
	 */
	
	
	protected static void deleteUser() {
		guiDeleteUser.ViewDeleteUser.displayDeleteUser(
			ViewAdminHome.theStage,
			ViewAdminHome.theUser
		);
	}
	
	
	
	
	
	
	/**********
	 * <p> 
	 * 
	 * Title: listUsers () Method. </p>
	 * 
	 * <p> Description: Protected method that is  been implemented. </p>
	 */
	protected static void listUsers() {
		guiListUsers.ViewListUsers.displayListUsers(ViewAdminHome.theStage);
	}

	
	/**********
	 * <p> 
	 * 
	 * Title: addRemoveRoles () Method. </p>
	 * 
	 * <p> Description: Protected method that allows an admin to add and remove roles for any of
	 * the users currently in the system.  This is done by invoking the AddRemoveRoles Page. There
	 * is no need to specify the home page for the return as this can only be initiated by and
	 * Admin.</p>
	 */
	
	protected static void addRemoveRoles() {
	    // Pass the current Stage and the currently logged-in admin User
	    guiAddRemoveRoles.ViewAddRemoveRoles.displayAddRemoveRoles(
	        ViewAdminHome.theStage,
	        ViewAdminHome.theUser
	    );
	}
	

	/**********
	 * <p> 
	 * 
	 * Title: invalidEmailAddress () Method. </p>
	 * 
	 * <p> Description: Protected method that is intended to check an email address before it is
	 * used to reduce errors.  The code currently only checks to see that the email address is not
	 * empty.  In the future, a syntactic check must be performed and maybe there is a way to check
	 * if a properly email address is active.</p>
	 * 
	 * @param emailAddress	This String holds what is expected to be an email address
	 */
	protected static boolean invalidEmailAddress(String emailAddress) {
		if (emailAddress.length() == 0 && !emailAddress.contains("@gmail.com")) {
			ViewAdminHome.alertEmailError.setContentText(
					"Correct the email address and try again.");
			ViewAdminHome.alertEmailError.showAndWait();
			return true;
		}
		return false;
	}

	
	/**********
	 * <p> 
	 * 
	 * Title: performLogout () Method. </p>
	 * 
	 * <p> Description: Protected method that logs this user out of the system and returns to the
	 * login page for future use.</p>
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewAdminHome.theStage);
	}
	
	/**********
	 * <p> 
	 * 
	 * Title: performQuit () Method. </p>
	 * 
	 * <p> Description: Protected method that gracefully terminates the execution of the program.
	 * </p>
	 */
	protected static void performQuit() {
		System.exit(0);
	}
}
