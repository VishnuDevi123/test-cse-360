package entityClasses;

public class Request {

	private int requestID;
	private String staffUserName;
	private String description;
	private String adminNotes;
	private String status;               // "OPEN", "CLOSED", "REOPENED"
	private Integer originalRequestID;   // null unless reopened
	private String createdDateTime;
	private String lastUpdatedDateTime;

	public Request(int requestID, String staffUserName, String description, String status) {
		this.requestID = requestID;
		this.staffUserName = staffUserName;
		this.description = description;
		this.status = status;
		this.adminNotes = "";
		this.originalRequestID = null;
		this.createdDateTime = "";
		this.lastUpdatedDateTime = "";
	}

	public int getRequestID() {
		return requestID;
	}

	public String getStaffUserName() {
		return staffUserName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getAdminNotes() {
		return adminNotes;
	}

	public void setAdminNotes(String adminNotes) {
		this.adminNotes = adminNotes;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Integer getOriginalRequestID() {
		return originalRequestID;
	}

	public void setOriginalRequestID(Integer originalRequestID) {
		this.originalRequestID = originalRequestID;
	}

	public String getCreatedDateTime() {
		return createdDateTime;
	}

	public void setCreatedDateTime(String createdDateTime) {
		this.createdDateTime = createdDateTime;
	}

	public String getLastUpdatedDateTime() {
		return lastUpdatedDateTime;
	}

	public void setLastUpdatedDateTime(String lastUpdatedDateTime) {
		this.lastUpdatedDateTime = lastUpdatedDateTime;
	}

	public String toString() {
		return "[" + requestID + "] " + staffUserName + ": " + description;
	}
}
