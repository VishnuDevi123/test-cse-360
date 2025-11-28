module FoundationsF25 {
	requires javafx.controls;
	requires java.sql;
	requires javafx.graphics;
	requires javafx.fxml;

	requires javafx.base;
	requires org.junit.jupiter.api;

	


	
	opens applicationMain to javafx.graphics, javafx.fxml;
	opens entityClasses to javafx.base;

}