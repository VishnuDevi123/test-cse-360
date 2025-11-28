package guiStaffThreads;

import java.util.ArrayList;

/*******
 * <p> Title: ControllerStaffThreads Class. </p>
 *
 * <p> Description: Controller for the Staff Thread Management MVC.  Delegates all
 * operations to the ModelStaffThreads class. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Lynn Robert Carter
 *
 * @version 1.02        2025-11-27 Keep threadHasPosts helper; delete is now always soft
 *  
 */

public class ControllerStaffThreads {

    protected static ArrayList<String> getAllThreads() {
        return ModelStaffThreads.getAllThreads();
    }

    protected static ArrayList<String> getDeletedThreads() {
        return ModelStaffThreads.getDeletedThreads();
    }

    protected static boolean createThread(String name) {
        return ModelStaffThreads.createThread(name);
    }

    protected static boolean renameThread(String oldName, String newName) {
        return ModelStaffThreads.renameThread(oldName, newName);
    }

    /**********
     * <p> Method: threadHasPosts(String) </p>
     *
     * <p> Description: Return true if there is at least one post for this thread.  This is
     * now an informational helper only; it is not used to block deletions. </p>
     *
     * @param name the thread name
     * @return true if posts exist; false otherwise
     */
    protected static boolean threadHasPosts(String name) {
        return ModelStaffThreads.hasPostsForThread(name);
    }

    protected static boolean deleteThread(String name) {
        return ModelStaffThreads.deleteThread(name);
    }

    protected static boolean restoreThread(String name) {
        return ModelStaffThreads.restoreThread(name);
    }
}
