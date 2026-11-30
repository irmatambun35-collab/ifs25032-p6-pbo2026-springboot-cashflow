package org.delcom.ifs25032springbootcashflow.adapter.repository;

import org.delcom.ifs25032springbootcashflow.domain.entity.User;
import org.delcom.ifs25032springbootcashflow.domain.repository.IUserRepository;
import java.util.Optional;

public class UserRepository extends InMemoryRepository<User> implements IUserRepository {
    @Override protected int idOf(User u) { return u.id(); }
    @Override protected User withId(User u, int id) { return u.withId(id); }

    @Override
    public synchronized Optional<User> findByUsername(String username) {
        return store.values().stream().filter(u -> u.username().equalsIgnoreCase(username)).findFirst();
    }
}
