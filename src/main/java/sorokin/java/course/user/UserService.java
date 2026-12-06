package sorokin.java.course.user;

import org.springframework.stereotype.Component;
import sorokin.java.course.account.AccountService;
import sorokin.java.course.config.TransactionHelper;

import java.util.*;

@Component
public class UserService {

    private final AccountService accountService;
    private final TransactionHelper transactionHelper;

    public UserService(AccountService accountService, TransactionHelper transactionHelper) {
        this.accountService = accountService;
        this.transactionHelper = transactionHelper;
    }

    public User createUser(String login) {
        String normalizedLogin = validateLogin(login);


        return transactionHelper.executeInTransaction(session -> {
            long existing = session
                    .createQuery("select count(u) from User u where u.login = :login", Long.class)
                    .setParameter("login", normalizedLogin)
                    .uniqueResult();
            if (existing > 0) {
                throw new IllegalStateException("User already exists with login: " + normalizedLogin);
            }
            User user = new User();
            user.setLogin(normalizedLogin);
            session.persist(user);

            accountService.createAccount(user);

            return user;
        });
    }

    public User findUserById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("user id must be > 0");
        }
        return transactionHelper.executeInTransaction(session -> {
            User user = session.find(User.class, id);
            if (user == null) {
                throw new IllegalStateException("user not found with id: " + id);
            }
            return user;
        });
    }

    public List<User> findAll() {
        return transactionHelper.executeInTransaction(session ->{
                return session.createQuery(
                                "select distinct u from User u left join fetch u.accountList",
                                User.class)
                        .getResultList();
        });
    }

    private String validateLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("login must not be blank");
        }
        return login.trim();
    }
}
