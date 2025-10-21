package controllers;

import java.io.File;
import java.io.IOException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import services.EmailCleaningService;
import services.EmailCleaningServiceImpl;

public class EmailPageController {
	
	// Service instance
	private EmailCleaningService emailService = new EmailCleaningServiceImpl();
	
	// Store the imported file for statistics
	private File importedFile;
	
	// Current email list being worked on
	private ObservableList<String> currentEmails = FXCollections.observableArrayList();
	
	// FXML Components
	@FXML
	private Pane LeftBar;
	
	@FXML
	private TableView<String> emailTableView;
	
	@FXML
	private TableColumn<String, String> emailColumn;
	
	@FXML
	private Button importButton;
	
	@FXML
	private Button removeAllButton;
	
	@FXML
	private Button cleanListButton;
	
	@FXML
	private Button advancedFiltersButton;
	
	@FXML
	private Button validateDomainsButton;
	
	@FXML
	private Button exportButton;
	
	@FXML
	private Button passToCheckingButton;
	
	// Statistics Text Fields
	@FXML
	private Text NumberTotal;
	
	@FXML
	private Text LinesUncleaned;
	
	@FXML
	private Text LinesInvalid;
	
	@FXML
	private Text LinesUnfiltred;
	
	@FXML
	private Text ResultatTotal;
	
	
	@FXML
	public void initialize() throws IOException {
		// Import left bar
		FXMLLoader loader1 = new FXMLLoader(getClass().getResource("/views/NavigationLeftBar.fxml"));
		AnchorPane leftbar = loader1.load();
		LeftBar.getChildren().add(leftbar);
		
		// Setup TableView
		setupTableView();
		
		// Setup button actions
		setupButtonActions();
		
		// Initialize statistics
		resetStatistics();
	}
	
	private void setupTableView() {
		// Setup the single column for email display
		emailColumn.setCellValueFactory(data -> 
			new javafx.beans.property.SimpleStringProperty(data.getValue())
		);
		
		// Bind the observable list to the table
		emailTableView.setItems(currentEmails);
	}
	
	private void setupButtonActions() {
		importButton.setOnAction(event -> handleImport());
		removeAllButton.setOnAction(event -> handleRemoveAll());
		cleanListButton.setOnAction(event -> handleCleanList());
		advancedFiltersButton.setOnAction(event -> handleAdvancedFilters());
		validateDomainsButton.setOnAction(event -> handleValidateDomains());
		exportButton.setOnAction(event -> handleExport());
		passToCheckingButton.setOnAction(event -> handlePassToChecking());
	}
	
	// ================== BUTTON HANDLERS ==================
	
	private void handleImport() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Import Email List");
		fileChooser.getExtensionFilters().add(
			new FileChooser.ExtensionFilter("Text Files", "*.txt", "*.csv")
		);
		
		importedFile = fileChooser.showOpenDialog(importButton.getScene().getWindow());
		
