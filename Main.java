package com.example.expensetracker;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Scanner;


public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static  final ExpenseDAO dao = new ExpenseDAO();

    public static void main(String[] args) {
        System.out.println("=== Expense Tracker ===");
        DBHelper.initDatabase();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addExpense();
                    case "2" -> listExpenses();
                    case "3" -> deleteExpense();
                    case "4" -> monthlySummary();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Unknown option.");
                }
            } catch (SQLException ex) {
                System.err.println("DB error: " + ex.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\nChoose:");
        System.out.println("1) Add expense");
        System.out.println("2) List expenses");
        System.out.println("3) Delete expense (by id)");
        System.out.println("4) Show this month's total");
        System.out.println("0) Exit");
        System.out.print("> ");
    }

    private static void addExpense() throws SQLException {
        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();
        System.out.print("Amount: ");
        double amt = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Date (YYYY-MM-DD), leave empty for today: ");
        String dateIn = scanner.nextLine().trim();
        LocalDate date = dateIn.isEmpty() ? LocalDate.now() : LocalDate.parse(dateIn);
        System.out.print("Category (optional): ");
        String cat = scanner.nextLine().trim();
        if (cat.isEmpty()) cat = null;
        Expense e = new Expense(desc, amt, date, cat);
        dao.addExpense(e);
        System.out.println("Added: " + e);
    }

    private static void listExpenses() throws SQLException {
        List<Expense> list = dao.listAll();
        if (list.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        for (Expense e : list) {
            System.out.println(e.toString());
        }
    }

    private static void deleteExpense() throws SQLException {
        System.out.print("Enter id to delete: ");
        long id = Long.parseLong(scanner.nextLine().trim());
        boolean ok = dao.deleteById(id);
        System.out.println(ok ? "Deleted." : "No row with id " + id);
    }

    private static void monthlySummary() throws SQLException {
        YearMonth ym = YearMonth.now();
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        double total = dao.totalBetween(start, end);
        System.out.printf("Total for %s: ₹%.2f%n", ym.toString(), total);
    }
}
