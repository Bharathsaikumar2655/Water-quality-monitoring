package com.waterquality.gateway.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * API Adapter Controller for Authority-B
 * 
 * This controller implements the standardized API contract endpoints
 * required by the frontend dashboard. It adapts internal service responses
 * to match the contract format.
 */
@RestController
@RequestMapping("/api")
public class AdapterController {

    private final WebClient dataServiceClient;
    private final WebClient rewardsServiceClient;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AdapterController(WebClient.Builder webClientBuilder, ObjectMapper objectMapper, RestTemplate restTemplate) {
        this.dataServiceClient = webClientBuilder.baseUrl("http://localhost:8091").build();
        this.rewardsServiceClient = webClientBuilder.baseUrl("http://localhost:8092").build();
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * GET /api/observations/count
     * Returns the total count of observations
     */
    @GetMapping("/observations/count")
    public ResponseEntity<?> getObservationCount(
            @RequestParam(name = "authority", required = false) String authority) {
        try {
            String statsJson = dataServiceClient.get()
                    .uri("/api/data/stats")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode statsNode = objectMapper.readTree(statsJson);
            long total = statsNode.has("total") ? statsNode.get("total").asLong() : 0;

            Map<String, Object> response = new HashMap<>();
            response.put("count", total);
            return ResponseEntity.ok(response);
        } catch (WebClientResponseException.ServiceUnavailable | 
                 WebClientResponseException.GatewayTimeout e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(createErrorResponse(HttpStatus.SERVICE_UNAVAILABLE.value(),
                            "Service Unavailable",
                            "Data service is currently unavailable",
                            "/api/observations/count"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Internal Server Error",
                            "Failed to retrieve observation count: " + e.getMessage(),
                            "/api/observations/count"));
        }
    }

    /**
     * GET /api/observations/recent?limit=5
     * Returns recent observations ordered by creation time (newest first)
     */
    @GetMapping("/observations/recent")
    public ResponseEntity<?> getRecentObservations(
            @RequestParam(name = "limit", required = false, defaultValue = "5") int limit,
            @RequestParam(name = "authority", required = false) String authority) {
        
        // Validate limit parameter
        if (limit < 1 || limit > 50) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(HttpStatus.BAD_REQUEST.value(),
                            "Bad Request",
                            "Invalid limit parameter. Must be between 1 and 50.",
                            "/api/observations/recent"));
        }

