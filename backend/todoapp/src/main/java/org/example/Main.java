package org.example;

import com.sun.net.httpserver.HttpServer;
import org.example.handlers.*;
import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/register", new RegisterHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/tasks", new TasksHandler());
        server.createContext("/addTask", new AddTaskHandler());
        server.createContext("/deleteTask", new DeleteTaskHandler());
        server.createContext("/updateTask", new UpdateTaskHandler());
        server.createContext("/verify-email", new EmailVerificationHandler());
        server.createContext("/resend-verification", new ResendVerificationHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Server started on port " + port);
    }
}