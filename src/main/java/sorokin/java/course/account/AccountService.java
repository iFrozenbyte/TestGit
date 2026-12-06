package sorokin.java.course.account;

import org.hibernate.Session;
import org.springframework.stereotype.Component;
import sorokin.java.course.config.TransactionHelper;
import sorokin.java.course.user.User;

@Component
public class AccountService {
    private final AccountProperties accountProperties;
    private final TransactionHelper transactionHelper;

    public AccountService(AccountProperties accountProperties, TransactionHelper transactionHelper) {
        this.accountProperties = accountProperties;
        this.transactionHelper = transactionHelper;
    }

    public Account createAccount(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }

        return transactionHelper.executeInTransaction(session -> {
            Account newAccount = new Account(user, accountProperties.getDefaultAmount());
            session.persist(newAccount);
            return newAccount;
        });
    }


    public void withdraw(long fromAccountId, long amount) {
        validatePositiveAmount(amount);
        transactionHelper.executeInTransaction(session -> {
            Account account = findAccountById(fromAccountId, session);
            if (account == null) {
                throw new IllegalArgumentException("account with id " + fromAccountId + " does not exist");
            }
            if (amount > account.getMoneyAmount()) {
                throw new IllegalArgumentException(
                        "insufficient funds on account id=%s, moneyAmount=%s, attempted withdraw=%s"
                                .formatted(account.getId(), account.getMoneyAmount(), amount)
                );
            }
            account.setMoneyAmount(account.getMoneyAmount() - amount);
        });
    }

    public void deposit(long toAccountId, long amount) {
        validatePositiveAmount(amount);
        transactionHelper.executeInTransaction(session -> {
            Account account = findAccountById(toAccountId, session);
            account.setMoneyAmount(Math.addExact(account.getMoneyAmount(), amount));
        });
    }

    public void closeAccount(long accountId) {
        transactionHelper.executeInTransaction(session -> {
            Account accountToClose = findAccountById(accountId, session);
            long userId = accountToClose.getUser().getId();
            Account target = session.createQuery(
                            "select a from Account a where a.user.id = :uid and a.id <> :id order by a.id",
                            Account.class)
                    .setParameter("uid", userId)
                    .setParameter("id", accountId)
                    .setMaxResults(1)
                    .uniqueResult();

            if (target == null) {
                throw new IllegalStateException("Can't close the only one account");
            }
            long newAmount = Math.addExact(target.getMoneyAmount(), accountToClose.getMoneyAmount());
            target.setMoneyAmount(newAmount);
            session.remove(accountToClose);
        });
    }

    public void transfer(long fromAccountId, long toAccountId, long amount) {
        validatePositiveAmount(amount);
        if (fromAccountId == toAccountId) {
            throw new IllegalArgumentException("source and target account id must be different");
        }

        transactionHelper.executeInTransaction(session -> {
            Account accountFrom = findAccountById(fromAccountId, session);
            Account accountTo = findAccountById(toAccountId, session);
            if (accountFrom.getMoneyAmount() < amount) {
                throw new IllegalArgumentException(
                        "insufficient funds on account id=%s, moneyAmount=%s, attempted transfer=%s"
                                .formatted(accountFrom.getId(), accountFrom.getMoneyAmount(), amount));
            }
            boolean sameUser = accountFrom.getUser().equals(accountTo.getUser());
            long amountToTransfer = sameUser ? amount : Math.round(amount * (1 - accountProperties.getTransferCommission()));
            long sourceAfter = Math.subtractExact(accountFrom.getMoneyAmount(), amount);
            long targetAfter = Math.addExact(accountTo.getMoneyAmount(), amountToTransfer);
            accountFrom.setMoneyAmount(sourceAfter);
            accountTo.setMoneyAmount(targetAfter);
        });
    }

    private Account findAccountById(long id, Session session) {
        if (id <= 0) {
            throw new IllegalArgumentException("account id must be > 0");
        }
        Account account = session.find(Account.class, id);
        if (account == null) {
            throw new IllegalArgumentException("No such account with id=%s".formatted(id));
        }
        return account;
    }

    private void validatePositiveAmount(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
    }
}