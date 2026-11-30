package org.delcom.ifs25032springbootcashflow.framework.view;

import org.delcom.ifs25032springbootcashflow.domain.entity.User;
import org.delcom.ifs25032springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25032springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25032springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25032springbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;

@Route("login")
@PageTitle("Masuk | Cashflow")
public class LoginView extends Main implements BeforeEnterObserver {
    private final IUserRepository users;

    public LoginView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        addClassName("cf-auth");
        H1 brand = new H1("Cashflow");
        Paragraph intro = new Paragraph("Catat pemasukan dan pengeluaran Anda, pantau saldo setiap saat.");
        intro.addClassName("cf-intro");

        TextField username = new TextField("Username");
        username.setWidthFull();
        username.setRequired(true);
        username.setAutocomplete(com.vaadin.flow.component.textfield.Autocomplete.USERNAME);
        PasswordField password = new PasswordField("Password");
        password.setWidthFull();
        password.setRequired(true);
        password.setRevealButtonVisible(false);
        password.setAutocomplete(com.vaadin.flow.component.textfield.Autocomplete.CURRENT_PASSWORD);
        nativeId(username, "login-username");
        nativeId(password, "login-password");

        Span error = new Span();
        error.addClassName("cf-error");
        error.getElement().setAttribute("role", "alert");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Memproses login");

        Button submit = new Button("Masuk");
        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(e -> {
            progress.setVisible(true);
            submit.setEnabled(false);
            try {
                User u = auth.login(username.getValue(), password.getValue());
                AuthSession.login(u);
                UI.getCurrent().navigate(FinanceView.class);
            } catch (DomainException ex) {
                error.setText(ex.getMessage());
            } finally {
                progress.setVisible(false);
                submit.setEnabled(true);
            }
        });

        Anchor register = new Anchor("register", "Belum punya akun? Daftar di sini");
        register.addClassName("cf-link");

        Div card = new Div(new H2("Masuk ke akun Anda"), username, password, error, progress, submit, register);
        card.addClassName("cf-auth-card");
        add(brand, intro, card);
    }

    /** Set ID pada elemen input native (bukan wrapper web component) untuk otomasi pengujian. */
    static void nativeId(com.vaadin.flow.component.Component field, String id) {
        field.getElement().executeJs(
                "const f=()=>this.inputElement?this.inputElement.id=$0:setTimeout(f,50);f();", id);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) event.forwardTo(FinanceView.class);
    }
}
