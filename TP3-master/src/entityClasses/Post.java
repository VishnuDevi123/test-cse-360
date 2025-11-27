package entityClasses;


/*******
 * <p> Title: Post class </p>
 * 
 * <p> Description: The post class represent a discussion post entity in the system.
 * 	Each post contains informations about the author, the thread its in, the post contents, 
 *  and its replies. It supports basic CRUD function. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Harry Nguyen
 * 
 * 
 */

public class Post {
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


	// validation method
	public boolean isValid() {
		return content != null & !content.trim().isEmpty();
	}

	@Override
	public String toString() {
		if(deleted){
			return "the original post has been deleted.";
		}
		return "Thread name: " + threadName + "\nAuthor: " + authorName + "\nContent: " + content;
	}
}