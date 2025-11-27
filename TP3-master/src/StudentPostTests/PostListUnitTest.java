package StudentPostTests;

import static org.junit.jupiter.api.Assertions.*;

import database.Database;
import entityClasses.PostList;
import entityClasses.Reply;
import entityClasses.ReplyList;
import org.junit.jupiter.api.*;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * <p> Title: PostListUnitTest Class. </p>
 * 
 * <p> Description: JUnit test class for testing post-related CRUD operations 
 * in the PostList class. Tests cover adding, deleting, searching, and filtering 
 * posts across different threads and authors. </p>
 * 
 */
public class PostListUnitTest {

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
     * <p> Method: testAddPost </p>
     * 
     * <p> Description: Adds a new post and verifies it appears in the getAllPosts() 
     * list with correct details and non-deleted status. </p>
     */
    @Test
    void testAddPost() {
        postList.addPost("vishnu01", "Tech Thread", "Java Tutorial", "Learn Java basics");
        
        ArrayList<PostList.Post> allPosts = postList.getAllPosts();
        assertEquals(1, allPosts.size());
        assertEquals("Java Tutorial", allPosts.get(0).getTitle());
        assertEquals("vishnu01", allPosts.get(0).getAuthorName());
        assertFalse(allPosts.get(0).isDeleted());
    }

    /**
     * <p> Method: testDeletePost </p>
     * 
     * <p> Description: Deletes a post and verifies it is marked as deleted 
     * using the soft-delete mechanism. </p>
     */
    @Test
    void testDeletePost() {
        postList.addPost("akash03", "Tech Thread", "Python Guide", "Python fundamentals");
        PostList.Post addedPost = postList.getAllPosts().get(0);
        int postId = addedPost.getPostID();
        
        assertTrue(postList.deletePost(postId));
        
        PostList.Post deletedPost = postList.getPostByID(postId);
        assertNotNull(deletedPost);
        assertTrue(deletedPost.isDeleted());
    }

    /**
     * <p> Method: testSearchPostByKeyword </p>
     * 
     * <p> Description: Searches posts by keyword in title and content, verifying 
     * results are filtered correctly within specific threads and across all threads. </p>
     */
    @Test
    void testSearchPostByKeyword() {
        postList.addPost("harry04", "Programming", "Java Basics", "Learn Java programming");
        postList.addPost("akash03", "Programming", "Python Intro", "Python for beginners");
        postList.addPost("tvishaa05", "Design", "UI Tips", "Advanced Java concepts");
        
        ArrayList<PostList.Post> results = postList.searchPost("java", "Programming");
        assertEquals(1, results.size());
        assertEquals("Java Basics", results.get(0).getTitle());
        
        ArrayList<PostList.Post> allJavaResults = postList.searchPost("java", null);
        assertEquals(2, allJavaResults.size());
        
        ArrayList<PostList.Post> noResults = postList.searchPost("nonexistent", null);
        assertEquals(0, noResults.size());
    }

    /**
     * <p> Method: testThreadPosts </p>
     * 
     * <p> Description: Filters posts by thread name and verifies all posts 
     * within a specific thread are returned correctly. </p>
     */
    @Test
    void testThreadPosts() {
        postList.addPost("vishnu01", "Tech Thread", "Post 1", "Content about Java");
        postList.addPost("demi02", "Tech Thread", "Post 2", "Content about Python");
        postList.addPost("harry04", "Science Thread", "Post 3", "Content about Physics");
        
        ArrayList<PostList.Post> techPosts = postList.getPostByThread("Tech Thread");
        assertEquals(2, techPosts.size());
        
        ArrayList<PostList.Post> sciencePosts = postList.getPostByThread("Science Thread");
        assertEquals(1, sciencePosts.size());
        assertEquals("Post 3", sciencePosts.get(0).getTitle());
    }

    /**
     * <p> Method: testMyPosts </p>
     * 
     * <p> Description: Retrieves all posts authored by specific users and verifies 
     * the correct posts are returned for each author. </p>
     */
    @Test
    void testMyPosts() {
        postList.addPost("vishnu01", "Thread 1", "Post A", "Content from Vishnu");
        postList.addPost("demi02", "Thread 1", "Post B", "Content from Demi");
        postList.addPost("vishnu01", "Thread 2", "Post C", "More content from Vishnu");
        
        ArrayList<PostList.Post> vishnuPosts = postList.getPostByAuthorName("vishnu01");
        assertEquals(2, vishnuPosts.size());
        
        ArrayList<PostList.Post> demiPosts = postList.getPostByAuthorName("demi02");
        assertEquals(1, demiPosts.size());
        assertEquals("Post B", demiPosts.get(0).getTitle());
    }

    /**
     * <p> Method: testSoftDeleteWithReplies </p>
     * 
     * <p> Description: Soft-deletes a post that has replies and verifies the post 
     * is marked as deleted while replies remain visible and search results exclude 
     * the deleted post. </p>
     */
    @Test
    void testSoftDeleteWithReplies() {
        postList.addPost("akash03", "Tech Thread", "Main Post", "Important content");
        PostList.Post addedPost = postList.getAllPosts().get(0);
        int postId = addedPost.getPostID();
        
        replyList.addReply(postId, "harry04", "Great explanation!");
        replyList.addReply(postId, "tvishaa05", "Very helpful, thanks!");
        
        ArrayList<Reply> repliesBeforeDeletion = replyList.getRepliesForPost(postId);
        assertEquals(2, repliesBeforeDeletion.size());
        
        assertTrue(postList.deletePost(postId));
        
        PostList.Post deletedPost = postList.getPostByID(postId);
        assertNotNull(deletedPost);
        assertTrue(deletedPost.isDeleted());
        assertEquals("the original post has been deleted.", deletedPost.toString());
        
        ArrayList<Reply> repliesAfterDeletion = replyList.getRepliesForPost(postId);
        assertEquals(2, repliesAfterDeletion.size());
        
        ArrayList<PostList.Post> searchResults = postList.searchPost("Main", null);
        assertEquals(0, searchResults.size());
    }
}
