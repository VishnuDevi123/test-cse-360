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
 * <p> Title: ControllerDiscussionUnitTest Class. </p>
 * 
 * <p> Description: JUnit integration test for ControllerDiscussion combining 
 * post and reply logic. Tests verify end-to-end workflows including creating posts, 
 * replying, searching, deleting with replies, and managing read/unread status. </p>
 */
public class ControllerDiscussionUnitTest {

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
     * <p> Method: testAddPostAndReplyFlow </p>
     * 
     * <p> Description: Tests the complete flow of creating a post and receiving 
     * a reply, verifying reply counts update correctly. </p>
     */
    @Test
    void testAddPostAndReplyFlow() {
        postList.addPost("vishnu01", "Tech Thread", "Java Question", "How do I use Java?");
        ArrayList<PostList.Post> posts = postList.getAllPosts();
        assertEquals(1, posts.size());
        
        int postId = posts.get(0).getPostID();
        
        assertEquals(0, replyList.countAllRep(postId));
        assertEquals(0, replyList.countUnread(postId));
        
        replyList.addReply(postId, "demi02", "Check the Java documentation online");
        
        assertEquals(1, replyList.countAllRep(postId));
        assertEquals(1, replyList.countUnread(postId));
        
        ArrayList<Reply> replies = replyList.getRepliesForPost(postId);
        assertEquals(1, replies.size());
        assertEquals("Check the Java documentation online", replies.get(0).getContent());
        assertEquals("demi02", replies.get(0).getAuthorUsername());
    }

    /**
     * <p> Method: testSearchAcrossThreads </p>
     * 
     * <p> Description: Verifies keyword search works across multiple threads, 
     * filtering by thread name when specified and returning all matches when not. </p>
     */
    @Test
    void testSearchAcrossThreads() {
        postList.addPost("akash03", "Programming", "Java Tutorial", "Learn Java programming");
        postList.addPost("harry04", "Programming", "Python Guide", "Python for beginners");
        postList.addPost("tvishaa05", "Design", "UI Design", "Java Swing interfaces");
        postList.addPost("vishnu01", "Architecture", "System Design", "Design patterns");
        
        ArrayList<PostList.Post> javaResults = postList.searchPost("java", null);

        // Act 2: keyword appears only in title/thread
        ArrayList<PostList.Post> designResults = postList.searchPost("design", null);

        // Act 3: keyword and thread combined filter
        ArrayList<PostList.Post> javaInProgramming = postList.searchPost("java", "Programming");

        // Assert
        System.out.println("javaResults: " + javaResults.size());
        System.out.println("designResults: " + designResults.size());
        System.out.println("javaInProgramming: " + javaInProgramming.size());

        // check in both title and content should still only return 1 post not duplicate
        assertEquals(2, javaResults.size());

        // check if only the title have the highlight keyword would it still work
        assertEquals(2, designResults.size());

        assertEquals(1, javaInProgramming.size());
        //assertEquals("Java Tutorial", javaInProgramming.get(0).getTitle());
    }

    /**
     * <p> Method: testViewMyPosts </p>
     * 
     * <p> Description: Confirms that posts authored by specific users are returned 
     * correctly when querying by author name. </p>
     */
    @Test
    void testViewMyPosts() {
        postList.addPost("vishnu01", "Tech Thread", "Post 1", "Content from Vishnu");
        postList.addPost("demi02", "Tech Thread", "Post 2", "Content from Demi");
        postList.addPost("vishnu01", "Science Thread", "Post 3", "More from Vishnu");
        postList.addPost("akash03", "Tech Thread", "Post 4", "Content from Akash");
        postList.addPost("vishnu01", "Tech Thread", "Post 5", "Another from Vishnu");
        
        ArrayList<PostList.Post> vishnuPosts = postList.getPostByAuthorName("vishnu01");
        assertEquals(3, vishnuPosts.size());
        
        for (PostList.Post post : vishnuPosts) {
            assertEquals("vishnu01", post.getAuthorName());
        }
        
        ArrayList<PostList.Post> demiPosts = postList.getPostByAuthorName("demi02");
        assertEquals(1, demiPosts.size());
        assertEquals("Post 2", demiPosts.get(0).getTitle());
        
        ArrayList<PostList.Post> akashPosts = postList.getPostByAuthorName("akash03");
        assertEquals(1, akashPosts.size());
        assertEquals("Post 4", akashPosts.get(0).getTitle());
    }

