package sorokin.java.course.user;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.Hibernate;
import sorokin.java.course.account.Account;

@Entity
@Table(name = "users")
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "login", length = 100, unique = true, nullable = false)
    private String login;

    @OneToMany(mappedBy = "user")
    private List<Account> accountList =  new ArrayList<>();

    @Override
    public String toString() {
        String accounts = Hibernate.isInitialized(accountList)
                ? accountList.stream()
                .map(a -> "{id=" + a.getId() + ", moneyAmount=" + a.getMoneyAmount() + "}")
                .collect(Collectors.joining(", ", "[", "]"))
                : "<not initialized>";

        return "User{" +
                "id=" + id +
                ", login='" + login + '\'' +
                ", accounts=" + accounts +
                '}';
    }
}