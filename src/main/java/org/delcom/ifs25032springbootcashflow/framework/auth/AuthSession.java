package org.delcom.ifs25032springbootcashflow.framework.auth;

import org.delcom.ifs25032springbootcashflow.domain.entity.User;
import org.delcom.ifs25032springbootcashflow.domain.repository.IUserRepository;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;

/** Sesi login disimpan di VaadinSession (cookie sesi HttpOnly CASHFLOWSESSION), sehingga refresh tetap login. */
public final class AuthSession {
    private static final String KEY = "cashflow.userId";
    private AuthSession() {}

    public static void login(User user) {
        VaadinSession.getCurrent().setAttribute(KEY, user.id());
    }

    public static User currentUser(IUserRepository users) {
        VaadinSession s = VaadinSession.getCurrent();
        Object id = s == null ? null : s.getAttribute(KEY);
        return id instanceof Integer i ? users.findById(i).orElse(null) : null;
    }

    public static void logout() {
        UI ui = UI.getCurrent();
        VaadinSession s = VaadinSession.getCurrent();
        s.setAttribute(KEY, null);
        ui.getPage().setLocation("login");
        s.getSession().invalidate();
        s.close();
    }
}
