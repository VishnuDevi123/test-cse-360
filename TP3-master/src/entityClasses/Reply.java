package entityClasses;
/**
 * <p> Title: Reply class </p>
 * 
 * <p> Description: The Reply class represent a reply entity in the system.
 * Each reply contains informations about the author, the post its in, and the reply contents.
 * It supports basic CRUD function. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Harry Nguyen
 */



public class Reply {
    /**
     * These are private attribute for this entity object 
     */

    private int replyId;
	private int parentPostId;
	private String authorUsername;
	private String content;
	private boolean read; // flag for read/unread status

    /*******
     * <p>	Method: Reply() </p>
     * 
     * <p> Description: Default constructor, won't be used. </p>
     */
    public Reply() {}

    /*******
     * <p>	Method: Reply(int, int, String, String, boolean) </p>
     * 
     * <p> Description: Parameterized constructor. </p>
     * 
     * @param replyId - The unique ID of the reply
     * @param parentPostId - The ID of the post the reply belongs to
     * @param authorUsername - The username of the author who created the reply
     * @param content - The content of the reply
     */
    public Reply(int replyId, int parentPostId, String authorUsername, String content) {
        this.replyId = replyId;
        this.parentPostId = parentPostId;
        this.authorUsername = authorUsername;
        this.content = content;
        this.read = false;
    }

    // Getters and Setters

    /**
     * <p> Method : getReplyId() <p>
     * 
     * <p> Description: This method returns the unique ID of the reply. </p>
     * 
     * @return The unique ID of the reply
     */
    public int getReplyId() {return replyId;}

    /**
     * <p> Method : getParentPostId() <p>
     * 
     * <p> Description: This method returns the ID of the post the reply belongs to. </p>
     * 
     * @return The ID of the post the reply belongs to
     */
    public int getParentPostId() {return parentPostId;}

    /**
     * <p> Method : getAuthorUsername() <p>
     * 
     * <p> Description: This method returns the username of the author who created the reply. </p>
     * 
     * @return The username of the author who created the reply
     */
    public String getAuthorUsername() {return authorUsername;}

    /**
     * <p> Method : getContent() <p>
     * 
     * <p> Description: This method returns the content of the reply. </p>
     * 
     * @return The content of the reply
     */
    public String getContent() {return content;}

    /**
     * <p> Method : isRead() <p>
     * 
     * <p> Description: This method returns whether the reply has been read. </p>
     * 
     * @return A flag indicating whether the reply has been read
     */
    public boolean isRead() {return read;}

    /**
     * <p> Method : setRead(boolean) <p>
     * 
     * <p> Description: This method sets the read status of the reply. </p>
     * 
     * @param read A flag indicating whether the reply has been read
     */
    public void setRead(boolean read) {this.read = read;}

    /**
     * <p> Method: isValid() </p>
     * 
     * <p> Description: This method checks if the reply content is valid (not null or empty). </p>
     * 
     * @return True if the reply content is valid, false otherwise
     */
    public boolean isValid() {
        return content != null && !content.trim().isEmpty();
    }

    @Override
    public String toString() {
        return (read ? "(read)" : "(unread)") + authorUsername + ": " + content;   
    }

}
