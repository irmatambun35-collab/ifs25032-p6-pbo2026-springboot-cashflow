package org.delcom.ifs25032springbootcashflow.adapter.ai;

import org.delcom.ifs25032springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25032springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25032springbootcashflow.domain.repository.IFinanceAiService;
import java.util.List;

/** Stub deterministik untuk unit test (tanpa jaringan). */
public class InMemoryFinanceAiService implements IFinanceAiService {
    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) {
        return List.of(new AiGeneratedTransaction("Gaji", 5_000_000, TransactionType.INCOME),
                new AiGeneratedTransaction("Makan siang", 25_000, TransactionType.EXPENSE));
    }
}
