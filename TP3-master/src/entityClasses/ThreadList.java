package entityClasses;

import java.util.ArrayList;

import database.Database;

/*******
 * <p> Title: ThreadList Class. </p>
 *
 * <p> Description: Entity class that manages the list of discussion thread names.
 * The actual storage is in the database in the <code>threads</code> table; this
 * class keeps an in-memory cache of both active and soft-deleted thread names
 * and provides operations used by the Staff and Student GUIs. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Lynn Robert Carter
 *
 * @version 1.00        2025-11-27 Initial version (uses soft delete / restore)
 *
 */

public class ThreadList {

    /*-*******************************************************************************************

    Attributes

    **********************************************************************************************/

    // Shared database reference (same pattern as PostList / ReplyList)
    private static final Database theDatabase = applicationMain.FoundationsMain.database;

    // In-memory cache of active and deleted thread names
    private ArrayList<String> activeThreads  = new ArrayList<String>();
    private ArrayList<String> deletedThreads = new ArrayList<String>();



    /*-*******************************************************************************************

    Constructors

    **********************************************************************************************/

    /**********
     * <p> Constructor: ThreadList() </p>
     *
     * <p> Description: Construct a ThreadList and immediately synchronize the
     * in-memory cache with the database. </p>
     */
    public ThreadList() {
        syncMem();
    }



    /*-*******************************************************************************************

    Synchronization

    **********************************************************************************************/

    /**********
     * <p> Method: syncMem() </p>
     *
     * <p> Description: Refresh the in-memory lists of active and deleted thread
     * names from the database.  This should be called whenever a change is made
     * (add/rename/delete/restore) so that all GUIs see the current state. </p>
     */
    public void syncMem() {
        if (theDatabase == null) return;

        activeThreads.clear();
        deletedThreads.clear();

        // Use the Database helpers you posted
        activeThreads.addAll(theDatabase.getAllActiveThreads());
        deletedThreads.addAll(theDatabase.getDeletedThreads());
    }



    /*-*******************************************************************************************

    Accessors

    **********************************************************************************************/

    /**********
     * <p> Method: getAllThreads() </p>
     *
     * <p> Description: Return a copy of the list of active (non-deleted) thread
     * names. </p>
     *
     * @return list of active thread names
     */
    public ArrayList<String> getAllThreads() {
        return new ArrayList<String>(activeThreads);
    }

    /**********
     * <p> Method: getDeletedThreads() </p>
     *
     * <p> Description: Return a copy of the list of soft-deleted thread names. </p>
     *
     * @return list of deleted thread names
     */
    public ArrayList<String> getDeletedThreads() {
        return new ArrayList<String>(deletedThreads);
    }



    /*-*******************************************************************************************

    Mutators

    **********************************************************************************************/

    /**********
     * <p> Method: addThread(String) </p>
     *
     * <p> Description: Add a new thread name.  The name must be non-empty and
     * unique (the database enforces uniqueness).  On success the database is
     * updated and the in-memory cache is refreshed. </p>
     *
     * @param name the new thread name
     * @return true if created; false if invalid or duplicate
     */
    public boolean addThread(String name) {
        if (theDatabase == null) return false;

        boolean ok = theDatabase.addThread(name);
        if (ok) syncMem();
        return ok;
    }

    /**********
     * <p> Method: renameThread(String, String) </p>
     *
     * <p> Description: Rename an existing active thread.  New name must be
     * non-empty and unique. </p>
     *
     * @param oldName the current thread name
     * @param newName the desired new thread name
     * @return true if renamed, false otherwise
     */
    public boolean renameThread(String oldName, String newName) {
        if (theDatabase == null) return false;

        boolean ok = theDatabase.renameThread(oldName, newName);
        if (ok) syncMem();
        return ok;
    }

    /**********
     * <p> Method: softDeleteThread(String) </p>
     *
     * <p> Description: Soft-delete a thread by marking it deleted in the
     * database.  The Staff GUI has already ensured that there are no posts
     * for this thread before calling this method. </p>
     *
     * @param name the thread name to delete
     * @return true if the thread was marked deleted; false otherwise
     */
    public boolean softDeleteThread(String name) {
        if (theDatabase == null) return false;

        boolean ok = theDatabase.markThreadDeleted(name);
        if (ok) syncMem();
        return ok;
    }

    /**********
     * <p> Method: restoreThread(String) </p>
     *
     * <p> Description: Restore a previously soft-deleted thread so that it is
     * visible again to students and staff. </p>
     *
     * @param name the deleted thread name to restore
     * @return true if restored; false otherwise
     */
    public boolean restoreThread(String name) {
        if (theDatabase == null) return false;

        boolean ok = theDatabase.restoreThread(name);
        if (ok) syncMem();
        return ok;
    }
}
