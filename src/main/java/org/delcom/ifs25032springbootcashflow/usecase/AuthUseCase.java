package org.delcom.ifs25032springbootcashflow.usecase;

import org.delcom.ifs25032springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25032springbootcashflow.domain.entity.Role;
import org.delcom.ifs25032springbootcashflow.domain.entity.User;
import org.delcom.ifs25032springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25032springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25032springbootcashflow.domain.repository.IUserRepository;

public class AuthUseCase {
    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) { this.users = users; }

    public User register(String username, String password, String fullName) throws DomainException {
        String u = username == null ? "" : username.strip();
        if (!u.matches("[A-Za-z0-9_.-]{3,50}"))
            throw new ValidationException("Username 3-50 karakter (huruf, angka, titik, garis bawah, strip)");
        if (fullName == null || fullName.isBlank()) throw new ValidationException("Nama lengkap wajib diisi");
        if (password == null || password.length() < 6) throw new ValidationException("Password minimal 6 karakter");
        if (users.findByUsername(u).isPresent()) throw new ValidationException("Username sudah dipakai");
        return users.save(new User(0, u, PasswordHasher.hash(password), fullName.strip(), Role.USER, null));
    }

    public User login(String username, String password) throws DomainException {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new ValidationException("Username dan password wajib diisi");
        return users.findByUsername(username.strip())
                .filter(u -> PasswordHasher.verify(password, u.passwordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    public void ensureRootAdmin(String username, String password) {
        if (users.findByUsername(username).isEmpty()) {
            users.save(new User(0, username, PasswordHasher.hash(password), "Administrator", Role.ADMIN, null));
        }
    }
}
