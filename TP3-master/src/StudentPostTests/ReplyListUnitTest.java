package StudentPostTests;

import static org.junit.jupiter.api.Assertions.*;

import database.Database;
import entityClasses.PostList;
import entityClasses.Reply;
import entityClasses.ReplyList;
import guiDiscussions.ViewDiscussionBoard;
import org.junit.jupiter.api.*;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * <p> Title: ReplyListUnitTest Class. </p>
 * 
 * <p> Description: JUnit test class for testing reply-related operations in 
 * the ReplyList class. Tests cover adding replies, marking as read/unread, counting, 
 * and isolating replies across different posts. </p>
 */
public class ReplyListUnitTest {

    private Database db;
    private PostList postList;
    private ReplyList replyList;

    /**
     * <p> Method: setup </p>
     * 
     * <p> Description: Initializes database connection and post/reply lists with 
     * clean test state before each test. </p>
     * 
     * @throws SQLException when database connection cannot be established
     */
    @BeforeEach
    void setup() throws SQLException {
        db = new Database();
        db.connectToDatabase();
        db.resetDatabase();
        postList = new PostList(db);
        replyList = new ReplyList(db);
    }

    /**
     * <p> Method: teardown </p>
     * 
     * <p> Description: Closes database connection after each test completes. </p>
     */
    @AfterEach
    void teardown() {
        db.closeConnection();
    }

    /**
     * <p> Method: testAddReply </p>
     * 
     * <p> Description: Adds a reply to a post and confirms it can be retrieved 
     * with correct content, author, and unread status. </p>
     */
    @Test
    void testAddReply() {
        postList.addPost("vishnu01", "Tech Thread", "Test Post", "Test content");
        PostList.Post post = postList.getAllPosts().get(0);
        int postId = post.getPostID();
        
        replyList.addReply(postId, "demi02", "This is helpful!");
        
        ArrayList<Reply> replies = replyList.getRepliesForPost(postId);
        assertEquals(1, replies.size());
        assertEquals("This is helpful!", replies.get(0).getContent());
        assertEquals("demi02", replies.get(0).getAuthorUsername());
        assertFalse(replies.get(0).isRead());
    }

    /**
     * <p> Method: testGetRepliesForPost </p>
     * 
     * <p> Description: Adds multiple replies to a post and verifies they are 
     * all returned with correct post associations. </p>
     */
    @Test
    void testGetRepliesForPost() {
        postList.addPost("akash03", "Tech Thread", "Question Post", "How does Java work?");
        PostList.Post post = postList.getAllPosts().get(0);
        int postId = post.getPostID();
        
        replyList.addReply(postId, "harry04", "Java uses JVM");
        replyList.addReply(postId, "tvishaa05", "It's compiled to bytecode");
        replyList.addReply(postId, "vishnu01", "Check the documentation");
        
        ArrayList<Reply> replies = replyList.getRepliesForPost(postId);
        assertEquals(3, replies.size());
        
        for (Reply reply : replies) {
            assertEquals(postId, reply.getParentPostId());
        }
    }

    /**
     * <p> Method: testMarkReplyAsRead </p>
     * 
     * <p> Description: Marks a reply as read and verifies unread counts update 
     * correctly and the specific reply is marked as read. </p>
     */
    @Test
    void testMarkReplyAsRead() {
        postList.addPost("demi02", "Tech Thread", "Help Needed", "Need assistance");
        PostList.Post post = postList.getAllPosts().get(0);
        int postId = post.getPostID();
        
        replyList.addReply(postId, "akash03", "I can help");
        replyList.addReply(postId, "harry04", "Me too");
        replyList.addReply(postId, "tvishaa05", "Count me in");
        
        int initialUnread = replyList.countUnread(postId);
        assertEquals(3, initialUnread);
        
        ArrayList<Reply> replies = replyList.getRepliesForPost(postId);
        int firstReplyId = replies.get(0).getReplyId();
        assertTrue(replyList.markReplyAsRead(firstReplyId));
        
        int unreadAfter = replyList.countUnread(postId);
        assertEquals(2, unreadAfter);
        
        Reply markedReply = replyList.getReplyByReplyId(firstReplyId);
        assertTrue(markedReply.isRead());
    }

