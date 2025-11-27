package guiDiscussions;

import java.util.ArrayList;

import database.Database;
import entityClasses.PostList;
import entityClasses.Reply;
import entityClasses.ReplyList;

/*******
 * <p> Title: ControllerDiscussion Class. </p>
 *
 * <p> Description: Controller for the Discussion Board MVC. This controller exposes the actions
 * for posts and replies and mediates between the view and the entity lists backed by the database. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Akash Reddy
 *
 * @version 1.00        2025-08-20 Initial extraction from Role1 controller
 * @see guiDiscussions.ViewDiscussionBoard
 * @see guiDiscussions.ModelDiscussion
 */

public class ControllerDiscussion {

    /*-*******************************************************************************************

    Attributes

    **********************************************************************************************/

    private static final Database db = applicationMain.FoundationsMain.database;
    private static final PostList postList = new PostList(db);
    private static final ReplyList replyList = new ReplyList(db);
    
    
    
    
    
    
    

    /*-*******************************************************************************************

    Post operations

    **********************************************************************************************/

    /**
     * <p> Method: addPost(String, String, String, String) </p>
     *
     * <p> Description: Add a new post into the discussion board. </p>
     *
     * @param author  the author username
     * @param thread  the thread name
     * @param title   the post title
     * @param content the post content
     * @return true when successfully created, false otherwise
     */
    protected static boolean addPost(String author, String thread, String title, String content) {
        try {
            postList.addPost(author, thread, title, content);
            postList.syncMem();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * <p> Method: deletePost(int) </p>
     *
     * <p> Description: Delete a post by id. This controller method marks the post as deleted
     * in the data layer. <b>Note:</b> The decision to display a placeholder 
     * for posts that already have replies is handled entirely in the View layer
     * ({@link guiDiscussions.ViewDiscussionBoard}). </p>
     *
     * @param id the post id
     * @return true if success, false otherwise
     */
    
    
    protected static boolean deletePost(int id) {
        boolean ok = postList.deletePost(id);
        postList.syncMem();
        return ok;
    }

    /**
     * <p> Method: myPost(String) </p>
     *
     * <p> Description: Return the list of posts by the given author. </p>
     *
     * @param name the author's username
     * @return list of posts
     */
    protected static ArrayList<PostList.Post> myPost(String name) {
        return postList.getPostByAuthorName(name);
    }

    /**
     * <p> Method: searchPost(String, String) </p>
     *
     * <p> Description: Search posts by keyword and thread name. </p>
     *
     * @param keyword    the search keyword
     * @param threadName the thread name
     * @return list of posts matching criteria
     */
    protected static ArrayList<PostList.Post> searchPost(String keyword, String threadName) {
        return postList.searchPost(keyword, threadName);
    }

    /**
     * <p> Method: threadPost(String) </p>
     *
     * <p> Description: Get posts within a thread. </p>
     *
     * @param thread thread name
     * @return list of posts in thread
     */
    protected static ArrayList<PostList.Post> threadPost(String thread) {
        return postList.getPostByThread(thread);
    }

    /**
     * <p> Method: getAllPosts() </p>
     *
     * <p> Description: Return all posts currently in memory. This method first synchronizes the
     * in-memory cache with the database to ensure the list is up-to-date before returning it. </p>
     *
     * @return list of all posts
     */
    
    protected static ArrayList<PostList.Post> getAllPosts() {
        postList.syncMem();
        return postList.getAllPosts();
    }
    
    
    
    
    
    

    /*-*******************************************************************************************

    Reply operations

    **********************************************************************************************/

    /**
     * <p> Method: getReplyStatsForPost(int) </p>
     *
     * <p> Description: Calculate reply statistics for a post. The View uses these totals to decide
     * whether to show the deleted-post placeholder (shown only when total &gt; 0). </p>
     *
     * @param postId the post id
     * @return ViewDiscussionBoard.ReplyStats with totals
     */
    
    protected static ViewDiscussionBoard.ReplyStats getReplyStatsForPost(int postId) {
        int total = replyList.countAllRep(postId);
        int unread = replyList.countUnread(postId);
        int read = total - unread;
        return new ViewDiscussionBoard.ReplyStats(total, unread, read);
    }

    /**
     * <p> Method: addReply(int, String, String) </p>
     *
     * <p> Description: Add a reply to a post and synchronize the in-memory reply cache with the
     * database. </p>
     *
     * @param parentId post id
     * @param author   reply author username
     * @param content  reply content
     */
    
    
    protected static void addReply(int parentId, String author, String content) {
        replyList.addReply(parentId, author, content);
        replyList.syncMem();
    }

    /**
     * <p> Method: getRepliesForPost(int) </p>
     *
     * <p> Description: Return replies for a post. </p>
     *
     * @param postId post id
     * @return list of replies
     */
    protected static ArrayList<Reply> getRepliesForPost(int postId) {
        return replyList.getRepliesForPost(postId);
    }

    /**
     * <p> Method: markReplyAsRead(int) </p>
     *
     * <p> Description: Mark a reply read by id. </p>
     *
     * @param replyId reply id
     * @return true if updated, false otherwise
     */
    protected static boolean markReplyAsRead(int replyId) {
        boolean ok = replyList.markReplyAsRead(replyId);
        replyList.syncMem();
        return ok;
    }

    /**
     * <p> Method: syncReplies() </p>
     *
     * <p> Description: Refresh the in-memory list of replies from the database. The view calls
     * this to ensure reply counts and read/unread state are current before rendering. </p>
     */
    protected static void syncReplies() {
        replyList.syncMem();
    }
}