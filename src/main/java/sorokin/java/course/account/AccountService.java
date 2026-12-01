package sorokin.java.course.account;

import org.hibernate.Session;
import org.springframework.stereotype.Component;
import sorokin.java.course.TransactionHelper;
import sorokin.java.course.user.User;

import java.util.List;
import java.util.Objects;

@Component
public class AccountService {

    private final AccountProperties accountProperties;
    private final TransactionHelper transactionHelper;

    public AccountService(AccountProperties accountProperties, TransactionHelper transactionHelper) {
        this.accountProperties = accountProperties;
        this.transactionHelper = transactionHelper;
    }

    public Account createAccount(Long userId) {
        validatePositiveId(userId, "user id");
        return transactionHelper.executeInTransactionOrJoin(session-> {
            User user = session.find(User.class, userId);
             if ( user == null) {
              throw new IllegalArgumentException("user not found");
             }
             Account newAccount = new Account( user, accountProperties.getDefaultAmount());
             session.persist(newAccount);
             return newAccount;});
    }

    public List<Account> getUserAccounts(Long userId, Session session) {
                return session.createQuery("SELECT a FROM Account a where a.user.id = :userId ", Account.class)
                        .setParameter("userId", userId)
                        .getResultList();}

    public void withdraw(Long fromAccountId, Integer amount) {
        validatePositiveId(fromAccountId, "account id");
        validatePositiveAmount(amount);
        transactionHelper.executeInTransactionOrJoin(session -> {
        Account account =  session.find(Account.class, fromAccountId);
        if (account == null) {
            throw new IllegalArgumentException("No such account: id=%s".formatted(fromAccountId));}
            if (amount > account.getMoneyAmount()) {
                throw new IllegalArgumentException(
                        "insufficient funds on account id=%s, moneyAmount=%s, attempted withdraw=%s"
                                .formatted(account.getId(), account.getMoneyAmount(), amount));}
            int newBalance =  Math.subtractExact(account.getMoneyAmount(), amount);
            account.setMoneyAmount(newBalance);});
    }

    public void deposit(Long toAccountId, Integer amount) {
        validatePositiveId(toAccountId, "account id");
        validatePositiveAmount(amount);
        transactionHelper.executeInTransactionOrJoin(session -> {
            Account account = session.find(Account.class, toAccountId);
            if (account == null) {
                throw new IllegalArgumentException("No such account: id=%s".formatted(toAccountId));}
            int newBalance =  Math.addExact(account.getMoneyAmount(), amount);
            account.setMoneyAmount(newBalance);});
    }

    public void closeAccount(Long accountId) {
        validatePositiveId(accountId, "account id");
        transactionHelper.executeInTransactionOrJoin(session-> {
            Account accountToClose = session.find(Account.class, accountId);
            if (accountToClose == null) {
               throw new IllegalArgumentException("No such account: id=%s".formatted(accountId));}
            long userId = accountToClose.getUserId();
            validatePositiveId(userId, "user id");
            List<Account> userAccounts = getUserAccounts(userId, session);
            if (userAccounts.size() == 1) {
                throw new IllegalStateException("Can't close the only one account");}
            Account accountToTransferMoney = session.createQuery(
                      """
                      SELECT a FROM Account a where a.user.id = :userId AND
                                                     a.id <> :closedAccount
                                                     ORDER BY a.id asc
                      """,  Account.class)
                    .setParameter("userId",  userId )
                    .setParameter("closedAccount",accountId)
                    .setMaxResults(1)
                    .getSingleResult();
            var newAmount = Math.addExact(accountToTransferMoney.getMoneyAmount(), accountToClose.getMoneyAmount());
            accountToTransferMoney.setMoneyAmount(newAmount);
            session.remove(accountToClose);});
    }

    public void transfer(Long fromAccountId, Long toAccountId, Integer amount) {
        validatePositiveId(fromAccountId, "source account id");
        validatePositiveId(toAccountId, "target account id");
        validatePositiveAmount(amount);
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("source and target account id must be different");}
        transactionHelper.executeInTransactionOrJoin(session-> {
            Account accountFrom =  session.find(Account.class, fromAccountId);
            if (accountFrom == null) {
               throw new IllegalArgumentException("No such account: id=%s".formatted(fromAccountId));}
            Account accountTo =  session.find(Account.class, toAccountId);
            if (accountTo == null) {
              throw new IllegalArgumentException("No such account: id=%s".formatted(toAccountId));}
            if (amount > accountFrom.getMoneyAmount()) {
                throw new IllegalArgumentException(
                        "insufficient funds on account id=%s, moneyAmount=%s, attempted transfer=%s"
                                .formatted(accountFrom.getId(), accountFrom.getMoneyAmount(), amount));}
            int amountToTransfer = Objects.equals(accountTo.getUserId(), accountFrom.getUserId())
                    ? amount
                    : (int) Math.round(amount * (1 - accountProperties.getTransferCommission()));
            int sourceAfter = Math.subtractExact(accountFrom.getMoneyAmount(), amount);
            int targetAfter = Math.addExact(accountTo.getMoneyAmount(), amountToTransfer);
            accountFrom.setMoneyAmount(sourceAfter);
            accountTo.setMoneyAmount(targetAfter); });
    }

    private void validatePositiveId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(fieldName + " must be > 0");}
    }

    private void validatePositiveAmount(Integer amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");}
    }
}
