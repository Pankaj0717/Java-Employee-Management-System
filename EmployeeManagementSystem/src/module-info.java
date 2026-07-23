/**
 * 
 */
/**
 * 
 */
module EmployeeManagementSystem {
	requires java.desktop; // provides SwingUtilities and other GUI classes
	requires java.sql;     // provides JDBC interfaces used by DatabaseConnection
	
	// Export packages (optional but helpful if other modules/tools need access)
	exports com.employee.main;
	exports com.employee.gui;
	exports com.employee.database;
	exports com.employee.model;
}