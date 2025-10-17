module AllinOneChecker1 {
	requires javafx.controls;
	requires javafx.fxml;
	
	requires javafx.graphics;
	requires javafx.base;
	requires java.sql;
	requires javafx.media;
	requires java.desktop;
	requires javafx.web;
	opens controllers to javafx.fxml;
	opens application to javafx.graphics, javafx.fxml;
	
}
