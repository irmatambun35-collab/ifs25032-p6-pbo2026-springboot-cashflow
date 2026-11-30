package org.delcom.ifs25032springbootcashflow;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs25032springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25032springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25032springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25032springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25032springbootcashflow.domain.entity.*;
import org.delcom.ifs25032springbootcashflow.domain.exception.*;
import org.delcom.ifs25032springbootcashflow.usecase.*;
import org.junit.jupiter.api.Test;

class FinanceUseCaseTest {
    private final FinanceUseCase finance = new FinanceUseCase(new TransactionRepository());

    @Test
    void balanceAndOrdering() throws Exception {
        finance.add(1, "Gaji", "5000000", TransactionType.INCOME, null);
        finance.add(1, "Makan", "25000", TransactionType.EXPENSE, null);
        assertEquals(4_975_000, finance.getBalance(1));
        assertEquals("Makan", finance.listTransactions(1).get(0).description());
        assertEquals("Saldo: Rp 4,975,000.00", new FinancePresenter().balance(finance.getBalance(1)));
    }

    @Test
    void validation() {
        assertThrows(ValidationException.class, () -> finance.add(1, " ", "10", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.add(1, "x", "abc", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.add(1, "x", "-5", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.delete(1, 0));
        assertThrows(EntityNotFoundException.class, () -> finance.delete(1, 99));
    }

    @Test
    void ownershipOnDelete() throws Exception {
        var t = finance.add(1, "A", 10, TransactionType.INCOME, null);
        assertThrows(ValidationException.class, () -> finance.delete(2, t.id()));
        finance.delete(1, t.id());
        assertTrue(finance.listTransactions(1).isEmpty());
    }

    @Test
    void aiSaves() throws Exception {
        var aiUc = new FinanceAiUseCase(new InMemoryFinanceAiService(), finance);
        assertEquals(2, aiUc.saveGenerated(1, aiUc.generateTransactions("gaji")));
        assertThrows(ValidationException.class, () -> aiUc.generateTransactions(" "));
    }

    @Test
    void authFlow() throws Exception {
        var auth = new AuthUseCase(new UserRepository());
        auth.ensureRootAdmin("admin", "admin");
        assertEquals(Role.ADMIN, auth.login("admin", "admin").role());
        auth.register("budi", "secret1", "Budi");
        assertThrows(ValidationException.class, () -> auth.register("budi", "secret1", "Budi"));
        assertThrows(ValidationException.class, () -> auth.login("budi", "salah"));
        assertTrue(PasswordHasher.verify("x", PasswordHasher.hash("x")));
    }
}
