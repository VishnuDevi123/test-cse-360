package entityClasses;

import java.util.ArrayList;
import applicationMain.FoundationsMain;

public class RequestList {

    private ArrayList<Request> requests = new ArrayList<>();

    public void addRequest(Request r) {
        requests.add(r);
    }

    public Request getRequestByID(int id) {
        for (Request r : requests) {
            if (r.getRequestID() == id) return r;
        }
        return null;
    }

    public ArrayList<Request> getOpenRequestsForStaff(String staffUser) {
        ArrayList<Request> list = new ArrayList<>();
        for (Request r : requests) {
            if (r.getStaffUserName().equals(staffUser) &&
               (r.getStatus().equals("OPEN") || r.getStatus().equals("REOPENED"))) {

                list.add(r);
            }
        }
        return list;
    }

    public ArrayList<Request> getClosedRequestsForStaff(String staffUser) {
        ArrayList<Request> list = new ArrayList<>();
        for (Request r : requests) {
            if (r.getStaffUserName().equals(staffUser) &&
                r.getStatus().equals("CLOSED")) {

                list.add(r);
            }
        }
        return list;
    }

    /** Treat REOPENED as open */
    public ArrayList<Request> getAllOpenRequests() {
        ArrayList<Request> list = new ArrayList<>();
        for (Request r : requests) {
            if (r.getStatus().equals("OPEN") || r.getStatus().equals("REOPENED")) {
                list.add(r);
            }
        }
        return list;
    }

    public ArrayList<Request> getAllClosedRequests() {
        ArrayList<Request> list = new ArrayList<>();
        for (Request r : requests) {
            if (r.getStatus().equals("CLOSED")) {
                list.add(r);
            }
        }
        return list;
    }

    public ArrayList<Request> getOpenRequests() {
        return getAllOpenRequests();
    }

    public ArrayList<Request> getClosedRequests() {
        return getAllClosedRequests();
    }

    /** CLOSE a request (now also persists to DB) */
    public void closeRequest(int id, String adminNotes) {
        Request r = getRequestByID(id);
        if (r != null) {

            // Update in memory
            r.setStatus("CLOSED");
            r.setAdminNotes(adminNotes);

            // Persist in DB
            FoundationsMain.database.closeRequestInDB(id, adminNotes);
        }
    }

    /** REOPEN a request (now also persists to DB) */
    public void reopenRequest(int id, String newDescription, int originalId) {
        Request r = getRequestByID(id);
        if (r != null) {

            // Update in memory
            r.setStatus("REOPENED");
            r.setDescription(newDescription);
            r.setOriginalRequestID(originalId);

            // Persist in DB
            FoundationsMain.database.reopenRequestInDB(id, newDescription, originalId);
        }
    }

    /** Update request description (persist to DB) */
    public void updateDescription(int id, String newDescription) {
        Request r = getRequestByID(id);
        if (r != null) {

            r.setDescription(newDescription);

            FoundationsMain.database.updateRequestDescriptionInDB(id, newDescription);
        }
    }

    /** Add admin notes (persist to DB) */
    public void addAdminNotes(int id, String notes) {
        Request r = getRequestByID(id);
        if (r != null) {

            r.setAdminNotes(notes);

            FoundationsMain.database.updateAdminNotesInDB(id, notes);
        }
    }
}
