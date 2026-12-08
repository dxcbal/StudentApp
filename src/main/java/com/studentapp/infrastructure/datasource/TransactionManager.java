package com.studentapp.infrastructure.datasource;

import java.sql.Connection;

// Выполняет работу с БД как одну транзакцию (ACID):
//  A — Atomicity:   все запросы внутри выполняются целиком (commit) или не выполняются вовсе (rollback)
//  C — Consistency: ограничения БД (NOT NULL, CHECK, FOREIGN KEY) + проверки бизнес-правил до commit
//  I — Isolation:   уровень REPEATABLE READ + блокировки строк (SELECT ... FOR UPDATE)
//  D — Durability:  после commit данные InnoDB сохранены на диск и переживут перезапуск
public class TransactionManager {

    // Работа, которую нужно выполнить внутри транзакции
    @FunctionalInterface
    public interface SqlWork<T> {
        T execute(Connection conn) throws Exception;
    }

    private final DatabaseConfig config;

    public TransactionManager(DatabaseConfig config) {
        this.config = config;
    }

    public <T> T inTransaction(SqlWork<T> work) throws Exception {
        try (Connection conn = config.getConnection()) {
            conn.setAutoCommit(false); // начинаем транзакцию
            conn.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            try {
                T result = work.execute(conn);
                conn.commit();   // всё прошло — фиксируем
                return result;
            } catch (Exception e) {
                conn.rollback(); // ошибка — отменяем ВСЕ изменения этой транзакции
                System.out.println("ROLLBACK: " + e.getMessage());
                throw e;
            }
        }
    }
}
