package org.delcom.ifs25032springbootcashflow.usecase;

import org.delcom.ifs25032springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25032springbootcashflow.domain.entity.User;
import org.delcom.ifs25032springbootcashflow.domain.exception.*;
import org.delcom.ifs25032springbootcashflow.domain.repository.IUserRepository;
import java.util.List;

public class UserUseCase {
    private final IUserRepository users;

    public UserUseCase(IUserRepository users) { this.users = users; }

    public List<User> listUsers() { return users.findAll(); }

    public User getUser(int id) throws DomainException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User u = getUser(id);
        if (fullName == null || fullName.isBlank()) throw new ValidationException("Nama lengkap wajib diisi");
        u = u.withFullName(fullName.strip());
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < 6) throw new ValidationException("Password minimal 6 karakter");
            u = u.withPasswordHash(PasswordHasher.hash(newPassword));
        }
        return users.save(u);
    }

    public User updatePhoto(int id, String photoPath) throws DomainException {
        return users.save(getUser(id).withPhotoPath(photoPath));
    }
}
