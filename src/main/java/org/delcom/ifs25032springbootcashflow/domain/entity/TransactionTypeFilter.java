package org.delcom.ifs25032springbootcashflow.domain.entity;

public enum TransactionTypeFilter {
    ALL("Semua tipe"), INCOME("Pemasukan"), EXPENSE("Pengeluaran");

    private final String label;
    TransactionTypeFilter(String label) { this.label = label; }
    public String label() { return label; }

    public boolean matches(Transaction t) {
        return this == ALL || t.type().name().equals(name());
    }
}
