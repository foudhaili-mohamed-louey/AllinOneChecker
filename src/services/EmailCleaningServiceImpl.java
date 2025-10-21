package services;

import java.io.*;
import java.net.InetAddress;
import java.util.*;
import java.util.regex.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class EmailCleaningServiceImpl implements EmailCleaningService {

    private ObservableList<String> importedEmails = FXCollections.observableArrayList();

    // ================== IMPORT / REMOVE ==================

    @Override
    public ObservableList<String> importData(File file) {
        importedEmails.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                importedEmails.add(line.trim());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return importedEmails;
    }

    @Override
    public void removeDataImported() {
        importedEmails.clear();
    }

    // ================== CLEANING METHODS ==================

    @Override
    public List<String> removeDuplicates(List<String> emails) {
        return new ArrayList<>(new LinkedHashSet<>(emails));
    }

    @Override
    public List<String> removeEmptyLines(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        for (String email : emails) {
            if (email != null && !email.trim().isEmpty()) {
                cleaned.add(email);
            }
        }
        return cleaned;
    }

    @Override
    public List<String> removeEmailsWithMultipleAt(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        for (String email : emails) {
            if (email.chars().filter(ch -> ch == '@').count() == 1) {
                cleaned.add(email);
            }
        }
        return cleaned;
    }

    @Override
    public List<String> removeEmailsWithoutAt(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        for (String email : emails) {
            if (email.contains("@")) {
                cleaned.add(email);
            }
        }
        return cleaned;
    }

    @Override
    public List<String> removeInvalidDomainFormat(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        Pattern pattern = Pattern.compile("^[^@]+@[^@]+\\.[A-Za-z]{2,}$");
        for (String email : emails) {
            if (pattern.matcher(email).matches()) {
                cleaned.add(email);
            }
        }
        return cleaned;
    }

    @Override
    public List<String> removeInvalidCharacters(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        Pattern pattern = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
        for (String email : emails) {
            if (pattern.matcher(email).matches()) {
                cleaned.add(email);
            }
        }
        return cleaned;
    }

    @Override
    public List<String> removeAdminOrBotEmails(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        for (String email : emails) {
            String lower = email.toLowerCase();
            if (!lower.startsWith("admin@") && !lower.startsWith("noreply@") && !lower.startsWith("bot@")) {
                cleaned.add(email);
            }
        }
        return cleaned;
    }

    @Override
    public List<String> removeRoleBasedEmails(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        String[] roles = {"info@", "support@", "sales@", "contact@", "webmaster@", "help@", "careers@"};
        for (String email : emails) {
            String lower = email.toLowerCase();
            boolean skip = false;
            for (String role : roles) {
                if (lower.startsWith(role)) {
                    skip = true;
                    break;
                }
            }
            if (!skip) cleaned.add(email);
        }
        return cleaned;
    }

    @Override
    public List<String> removeDisposableEmails(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        String[] disposableDomains = {"mailinator.com", "yopmail.com", "10minutemail.com", "guerrillamail.com"};
        for (String email : emails) {
            boolean disposable = false;
            for (String d : disposableDomains) {
                if (email.toLowerCase().endsWith("@" + d)) {
                    disposable = true;
                    break;
                }
            }
            if (!disposable) cleaned.add(email);
        }
        return cleaned;
    }

    @Override
    public List<String> removeNonExistentDomains(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        for (String email : emails) {
            try {
                String domain = email.substring(email.indexOf("@") + 1);
                InetAddress.getByName(domain); // simple DNS test
                cleaned.add(email);
            } catch (Exception e) {
                // skip invalid domain
            }
        }
        return cleaned;
    }

    @Override
    public List<String> removeTooShortOrTooLongEmails(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        for (String email : emails) {
            if (email.length() >= 6 && email.length() <= 254) {
                cleaned.add(email);
            }
        }
        return cleaned;
    }

    @Override
    public List<String> removeRepeatedOrMeaninglessPatterns(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        String[] badWords = {"aaaa", "test", "qwerty"};
        for (String email : emails) {
            boolean bad = false;
            for (String w : badWords) {
                if (email.toLowerCase().contains(w)) {
                    bad = true;
                    break;
                }
            }
            if (!bad) cleaned.add(email);
        }
        return cleaned;
    }

    @Override
    public List<String> removeInvalidOrFakeTLDs(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        Pattern pattern = Pattern.compile("\\.[A-Za-z]{2,}$");
        for (String email : emails) {
            Matcher matcher = pattern.matcher(email);
            if (matcher.find()) {
                String tld = matcher.group().substring(1);
                if (tld.length() >= 2 && tld.length() <= 10) {
                    cleaned.add(email);
                }
            }
        }
        return cleaned;
    }

    @Override
    public List<String> trimAndNormalize(List<String> emails) {
        List<String> cleaned = new ArrayList<>();
        for (String email : emails) {
            cleaned.add(email.trim().toLowerCase());
        }
        return cleaned;
    }

    @Override
    public List<String> assignQualityScore(List<String> emails) {
        List<String> scored = new ArrayList<>();
        for (String email : emails) {
            if (email.contains("@") && email.contains(".")) {
                scored.add(email + " → VALID");
            } else {
                scored.add(email + " → INVALID");
            }
        }
        return scored;
    }

	@Override
	public double StaticsResultatImport(File file) {
		 long lineCount = 0;
		    
		    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
		        while (reader.readLine() != null) {
		            lineCount++;
		        }
		    } catch (IOException e) {
		        e.printStackTrace();
		        return -1;
		    }
		    
		    return lineCount;
	}

	@Override
	public double StaticsAfterCleaning() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double StaticsAfterValidating() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public double StaticsAfterFiltring() {
		// TODO Auto-generated method stub
		return 0;
	}
}
