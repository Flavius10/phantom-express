package com.phantomexpress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PhantomExpressApplication {

    public static void main(String[] args) {
        System.out.println("""
            ╔══════════════════════════════════════════════════════╗
            ║           THE PHANTOM EXPRESS RAILWAY               ║
            ║       ~ Ticketing System for the Shadows ~           ║
            ║                                                      ║
            ║   "All journeys begin in darkness..."                ║
            ║                                                      ║
            ║   API running at http://localhost:8080               ║
            ║   H2 Console  at http://localhost:8080/h2-console    ║
            ╚══════════════════════════════════════════════════════╝
            """);
        SpringApplication.run(PhantomExpressApplication.class, args);
    }
}
