package org.delcom.ifs25032springbootcashflow.framework.view;

import org.delcom.ifs25032springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25032springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25032springbootcashflow.domain.entity.User;
import org.delcom.ifs25032springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25032springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25032springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25032springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25032springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;

/** Admin: transaksi pengguna lain (read-only). */
@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna | Cashflow")
public class UserTransactionsView extends VerticalLayout implements HasUrlParameter<Integer> {
    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final FinanceUseCase finance;
    private final FinancePresenter presenter;

    public UserTransactionsView(IUserRepository users, UserUseCase userUseCase, FinanceUseCase finance,
                                FinancePresenter presenter) {
        this.users = users;
        this.userUseCase = userUseCase;
        this.finance = finance;
        this.presenter = presenter;
        addClassName("cf-page");
        setSizeFull();
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer userId) {
        User me = AuthSession.currentUser(users);
        if (me == null || !me.isAdmin()) {
            event.forwardTo(FinanceView.class);
            return;
        }
        if (userId == null) {
            event.forwardTo(UsersView.class);
            return;
        }
        try {
            User target = userUseCase.getUser(userId);
            Grid<Transaction> grid = new Grid<>();
            GridStyles.apply(grid, "Transaksi " + target.fullName());
            TransactionColumns.add(grid, presenter, null);
            grid.setItems(finance.listTransactions(target.id()));
            grid.setSizeFull();
            var s = finance.summary(target.id());
            add(new H1("Transaksi: " + target.fullName()),
                    new Paragraph(presenter.balance(s.balance()) + " (hanya lihat)"), grid);
            expand(grid);
        } catch (DomainException e) {
            event.forwardTo(UsersView.class);
        }
    }
}
