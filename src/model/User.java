package model;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

/**
 * Represents a bank customer.
 * Thread-safe implementation using the Monitor Pattern.
 */
public class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String accountNumber;
    private final String pinHash;
    private final String pinSalt;

    // Balance and transaction history must be protected as they are shared across threads
    private BigDecimal balance;
    private final LinkedList<String> transactions;

    public User(String name, String accountNumber, String pin) {
        this.name = name;
        this.accountNumber = accountNumber;

        // Secure PIN generation
        byte[] saltBytes = generateSalt();
        this.pinSalt = Base64.getEncoder().encodeToString(saltBytes);
        this.pinHash = hashPin(pin, saltBytes);

        this.balance = BigDecimal.ZERO;
        this.transactions = new LinkedList<>();

        // Synchronization is not needed inside the constructor (object is not yet shared)
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        transactions.addFirst("[" + sdf.format(new Date()) + "] Account created.");
    }

    /**
     * Thread-safe Deposit.
     */
    public synchronized void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        this.balance = this.balance.add(amount);
        addTransaction(String.format("Deposit: +%.2f", amount));
    }

    /**
     * Thread-safe Withdraw.
     * Includes balance check to prevent overdraft.
     */
    public synchronized void withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdraw amount must be positive.");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance!");
        }
        this.balance = this.balance.subtract(amount);
        addTransaction(String.format("Withdraw: -%.2f", amount));
    }

    /**
     * Log addition must also be synchronized because LinkedList is not thread-safe.
     */
    public synchronized void addTransaction(String message) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        transactions.addFirst("[" + sdf.format(new Date()) + "] " + message);
    }

    /**
     * Reading must also be synchronized to prevent Dirty Reads.
     */
    public synchronized BigDecimal getBalance() {
        return balance;
    }

    /**
     * CRITICAL: We return a COPY of the list, not the live reference.
     * This prevents ConcurrentModificationException if the UI iterates over the list
     * while a background thread adds a new transaction.
     */
    public synchronized List<String> getTransactions() {
        return new ArrayList<>(this.transactions);
    }

    // --- Getters (Synchronization not needed for immutable fields) ---
    public String getName() { return name; }
    public String getAccountNumber() { return accountNumber; }

    // --- Security / PIN Methods ---

    public boolean checkPin(String inputPin) {
        byte[] saltBytes = Base64.getDecoder().decode(this.pinSalt);
        String hashed = hashPin(inputPin, saltBytes);
        return this.pinHash.equals(hashed);
    }

    private static byte[] generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static String hashPin(String pinPlain, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hashed = md.digest(pinPlain.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hash algorithm not found", e);
        }
    }

    @Override
    public String toString() {
        return name + " (" + accountNumber + ")";
    }
}