    /**
     * <p> Method: testReplyCounts </p>
     * 
     * <p> Description: Verifies reply count statistics match the pattern used by 
     * ControllerDiscussion.getReplyStatsForPost(), testing total, unread, and read counts. </p>
     */
    @Test
    void testReplyCounts() {
        postList.addPost("vishnu01", "Tech Thread", "Discussion", "Let's discuss");
        PostList.Post post = postList.getAllPosts().get(0);
        int postId = post.getPostID();
        
        replyList.addReply(postId, "demi02", "First reply");
        replyList.addReply(postId, "akash03", "Second reply");
        replyList.addReply(postId, "harry04", "Third reply");
        
        int total = replyList.countAllRep(postId);
        int unread = replyList.countUnread(postId);
        int read = total - unread;
        
        assertEquals(3, total);
        assertEquals(3, unread);
        assertEquals(0, read);
        
        ArrayList<Reply> replies = replyList.getRepliesForPost(postId);
        int firstReplyId = replies.get(0).getReplyId();
        replyList.markReplyAsRead(firstReplyId);
        
        total = replyList.countAllRep(postId);
        unread = replyList.countUnread(postId);
        read = total - unread;
        
        assertEquals(3, total);
        assertEquals(2, unread);
        assertEquals(1, read);
        
        ViewDiscussionBoard.ReplyStats stats = new ViewDiscussionBoard.ReplyStats(total, unread, read);
        assertEquals(3, stats.total);
        assertEquals(2, stats.unread);
        assertEquals(1, stats.read);
    }

    /**
     * <p> Method: testRepliesForDifferentPosts </p>
     * 
     * <p> Description: Verifies that replies for different posts are isolated 
     * and counted separately. </p>
     */
    @Test
    void testRepliesForDifferentPosts() {
        postList.addPost("vishnu01", "Tech Thread", "Post 1", "Content 1");
        postList.addPost("demi02", "Tech Thread", "Post 2", "Content 2");
        
        ArrayList<PostList.Post> posts = postList.getAllPosts();
        int postId1 = posts.get(0).getPostID();
        int postId2 = posts.get(1).getPostID();
        
        replyList.addReply(postId1, "akash03", "Reply to Post 1");
        replyList.addReply(postId1, "harry04", "Another reply to Post 1");
        replyList.addReply(postId2, "tvishaa05", "Reply to Post 2");
        
        assertEquals(2, replyList.getRepliesForPost(postId1).size());
        assertEquals(1, replyList.getRepliesForPost(postId2).size());
        
        assertEquals(2, replyList.countAllRep(postId1));
        assertEquals(1, replyList.countAllRep(postId2));
        
        assertEquals(2, replyList.countUnread(postId1));
        assertEquals(1, replyList.countUnread(postId2));
    }

    /**
     * <p> Method: testMarkNonExistentReply </p>
     * 
     * <p> Description: Attempts to mark a non-existent reply as read and verifies 
     * the operation returns false. </p>
     */
    @Test
    void testMarkNonExistentReply() {
        assertFalse(replyList.markReplyAsRead(99999));
    }

    /**
     * <p> Method: testGetReplyByReplyId </p>
     * 
     * <p> Description: Retrieves a reply by its ID and verifies correct content, 
     * author, and post association. Also tests retrieval of non-existent reply returns null. </p>
     */
    @Test
    void testGetReplyByReplyId() {
        postList.addPost("akash03", "Tech Thread", "Post", "Content");
        PostList.Post post = postList.getAllPosts().get(0);
        int postId = post.getPostID();
        
        replyList.addReply(postId, "vishnu01", "Test reply");
        
        ArrayList<Reply> replies = replyList.getRepliesForPost(postId);
        int replyId = replies.get(0).getReplyId();
        
        Reply retrievedReply = replyList.getReplyByReplyId(replyId);
        assertNotNull(retrievedReply);
        assertEquals("Test reply", retrievedReply.getContent());
        assertEquals("vishnu01", retrievedReply.getAuthorUsername());
        assertEquals(postId, retrievedReply.getParentPostId());
        
        assertNull(replyList.getReplyByReplyId(99999));
    }
}
