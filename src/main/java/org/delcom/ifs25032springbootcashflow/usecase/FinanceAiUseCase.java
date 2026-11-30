package org.delcom.ifs25032springbootcashflow.usecase;

import org.delcom.ifs25032springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25032springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25032springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25032springbootcashflow.domain.repository.IFinanceAiService;
import java.util.List;

public class FinanceAiUseCase {
    private final IFinanceAiService ai;
    private final FinanceUseCase finance;

    public FinanceAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        this.ai = ai;
        this.finance = finance;
    }

    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) throw new ValidationException("Prompt wajib diisi");
        List<AiGeneratedTransaction> result = ai.generateTransactions(prompt.strip());
        if (result.isEmpty()) throw new ValidationException("AI tidak menghasilkan transaksi");
        return result;
    }

    public int saveGenerated(int userId, List<AiGeneratedTransaction> items) throws DomainException {
        for (AiGeneratedTransaction i : items) finance.add(userId, i.description(), i.amount(), i.type(), null);
        return items.size();
    }
}
