package com.waterquality.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for the API Gateway.
 * 
 * This is the entry point of the Spring Cloud Gateway application.
 * It provides a unified entry point for all microservices in the
 * Water Quality Monitoring system.
 * 
 * The API Gateway routes requests to:
 * - Crowdsourced Data Service (port 8091)
 * - Rewards Service (port 8092)
 * 
 * Features:
 * - Request routing based on path patterns
 * - Load balancing (future enhancement)
 * - Cross-cutting concerns (logging, security)
 * - Simplified client access
 * 
 * Default port: 8080 (configured in application.yml)
 * 
 * Architecture:
 * Client → API Gateway (8090) → Data Service (8091)
 *                              → Rewards Service (8092)
 * 
 * @author KF7014 Advanced Programming
 * @version 1.0
 */
@SpringBootApplication
public class ApiGatewayApplication {

    /**
     * Main method to launch the Spring Boot application.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);

        System.out.println("\n==============================================");
        System.out.println("API Gateway Started Successfully");
        System.out.println("==============================================");
        System.out.println("Gateway URL: http://localhost:8090");
        System.out.println("==============================================");
        System.out.println("Routing Configuration:");
        System.out.println("");
        System.out.println("  /data/**");
        System.out.println("  → Crowdsourced Data Service (Port 8091)");
        System.out.println("     Examples:");
        System.out.println("     POST   http://localhost:8090/data/submit");
        System.out.println("     GET    http://localhost:8090/data/observations");
        System.out.println("     GET    http://localhost:8090/data/stats");
        System.out.println("");
        System.out.println("  /rewards/**");
        System.out.println("  → Rewards Service (Port 8092)");
        System.out.println("     Examples:");
        System.out.println("     POST   http://localhost:8090/rewards/process");
        System.out.println("     GET    http://localhost:8090/rewards/leaderboard");
        System.out.println("     GET    http://localhost:8090/rewards/points/{id}");
        System.out.println("==============================================");
        System.out.println("Health Check: http://localhost:8090/actuator/health");
        System.out.println("==============================================\n");
    }
}
