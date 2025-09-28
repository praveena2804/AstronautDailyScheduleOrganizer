package com.example.astronaut;

import java.io.IOException;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) throws IOException {
        // start HTTP server
        SimpleHttpServer server = new SimpleHttpServer(8000);
        server.start();
        logger.info("HTTP server started at http://localhost:8000/ (serves frontend and API)");

        ConsoleUI ui = new ConsoleUI();
        ui.run();

        // stop server on exit
        server.stop();
        logger.info("Application exiting.");
    }
}