    /**
     * <p> Method: testDeletePostWithReplies </p>
     * 
     * <p> Description: Deletes a post that has replies and verifies the post 
     * is marked as deleted while replies remain visible and search results exclude 
     * the deleted post. </p>
     */
    @Test
    void testDeletePostWithReplies() {
        postList.addPost("harry04", "Tech Thread", "Main Topic", "Important discussion");
        PostList.Post post = postList.getAllPosts().get(0);
        int postId = post.getPostID();
        
        replyList.addReply(postId, "tvishaa05", "Great points!");
        replyList.addReply(postId, "vishnu01", "I agree completely");
        
        assertEquals(2, replyList.countAllRep(postId));
        
        assertTrue(postList.deletePost(postId));
        
        PostList.Post deletedPost = postList.getPostByID(postId);
        assertNotNull(deletedPost);
        assertTrue(deletedPost.isDeleted());
        assertEquals("the original post has been deleted.", deletedPost.toString());
        
        ArrayList<Reply> replies = replyList.getRepliesForPost(postId);
        assertEquals(2, replies.size());
        
        ArrayList<PostList.Post> searchResults = postList.searchPost("Topic", null);
        assertEquals(0, searchResults.size());
        
        assertTrue(deletedPost.isDeleted());
    }

    /**
     * <p> Method: testUnreadReplyCountUpdates </p>
     * 
     * <p> Description: Tests unread/read reply behavior and verifies counts update 
     * correctly as replies are marked read, using the ReplyStats pattern. </p>
     */
    @Test
    void testUnreadReplyCountUpdates() {
        postList.addPost("demi02", "Tech Thread", "Questions", "Ask your questions");
        PostList.Post post = postList.getAllPosts().get(0);
        int postId = post.getPostID();
        
        replyList.addReply(postId, "akash03", "Question about Java");
        replyList.addReply(postId, "harry04", "Question about Python");
        replyList.addReply(postId, "tvishaa05", "Question about design");
        
        ArrayList<Reply> allReplies = replyList.getRepliesForPost(postId);
        int replyId1 = allReplies.get(0).getReplyId();
        int replyId2 = allReplies.get(1).getReplyId();
        int replyId3 = allReplies.get(2).getReplyId();
        
        assertEquals(3, replyList.countUnread(postId));
        assertEquals(3, replyList.countAllRep(postId));
        
        assertTrue(replyList.markReplyAsRead(replyId1));
        
        assertEquals(2, replyList.countUnread(postId));
        assertEquals(3, replyList.countAllRep(postId));
        
        Reply readReply = replyList.getReplyByReplyId(replyId1);
        assertTrue(readReply.isRead());
        
        assertTrue(replyList.markReplyAsRead(replyId2));
        assertTrue(replyList.markReplyAsRead(replyId3));
        
        assertEquals(0, replyList.countUnread(postId));
        assertEquals(3, replyList.countAllRep(postId));
        
        int total = replyList.countAllRep(postId);
        int unread = replyList.countUnread(postId);
        int read = total - unread;
        ViewDiscussionBoard.ReplyStats stats = new ViewDiscussionBoard.ReplyStats(total, unread, read);
        
        assertEquals(3, stats.total);
        assertEquals(0, stats.unread);
        assertEquals(3, stats.read);
    }

    /**
     * <p> Method: testComplexInteractionFlow </p>
     * 
     * <p> Description: Tests complex scenario with multiple posts, replies, mixed 
     * read/unread states, and post deletion to verify system handles interconnected 
     * operations correctly. </p>
     */
    @Test
    void testComplexInteractionFlow() {
        postList.addPost("vishnu01", "Thread1", "Post A", "Content from Vishnu");
        postList.addPost("demi02", "Thread1", "Post B", "Content from Demi");
        postList.addPost("vishnu01", "Thread2", "Post C", "More from Vishnu");
        
        ArrayList<PostList.Post> posts = postList.getAllPosts();
        int postIdA = posts.get(0).getPostID();
        int postIdB = posts.get(1).getPostID();
        int postIdC = posts.get(2).getPostID();
        
        replyList.addReply(postIdA, "akash03", "Reply to A1");
        replyList.addReply(postIdA, "akash03", "Reply to A2");
        
        replyList.addReply(postIdB, "harry04", "Reply to B1");
        
        replyList.addReply(postIdC, "tvishaa05", "Reply to C1");
        replyList.addReply(postIdC, "tvishaa05", "Reply to C2");
        replyList.addReply(postIdC, "akash03", "Reply to C3");
        
        assertEquals(2, replyList.countAllRep(postIdA));
        assertEquals(1, replyList.countAllRep(postIdB));
        assertEquals(3, replyList.countAllRep(postIdC));
        
        ArrayList<Reply> repliesA = replyList.getRepliesForPost(postIdA);
        replyList.markReplyAsRead(repliesA.get(0).getReplyId());
        assertEquals(1, replyList.countUnread(postIdA));
        
        ArrayList<Reply> repliesC = replyList.getRepliesForPost(postIdC);
        replyList.markReplyAsRead(repliesC.get(0).getReplyId());
        replyList.markReplyAsRead(repliesC.get(2).getReplyId());
        assertEquals(1, replyList.countUnread(postIdC));
        
        assertTrue(postList.deletePost(postIdA));
        assertTrue(postList.getPostByID(postIdA).isDeleted());
        
        assertEquals(1, replyList.countAllRep(postIdB));
        assertEquals(3, replyList.countAllRep(postIdC));
    }
}
