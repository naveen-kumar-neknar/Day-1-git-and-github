package com.day2;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

interface LedgerOperations {
    void registerCustomer(int id, String name);
    Optional<TransactionManager.Customer> findCustomer(int id);
    void addTransaction(int customerId, int txId, LocalDate date, String type, BigDecimal amount);
    List<TransactionManager.Transaction> getHistory(int customerId);
    BigDecimal netBalance(List<TransactionManager.Transaction> list);
}

public class TransactionManager implements LedgerOperations {
    record Customer(int id, String name) {
        Customer {
            if (id <= 0 || name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Valid ID and name are required.");
            }
            name = name.trim();
        }
    }

    record Transaction(int id, int customerId, String type, BigDecimal amount, LocalDate date) {
        Transaction {
            if (id <= 0 || customerId <= 0) {
                throw new IllegalArgumentException("IDs must be positive.");
            }
            if (type == null || (!type.equalsIgnoreCase("CREDIT") && !type.equalsIgnoreCase("DEBIT"))) {
                throw new IllegalArgumentException("Type must be CREDIT or DEBIT.");
            }
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || amount.stripTrailingZeros().scale() > 2) {
                throw new IllegalArgumentException("Amount must be positive with at most 2 decimals.");
            }
            if (date == null || date.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Date cannot be null or in the future.");
            }
            type = type.toUpperCase();
            amount = amount.setScale(2);
        }
    }

    private final Map<Integer, Customer> customers = new HashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final Set<Integer> txIds = new HashSet<>();

    @Override
    public void registerCustomer(int id, String name) {
        if (customers.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate customer ID: " + id);
        }
        customers.put(id, new Customer(id, name));
    }

    @Override
    public Optional<Customer> findCustomer(int id) {
        return Optional.ofNullable(customers.get(id));
    }

    @Override
    public void addTransaction(int customerId, int txId, LocalDate date, String type, BigDecimal amount) {
        findCustomer(customerId).orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        Transaction tx = new Transaction(txId, customerId, type, amount, date);
        if (!txIds.add(txId)) {
            throw new IllegalArgumentException("Duplicate transaction ID: " + txId);
        }
        transactions.add(tx);
    }

    @Override
    public List<Transaction> getHistory(int customerId) {
        findCustomer(customerId).orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        return transactions.stream().filter(t -> t.customerId() == customerId).toList();
    }

    @Override
    public BigDecimal netBalance(List<Transaction> list) {
        return list.stream()
                .map(t -> t.type().equals("CREDIT") ? t.amount() : t.amount().negate())
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public static void main(String[] args) {
        TransactionManager app = new TransactionManager();
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n1.Register  2.List  3.Add Transaction  4.History  5.Total Net  0.Exit");
            if (!sc.hasNextLine()) break;
            String ch = sc.nextLine().trim();
            if (ch.equals("0")) break;
            try {
                if (ch.equals("1")) {
                    System.out.print("Customer ID & Name: ");
                    app.registerCustomer(Integer.parseInt(sc.nextLine().trim()), sc.nextLine());
                    System.out.println("Registered.");
                } else if (ch.equals("2")) {
                    app.customers.values().forEach(c -> System.out.println(c.id() + " - " + c.name()));
                } else if (ch.equals("3")) {
                    System.out.print("CustomerID, TxID, Date(YYYY-MM-DD), Type, Amount: ");
                    int cid = Integer.parseInt(sc.nextLine().trim());
                    int tid = Integer.parseInt(sc.nextLine().trim());
                    LocalDate date = LocalDate.parse(sc.nextLine().trim());
                    String type = sc.nextLine().trim();
                    BigDecimal amt = new BigDecimal(sc.nextLine().trim());
                    app.addTransaction(cid, tid, date, type, amt);
                    System.out.println("Recorded.");
                } else if (ch.equals("4")) {
                    System.out.print("Customer ID: ");
                    List<Transaction> list = app.getHistory(Integer.parseInt(sc.nextLine().trim()));
                    list.forEach(t -> System.out.println("#" + t.id() + " " + t.date() + " " + t.type() + " " + t.amount()));
                    System.out.println("Net: " + app.netBalance(list));
                } else if (ch.equals("5")) {
                    System.out.println("Total Net: " + app.netBalance(app.transactions));
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}