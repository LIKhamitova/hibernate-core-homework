package sorokin.java.course.user;

import org.springframework.stereotype.Component;
import sorokin.java.course.TransactionHelper;
import sorokin.java.course.account.Account;
import sorokin.java.course.account.AccountService;

import java.util.*;

@Component
public class UserService {

    private final AccountService accountService;
    private final TransactionHelper transactionHelper;

    public UserService(AccountService accountService, TransactionHelper transactionHelper) {
        this.accountService = accountService;
        this.transactionHelper = transactionHelper;
    }

    public NewUser createUser(String login) {
        String normalizedLogin = validateLogin(login);
        return transactionHelper.executeInTransactionOrJoin(session  -> {
                Long count = session.createQuery( "SELECT COUNT(u) FROM User u where u.login = :login", Long.class )
                        .setParameter("login",normalizedLogin)
                        .getSingleResult();
                if (count > 0) {
                    throw new IllegalArgumentException("User already exists with login=%s".formatted(normalizedLogin));
                }
            User user = new User(normalizedLogin);
            session.persist(user);
            Account newAccount =  accountService.createAccount(user.getId());
            return new NewUser(user, newAccount) ;
        });
    }

    public List<User> findAll() {
        return transactionHelper.executeInTransactionOrJoin(session -> {
            return session.createQuery("SELECT u FROM User u", User.class)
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
