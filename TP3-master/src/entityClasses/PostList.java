package entityClasses;

import java.util.ArrayList;

import database.Database;


/*******
 * <p> Title: PostList class </p>
 * 
 * <p> Description: The PostList class represent a collection of post entities in the system and
 * supports retrieving subset of posts based on certain criteria. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Harry Nguyen
 */

public class PostList {
	
	/*******
	 * <p> Title: Post class </p>
	 * 
	 * <p> Description: The post class represent a discussion post entity in the system.
	 * 	Each post contains informations about the author, the title, the thread its in, the post contents, 
	 *  and its replies. It supports basic CRUD function. </p>
	 *  
	 *  <p><b>Source and Rationale:</b><br>
	 * - Student User Story: <br>
	 * 		+ Posts must have author, thread, title, and content.<br>
	 * 		+ Post can be deleted but replies is still visible, we used soft-deletion with {@code deleted} flag <br>
	 * 		+ Hold {@code threadName} for future use with staff epics<br>
	 * - Replies: <br>
	 * 		+ Each post is referenced by its unique {@code postID}.<br>
	 * 		+ Replies can be link back to the post using {@code postID}</p>
	 *
	 * 
	 * <p> Copyright: Lynn Robert Carter © 2025 </p>
	 * 
	 * 
	 * 
	 */

	public static class Post {
		/*
		 *This are private attribute for this entity object 
		 */
		private int postID; 
		private String authorName; 
		private String threadName;
		private String title;
		private String content;
		private boolean deleted;
		
		
		/*******
		 * <p>	Method: Post() </p>
		 * 
		 * <p> Description: Default constructor, won't be used. </p>
		 */
		public Post() {}
		
		/*******
		 * <p>	Method: Post(int, String, String, String, String) </p>
		 * 
		 * <p> Description: Parameterized constructor. </p>
		 * 
		 * @param postID - The unique ID of the post
		 * @param authorName - The name of the author who created the post
		 * @param threadName - The name of the thread the post belongs to
		 * @param title - the title of the post
		 * @param content - The content of the post
		 */
		public Post(int postID, String authorName, String threadName,String title, String content) {
			this.postID = postID;
			this.title = title;
			this.authorName = authorName;
			this.threadName = threadName;
			this.content = content;
			this.deleted = false;
		}

		// Getters and Setters

		/**
		 *  <p> Method : getPostID() </p>
		 * 	
		 * <p> Description: This method returns the unique ID of the post. </p>
		 * 
		 * @return the postID
		 */
		public int getPostID() { return postID; }

		/**
		 * <p> Method: get AuthorName() </p>
		 * 
		 * <p> Description: This method returns the name of the author who created the post. </p>
		 * 
		 * @return the authorName
		 */
		public String getAuthorName() { return authorName; }

		/**
		 * <p> Method: getThreadName() </p>
		 * 
		 * <p> Description: This method returns the name of the thread the post belongs to. </p>
		 * 
		 * @return the threadName
		 */
		public String getThreadName() { return threadName; }

		/**
		 * <p> Method: getContent() </p>
		 * 
		 * <p> Description: This method returns the content of the post. </p>
		 * 
		 * @return the content
		 */
		public String getContent() { return content; }
		
		/**
		 * <p> Method: getTitle() </p>
		 * 
		 * <p> Description: This method return the title of a post </p>
		 * 
		 * @return the title
		 */
		public String getTitle() {return title;}
		/**
		 * <p> Method: isDeleted() </p>
		 * 
		 * <p> Description: This method returns whether the post is deleted. </p>
		 * 
		 * @return True if the post is deleted, false otherwise
		 */	
		public boolean isDeleted() { return deleted; }

		/**
		 * <p> Method: setDeleted(boolean) </p>
		 * 
		 * <p> Description: This method sets the deleted status of the post. </p>
		 * 
		 * @param deleted - True to mark the post as deleted, false otherwise
		 */
		public void setDeleted(boolean deleted) { this.deleted = deleted; }


		/**
		 * <p> Method: isValid() </p>
		 * 
		 * <p> Description: This method check the validity of the post. </p>
		 * 
		 * @return True if the post is valid, false otherwise
		 */
		public boolean isValid() {
			return content != null && !content.trim().isEmpty();
		}

