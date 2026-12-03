package org.example;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnectionProfile {
    private Properties dbProperties;
    private String host;
    private int port;
    private String database;
    private String username;
    private String password;

    public ConnectionProfile(String pathDbProperties) throws IOException {
        try (Reader in = new FileReader(pathDbProperties)) {
            dbProperties = new Properties();
            dbProperties.load(in);

            host = dbProperties.getProperty("host");
            port = Integer.parseInt(dbProperties.getProperty("port"));
            database = dbProperties.getProperty("database");
            username = dbProperties.getProperty("username");
            password = dbProperties.getProperty("password");

        }
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(getJDBCUrl(), username, password);
    }

    public String getJDBCUrl() {
        return "jdbc:mysql://" + this.host + ":" + this.port + "/" + this.database;
    }

    public static void main(String[] args) throws IOException {
        ConnectionProfile profile = new ConnectionProfile("src/main/resources/db/db.properties");
        System.out.println(profile.getJDBCUrl());
    }
}
