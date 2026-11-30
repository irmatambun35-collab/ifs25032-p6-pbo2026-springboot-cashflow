package org.delcom.ifs25032springbootcashflow.usecase;

import org.delcom.ifs25032springbootcashflow.domain.entity.*;
import org.delcom.ifs25032springbootcashflow.domain.exception.*;
import org.delcom.ifs25032springbootcashflow.domain.repository.ITransactionRepository;
import java.time.LocalDateTime;
import java.util.List;

public class FinanceUseCase {
    public record Summary(int count, long income, long expense) {
        public long balance() { return income - expense; }
    }

    private final ITransactionRepository repo;

    public FinanceUseCase(ITransactionRepository repo) { this.repo = repo; }

    public static long parseAmount(String text) throws ValidationException {
        String t = text == null ? "" : text.strip();
        if (t.isEmpty()) throw new ValidationException("Jumlah wajib diisi");
        long v;
        try {
            v = Long.parseLong(t);
        } catch (NumberFormatException e) {
            throw new ValidationException("Jumlah harus berupa angka bulat positif");
        }
        if (v <= 0) throw new ValidationException("Jumlah harus lebih dari 0");
        return v;
    }

    public Transaction add(int userId, String description, String amountText, TransactionType type,
                           String proofPath) throws DomainException {
        return add(userId, description, parseAmount(amountText), type, proofPath);
    }

    public Transaction add(int userId, String description, long amount, TransactionType type,
                           String proofPath) throws DomainException {
        if (userId <= 0) throw new ValidationException("ID pengguna tidak valid");
        if (description == null || description.isBlank()) throw new ValidationException("Keterangan wajib diisi");
        if (amount <= 0) throw new ValidationException("Jumlah harus lebih dari 0");
        if (type == null) throw new ValidationException("Tipe transaksi wajib dipilih");
        return repo.save(new Transaction(0, userId, description.strip(), amount, type, proofPath,
                LocalDateTime.now()));
    }

    public void delete(int userId, int transactionId) throws DomainException {
        if (transactionId <= 0) throw new ValidationException("ID transaksi tidak valid");
        Transaction t = repo.findById(transactionId)
                .orElseThrow(() -> new EntityNotFoundException("Transaksi", transactionId));
        if (t.userId() != userId) throw new ValidationException("Transaksi bukan milik Anda");
        repo.deleteById(transactionId);
    }

    public List<Transaction> listTransactions(int userId) {
        return listTransactions(userId, null, TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);
    }

    public List<Transaction> listTransactions(int userId, String keyword, TransactionTypeFilter filter,
                                              SortOption sort) {
        String k = keyword == null ? "" : keyword.strip().toLowerCase();
        TransactionTypeFilter f = filter == null ? TransactionTypeFilter.ALL : filter;
        SortOption s = sort == null ? SortOption.NEWEST_FIRST : sort;
        return repo.findByUserId(userId).stream()
                .filter(f::matches)
                .filter(t -> k.isEmpty() || t.description().toLowerCase().contains(k))
                .sorted(s.comparator())
                .toList();
    }

    public Summary summary(int userId) {
        List<Transaction> all = repo.findByUserId(userId);
        long in = all.stream().filter(t -> t.type() == TransactionType.INCOME).mapToLong(Transaction::amount).sum();
        long out = all.stream().filter(t -> t.type() == TransactionType.EXPENSE).mapToLong(Transaction::amount).sum();
        return new Summary(all.size(), in, out);
    }

    public long getBalance(int userId) { return summary(userId).balance(); }
}
