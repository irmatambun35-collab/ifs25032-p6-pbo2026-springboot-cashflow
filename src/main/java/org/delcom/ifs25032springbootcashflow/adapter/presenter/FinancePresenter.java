package org.delcom.ifs25032springbootcashflow.adapter.presenter;

import org.delcom.ifs25032springbootcashflow.domain.entity.Transaction;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FinancePresenter {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    /** Contoh: Rp 1,000,000.00 */
    public String money(long amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return "Rp " + nf.format(amount);
    }

    public String line(Transaction t) {
        return "[" + t.id() + "] " + t.description() + " | " + money(t.amount()) + " | [" + t.type().label() + "]";
    }

    public String balance(long balance) { return "Saldo: " + money(balance); }

    public String dateTime(LocalDateTime d) { return DATE.format(d); }
}
