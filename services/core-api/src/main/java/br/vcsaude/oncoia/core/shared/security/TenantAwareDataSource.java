package br.vcsaude.oncoia.core.shared.security;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.DelegatingDataSource;

/**
 * Aplica {@code app.organization_id} em cada conexão emprestada do pool para o RLS.
 */
public final class TenantAwareDataSource extends DelegatingDataSource {

    public TenantAwareDataSource(DataSource target) {
        super(target);
    }

    @Override
    public Connection getConnection() throws SQLException {
        return wrap(super.getConnection());
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return wrap(super.getConnection(username, password));
    }

    private static Connection wrap(Connection delegate) throws SQLException {
        applyTenant(delegate);
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class},
                new ResetOnClose(delegate));
    }

    static void applyTenant(Connection connection) throws SQLException {
        UUID org = TenantContext.organizationId();
        try (PreparedStatement statement =
                connection.prepareStatement("SELECT set_config('app.organization_id', ?, false)")) {
            statement.setString(1, org == null ? "" : org.toString());
            statement.execute();
        }
    }

    static void clearTenant(Connection connection) {
        try (PreparedStatement statement =
                connection.prepareStatement("SELECT set_config('app.organization_id', '', false)")) {
            statement.setString(1, "");
            statement.execute();
        } catch (SQLException ignored) {
            // A conexão volta ao pool mesmo se o reset falhar; o próximo empréstimo reaplica o GUC.
        }
    }

    private record ResetOnClose(Connection delegate) implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("close".equals(method.getName()) && (args == null || args.length == 0)) {
                clearTenant(delegate);
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException ex) {
                throw ex.getCause();
            }
        }
    }
}
