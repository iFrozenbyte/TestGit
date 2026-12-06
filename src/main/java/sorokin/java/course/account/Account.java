package sorokin.java.course.account;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.Hibernate;
import sorokin.java.course.user.User;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "money_amount")
    private Long moneyAmount;

    public Account(User user, long moneyAmount) {
        this.user = user;
        this.moneyAmount = moneyAmount;
    }

    @Override
    public String toString() {
        long userId = (user != null && Hibernate.isInitialized(user))
                ? user.getId()
                : null;

        return "Account{" +
                "id=" + id +
                ", userId=" + userId +
                ", moneyAmount=" + moneyAmount +
                '}';
    }
}