		if (importedFile != null) {
			// Import data using service
			ObservableList<String> imported = emailService.importData(importedFile);
			currentEmails.setAll(imported);
			
			// Update statistics
			updateStatistics();
		}
	}
	
	private void handleRemoveAll() {
		emailService.removeDataImported();
		currentEmails.clear();
		importedFile = null;
		resetStatistics();
	}
	
	// 🧹 Clean List: Basic cleaning operations
	private void handleCleanList() {
		if (currentEmails.isEmpty()) {
			return;
		}
		
		List<String> emails = currentEmails;
		
		// Step 1: Remove duplicates
		emails = emailService.removeDuplicates(emails);
		
		// Step 2: Remove empty lines
		emails = emailService.removeEmptyLines(emails);
		
		// Step 3: Trim & normalize (lowercase)
		emails = emailService.trimAndNormalize(emails);
		
		// Step 4: Remove invalid formats
		emails = emailService.removeEmailsWithoutAt(emails);
		emails = emailService.removeEmailsWithMultipleAt(emails);
		emails = emailService.removeInvalidCharacters(emails);
		emails = emailService.removeInvalidDomainFormat(emails);
		emails = emailService.removeTooShortOrTooLongEmails(emails);
		
		// Update the list
		currentEmails.setAll(emails);
		
		// Update statistics
		updateAfterCleaningStatistics();
	}
	
	// ⚙️ Advanced Filters: Role-based, disposable, test emails
	private void handleAdvancedFilters() {
		if (currentEmails.isEmpty()) {
			return;
		}
		
		List<String> emails = currentEmails;
		
		// Remove role-based emails (info@, support@, admin@, etc.)
		emails = emailService.removeRoleBasedEmails(emails);
		emails = emailService.removeAdminOrBotEmails(emails);
		
		// Remove disposable emails (mailinator, yopmail, etc.)
		emails = emailService.removeDisposableEmails(emails);
		
		// Remove test or meaningless emails
		emails = emailService.removeRepeatedOrMeaninglessPatterns(emails);
		
		// Update the list
		currentEmails.setAll(emails);
		
		// Update statistics
		updateAfterFilteringStatistics();
	}
	
	// 🌐 Validate Domains: DNS/MX record verification and TLD validation
	private void handleValidateDomains() {
		if (currentEmails.isEmpty()) {
			return;
		}
		
		List<String> emails = currentEmails;
		
		// Check DNS / MX records (non-existent domains)
		emails = emailService.removeNonExistentDomains(emails);
		
		// TLD validation
		emails = emailService.removeInvalidOrFakeTLDs(emails);
		
		// Update the list
		currentEmails.setAll(emails);
		
		// Update statistics
		updateAfterValidatingStatistics();
	}
	
	private void handleExport() {
		if (currentEmails.isEmpty()) {
			return;
		}
		
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Export Email List");
		fileChooser.getExtensionFilters().add(
			new FileChooser.ExtensionFilter("Text Files", "*.txt")
		);
		fileChooser.setInitialFileName("cleaned_emails.txt");
		
		File file = fileChooser.showSaveDialog(exportButton.getScene().getWindow());
		
		if (file != null) {
			try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(file))) {
				for (String email : currentEmails) {
					writer.write(email);
					writer.newLine();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	private void handlePassToChecking() {
		// Implement navigation to checking page or further processing
		// This can be used to move to another view for email verification
		System.out.println("Passing " + currentEmails.size() + " emails to checking...");
	}
	
	// ================== STATISTICS UPDATE ==================
	
	private void resetStatistics() {
		NumberTotal.setText("0");
		LinesUncleaned.setText("0");
		LinesInvalid.setText("0");
		LinesUnfiltred.setText("0");
		ResultatTotal.setText("0");
	}
	
	private void updateStatistics() {
		if (importedFile != null) {
			// Get total number of lines from imported file
			double totalLines = emailService.StaticsResultatImport(importedFile);
			NumberTotal.setText(String.valueOf((int) totalLines));
			
			// Initially, all are uncleaned
			LinesUncleaned.setText(String.valueOf(currentEmails.size()));
			LinesInvalid.setText("0");
			LinesUnfiltred.setText("0");
			ResultatTotal.setText(String.valueOf(currentEmails.size()));
		}
	}
	
	private void updateAfterCleaningStatistics() {
		double afterCleaning = emailService.StaticsAfterCleaning();
		LinesUncleaned.setText(String.valueOf(currentEmails.size()));
		ResultatTotal.setText(String.valueOf(currentEmails.size()));
	}
	
	private void updateAfterValidatingStatistics() {
		double afterValidating = emailService.StaticsAfterValidating();
		LinesInvalid.setText(String.valueOf(afterValidating));
		ResultatTotal.setText(String.valueOf(currentEmails.size()));
	}
	
	private void updateAfterFilteringStatistics() {
		double afterFiltering = emailService.StaticsAfterFiltring();
		LinesUnfiltred.setText(String.valueOf(currentEmails.size()));
		ResultatTotal.setText(String.valueOf(currentEmails.size()));
	}
}
