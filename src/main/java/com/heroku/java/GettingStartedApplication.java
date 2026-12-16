package com.heroku.java;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.sql.DataSource;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;

@SpringBootApplication
@Controller
public class GettingStartedApplication {
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private final DataSource dataSource;

    @Autowired
    public GettingStartedApplication(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    static String getRandomString() {
        var value = new StringBuilder(20);
        for (int i = 0; i < 20; i++) {
            value.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return value.toString();
    }

    private static void createTable(Connection connection) throws SQLException {
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS table_timestamp_and_random_string "
                    + "(tick timestamp, random_string varchar(50))");
        }
    }

    private static void insert(Connection connection, String value) throws SQLException {
        try (var statement = connection.prepareStatement(
                "INSERT INTO table_timestamp_and_random_string (tick, random_string) VALUES (now(), ?)")) {
            statement.setString(1, value);
            statement.executeUpdate();
        }
    }

    @GetMapping("/database")
    String database(Map<String, Object> model) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            createTable(connection);
            String randomString = getRandomString();
            insert(connection, randomString);
            System.out.println("Davis Garman | GET /database | inserted timestamp and random string: " + randomString);

            var output = new ArrayList<Map<String, String>>();
            try (var statement = connection.createStatement();
                 var results = statement.executeQuery("SELECT tick, random_string "
                         + "FROM table_timestamp_and_random_string ORDER BY tick DESC, random_string")) {
                while (results.next()) {
                    output.add(Map.of("timestamp", results.getTimestamp("tick").toString(),
                            "value", results.getString("random_string")));
                }
            }
            model.put("records", output);
            return "database";
        }
    }

    @GetMapping("/dbinput")
    String dbinput() {
        return "dbinput";
    }

    @PostMapping("/dbinput")
    String saveInput(@RequestParam(defaultValue = "") String value, RedirectAttributes redirect) throws SQLException {
        if (value.isBlank() || value.codePointCount(0, value.length()) > 50) {
            redirect.addFlashAttribute("error", "Enter a nonblank string of 50 characters or fewer.");
            return "redirect:/dbinput";
        }
        try (Connection connection = dataSource.getConnection()) {
            createTable(connection);
            insert(connection, value);
        }
        return "redirect:/database";
    }

    public static void main(String[] args) {
        SpringApplication.run(GettingStartedApplication.class, args);
    }
}
