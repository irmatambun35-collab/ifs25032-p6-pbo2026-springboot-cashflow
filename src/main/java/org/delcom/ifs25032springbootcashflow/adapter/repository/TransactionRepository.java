package org.delcom.ifs25032springbootcashflow.adapter.repository;

import org.delcom.ifs25032springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25032springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25032springbootcashflow.domain.repository.ITransactionRepository;
import java.util.List;

public class TransactionRepository extends InMemoryRepository<Transaction> implements ITransactionRepository {
    @Override protected int idOf(Transaction t) { return t.id(); }
    @Override protected Transaction withId(Transaction t, int id) { return t.withId(id); }

    @Override
    public synchronized List<Transaction> findByUserId(int userId) {
        return store.values().stream().filter(t -> t.userId() == userId)
                .sorted(SortOption.NEWEST_FIRST.comparator()).toList();
    }
}
