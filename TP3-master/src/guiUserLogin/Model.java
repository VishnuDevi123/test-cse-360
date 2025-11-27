package guiUserLogin;

import inputValidator.passwordValidator;
import inputValidator.userValidator;

public class Model {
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
