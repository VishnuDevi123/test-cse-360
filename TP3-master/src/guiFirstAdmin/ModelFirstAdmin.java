package guiFirstAdmin;
import inputValidator.*;
/*******
 * <p> Title: ModelFirstAdmin Class. </p>
 * 
 * <p> Description: The First System Startup Page Model.  This class is not used as there is no
 * data manipulated by this MVC beyond accepting a username and password and then saving it in the
 * database.  When the code is enhanced for input validation, this model may be needed.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.00		2025-08-15 Initial version
 *  
 */

public class ModelFirstAdmin {
	public static boolean checkName(String name) {
		userValidator uv = new userValidator();
		// If the usernameValidator return any error message, return false so the controller can display the alert
		String result = uv.checkForValidUserName(name);
		return result.isEmpty();

	}
	
	public static boolean checkPassword(String password) {
		passwordValidator pv = new passwordValidator();
		// If the passwordValidator return any error message, return false so the controller can display the alert
		String result = pv.evaluatePassword(password);
		return result.isEmpty();
	}
}
