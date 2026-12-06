package sorokin.java.course.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.hibernate.SessionFactory;
import sorokin.java.course.account.Account;
import sorokin.java.course.user.User;

@Configuration
@PropertySource("classpath:application.properties")
public class HiberCfg {

    private final Environment env;

    public HiberCfg(Environment env) {
        this.env = env;
    }

    @Bean
    public SessionFactory sessionFactory() {
        org.hibernate.cfg.Configuration configuration = new org.hibernate.cfg.Configuration();

        configuration
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(Account.class)
                .setProperty("hibernate.connection.driver_class", env.getProperty("db.driver"))
                .setProperty("hibernate.connection.url", env.getProperty("db.url"))
                .setProperty("hibernate.connection.username", env.getProperty("db.username"))
                .setProperty("hibernate.connection.password", env.getProperty("db.password"))
                .setProperty("hibernate.dialect", env.getProperty("db.dialect"))
                .setProperty("hibernate.hbm2ddl.auto", env.getProperty("hibernate.hbm2ddl.auto")) // create-drop update
                .setProperty("hibernate.show_sql", env.getProperty("hibernate.show_sql"))
                .setProperty("hibernate.format_sql", env.getProperty("hibernate.format_sql"))
                .setProperty("hibernate.current_session_context_class", env.getProperty("hibernate.current_session_context_class"));


        return configuration.buildSessionFactory();
    }
}
// Available commands: USER_CREATE, SHOW_ALL_USERS, ACCOUNT_CREATE, ACCOUNT_CLOSE, ACCOUNT_DEPOSIT, ACCOUNT_TRANSFER, ACCOUNT_WITHDRAW, EXIT