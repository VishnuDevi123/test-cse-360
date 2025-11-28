package guiRequests;

import guiRole2.ViewRole2Home;

public class ControllerRole2Requests {

    protected static void performCreateRequest() {
        ViewRole2CreateRequest.displayRole2CreateRequest(
            ViewRole2Requests.theStage,
            ViewRole2Requests.theUser
        );
    }

    protected static void performOpenRequests() {
        ViewRole2OpenRequests.displayRole2OpenRequests(
            ViewRole2Requests.theStage,
            ViewRole2Requests.theUser
        );
    }

    protected static void performClosedRequests() {
        ViewRole2ClosedRequests.displayRole2ClosedRequests(
            ViewRole2Requests.theStage,
            ViewRole2Requests.theUser
        );
    }

    protected static void performBack() {
        ViewRole2Home.displayRole2Home(
            ViewRole2Requests.theStage,
            ViewRole2Requests.theUser
        );
    }
}
