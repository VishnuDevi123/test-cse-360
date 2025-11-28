package guiStaffThreads;

import java.util.ArrayList;

import database.Database;
import entityClasses.PostList;
import entityClasses.Reply;
import entityClasses.ReplyList;

/*******
 * <p> Title: ControllerStaffThreadDiscussion Class. </p>
 *
 * <p> Description: Controller that exposes read-only operations for viewing
 * posts and replies within a particular discussion thread from the Staff
 * Thread Management pages. It mirrors a small subset of the student
 * discussion controller but is kept in the guiStaffThreads package to
 * preserve the MVC structure for staff-specific GUI code. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Your Name
 *
 * @version 1.00        2025-11-27 Initial version
 *
 * @see guiStaffThreads.ViewStaffThreadDiscussion
 */

public class ControllerStaffThreadDiscussion {

    /*-*******************************************************************************************

    Attributes

    **********************************************************************************************/

    private static final Database db = applicationMain.FoundationsMain.database;
    private static final PostList postList = new PostList(db);
    private static final ReplyList replyList = new ReplyList(db);



    /*-*******************************************************************************************

    Public operations

    **********************************************************************************************/

    /**********
     * <p> Method: threadPost(String) </p>
     *
     * <p> Description: Return all posts that belong to a given thread. The in-memory
     * post list is synchronized with the database before the query is evaluated. </p>
     *
     * @param threadName the name of the discussion thread
     * @return list of posts for that thread
     */
    protected static ArrayList<PostList.Post> threadPost(String threadName) {
        postList.syncMem();
        return postList.getPostByThread(threadName);
    }

    /**********
     * <p> Method: getRepliesForPost(int) </p>
     *
     * <p> Description: Return all replies for a given post id. </p>
     *
     * @param postId the parent post id
     * @return list of replies
     */
    protected static ArrayList<Reply> getRepliesForPost(int postId) {
        return replyList.getRepliesForPost(postId);
    }

    /**********
     * <p> Method: syncReplies() </p>
     *
     * <p> Description: Refresh the in-memory list of replies from the database. </p>
     */
    protected static void syncReplies() {
        replyList.syncMem();
    }
}
