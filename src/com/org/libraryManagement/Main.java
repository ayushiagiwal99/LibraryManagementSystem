package com.org.libraryManagement;

import com.org.libraryManagement.constants.BookCopyStatus;
import com.org.libraryManagement.entity.Book;
import com.org.libraryManagement.entity.BookCopy;
import com.org.libraryManagement.entity.Branch;
import com.org.libraryManagement.entity.LoanRecord;
import com.org.libraryManagement.entity.Patron;
import com.org.libraryManagement.entity.Reservation;
import com.org.libraryManagement.pattern.*;
import com.org.libraryManagement.repository.BookCopyRepository;
import com.org.libraryManagement.repository.BookRepository;
import com.org.libraryManagement.repository.BranchRepository;
import com.org.libraryManagement.repository.PatronRepository;
import com.org.libraryManagement.service.InventoryService;
import com.org.libraryManagement.service.LendingService;
import com.org.libraryManagement.service.PatronService;
import com.org.libraryManagement.service.RecommendationService;
import com.org.libraryManagement.service.ReservationService;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    private final Scanner scanner;
    private final InventoryService inventoryService;
    private final PatronService patronService;
    private final ReservationService reservationService;
    private final LendingService lendingService;
    private final RecommendationService recommendationService;

    public Main(Scanner scanner,
                InventoryService inventoryService,
                PatronService patronService,
                ReservationService reservationService,
                LendingService lendingService,
                RecommendationService recommendationService) {
        this.scanner = scanner;
        this.inventoryService = inventoryService;
        this.patronService = patronService;
        this.reservationService = reservationService;
        this.lendingService = lendingService;
        this.recommendationService = recommendationService;
    }

    public static void main(String[] args) {
        BookRepository bookRepository = new BookRepository();
        BookCopyRepository copyRepository = new BookCopyRepository();
        PatronRepository patronRepository = new PatronRepository();
        BranchRepository branchRepository = new BranchRepository();

        InventoryService inventoryService = new InventoryService(
                bookRepository, copyRepository, branchRepository);
        PatronService patronService = new PatronService(patronRepository);
        ReservationService reservationService = new ReservationService(
                bookRepository, copyRepository, patronRepository, branchRepository);
        LendingService lendingService = new LendingService(
                copyRepository, patronRepository, reservationService, 14);
        RecommendationService recommendationService = new RecommendationService(
                bookRepository, patronRepository, new PreferenceAndHistoryRecommendationStrategy());

        reservationService.addObserver(new EmailNotificationObserver());

        seedSampleData(inventoryService, patronService);

        try (Scanner scanner = new Scanner(System.in)) {
            Main app = new Main(
                    scanner,
                    inventoryService,
                    patronService,
                    reservationService,
                    lendingService,
                    recommendationService
            );
            app.run();
        }
    }

    private static void seedSampleData(InventoryService inventoryService, PatronService patronService) {
        Branch centralBranch = new Branch("Central Library", "Downtown");
        Branch eastsideBranch = new Branch("Eastside Branch", "East End");

        inventoryService.addBranch(centralBranch);
        inventoryService.addBranch(eastsideBranch);

        Book cleanCode = new Book("978-0132350884", "Clean Code",
                List.of("Robert C. Martin"), 2008, List.of("Software Engineering", "Programming"));
        Book effectiveJava = new Book("978-0134685991", "Effective Java",
                List.of("Joshua Bloch"), 2018, List.of("Java", "Programming"));
        Book cleanArch = new Book("978-0134494166", "Clean Architecture",
                List.of("Robert C. Martin"), 2017, List.of("Software Engineering", "Architecture"));

        inventoryService.addBook(cleanCode);
        inventoryService.addBook(effectiveJava);
        inventoryService.addBook(cleanArch);

        inventoryService.addBookCopy(new BookCopy(cleanCode.getIsbn(), centralBranch.getBranchId()));
        inventoryService.addBookCopy(new BookCopy(effectiveJava.getIsbn(), centralBranch.getBranchId()));
        inventoryService.addBookCopy(new BookCopy(cleanArch.getIsbn(), eastsideBranch.getBranchId()));

        patronService.addPatron("Alice", "alice@example.com", "+91 9876543210");
        patronService.addPatron("Bob", "bob@example.com", "+91 9123456789");
        patronService.addPreferredGenre("PAT-01", "Software Engineering");
        patronService.addPreferredAuthor("PAT-01", "Robert C. Martin");
    }

    private void run() {
        System.out.printf("Library Management System console started");
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = prompt("Select an option");
            try {
                switch (choice) {
                    case "1" -> runInventoryMenu();
                    case "2" -> runBranchMenu();
                    case "3" -> runPatronMenu();
                    case "4" -> runLendingMenu();
                    case "5" -> runReservationMenu();
                    case "6" -> runRecommendationMenu();
                    case "0" -> {
                        running = false;
                        System.out.println("Exiting Library Management System. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please choose 0-6.");
                }
            } catch (RuntimeException ex) {
                System.out.printf("Operation failed: {}", ex.getMessage());
                System.out.println("Error: " + ex.getMessage());
            }
        }
        System.out.printf("Library Management System console stopped");
    }

    private void printMainMenu() {
        System.out.println("\n=== Library Management System ===");
        System.out.println("1. Inventory");
        System.out.println("2. Branches");
        System.out.println("3. Patrons");
        System.out.println("4. Lending (Checkout / Return)");
        System.out.println("5. Reservations");
        System.out.println("6. Recommendations");
        System.out.println("0. Exit");
    }

    // -------------------- 1. Inventory Sub-menu --------------------

    private void runInventoryMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Inventory ---");
            System.out.println("1. Add Book");
            System.out.println("2. Update Book Metadata");
            System.out.println("3. Remove Book");
            System.out.println("4. Add Book Copy");
            System.out.println("5. Search Books");
            System.out.println("6. View Available Copies");
            System.out.println("7. View Borrowed Copies");
            System.out.println("8. View Copies at Branch");
            System.out.println("9. Transfer Copy Between Branches");
            System.out.println("0. Back to Main Menu");

            String choice = prompt("Select an option");
            try {
                switch (choice) {
                    case "1" -> handleAddBook();
                    case "2" -> handleUpdateBook();
                    case "3" -> handleRemoveBook();
                    case "4" -> handleAddBookCopy();
                    case "5" -> handleSearchBooks();
                    case "6" -> printCopies(inventoryService.getAvailableCopies(), "Available Copies");
                    case "7" -> printCopies(inventoryService.getBorrowedCopies(), "Borrowed Copies");
                    case "8" -> handleViewCopiesAtBranch();
                    case "9" -> handleTransferCopy();
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option. Please choose 0-9.");
                }
            } catch (RuntimeException ex) {
                System.out.printf("Inventory operation failed: {}", ex.getMessage());
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    // -------------------- 2. Branch Sub-menu --------------------

    private void runBranchMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Branches ---");
            System.out.println("1. Add Branch");
            System.out.println("2. View Branches");
            System.out.println("3. View Copies at Branch");
            System.out.println("0. Back to Main Menu");

            String choice = prompt("Select an option");
            try {
                switch (choice) {
                    case "1" -> handleAddBranch();
                    case "2" -> handleViewBranches();
                    case "3" -> handleViewCopiesAtBranch();
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option. Please choose 0-3.");
                }
            } catch (RuntimeException ex) {
                System.out.printf("Branch operation failed: {}", ex.getMessage());
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void handleAddBranch() {
        String name = prompt("Branch Name");
        String location = prompt("Location");
        Branch branch = new Branch(name, location);
        inventoryService.addBranch(branch);
        System.out.println("Branch added successfully. Generated ID: " + branch.getBranchId());
    }

    private void handleViewBranches() {
        List<Branch> branches = inventoryService.getAllBranches();
        System.out.println("\nBranches:");
        if (branches.isEmpty()) {
            System.out.println(" (none)");
            return;
        }
        branches.forEach(branch -> System.out.println(" - ID: " + branch.getBranchId()
                + " | Name: " + branch.getName()
                + " | Location: " + branch.getAddress()));
    }

    private void handleAddBook() {
        String isbn = prompt("ISBN");
        String title = prompt("Title");
        List<String> authors = promptList("Authors (comma-separated)");
        int year = promptInt("Publication Year");
        List<String> genres = promptList("Genres (comma-separated)");
        inventoryService.addBook(new Book(isbn, title, authors, year, genres));
        System.out.println("Book added successfully.");
    }

    private void handleUpdateBook() {
        String isbn = prompt("ISBN of book to update");
        String title = prompt("New Title");
        List<String> authors = promptList("New Authors (comma-separated)");
        int year = promptInt("New Publication Year");
        inventoryService.updateBook(isbn, title, authors, year);
        System.out.println("Book metadata updated.");
    }

    private void handleRemoveBook() {
        String isbn = prompt("ISBN of book to remove");
        inventoryService.removeBook(isbn);
        System.out.println("Book and its copies removed.");
    }

    private void handleAddBookCopy() {
        String isbn = prompt("Book ISBN");
        String branchId = prompt("Branch ID");
        BookCopy copy = new BookCopy(isbn, branchId);
        inventoryService.addBookCopy(copy);
        System.out.println("Book copy added successfully. Generated Copy ID: " + copy.getCopyId());
    }

    private void handleSearchBooks() {
        System.out.println("Search by: 1) Title  2) Author  3) ISBN");
        String mode = prompt("Select search type");
        SearchStrategy strategy = switch (mode) {
            case "1" -> new TitleSearchStrategy();
            case "2" -> new AuthorSearchStrategy();
            case "3" -> new IsbnSearchStrategy();
            default -> throw new IllegalArgumentException("Invalid search type: " + mode);
        };
        String query = prompt("Search query");
        List<Book> results = inventoryService.searchBooks(strategy, query);
        if (results.isEmpty()) {
            System.out.println("No books matched '" + query + "'.");
        } else {
            System.out.println("Matching books:");
            results.forEach(book -> System.out.println(" - " + book.getTitle()
                    + " | ISBN: " + book.getIsbn()
                    + " | Authors: " + book.getAuthors()));
        }
    }

    private void handleViewCopiesAtBranch() {
        String branchId = prompt("Branch ID");
        printCopies(inventoryService.getCopiesAtBranch(branchId), "Copies at " + branchId);
    }

    private void handleTransferCopy() {
        System.out.println("1) Start Transfer (mark IN_TRANSIT)  2) Complete Transfer");
        String step = prompt("Select step");
        String copyId = prompt("Copy ID");
        if ("1".equals(step)) {
            String targetBranchId = prompt("Target Branch ID");
            inventoryService.startBranchTransfer(copyId, targetBranchId);
            System.out.println("Copy marked IN_TRANSIT to " + targetBranchId);
        } else if ("2".equals(step)) {
            BookCopyStatus status = BookCopyStatus.valueOf(
                    prompt("Arrival status (AVAILABLE / RESERVED)").toUpperCase());
            inventoryService.completeBranchTransfer(copyId, status);
            System.out.println("Transfer completed with status " + status);
        } else {
            System.out.println("Invalid transfer option.");
        }
    }

    private void printCopies(List<BookCopy> copies, String heading) {
        System.out.println("\n" + heading + ":");
        if (copies.isEmpty()) {
            System.out.println(" (none)");
            return;
        }
        copies.forEach(copy -> System.out.println(" - Copy: " + copy.getCopyId()
                + " | ISBN: " + copy.getIsbn()
                + " | Branch: " + copy.getBranchId()
                + " | Status: " + copy.getStatus()));
    }

    // -------------------- 3. Patron Sub-menu --------------------

    private void runPatronMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Patrons ---");
            System.out.println("1. Add New Patron");
            System.out.println("2. Update Patron Email");
            System.out.println("3. Update Patron Phone Number");
            System.out.println("4. Update Patron Email & Phone");
            System.out.println("5. Manage Preferences (Genres / Authors)");
            System.out.println("6. View Patron Details & Borrowing History");
            System.out.println("7. List All Patrons");
            System.out.println("0. Back to Main Menu");

            String choice = prompt("Select an option");
            try {
                switch (choice) {
                    case "1" -> handleAddPatron();
                    case "2" -> handleUpdatePatronEmail();
                    case "3" -> handleUpdatePatronPhone();
                    case "4" -> handleUpdatePatronContactInfo();
                    case "5" -> handleManagePreferences();
                    case "6" -> handleViewPatronHistory();
                    case "7" -> handleListAllPatrons();
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option. Please choose 0-7.");
                }
            } catch (RuntimeException ex) {
                System.out.printf("Patron operation failed: {}", ex.getMessage());
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void handleAddPatron() {
        String name = prompt("Full Name (immutable)");
        String email = prompt("Email");
        String phone = prompt("Phone Number");
        Patron patron = patronService.addPatron(name, email, phone);
        System.out.println("Added patron: " + patron);
    }

    private void handleUpdatePatronEmail() {
        String id = prompt("Patron ID");
        String email = prompt("New Email");
        patronService.updatePatronEmail(id, email);
        System.out.println("Patron email updated.");
    }

    private void handleUpdatePatronPhone() {
        String id = prompt("Patron ID");
        String phone = prompt("New Phone Number");
        patronService.updatePatronPhoneNumber(id, phone);
        System.out.println("Patron phone number updated.");
    }

    private void handleUpdatePatronContactInfo() {
        String id = prompt("Patron ID");
        String email = prompt("New Email");
        String phone = prompt("New Phone Number");
        patronService.updatePatronContactInfo(id, email, phone);
        System.out.println("Patron contact info updated.");
    }

    private void handleManagePreferences() {
        String id = prompt("Patron ID");
        System.out.println("1) Add Genre  2) Remove Genre  3) Add Author  4) Remove Author");
        String action = prompt("Select action");
        String value = prompt("Value");
        switch (action) {
            case "1" -> patronService.addPreferredGenre(id, value);
            case "2" -> patronService.removePreferredGenre(id, value);
            case "3" -> patronService.addPreferredAuthor(id, value);
            case "4" -> patronService.removePreferredAuthor(id, value);
            default -> throw new IllegalArgumentException("Invalid preference action: " + action);
        }
        System.out.println("Preferences updated.");
    }

    private void handleViewPatronHistory() {
        String id = prompt("Patron ID");
        Patron patron = patronService.getPatron(id);
        System.out.println(patron);
        System.out.println("Preferred Genres: " + patron.getPreferredGenres());
        System.out.println("Preferred Authors: " + patron.getPreferredAuthors());
        List<LoanRecord> history = patronService.getBorrowingHistory(id);
        System.out.println("Borrowing History:");
        if (history.isEmpty()) {
            System.out.println(" (no loans yet)");
        } else {
            history.forEach(record -> System.out.println(" - " + record.getLoanId()
                    + " | Copy: " + record.getCopyId()
                    + " | ISBN: " + record.getIsbn()
                    + " | Borrowed: " + record.getCheckoutDate()
                    + " | Due: " + record.getDueDate()
                    + " | Returned: " + record.getReturnDate()));
        }
    }

    private void handleListAllPatrons() {
        List<Patron> patrons = patronService.getAllPatrons();
        if (patrons.isEmpty()) {
            System.out.println("No patrons registered.");
            return;
        }
        patrons.forEach(p -> System.out.println(" - " + p));
    }

    // -------------------- 4. Lending Sub-menu --------------------

    private void runLendingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Lending ---");
            System.out.println("1. Checkout Copy");
            System.out.println("2. Return Copy");
            System.out.println("0. Back to Main Menu");

            String choice = prompt("Select an option");
            try {
                switch (choice) {
                    case "1" -> {
                        String copyId = prompt("Copy ID");
                        String patronId = prompt("Patron ID");
                        LoanRecord record = lendingService.checkoutCopy(copyId, patronId, LocalDate.now());
                        System.out.println("Checked out: " + record.getLoanId()
                                + " (due " + record.getDueDate() + ")");
                    }
                    case "2" -> {
                        String copyId = prompt("Copy ID");
                        LoanRecord record = lendingService.returnCopy(copyId, LocalDate.now());
                        System.out.println("Returned loan: " + record.getLoanId());
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option. Please choose 0-2.");
                }
            } catch (RuntimeException ex) {
                System.out.printf("Lending operation failed: {}", ex.getMessage());
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    // -------------------- 5. Reservation Sub-menu --------------------

    private void runReservationMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Reservations ---");
            System.out.println("1. Place Reservation");
            System.out.println("2. Peek Next Reservation for ISBN");
            System.out.println("0. Back to Main Menu");

            String choice = prompt("Select an option");
            try {
                switch (choice) {
                    case "1" -> {
                        String isbn = prompt("ISBN");
                        String patronId = prompt("Patron ID");
                        String branchId = prompt("Pickup Branch ID");
                        Reservation reservation = reservationService.placeReservation(isbn, patronId, branchId);
                        System.out.println("Reservation placed: " + reservation.getReservationId());
                    }
                    case "2" -> {
                        String isbn = prompt("ISBN");
                        reservationService.peekNextReservation(isbn).ifPresentOrElse(
                                r -> System.out.println("Next in queue: " + r.getReservationId()
                                        + " | Patron: " + r.getPatronId()
                                        + " | Branch: " + r.getBranchId()),
                                () -> System.out.println("No pending reservations for ISBN " + isbn)
                        );
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option. Please choose 0-2.");
                }
            } catch (RuntimeException ex) {
                System.out.printf("Reservation operation failed: {}", ex.getMessage());
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    // -------------------- 6. Recommendation Sub-menu --------------------

    private void runRecommendationMenu() {
        String patronId = prompt("Patron ID");
        int limit = promptInt("Max recommendations");
        List<Book> recommendations = recommendationService.recommendBooksForPatron(patronId, limit);
        if (recommendations.isEmpty()) {
            System.out.println("No recommendations available yet for " + patronId + ".");
        } else {
            System.out.println("Recommended books:");
            recommendations.forEach(book -> System.out.println(" - " + book.getTitle()
                    + " | Authors: " + book.getAuthors()
                    + " | Genres: " + book.getGenres()));
        }
    }

    // -------------------- Input Helpers --------------------

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    private int promptInt(String label) {
        while (true) {
            String raw = prompt(label);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private List<String> promptList(String label) {
        String raw = prompt(label);
        if (raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }
}