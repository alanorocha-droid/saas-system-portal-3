package br.com.exemplo.portal.infra;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Ponto único de acesso ao banco.
 *
 * A aplicação NÃO conhece host, usuário nem senha do banco: ela só pede ao
 * Tomcat o recurso "jdbc/PortalDB" (definido em tomcat/context.xml, que lê
 * as variáveis de ambiente). Assim o mesmo WAR roda em dev, homologação e
 * produção sem mudar uma linha de código.
 */
public final class BancoDeDados {

    private static final String JNDI = "java:comp/env/jdbc/PortalDB";
    private static volatile DataSource dataSource;

    private BancoDeDados() {
    }

    public static Connection conexao() throws SQLException {
        return dataSource().getConnection();
    }

    private static DataSource dataSource() throws SQLException {
        DataSource ds = dataSource;
        if (ds == null) {
            try {
                ds = (DataSource) new InitialContext().lookup(JNDI);
                dataSource = ds;
            } catch (NamingException e) {
                throw new SQLException("Recurso " + JNDI
                        + " não encontrado. Verifique o context.xml do Tomcat.", e);
            }
        }
        return ds;
    }
}