		@Override
		public String toString() {
			if(deleted){
				return "the original post has been deleted.";
			}
			return "Thread name: " + threadName + "\nAuthor: " + authorName + "\nContent: " + content;
		}
	}



    private ArrayList<Post> allPosts;
    private Database db;
    
    /**
     * <p> Method: syncMem() </p>
     * 
     * <p> Description: sync the memory with the database
     */
    
    public void syncMem() {
    	allPosts = db.getAllPosts();
    }

    /*******
     * <p>	Method: PostList() </p>
     * 
     * <p> Description: Default constructor </p>
     * 
     * @param db - the database
     */

    public PostList(Database db) {
        this.db = db;
        this.allPosts = new ArrayList<>();
        syncMem();
        
    }

    // === CRUD OPERATIONS SECTION ===
    /**
     *  <p> Method: addPost( String, String, String, String) </p>
     * 
     * <p> Description: This method adds a post to the list of posts. </p>
     * 
     * @param authorName - The name of the author who created the post
     * @param title -  The title for the post
     * @param threadName - The name of the thread the post belongs to
     * @param content - The content of the post=
     */

    public void addPost(String authorName, String threadName,String title, String content) { 
       db.addPost(authorName, threadName, title, content);
       syncMem();
       
    }

    /**
     * <p> Method: getAllPosts() </p>
     * 
     * <p> Description: This method returns the list of all posts. </p>
     * 
     * @return all of the posts
     * 
     */
    public ArrayList<Post> getAllPosts() {
        return allPosts;
    }

    /**
     * <p> Method: getPostbyID(int) </p>
     * 
     * <p> Description: This method returns a post based on its unique ID. </p>
     * 
     * @param id - The unique ID of the post to be retrieved
     * @return The post with the specified ID, or null if not found
     */
    public Post getPostByID(int id){
        for(Post post : allPosts){
            if(post.getPostID() == id){
                return post;
            }
        }
        return null; // Return null if no post with the given ID is found
    }
    
    /**
     *  <p> Method: getPostByAuthorName(String) </p>
     *  
     *  <p> Description: This method returns all the posts make by given author
     *  
     *  @param name - the author name
     *  @return the list of posts
     */
    
    public ArrayList<Post> getPostByAuthorName(String name){
    	ArrayList<Post> resultArrayList = db.getUserPost(name);
    	return resultArrayList;
    	
    }
    
    /**
     *  <p> Method: getPostByThread(String) </p>
     *  
     *  <p> Description: this method returns all the posts in a given thread
     *  
     *  @param thread - thread name
     *  @return the list of posts
     */
    
    public ArrayList<Post> getPostByThread(String thread){
    	ArrayList<Post> resultArrayList = db.getThreadPost(thread);
    	return resultArrayList;
    }

    /**
     * <p> Method: deletePost(int) </p>
     * 
     * <p> Description: This method marks a post as deleted based on its unique ID. </p>
     * 
     * @param id - The unique ID of the post to be deleted
     * @return true if the post was found and marked as deleted, false otherwise
     */

    public boolean deletePost(int id){
    	if(getPostByID(id).isDeleted()) {
    		return false;
    	}
    		
        boolean success = db.deletePost(id);
        if(success) {syncMem();}
        
        return success;
    }

    /**
     * <p> Method: searchPost(String String)</p>
     * 
     * <p> Description: This method searches for posts containing specific keywords in their content. </p>
     * 
     * @param keyword - The keyword to search for.
     * @param threadName - The name of the thread to filter posts.
     * @return A list of posts that contain the keyword in their content.
     */
    public ArrayList<Post> searchPost(String keyword, String threadName){
        ArrayList<Post> result = new ArrayList<>();

        //validate input
        if(keyword == null || keyword.trim().isEmpty()){
            return result; // return empty list if input is invalid
        }

        String lowerKey = keyword.toLowerCase();

        for(Post post : allPosts){
            boolean matchesKeyword = post.getContent().toLowerCase().contains(lowerKey) || post.getTitle().toLowerCase().contains(lowerKey);
            boolean matchesThread = (threadName == null || threadName.trim().isEmpty()) || post.getThreadName().equalsIgnoreCase(threadName);

            if(matchesThread && matchesKeyword && !post.isDeleted()){
                result.add(post);
            }
        }
        return result;
    }
}