        try {
            String observationsJson = dataServiceClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/data/observations")
                            .queryParam("limit", limit)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode observationsArray = objectMapper.readTree(observationsJson);
            List<Map<String, Object>> response = new ArrayList<>();

            if (observationsArray.isArray()) {
                for (JsonNode observation : observationsArray) {
                    Map<String, Object> transformed = transformObservation(observation);
                    response.add(transformed);
                }
            }

            // Sort by createdAt descending (newest first) - data service should already do this
            response.sort((a, b) -> {
                String dateA = (String) a.get("createdAt");
                String dateB = (String) b.get("createdAt");
                if (dateA == null || dateB == null) return 0;
                return dateB.compareTo(dateA); // Descending
            });

            return ResponseEntity.ok(response);
        } catch (WebClientResponseException.ServiceUnavailable | 
                 WebClientResponseException.GatewayTimeout e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(createErrorResponse(HttpStatus.SERVICE_UNAVAILABLE.value(),
                            "Service Unavailable",
                            "Data service is currently unavailable",
                            "/api/observations/recent"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Internal Server Error",
                            "Failed to retrieve recent observations: " + e.getMessage(),
                            "/api/observations/recent"));
        }
    }

    /**
     * GET /api/rewards/leaderboard?limit=3
     * Returns top contributors ranked by points
     */
    @GetMapping("/rewards/leaderboard")
    public ResponseEntity<?> getLeaderboard(
            @RequestParam(name = "limit", required = false, defaultValue = "3") int limit,
            @RequestParam(name = "authority", required = false) String authority) {
        
        // Validate limit parameter
        if (limit < 1 || limit > 50) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(HttpStatus.BAD_REQUEST.value(),
                            "Bad Request",
                            "Invalid limit parameter. Must be between 1 and 50.",
                            "/api/rewards/leaderboard"));
        }

        try {
            String leaderboardJson = rewardsServiceClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/rewards/leaderboard")
                            .queryParam("top", limit)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode leaderboardNode = objectMapper.readTree(leaderboardJson);
            List<Map<String, Object>> response = new ArrayList<>();

            // Extract leaderboard array
            JsonNode leaderboardArray = leaderboardNode.has("leaderboard") 
                    ? leaderboardNode.get("leaderboard") 
                    : leaderboardNode;

            if (leaderboardArray.isArray()) {
                int rank = 1;
                for (JsonNode entry : leaderboardArray) {
                    Map<String, Object> transformed = new HashMap<>();
                    transformed.put("contributorId", entry.has("citizenId") 
                            ? entry.get("citizenId").asText() 
                            : entry.has("contributorId") ? entry.get("contributorId").asText() : "");
                    transformed.put("points", entry.has("points") ? entry.get("points").asInt() : 0);
                    
                    // Add badge field - check for badges array or tier field
                    if (entry.has("badges") && entry.get("badges").isArray() && entry.get("badges").size() > 0) {
                        // Get the highest tier badge (last in array, or use tier field)
                        JsonNode badges = entry.get("badges");
                        String highestBadge = badges.get(badges.size() - 1).asText();
                        transformed.put("badge", highestBadge);
                    } else if (entry.has("tier")) {
                        transformed.put("badge", entry.get("tier").asText());
                    } else {
                        transformed.put("badge", "None");
                    }
                    
                    transformed.put("rank", rank++);
                    response.add(transformed);
                }
            }

            return ResponseEntity.ok(response);
        } catch (WebClientResponseException.ServiceUnavailable | 
                 WebClientResponseException.GatewayTimeout e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(createErrorResponse(HttpStatus.SERVICE_UNAVAILABLE.value(),
                            "Service Unavailable",
                            "Rewards service is currently unavailable",
                            "/api/rewards/leaderboard"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Internal Server Error",
                            "Failed to retrieve leaderboard: " + e.getMessage(),
                            "/api/rewards/leaderboard"));
        }
    }

    /**
     * POST /api/crowdsourced/submit
     * Submit a new observation
     * Transforms the request to match the data service format and forwards it
     */
    @PostMapping("/crowdsourced/submit")
    public ResponseEntity<?> submitObservation(@RequestBody Map<String, Object> request) {
        try {
            // Transform the request to match data service format
            Map<String, Object> transformedRequest = transformSubmissionRequest(request);
            
            // Set up headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(transformedRequest, headers);
            
            // Forward to data service using RestTemplate (synchronous, no blocking issues)
            ResponseEntity<String> response = restTemplate.exchange(
                    "http://localhost:8091/api/data/submit",
                    HttpMethod.POST,
                    entity,
                    String.class
            );
            
            // Parse and return the response
            JsonNode responseNode = objectMapper.readTree(response.getBody());
            return ResponseEntity.status(HttpStatus.CREATED).body(responseNode);
        } catch (HttpServerErrorException.ServiceUnavailable e) {
            // Handle service unavailable (most specific)
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(createErrorResponse(HttpStatus.SERVICE_UNAVAILABLE.value(),
                            "Service Unavailable",
                            "Data service is currently unavailable",
                            "/api/crowdsourced/submit"));
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            // Forward error response from data service (HTTP errors)
            try {
                JsonNode errorNode = objectMapper.readTree(e.getResponseBodyAsString());
                return ResponseEntity.status(e.getStatusCode())
                        .body(errorNode);
            } catch (Exception ex) {
                return ResponseEntity.status(e.getStatusCode())
                        .body(createErrorResponse(e.getStatusCode().value(),
                                "Bad Request",
                                e.getMessage(),
                                "/api/crowdsourced/submit"));
            }
        } catch (RestClientException e) {
            // Handle connection errors (connection refused, timeout, etc.)
            // This catches RestClientException that are not HTTP errors
            if (e.getMessage() != null && 
                (e.getMessage().contains("Connection refused") || 
                 e.getMessage().contains("timeout") ||
                 e.getMessage().contains("I/O error"))) {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(createErrorResponse(HttpStatus.SERVICE_UNAVAILABLE.value(),
                                "Service Unavailable",
                                "Data service is currently unavailable",
                                "/api/crowdsourced/submit"));
            }
            // Fall through to general error handling
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Internal Server Error",
                            "Failed to submit observation: " + e.getMessage(),
                            "/api/crowdsourced/submit"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Internal Server Error",
                            "Failed to submit observation: " + e.getMessage(),
                            "/api/crowdsourced/submit"));
        }
    }

    /**
     * Transforms a submission request from frontend format to data service format
     * Handles both formats:
     * 1. Frontend format: { citizenId, postcode, temperature, ph, alkalinity, turbidity, observations }
     * 2. Already nested: { citizenId, postcode, measurements: { temperature, ph, ... }, observations }
     * Data service expects: { citizenId, postcode, measurements: { temperature, ph, alkalinity, turbidity }, observations }
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> transformSubmissionRequest(Map<String, Object> request) {
        Map<String, Object> transformed = new HashMap<>();
        
        // Copy required fields
        if (request.containsKey("citizenId")) {
            transformed.put("citizenId", request.get("citizenId"));
        }
        if (request.containsKey("postcode")) {
            transformed.put("postcode", request.get("postcode"));
        }
        
        // Handle measurements - check if already nested or at top level
        Map<String, Object> measurements = new HashMap<>();
        
        if (request.containsKey("measurements") && request.get("measurements") instanceof Map) {
            // Already has nested measurements object - copy it
            Map<String, Object> existingMeasurements = (Map<String, Object>) request.get("measurements");
            measurements.putAll(existingMeasurements);
        } else {
            // Build measurements object from top-level fields
            if (request.containsKey("temperature") && request.get("temperature") != null) {
                measurements.put("temperature", request.get("temperature"));
            }
            if (request.containsKey("ph") && request.get("ph") != null) {
                measurements.put("ph", request.get("ph"));
            }
            if (request.containsKey("alkalinity") && request.get("alkalinity") != null) {
                measurements.put("alkalinity", request.get("alkalinity"));
            }
            if (request.containsKey("turbidity") && request.get("turbidity") != null) {
                measurements.put("turbidity", request.get("turbidity"));
            }
        }
        
        // Only add measurements object if it has at least one value
        if (!measurements.isEmpty()) {
            transformed.put("measurements", measurements);
        }
        
        // Copy observations if present
        if (request.containsKey("observations")) {
            transformed.put("observations", request.get("observations"));
        }
        
        // Copy images if present
        if (request.containsKey("images")) {
            transformed.put("images", request.get("images"));
        }
        
        return transformed;
    }

    /**
     * Transforms an observation from Authority-B format to contract format
     */
    private Map<String, Object> transformObservation(JsonNode observation) {
        Map<String, Object> result = new HashMap<>();
        
        // Postcode
        if (observation.has("postcode")) {
            result.put("postcode", observation.get("postcode").asText());
        }
        
        // Measurements object - fields are at top level in the response
        Map<String, Object> measurements = new HashMap<>();
        // Check for nested measurements object first (for compatibility)
        if (observation.has("measurements") && observation.get("measurements").isObject()) {
            JsonNode measurementsNode = observation.get("measurements");
            if (measurementsNode.has("temperature")) {
                measurements.put("temp", measurementsNode.get("temperature").asDouble());
            }
            if (measurementsNode.has("ph")) {
                measurements.put("ph", measurementsNode.get("ph").asDouble());
            }
            if (measurementsNode.has("alkalinity")) {
                measurements.put("alk", measurementsNode.get("alkalinity").asDouble());
            }
            if (measurementsNode.has("turbidity")) {
                measurements.put("turbidity", measurementsNode.get("turbidity").asDouble());
            }
        } else {
            // Check for fields at top level (actual format from data service)
            if (observation.has("temperature") && !observation.get("temperature").isNull()) {
                measurements.put("temp", observation.get("temperature").asDouble());
            }
            if (observation.has("ph") && !observation.get("ph").isNull()) {
                measurements.put("ph", observation.get("ph").asDouble());
            }
            if (observation.has("alkalinity") && !observation.get("alkalinity").isNull()) {
                measurements.put("alk", observation.get("alkalinity").asDouble());
            }
            if (observation.has("turbidity") && !observation.get("turbidity").isNull()) {
                measurements.put("turbidity", observation.get("turbidity").asDouble());
            }
        }
        result.put("measurements", measurements);
        
        // Observation text - check for observations array or observation field
        if (observation.has("observations") && observation.get("observations").isArray()) {
            List<String> obsList = StreamSupport.stream(
                    observation.get("observations").spliterator(), false)
                    .map(JsonNode::asText)
                    .collect(Collectors.toList());
            result.put("observation", String.join(", ", obsList));
        } else if (observation.has("observation")) {
            result.put("observation", observation.get("observation").asText());
        }
        
        // CreatedAt - check for various timestamp fields
        if (observation.has("submittedAt")) {
            result.put("createdAt", observation.get("submittedAt").asText());
        } else if (observation.has("createdAt")) {
            result.put("createdAt", observation.get("createdAt").asText());
        } else if (observation.has("timestamp")) {
            result.put("createdAt", observation.get("timestamp").asText());
        }
        
        // Contributor ID
        if (observation.has("citizenId")) {
            result.put("contributorId", observation.get("citizenId").asText());
        } else if (observation.has("contributorId")) {
            result.put("contributorId", observation.get("contributorId").asText());
        }
        
        return result;
    }

    /**
     * Creates a standardized error response
     */
    private Map<String, Object> createErrorResponse(int status, String error, String message, String path) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", ZonedDateTime.now(ZoneId.of("UTC")).format(DateTimeFormatter.ISO_INSTANT));
        errorResponse.put("status", status);
        errorResponse.put("error", error);
        errorResponse.put("message", message);
        errorResponse.put("path", path);
        return errorResponse;
    }
}

