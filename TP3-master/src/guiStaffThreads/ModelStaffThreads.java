package guiStaffThreads;

import java.util.ArrayList;

import entityClasses.ThreadList;
import entityClasses.PostList;
import guiDiscussions.ControllerDiscussion;

/*******
 * <p> Title: ModelStaffThreads Class. </p>
 * 
 * <p> Description: The StaffThreads Page Model.  This class provides the operations needed by
 * the Staff Thread Management GUI for creating, renaming, and deleting thread names, while
 * enforcing constraints related to existing discussion posts.  The actual list of thread names
 * is stored in the shared ThreadList entity class. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.00		2025-11-27 Initial version
 *  
 */

public class ModelStaffThreads {

	/*-********************************************************************************************

	Attributes
	
	 */
	
	// Shared thread list used by both Staff and Student GUIs
	private static ThreadList threadList = new ThreadList();
	
	
	/*-********************************************************************************************

	Methods
	
	 */

	/**********
	 * <p> Method: getAllThreads() </p>
	 * 
	 * <p> Description: Return all thread names currently defined. </p>
	 * 
	 * @return ArrayList<String> of thread names
	 */
	protected static ArrayList<String> getAllThreads() {
		return threadList.getAllThreads();
	}
	
	
	/**********
	 * <p> Method: createThread(String) </p>
	 * 
	 * <p> Description: Attempt to create a new thread.  The name must be non-empty and unique
	 * (case-insensitive). </p>
	 * 
	 * @param name the new thread name
	 * @return true on success; false if invalid or already exists
	 */
	protected static boolean createThread(String name) {
		return threadList.addThread(name);
	}
	
	
	/**********
	 * <p> Method: renameThread(String, String) </p>
	 * 
	 * <p> Description: Attempt to rename an existing thread.  The GUI ensures that only threads
	 * without posts can be renamed, so this method simply delegates to ThreadList. </p>
	 * 
	 * @param oldName the existing thread name
	 * @param newName the desired new thread name
	 * @return true on success; false otherwise
	 */
	protected static boolean renameThread(String oldName, String newName) {
		return threadList.renameThread(oldName, newName);
	}
	
	
	/**********
	 * <p> Method: deleteThread(String) </p>
	 * 
	 * <p> Description: Attempt to delete a thread.  This method first checks whether there are
	 * any posts for the thread using the ControllerDiscussion API.  If posts exist, the delete
	 * will fail and the caller can display an appropriate error message. </p>
	 * 
	 * @param name the thread name to delete
	 * @return true if the thread was removed; false if posts exist or the thread does not exist
	 */
	protected static boolean deleteThread(String name) {
		// Use the discussion controller to find posts for this thread
		ArrayList<PostList.Post> posts = ControllerDiscussion.threadPost(name);
		if (posts != null && posts.size() > 0) {
			return false;
		}
		return threadList.deleteThread(name);
	}
}
