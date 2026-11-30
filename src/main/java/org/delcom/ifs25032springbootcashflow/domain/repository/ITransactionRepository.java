package org.delcom.ifs25032springbootcashflow.domain.repository;

import org.delcom.ifs25032springbootcashflow.domain.entity.Transaction;
import java.util.List;

public interface ITransactionRepository extends IRepository<Transaction, Integer> {
    /** Urut terbaru di atas. */
    List<Transaction> findByUserId(int userId);
}
