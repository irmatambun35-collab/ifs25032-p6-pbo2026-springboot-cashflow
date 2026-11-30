package org.delcom.ifs25032springbootcashflow.framework.view;

import org.delcom.ifs25032springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25032springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25032springbootcashflow.domain.entity.*;
import org.delcom.ifs25032springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25032springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25032springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25032springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25032springbootcashflow.usecase.FinanceUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Transaksi | Cashflow")
public class FinanceView extends VerticalLayout {
    private final FinanceUseCase finance;
    private final FinanceAiUseCase ai;
    private final FinancePresenter presenter;
    private final FileStorage storage;
    private final User user;

    private final TextField search = new TextField("Cari keterangan");
    private final ComboBox<TransactionTypeFilter> typeFilter = new ComboBox<>("Filter tipe");
    private final ComboBox<SortOption> sort = new ComboBox<>("Urutan");
    private final Grid<Transaction> grid = new Grid<>();
    private final Div cards = new Div();

    public FinanceView(IUserRepository users, FinanceUseCase finance, FinanceAiUseCase ai,
                       FinancePresenter presenter, FileStorage storage) {
        this.finance = finance;
        this.ai = ai;
        this.presenter = presenter;
        this.storage = storage;
        this.user = AuthSession.currentUser(users);
        if (user == null) return; // MainLayout akan mengarahkan ke /login

        addClassName("cf-page");
        setSizeFull();
        H1 title = new H1("Catatan Keuangan");

        cards.addClassName("cf-cards");

        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());
        typeFilter.setItems(TransactionTypeFilter.values());
        typeFilter.setItemLabelGenerator(TransactionTypeFilter::label);
        typeFilter.setValue(TransactionTypeFilter.ALL);
        typeFilter.setAllowCustomValue(false);
        typeFilter.addValueChangeListener(e -> refresh());
        sort.setItems(SortOption.values());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.setAllowCustomValue(false);
        sort.addValueChangeListener(e -> refresh());

        Button reload = new Button("Muat ulang", VaadinIcon.REFRESH.create(), e -> refresh());
        Button genAi = new Button("Generate AI", VaadinIcon.MAGIC.create(), e -> openAi());
        Button addIn = new Button("Tambah Pemasukan", VaadinIcon.PLUS.create(), e -> openForm(TransactionType.INCOME));
        addIn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button addOut = new Button("Tambah Pengeluaran", VaadinIcon.MINUS.create(), e -> openForm(TransactionType.EXPENSE));
        addOut.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout toolbar = new HorizontalLayout(search, typeFilter, sort, reload, genAi, addIn, addOut);
        toolbar.addClassName("cf-toolbar");
        toolbar.setDefaultVerticalComponentAlignment(Alignment.END);
        toolbar.setWidthFull();
        toolbar.getStyle().set("flex-wrap", "wrap");

        GridStyles.apply(grid, "Daftar transaksi");
        TransactionColumns.add(grid, presenter, this::confirmDelete);
        grid.setSizeFull();

