package entityClasses;

import java.util.ArrayList;

import database.Database;

/*******
 * <p> Title: ThreadList Class. </p>
 *
 * <p> Description: Maintains the list of discussion threads for the Discussion Board.
 * This class is backed by the database (threads table) so that threads created by
 * Staff are persisted across application restarts. It also coordinates renames and
 * deletions with the posts table via the Database helper methods. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author (your name)
 *
 * @version 1.00        2025-11-27 Initial DB-backed version
 */

public class ThreadList {

    /*-*******************************************************************************************

    Attributes

    **********************************************************************************************/

    private static final Database db = applicationMain.FoundationsMain.database;

    /** Local in-memory copy of the thread names. */
    private ArrayList<String> threads = new ArrayList<String>();



    /*-*******************************************************************************************

    Constructors

    **********************************************************************************************/

    /**********
     * <p> Method: ThreadList() </p>
     *
     * <p> Description: Construct a ThreadList and synchronize it with the database. </p>
     */
    public ThreadList() {
        syncMem();
    }



    /*-*******************************************************************************************

    Public operations

    **********************************************************************************************/

    /**********
     * <p> Method: syncMem() </p>
     *
     * <p> Description: Refresh the in-memory list of thread names from the database. </p>
     */
    public void syncMem() {
        threads = db.getAllThreadNames();
        if (threads == null) threads = new ArrayList<String>();
    }

    /**********
     * <p> Method: getAllThreads() </p>
     *
     * <p> Description: Return a copy of the current thread list. </p>
     *
     * @return list of all thread names
     */
    public ArrayList<String> getAllThreads() {
        return new ArrayList<String>(threads);
    }

    /**********
     * <p> Method: addThread(String) </p>
     *
     * <p> Description: Add a new thread. The name is trimmed and must be non-empty and
     * unique. The change is persisted in the database and then the in-memory list is
     * synchronized. </p>
     *
     * @param name the new thread name
     * @return true if the thread was created, false otherwise
     */
    public boolean addThread(String name) {
        if (name == null) return false;

        String trimmed = name.trim();
        if (trimmed.length() == 0) return false;

        // avoid duplicates
        if (db.threadExists(trimmed)) return false;

        boolean ok = db.insertThread(trimmed);
        syncMem();
        return ok;
    }

    /**********
     * <p> Method: renameThread(String, String) </p>
     *
     * <p> Description: Rename an existing thread and update any posts that belong to that
     * thread. Delegates to Database.renameThread and then refreshes this list. </p>
     *
     * @param oldName the existing thread name
     * @param newName the desired new name
     * @return true if the rename succeeded, false otherwise
     */
    public boolean renameThread(String oldName, String newName) {
        boolean ok = db.renameThread(oldName, newName);
        syncMem();
        return ok;
    }

    /**********
     * <p> Method: deleteThread(String) </p>
     *
     * <p> Description: Delete a thread and mark all posts in that thread as deleted.
     * Delegates to Database.deleteThreadAndPosts and then refreshes this list. </p>
     *
     * @param threadName the name of the thread to delete
     * @return true if the thread row was deleted, false otherwise
     */
    public boolean deleteThread(String threadName) {
        boolean ok = db.deleteThreadAndPosts(threadName);
        syncMem();
        return ok;
    }
}
