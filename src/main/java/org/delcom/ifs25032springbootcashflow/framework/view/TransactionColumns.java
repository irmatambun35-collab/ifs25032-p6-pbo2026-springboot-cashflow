package org.delcom.ifs25032springbootcashflow.framework.view;

import org.delcom.ifs25032springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25032springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25032springbootcashflow.domain.entity.TransactionType;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import java.util.function.Consumer;

final class TransactionColumns {
    private TransactionColumns() {}

    /** @param onDelete null untuk tampilan read-only */
    static void add(Grid<Transaction> grid, FinancePresenter p, Consumer<Transaction> onDelete) {
        grid.addColumn(Transaction::id).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Transaction::description).setHeader("Keterangan").setSortable(true).setFlexGrow(1);
        grid.addColumn(t -> p.money(t.amount())).setHeader("Jumlah")
                .setComparator(Transaction::amount).setAutoWidth(true);
        grid.addComponentColumn(t -> {
            Span s = new Span(t.type().label());
            s.addClassName(t.type() == TransactionType.INCOME ? "cf-income" : "cf-expense");
            s.getStyle().set("font-weight", "600");
            return s;
        }).setHeader("Tipe").setAutoWidth(true);
        grid.addComponentColumn(t -> {
            if (t.proofPath() == null) return new Span("-");
            Image img = new Image(Ui.upload(t.proofPath()), "");
            img.addClassName("cf-thumb");
            img.setHeight("40px");
            Button b = new Button(img, e -> new ImagePreviewDialog(Ui.upload(t.proofPath()),
                    "Bukti transaksi: " + t.description()).open());
            b.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            b.setAriaLabel("Lihat bukti transaksi " + t.description());
            return b;
        }).setHeader("Bukti").setAutoWidth(true);
        grid.addColumn(t -> p.dateTime(t.createdAt())).setHeader("Waktu")
                .setComparator(Transaction::createdAt).setAutoWidth(true);
        if (onDelete != null) {
            grid.addComponentColumn(t -> {
                Button del = new Button(VaadinIcon.TRASH.create(), e -> onDelete.accept(t));
                del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
                del.setAriaLabel("Hapus transaksi " + t.description());
                return del;
            }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        }
    }
}
