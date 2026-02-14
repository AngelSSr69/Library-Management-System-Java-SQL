package com.library.app;

import com.library.dao.LibraryDao;
import com.library.db.Db;

import java.util.Scanner;


public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
            System.out.println("\nLibrary Management System");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Register Member");
            System.out.println("4. Borrow Book");
            System.out.println("5. Return Book");
            System.out.println("6. Search Book");
            System.out.println("7. Delete Book");
            System.out.println("8. View Active Loans");
            System.out.println("9. Exit");

            int choice = getIntInput("Choose an option: ");

            switch (choice) {
                case 1 -> addBook();
                case 2 -> viewBooks();
                case 3 -> registerMember();
                case 4 -> borrowBook();
                case 5 -> returnBook();
                case 6 -> searchBook();
                case 7 -> deleteBook();
                case 8 -> viewActiveLoans();
                case 9 -> {
                    System.out.println("Exiting System...");
                    scanner.close();
                    System.exit(0);
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void addBook() {
        System.out.print("Title: ");
        String title = scanner.nextLine();

        System.out.print("Author: ");
        String author = scanner.nextLine();

        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();

        int year = getIntInput("Published Year: ");

        dao.addBook(title, author, isbn, year);
    }

    private static final LibraryDao dao = new LibraryDao();

    private static void viewBooks() {
        dao.displayAllBooks();
    }

    private static void registerMember() {
        System.out.print("First Name: ");
        String first = scanner.nextLine();

        System.out.print("Last Name: ");
        String last = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        dao.registerMember(first, last, email);
    }

    private static void borrowBook() {
        int memberId = getIntInput("Member ID: ");
        int bookId = getIntInput("Book ID: ");

        dao.borrowBook(memberId, bookId);
    }

    private static void returnBook() {
        int loanId = getIntInput("Loan ID: ");
        dao.returnBook(loanId);
    }

    private static void searchBook() {
        System.out.print("Enter book title to search: ");
        String title = scanner.nextLine();
        dao.searchBook(title);
    }

    private static void deleteBook() {
        int id = getIntInput("Enter Book ID to delete: ");

        System.out.print("Are you sure you want to delete book ID " + id + "? (yes/no): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            dao.deleteBook(id);
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                scanner.nextLine();
                return value;
            } else {
                System.out.println("Invalid input! Please enter a valid whole number.");
                scanner.nextLine();
            }
        }
    }

    private static void viewActiveLoans() {
        dao.displayActiveLoans();
    }

}
