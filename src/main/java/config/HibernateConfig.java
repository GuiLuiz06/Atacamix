package config;

import com.estoque.atacamix.model.Categoria;
import com.estoque.atacamix.model.Movimentacao;
import com.estoque.atacamix.model.Produto;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@org.springframework.context.annotation.Configuration
@EnableTransactionManagement
public class HibernateConfig {

    @Bean(destroyMethod = "close")
    public EntityManagerFactory entityManagerFactory() {

        Configuration cfg = new Configuration();

        // Conexao com SQLite
        cfg.setProperty("hibernate.connection.driver_class", "org.sqlite.JDBC");
        cfg.setProperty("hibernate.connection.url", "jdbc:sqlite:estoque.db");

        // Dialeto SQLite
        cfg.setProperty("hibernate.dialect", "org.hibernate.community.dialect.SQLiteDialect");

        // Atualizacao das tabelas
        cfg.setProperty("hibernate.hbm2ddl.auto", "update");

        // Exibicao dos comandos SQL
        cfg.setProperty("hibernate.show_sql", "true");
        cfg.setProperty("hibernate.format_sql", "true");

        // Configuracao de conexao
        cfg.setProperty("hibernate.connection.autocommit", "false");

        // Registre TODAS as entidades aqui
        cfg.addAnnotatedClass(Categoria.class);
        cfg.addAnnotatedClass(Movimentacao.class);
        cfg.addAnnotatedClass(Produto.class);

        return cfg.buildSessionFactory();
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
