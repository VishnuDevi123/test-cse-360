package guiStaffThreads;

import java.util.ArrayList;

/*******
 * <p> Title: ControllerStaffThreads Class. </p>
 * 
 * <p> Description: The Staff Thread Management Controller.  This controller is not a class that
 * gets instantiated.  Rather, it is a collection of protected static methods that can be called
 * by the View (which is a singleton instantiated object) and the Model is a singleton in-memory
 * representation of thread names. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.00		2025-11-27 Initial version
 *  
 */

public class ControllerStaffThreads {
	
	/*-********************************************************************************************

	The User Interface Actions for this page
	
	**********************************************************************************************/

	
	/**********
	 * <p> Method: getAllThreads() </p>
	 * 
	 * <p> Description: Fetch all thread names for display in the Staff Thread Management GUI. </p>
	 * 
	 * @return ArrayList<String> of thread names
	 */
	protected static ArrayList<String> getAllThreads() {
		return ModelStaffThreads.getAllThreads();
	}
	
	
	/**********
	 * <p> Method: createThread(String) </p>
	 * 
	 * <p> Description: Attempt to create a new thread with the specified name. </p>
	 * 
	 * @param name the requested thread name
	 * @return true on success; false on validation error
	 */
	protected static boolean createThread(String name) {
		return ModelStaffThreads.createThread(name);
	}
	
	
	/**********
	 * <p> Method: renameThread(String, String) </p>
	 * 
	 * <p> Description: Attempt to rename an existing thread. </p>
	 * 
	 * @param oldName the current thread name
	 * @param newName the desired new thread name
	 * @return true on success; false otherwise
	 */
	protected static boolean renameThread(String oldName, String newName) {
		return ModelStaffThreads.renameThread(oldName, newName);
	}
	
	
	/**********
	 * <p> Method: deleteThread(String) </p>
	 * 
	 * <p> Description: Attempt to delete the specified thread.  This will fail if posts exist for
	 * the thread. </p>
	 * 
	 * @param name the thread name to delete
	 * @return true if deleted; false if the thread has posts or cannot be removed
	 */
	protected static boolean deleteThread(String name) {
		return ModelStaffThreads.deleteThread(name);
	}
}
