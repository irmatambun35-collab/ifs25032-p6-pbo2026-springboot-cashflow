package org.delcom.ifs25032springbootcashflow.domain.entity;

import java.util.Comparator;

public enum SortOption {
    NEWEST_FIRST("Terbaru di atas", (a, b) -> b.createdAt().compareTo(a.createdAt()) != 0
            ? b.createdAt().compareTo(a.createdAt()) : Integer.compare(b.id(), a.id())),
    OLDEST_FIRST("Terlama di atas", (a, b) -> a.createdAt().compareTo(b.createdAt()) != 0
            ? a.createdAt().compareTo(b.createdAt()) : Integer.compare(a.id(), b.id())),
    AMOUNT_DESC("Jumlah terbesar", (a, b) -> Long.compare(b.amount(), a.amount())),
    AMOUNT_ASC("Jumlah terkecil", (a, b) -> Long.compare(a.amount(), b.amount())),
    DESCRIPTION_AZ("Keterangan A-Z", (a, b) -> a.description().compareToIgnoreCase(b.description())),
    TYPE("Tipe", (a, b) -> a.type().compareTo(b.type()));

    private final String label;
    private final Comparator<Transaction> comparator;

    SortOption(String label, Comparator<Transaction> comparator) {
        this.label = label;
        this.comparator = comparator;
    }
    public String label() { return label; }
    public Comparator<Transaction> comparator() { return comparator; }
}
