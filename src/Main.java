import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        Librarian librarian = new Librarian("LIB001", "Mr.M.Sakthivel");
        Library library = new Library("LibraTrack College Library", librarian);
        library.loadSampleData();

        System.out.println("============================================================");
        System.out.println("  Welcome to " + library.getLibraryName());
        System.out.println("  Operator: " + library.getLibrarian());
        System.out.println("  Sample books and members loaded successfully.");
        System.out.println("============================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readMenuChoice("Select an option (0-10): ");
            System.out.println();

            switch (choice) {
                case 1 -> handleAddBook(library);
                case 2 -> handleRegisterMember(library);
                case 3 -> handleSearchBooks(library);
                case 4 -> handleIssueBook(library);
                case 5 -> handleReturnBook(library);
                case 6 -> handleViewMemberLoans(library);
                case 7 -> handleViewOverdueBooks(library);
                case 8 -> handleInventorySummary(library);
                case 9 -> handleListAll(library);
                case 10 -> handleShowPolicy(library);
                case 0 -> {
                    System.out.println("Exiting LibraTrack. Goodbye!");
                    running = false;
                }
                default -> System.out.println("[Error] Please enter a number between 0 and 10.");
            }
        }
        SCANNER.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("------------------------- MENU -------------------------");
        System.out.println("1.  Add a Book");
        System.out.println("2.  Register a Member");
        System.out.println("3.  Search Books (by ID, Title, or Author)");
        System.out.println("4.  Issue a Book");
        System.out.println("5.  Return a Book");
        System.out.println("6.  View Books Issued to a Member");
        System.out.println("7.  View Overdue Books");
        System.out.println("8.  View Inventory Summary");
        System.out.println("9.  List All Books and Members");
        System.out.println("10. View Borrowing Policy");
        System.out.println("0.  Exit");
        System.out.println("--------------------------------------------------------");
    }

    private static void handleAddBook(Library library) {
        System.out.println("--- Add a New Book ---");
        try {
            String bookId = readNonBlank("Book ID: ");
            String title = readNonBlank("Title: ");
            String author = readNonBlank("Author: ");
            String category = readNonBlank("Category: ");
            int copies = readPositiveInt("Total copies: ");

            Book book = new Book(bookId, title, author, category, copies);
            library.addBook(book);
            System.out.println("[Success] Added book: " + book);
        } catch (DuplicateIdException | IllegalArgumentException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static void handleRegisterMember(Library library) {
        System.out.println("--- Register a New Member ---");
        try {
            String memberId = readNonBlank("Member ID: ");
            String name = readNonBlank("Member Name: ");
            String typeInput = readNonBlank("Member Type (1 = Student, 2 = Faculty): ");

            Member member;
            if (typeInput.equals("1") || typeInput.equalsIgnoreCase("student")) {
                member = new StudentMember(memberId, name);
            } else if (typeInput.equals("2") || typeInput.equalsIgnoreCase("faculty")) {
                member = new FacultyMember(memberId, name);
            } else {
                System.out.println("[Error] Invalid member type. Enter 1/Student or 2/Faculty.");
                return;
            }

            library.registerMember(member);
            System.out.println("[Success] Registered member: " + member);
        } catch (DuplicateIdException | IllegalArgumentException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static void handleSearchBooks(Library library) {
        System.out.println("--- Search Books ---");
        try {
            String query = readNonBlank("Enter Book ID, Title, or Author keyword: ");
            List<Book> results = library.searchBooks(query);
            if (results.isEmpty()) {
                System.out.println("No books found matching '" + query + "'.");
            } else {
                System.out.println("Found " + results.size() + " matching book(s):");
                for (Book book : results) {
                    System.out.println("  " + book);
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static void handleIssueBook(Library library) {
        System.out.println("--- Issue a Book ---");
        try {
            String bookId = readNonBlank("Book ID: ");
            String memberId = readNonBlank("Member ID: ");
            LocalDate issueDate = readDateOrToday("Issue date (yyyy-MM-dd) [Enter for today]: ");

            Loan loan = library.issueBook(bookId, memberId, issueDate);
            System.out.println("[Success] Book issued successfully!");
            System.out.println("  Loan ID    : " + loan.getLoanId());
            System.out.println("  Book       : " + loan.getBook().getTitle() + " (" + loan.getBook().getBookId() + ")");
            System.out.println("  Member     : " + loan.getMember().getName() + " (" + loan.getMember().getMemberType() + ")");
            System.out.println("  Issue Date : " + loan.getIssueDate());
            System.out.println("  Due Date   : " + loan.getDueDate());
            System.out.println("  Issued By  : " + loan.getIssuedBy());
            System.out.println("  Remaining  : " + loan.getBook().getAvailableCopies() + "/" + loan.getBook().getTotalCopies());
        } catch (BookNotFoundException | MemberNotFoundException | BookUnavailableException
                 | BorrowingLimitReachedException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static void handleReturnBook(Library library) {
        System.out.println("--- Return a Book ---");
        try {
            String bookId = readNonBlank("Book ID: ");
            String memberId = readNonBlank("Member ID: ");
            LocalDate returnDate = readDateOrToday("Return date (yyyy-MM-dd) [Enter for today]: ");

            Loan returnedLoan = library.returnBook(bookId, memberId, returnDate);
            long overdueDays = returnedLoan.getOverdueDays(returnDate);
            System.out.println("[Success] Book returned successfully!");
            System.out.println("  Loan ID      : " + returnedLoan.getLoanId());
            System.out.println("  Book         : " + returnedLoan.getBook().getTitle());
            System.out.println("  Issue Date   : " + returnedLoan.getIssueDate());
            System.out.println("  Due Date     : " + returnedLoan.getDueDate());
            System.out.println("  Return Date  : " + returnedLoan.getReturnDate());
            System.out.println("  Overdue Days : " + overdueDays);
            System.out.printf("  Fine Amount  : Rs %.2f (Rate: Rs %.2f/day)%n",
                    returnedLoan.getFineAmount(), returnedLoan.getMember().getFinePerDay());
            System.out.println("  Available    : " + returnedLoan.getBook().getAvailableCopies()
                    + "/" + returnedLoan.getBook().getTotalCopies());
        } catch (BookNotFoundException | MemberNotFoundException | InvalidReturnException
                 | IllegalArgumentException | IllegalStateException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static void handleViewMemberLoans(Library library) {
        System.out.println("--- Books Issued to a Member ---");
        try {
            String memberId = readNonBlank("Member ID: ");
            Member member = library.findMemberById(memberId);
            List<Loan> loans = library.getLoansForMember(memberId);

            System.out.println("Member: " + member);
            if (loans.isEmpty()) {
                System.out.println("No books are currently issued to this member.");
            } else {
                for (Loan loan : loans) {
                    System.out.println("  " + loan);
                }
            }
        } catch (MemberNotFoundException | IllegalArgumentException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private static void handleViewOverdueBooks(Library library) {
        System.out.println("--- Overdue Books ---");
        LocalDate referenceDate = readDateOrToday("Check overdue as of (yyyy-MM-dd) [Enter for today]: ");
        List<Loan> overdueLoans = library.getOverdueLoans(referenceDate);

        if (overdueLoans.isEmpty()) {
            System.out.println("No overdue books as of " + referenceDate + ".");
        } else {
            System.out.println("Overdue books as of " + referenceDate + " (" + overdueLoans.size() + "):");
            for (Loan loan : overdueLoans) {
                long days = loan.getOverdueDays(referenceDate);
                double fine = loan.calculateFine(referenceDate);
                System.out.printf("  %s | Overdue: %d day(s) | Accrued Fine: Rs %.2f%n", loan, days, fine);
            }
        }
    }

    private static void handleInventorySummary(Library library) {
        System.out.println("--- Inventory Summary ---");
        System.out.println(library.getInventorySummary());
    }

    private static void handleListAll(Library library) {
        System.out.println("--- All Books ---");
        for (Book book : library.getAllBooks()) {
            System.out.println("  " + book);
        }
        System.out.println();
        System.out.println("--- All Members ---");
        for (Member member : library.getAllMembers()) {
            System.out.println("  " + member);
        }
    }

    private static void handleShowPolicy(Library library) {
        System.out.println("--- Borrowing Policy ---");
        System.out.println(library.getBorrowingPolicy());
    }

    // Input helper methods with validation so invalid input never crashes the program

    private static int readMenuChoice(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLineSafe();
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("[Error] Invalid input. Please enter a whole number.");
            }
        }
    }

    private static String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLineSafe().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[Error] This field cannot be blank. Please try again.");
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLineSafe().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 1) {
                    return value;
                }
                System.out.println("[Error] Please enter a positive number (at least 1).");
            } catch (NumberFormatException e) {
                System.out.println("[Error] Invalid number. Please enter digits only.");
            }
        }
    }

    private static LocalDate readDateOrToday(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLineSafe().trim();
            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(input, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("[Error] Invalid date. Use format yyyy-MM-dd (e.g., 2026-12-22) or press Enter for today.");
            }
        }
    }

    private static String readLineSafe() {
        if (!SCANNER.hasNextLine()) {
            throw new IllegalStateException("Input stream ended unexpectedly.");
        }
        return SCANNER.nextLine();
    }
}
