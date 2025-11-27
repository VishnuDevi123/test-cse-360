package entityClasses;

import java.util.ArrayList;
import database.Database;

/**
 * <p> Title: ReplyList class </p>
 * 
 * <p> Description: The ReplyList class represent a collection of reply entities in the system and
 * supports retrieving subset of replies based on certain criteria. </p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Harry Nguyen
 */

public class ReplyList {
    private ArrayList<Reply> allReplys;
    private Database db;
    
    /**
     * <p> Method: syncMem() </p>
     * 
     * <p> Description: sync the memory with the database
     */
    
    public void syncMem() {
    	allReplys = db.getAllReplies();
    }

    /*******
     * <p>	Method: ReplyList() </p>
     * 
     * <p> Description: Default constructor </p>
     */

    public ReplyList(Database db){
        this.allReplys = new ArrayList<>();
        this.db = db;
        syncMem();
        
    }

    /**
	 * <p> Method: addReply(Reply) </p>
	 * 
	 * <p> Description: This method adds a reply to the list of replies associated with the post. </p>
	 * 
	 * @param authorUsername - The username of the author who created the reply
     * @param parentPostId - The ID of the post the reply belongs to
     * @param content - The content of the reply
	 */
	public void addReply( int parentPostId, String authorUsername,  String content) { 
		db.addReply(parentPostId, authorUsername, content);
		syncMem();
	}
    /**
     * <p> Method: getAllReplys() </p>
     * 
     * <p> Description: This method returns the list of all replies. </p>
     * 
     * @return The list of all replies
     */
    public ArrayList<Reply> getAllReplys() {
        return allReplys;
    }

    /**
     * <p> Method: getReplyByReplyId(int) </p>
     * 
     * <p> Description: This method returns a reply based on its unique ID. </p>
     * 
     * @param replyId - The unique ID of the reply
     * @return The reply with the specified ID, or null if not found
     */
    public Reply getReplyByReplyId(int replyId) {
        for (Reply rep : allReplys) {
            if (rep.getReplyId() == replyId) {
                return rep;
            }
        }
        return null; // Return null if no reply with the given ID is found
    }
    
    /*******
     * <p> Method: getRepliesForPost(int) </p>
     * 
     * <p> Description: Returns a list of replies belonging to a specific post. </p>
     * 
     * @param parentPostId - The ID of the parent post
     * @return A list of replies belonging to that post
     */
    public ArrayList<Reply> getRepliesForPost(int parentPostId) {
        return db.getRepliesForPost(parentPostId);
    }

    /*******
     * <p> Method: markReplyAsRead(int) </p>
     * 
     * <p> Description: Marks a specific reply as read in the database and updates memory. </p>
     * 
     * @param replyId - The ID of the reply to mark as read
     * @return true if successful, false otherwise
     */
    public boolean markReplyAsRead(int replyId) {
        boolean success = db.markReplyAsRead(replyId);
        if (success) syncMem();
        return success;
    }
    
    /**
     *  <p> Method: countUnread(int) </p>
     *  
     *  <p> Description: return amount of unread replies for the post
     *  
     *  @param id - the parent id
     *  @return the number of unread replies
     */
    
    public int countUnread(int parentId) {
    	int count = 0;
    	
    	for(Reply rep : allReplys) {
    		if(!rep.isRead() && rep.getParentPostId() == parentId) {
    			count++;
    		}
    	}
    	
    	return count;
    }
    
    /**
     *  <p> Method: countAllRep(int) </p>
     *  
     *  <p> Description: return amount of replies for the post
     *  
     *  @param id - the parent id
     *  @return the number of unread replies
     */
    
    public int countAllRep(int parentId) {
    	int count = 0;
    	
    	for(Reply rep : allReplys) {
    		if(rep.getParentPostId() == parentId) {
    			count++;
    		}
    	}
    	
    	return count;
    }
    
    

}
