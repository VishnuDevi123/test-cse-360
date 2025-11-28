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
 * enforcing constraints related to existing discussion posts when needed.  The actual list of
 * thread names is stored in the shared ThreadList entity class. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.02        2025-11-27 Allow delete even when posts exist (soft delete only)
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
     * <p> Description: Return all active (non-deleted) thread names currently defined. </p>
     * 
     * @return ArrayList<String> of thread names
     */
    protected static ArrayList<String> getAllThreads() {
        return threadList.getAllThreads();
    }
    
    
    /**********
     * <p> Method: getDeletedThreads() </p>
     * 
     * <p> Description: Return all soft-deleted thread names. </p>
     * 
     * @return ArrayList<String> of deleted thread names
     */
    protected static ArrayList<String> getDeletedThreads() {
        return threadList.getDeletedThreads();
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
     * <p> Description: Attempt to rename an existing thread.  The GUI may optionally enforce
     * additional constraints (for example, only rename if there are no posts). </p>
     * 
     * @param oldName the existing thread name
     * @param newName the desired new thread name
     * @return true on success; false otherwise
     */
    protected static boolean renameThread(String oldName, String newName) {
        return threadList.renameThread(oldName, newName);
    }
    
    
    /**********
     * <p> Method: hasPostsForThread(String) </p>
     * 
     * <p> Description: Return true if the specified thread currently has one or more posts.
     * This helper is available if the View wishes to do any pre-checks.  It is no longer used
     * to block deletion, since deletions are soft and posts remain for possible restore. </p>
     * 
     * @param name the thread name
     * @return true if posts exist for this thread; false otherwise
     */
    protected static boolean hasPostsForThread(String name) {
        ArrayList<PostList.Post> posts = ControllerDiscussion.threadPost(name);
        return posts != null && posts.size() > 0;
    }
    
    
    /**********
     * <p> Method: deleteThread(String) </p>
     * 
     * <p> Description: Soft-delete a thread by setting its deleted flag in the ThreadList/DB.
     * Any posts that belong to this thread are left untouched in the posts table.  As a
     * result, the thread disappears from the Student GUI but Staff can still view its posts
     * using the Staff-only discussion view or by restoring the thread. </p>
     * 
     * @param name the thread name to delete
     * @return true if the thread was marked deleted; false if a database error occurred
     */
    protected static boolean deleteThread(String name) {
        return threadList.softDeleteThread(name);
    }
    
    
    /**********
     * <p> Method: restoreThread(String) </p>
     * 
     * <p> Description: Restore a soft-deleted thread.  Because posts were never removed,
     * restoring immediately makes the thread and all of its posts visible again to students. </p>
     * 
     * @param name the thread to restore
     * @return true if restored, false otherwise
     */
    protected static boolean restoreThread(String name) {
        return threadList.restoreThread(name);
    }
}
