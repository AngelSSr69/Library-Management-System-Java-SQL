package com.library.dao;

import com.library.db.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;


public class LibraryDao {
    public void addBook(String title, String author, String isbn, int year) {
        String sql = "INSERT INTO books (title, author, isbn, published_year) VALUES (?, ?, ?, ?)";

        try (Connection conn = Db.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setString(3, isbn);
            stmt.setInt(4, year);

            stmt.executeUpdate();
            System.out.println("Book added to database successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void displayAllBooks() {
        String sql = "SELECT book_id, title, author, available FROM books";
        try (Connection conn = Db.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("book_id") + " | " +
                                rs.getString("title") + " | " +
                                rs.getString("author") + " | Available: " +
                                rs.getBoolean("available")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void registerMember(String firstName, String lastName, String email) {
        String sql = "INSERT INTO members (first_name, last_name, email) VALUES (?, ?, ?)";
        try (Connection conn = Db.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, email);
            stmt.executeUpdate();
            System.out.println("Member registered successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void borrowBook(int memberId, int bookId) {
        String checkSql = "SELECT available FROM books WHERE book_id = ?";
        String loanSql = "INSERT INTO loans (member_id, book_id) VALUES (?, ?)";
        String updateSql = "UPDATE books SET available = false WHERE book_id = ?";

        try (Connection conn = Db.connect()) {
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    boolean isAvailable = rs.getBoolean("available");
                    if (!isAvailable) {
                        System.out.println("Error: Book is already borrowed.");
                        return;
                    }
                } else {
                    System.out.println("Error: Book ID " + bookId + " not found.");
                    return;
                }
            }

            try {
                conn.setAutoCommit(false);

                try (PreparedStatement loanStmt = conn.prepareStatement(loanSql);
                     PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

                    loanStmt.setInt(1, memberId);
                    loanStmt.setInt(2, bookId);
                    loanStmt.executeUpdate();

                    updateStmt.setInt(1, bookId);
                    updateStmt.executeUpdate();

                    conn.commit();
                    System.out.println("Book borrowed successfully!");
                }
            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void returnBook(int loanId) {
        String updateLoan = "UPDATE loans SET return_date = CURRENT_DATE WHERE loan_id = ?";
        String updateBook = """
        UPDATE books 
        SET available = true 
        WHERE book_id = (SELECT book_id FROM loans WHERE loan_id = ?)
        """;

        try (Connection conn = Db.connect()) {
            try {
                conn.setAutoCommit(false);

                try (PreparedStatement loanStmt = conn.prepareStatement(updateLoan);
                     PreparedStatement bookStmt = conn.prepareStatement(updateBook)) {

                    loanStmt.setInt(1, loanId);
                    loanStmt.executeUpdate();

                    bookStmt.setInt(1, loanId);
                    bookStmt.executeUpdate();

                    conn.commit();
                    System.out.println("Book returned successfully!");
                }
            } catch (Exception e) {
                conn.rollback();
                System.err.println("Transaction failed. Book return rolled back.");
                e.printStackTrace();
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void searchBook(String title) {
        String sql = "SELECT * FROM books WHERE title ILIKE ?";

        try (Connection conn = Db.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + title + "%");
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n--- Search Results ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(rs.getInt("book_id") + " | " + rs.getString("title") + " | " + rs.getString("author"));
            }
            if (!found) System.out.println("No books found with that title.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteBook(int bookId) {
        String sql = "DELETE FROM books WHERE book_id = ?";

        try (Connection conn = Db.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            int rowsDeleted = stmt.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("Book deleted successfully!");
            } else {
                System.out.println("No book found with ID: " + bookId);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void displayActiveLoans() {
        String sql = """
        SELECT l.loan_id, m.first_name, m.last_name, b.title, l.loan_date
        FROM loans l
        JOIN members m ON l.member_id = m.member_id
        JOIN books b ON l.book_id = b.book_id
        WHERE l.return_date IS NULL
        """;
        try (Connection conn = Db.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- Active Loans ---");
            while (rs.next()) {
                System.out.println(
                        rs.getInt("loan_id") + " | " +
                                rs.getString("first_name") + " " + rs.getString("last_name") +
                                " borrowed \"" + rs.getString("title") + "\""
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
