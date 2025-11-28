package guiRole2;

import guiRequests.ViewRole2Requests;

public class ControllerRole2Home {
	
	/*-*******************************************************************************************

	User Interface Actions for this page
	
	**********************************************************************************************/
	
	protected static void performUpdate () {
		guiUserUpdate.ViewUserUpdate.displayUserUpdate(ViewRole2Home.theStage, ViewRole2Home.theUser);
	}	

	
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewRole2Home.theStage);
	}
	
	protected static void performQuit() {
		System.exit(0);
	}
	
	protected static void performRequests() {
		ViewRole2Requests.displayRole2Requests(ViewRole2Home.theStage, ViewRole2Home.theUser);
	}
	/**********
	 * <p> Method: performThreads() </p>
	 * 
	 * <p> Description: This method is called when the Staff clicks on the Threads button on the
	 * Staff Home page.  It dispatches the Staff user to the Staff Thread Management page in the
	 * guiStaffThreads package. </p>
	 * 
	 */
	protected static void performThreads() {
		guiStaffThreads.ViewStaffThreads.displayStaffThreads(
				ViewRole2Home.theStage,
				ViewRole2Home.theUser);
	}
	
	/**********
	 * <p> Method: performRubricManagement() </p>
	 * 
	 * <p> Description: This method is called when the Staff clicks on the Rubric Management button
	 * on the Staff Home page. It dispatches the Staff user to the Rubric Management page. </p>
	 * 
	 */
	protected static void performRubricManagement() {
		guiRubricManagement.ViewRubricManagement.displayRubricManagement(
				ViewRole2Home.theStage,
				ViewRole2Home.theUser);
	}
}
