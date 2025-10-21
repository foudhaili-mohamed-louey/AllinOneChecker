package services;

import java.io.File;
import java.util.List;
import javafx.collections.ObservableList;

public interface EmailCleaningService {

    // ========== Import / Display / Remove ==========

    /**
     * Imports email data from a TXT or CSV file on the desktop
     * and returns it as a list of strings.
     * Example: importData(new File("C:/Users/Me/Desktop/emails.csv"))
     */
    ObservableList<String> importData(File file);

    /**
     * Clears or removes all imported email data.
     * Example: removeDataImported();
     */
    void removeDataImported();


    // ========== Cleaning Functions ==========

    /**
     * Removes duplicate emails.
     * Example: ["a@gmail.com", "a@gmail.com"] → ["a@gmail.com"]
     */
    List<String> removeDuplicates(List<String> emails);

    /**
     * Removes empty or blank lines.
     * Example: ["", "test@gmail.com"] → ["test@gmail.com"]
     */
    List<String> removeEmptyLines(List<String> emails);

    /**
     * Removes emails containing more than one '@'.
     * Example: ["a@@gmail.com"] → removed
     */
    List<String> removeEmailsWithMultipleAt(List<String> emails);

    /**
     * Removes emails without '@' character.
     * Example: ["invalidemail.com"] → removed
     */
    List<String> removeEmailsWithoutAt(List<String> emails);

    /**
     * Removes emails with invalid domain format (no '.' or invalid TLD).
     * Example: ["user@gmail"] → removed
     */
    List<String> removeInvalidDomainFormat(List<String> emails);

    /**
     * Removes emails with invalid characters (spaces, commas, etc.).
     * Example: ["user name@gmail.com"] → removed
     */
    List<String> removeInvalidCharacters(List<String> emails);

    /**
     * Removes admin or bot emails (admin@, noreply@, bot@, etc.).
     * Example: ["admin@domain.com", "noreply@site.com"] → removed
     */
    List<String> removeAdminOrBotEmails(List<String> emails);

    /**
     * Removes role-based or generic emails (info@, support@, sales@, etc.).
     * Example: ["info@domain.com", "support@company.com"] → removed
     */
    List<String> removeRoleBasedEmails(List<String> emails);

    /**
     * Removes disposable or temporary emails (mailinator, yopmail, etc.).
     * Example: ["user@mailinator.com"] → removed
     */
    List<String> removeDisposableEmails(List<String> emails);

    /**
     * Removes emails whose domain doesn’t exist (no MX record).
     * Example: ["user@fakedomain.zzz"] → removed
     */
    List<String> removeNonExistentDomains(List<String> emails);

    /**
     * Removes emails that are too short or too long.
     * Example: ["a@b.c", "verylongemailaddress...@domain.com"] → removed
     */
    List<String> removeTooShortOrTooLongEmails(List<String> emails);

    /**
     * Removes meaningless or repeated patterns.
     * Example: ["aaaa@domain.com", "test@test.com", "qwerty@xyz.com"] → removed
     */
    List<String> removeRepeatedOrMeaninglessPatterns(List<String> emails);

    /**
     * Removes emails with invalid or fake TLDs.
     * Example: ["user@domain.zzz"] → removed
     */
    List<String> removeInvalidOrFakeTLDs(List<String> emails);

    /**
     * Trims spaces, converts to lowercase, and removes invisible characters.
     * Example: ["  USER@GMAIL.COM "] → ["user@gmail.com"]
     */
    List<String> trimAndNormalize(List<String> emails);


    // ========== Optional Quality Scoring ==========

    /**
     * Assigns a quality score for each email: valid, suspicious, or invalid.
     * Example: "john@gmail.com → VALID", "noreply@domain.com → SUSPICIOUS"
     */
    List<String> assignQualityScore(List<String> emails);
    
    double StaticsResultatImport(File file);
    double StaticsAfterCleaning();
    double StaticsAfterValidating();
    double StaticsAfterFiltring();
}
