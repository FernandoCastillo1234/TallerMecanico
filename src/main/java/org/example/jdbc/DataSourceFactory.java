package org.example.jdbc;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

public class DataSourceFactory {

    private static MysqlDataSource dataSource;

    public static DataSource getDataSource() {
        if (dataSource == null) {
            dataSource = new MysqlDataSource();
            dataSource.setUrl("jdbc:mysql://localhost:3307/taller_clientes");
            dataSource.setUser(System.getenv("USER"));
            dataSource.setPassword(System.getenv("PASSWORD"));
        }
        return dataSource;
    }
}