        add(title, cards, toolbar, grid);
        expand(grid);
        refresh();
    }

    private void refresh() {
        grid.setItems(finance.listTransactions(user.id(), search.getValue(), typeFilter.getValue(), sort.getValue()));
        var s = finance.summary(user.id());
        cards.removeAll();
        cards.add(stat("Total transaksi", String.valueOf(s.count()), ""),
                stat("Pemasukan", presenter.money(s.income()), "cf-income"),
                stat("Pengeluaran", presenter.money(s.expense()), "cf-expense"),
                stat("Saldo", presenter.money(s.balance()), "cf-balance"));
    }

    private PageCard stat(String label, String value, String cls) {
        PageCard c = new PageCard();
        Span l = new Span(label);
        l.addClassName("cf-stat-label");
        Span v = new Span(value);
        v.addClassName("cf-stat-value");
        if (!cls.isEmpty()) v.addClassName(cls);
        c.add(l, v);
        return c;
    }

    private void confirmDelete(Transaction t) {
        CfDialog d = new CfDialog("Hapus transaksi?");
        d.add(new Paragraph("Transaksi " + presenter.line(t) + " akan dihapus permanen."));
        Button cancel = new Button("Batal", e -> d.close());
        Button ok = new Button("Hapus", e -> {
            try {
                finance.delete(user.id(), t.id());
                d.close();
                Ui.ok("Transaksi dihapus");
                refresh();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        ok.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        d.actions(cancel, ok);
        d.open();
    }

    private void openForm(TransactionType type) {
        CfDialog d = new CfDialog(type == TransactionType.INCOME ? "Tambah Pemasukan" : "Tambah Pengeluaran");
        TextField desc = new TextField("Keterangan");
        desc.setRequired(true);
        desc.setWidthFull();
        TextField amount = new TextField("Jumlah (Rp)");
        amount.setHelperText("Angka bulat, contoh: 1500000");
        amount.setWidthFull();
        byte[][] data = new byte[1][];
        String[] fileName = new String[1];
        Upload upload = new Upload(UploadHandler.inMemory((meta, bytes) -> {
            fileName[0] = meta.fileName();
            data[0] = bytes;
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        Span uploadLabel = new Span("Bukti transaksi (opsional, gambar maks. 5 MB)");
        Span error = new Span();
        error.addClassName("cf-error");
        error.getElement().setAttribute("role", "alert");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Menyimpan transaksi");

        VerticalLayout body = new VerticalLayout(desc, amount, uploadLabel, upload, error, progress);
        body.setPadding(false);
        body.setWidth("min(28rem, 85vw)");
        d.add(body);

        Button cancel = new Button("Batal", e -> d.close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                String proof = data[0] != null ? storage.save(fileName[0], data[0]) : null;
                finance.add(user.id(), desc.getValue(), amount.getValue(), type, proof);
                d.close();
                Ui.ok("Transaksi disimpan");
                refresh();
            } catch (DomainException ex) {
                error.setText(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });
        d.actions(cancel, save);
        d.open();
    }

    private void openAi() {
        CfDialog d = new CfDialog("Generate AI");
        TextArea prompt = new TextArea("Catatan keuangan");
        prompt.setPlaceholder("Contoh: gaji 5 juta, makan siang 25 ribu, bayar listrik 350 ribu");
        prompt.setWidthFull();
        prompt.setMinHeight("8rem");
        Button run = new Button("Proses AI", VaadinIcon.MAGIC.create());
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "AI sedang memproses");
        Grid<AiGeneratedTransaction> preview = new Grid<>();
        GridStyles.apply(preview, "Pratinjau transaksi hasil AI");
        preview.addColumn(AiGeneratedTransaction::description).setHeader("Keterangan").setFlexGrow(1);
        preview.addColumn(t -> presenter.money(t.amount())).setHeader("Jumlah").setAutoWidth(true);
        preview.addColumn(t -> t.type().label()).setHeader("Tipe").setAutoWidth(true);
        preview.setAllRowsVisible(true);
        VerticalLayout body = new VerticalLayout(prompt, run, progress, preview);
        body.setPadding(false);
        body.setWidth("min(40rem, 85vw)");
        d.add(body);

        List<AiGeneratedTransaction> results = new ArrayList<>();
        Button add = new Button("Tambahkan ke Catatan");
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add.setEnabled(false);
        Button close = new Button("Tutup", e -> d.close());

        run.addClickListener(e -> {
            UI ui = UI.getCurrent();
            String text = prompt.getValue();
            progress.setVisible(true);
            run.setEnabled(false);
            add.setEnabled(false);
            ui.setPollInterval(400);
            CompletableFuture.supplyAsync(() -> {
                try {
                    return ai.generateTransactions(text);
                } catch (DomainException ex) {
                    throw new CompletionException(ex);
                }
            }).whenComplete((res, err) -> ui.access(() -> {
                ui.setPollInterval(-1);
                progress.setVisible(false);
                run.setEnabled(true);
                if (err != null) {
                    Throwable c = err.getCause() != null ? err.getCause() : err;
                    Ui.error(c.getMessage());
                } else {
                    results.clear();
                    results.addAll(res);
                    preview.setItems(results);
                    add.setEnabled(true);
                }
            }));
        });
        add.addClickListener(e -> {
            try {
                int n = ai.saveGenerated(user.id(), results);
                d.close();
                Ui.ok(n + " transaksi ditambahkan");
                refresh();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        d.actions(close, add);
        d.open();
    }
}
