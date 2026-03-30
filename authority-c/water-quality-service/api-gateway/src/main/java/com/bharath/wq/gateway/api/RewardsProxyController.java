package com.bharath.wq.gateway.api;

import com.bharath.wq.gateway.config.UpstreamsProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/rewards")
public class RewardsProxyController {

  private final WebClient web;
  private final UpstreamsProperties upstreams;
  private final ObjectMapper objectMapper;

  public RewardsProxyController(WebClient.Builder builder, UpstreamsProperties ups, ObjectMapper om) {
    this.web = builder.build();
    this.upstreams = ups;
    this.objectMapper = om;
  }

  @PostMapping("/ingest")
  public ResponseEntity<?> ingest(@RequestBody String json) {
    // Validate and enrich JSON with default values before forwarding
    try {
      JsonNode jsonNode = objectMapper.readTree(json);
      Map<String, Object> enrichedEvent = new HashMap<>();
      
      // Provide defaults for required fields if missing
      if (jsonNode.has("id") && !jsonNode.get("id").asText().trim().isEmpty()) {
        enrichedEvent.put("id", jsonNode.get("id").asText());
      } else {
        enrichedEvent.put("id", UUID.randomUUID().toString());
      }
      
      if (jsonNode.has("citizenId") && !jsonNode.get("citizenId").asText().trim().isEmpty()) {
        enrichedEvent.put("citizenId", jsonNode.get("citizenId").asText());
      } else {
        enrichedEvent.put("citizenId", "test-citizen-" + UUID.randomUUID().toString().substring(0, 8));
      }
      
      // Optional fields with defaults
      if (jsonNode.has("authority") && !jsonNode.get("authority").asText().trim().isEmpty()) {
        enrichedEvent.put("authority", jsonNode.get("authority").asText());
      } else {
        enrichedEvent.put("authority", "authority-c");
      }
      
      if (jsonNode.has("temperatureC")) {
        enrichedEvent.put("temperatureC", jsonNode.get("temperatureC").asDouble());
      } else if (jsonNode.has("temperature")) {
        enrichedEvent.put("temperatureC", jsonNode.get("temperature").asDouble());
      }
      
      if (jsonNode.has("pH")) {
        enrichedEvent.put("pH", jsonNode.get("pH").asDouble());
      } else if (jsonNode.has("ph")) {
        enrichedEvent.put("pH", jsonNode.get("ph").asDouble());
      }
      
      if (jsonNode.has("alkalinityMgL")) {
        enrichedEvent.put("alkalinityMgL", jsonNode.get("alkalinityMgL").asDouble());
      } else if (jsonNode.has("alkalinity")) {
        enrichedEvent.put("alkalinityMgL", jsonNode.get("alkalinity").asDouble());
      }
      
      if (jsonNode.has("turbidityNTU")) {
        enrichedEvent.put("turbidityNTU", jsonNode.get("turbidityNTU").asDouble());
      } else if (jsonNode.has("turbidity")) {
        enrichedEvent.put("turbidityNTU", jsonNode.get("turbidity").asDouble());
      }
      
      // Observations - convert array to Set if present
      if (jsonNode.has("observations")) {
        if (jsonNode.get("observations").isArray()) {
          Set<String> obsSet = new HashSet<>();
          for (JsonNode obs : jsonNode.get("observations")) {
            obsSet.add(obs.asText());
          }
          enrichedEvent.put("observations", obsSet);
        } else {
          enrichedEvent.put("observations", new HashSet<>());
        }
      } else {
        enrichedEvent.put("observations", new HashSet<>());
      }
      
      // Image paths
      if (jsonNode.has("imagePaths") && jsonNode.get("imagePaths").isArray()) {
        List<String> imagePaths = new ArrayList<>();
        for (JsonNode img : jsonNode.get("imagePaths")) {
          imagePaths.add(img.asText());
        }
        enrichedEvent.put("imagePaths", imagePaths);
      } else if (jsonNode.has("images") && jsonNode.get("images").isArray()) {
        List<String> imagePaths = new ArrayList<>();
        for (JsonNode img : jsonNode.get("images")) {
          imagePaths.add(img.asText());
        }
        enrichedEvent.put("imagePaths", imagePaths);
      } else {
        enrichedEvent.put("imagePaths", new ArrayList<>());
      }
      
      // CreatedAt - use current time if not provided
      if (jsonNode.has("createdAt")) {
        enrichedEvent.put("createdAt", jsonNode.get("createdAt").asText());
      } else {
        enrichedEvent.put("createdAt", Instant.now().toString());
      }
      
      // Convert enriched event back to JSON
      String enrichedJson = objectMapper.writeValueAsString(enrichedEvent);
      
      final URI uri = URI.create(upstreams.getRewards() + "/rewards/ingest");
      ResponseEntity<String> response = web.post()
          .uri(uri)
          .contentType(MediaType.APPLICATION_JSON)
          .bodyValue(enrichedJson)
          .retrieve()
          .toEntity(String.class)
          .block();
      
      // Ensure successful processing - rewards service returns 202 ACCEPTED
      if (response != null && response.getStatusCode().is2xxSuccessful()) {
        return response;
      } else {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.put("error", "Internal Server Error");
        error.put("message", "Failed to process observation event");
        error.put("path", "/api/rewards/ingest");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
      }
    } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
      Map<String, Object> error = new HashMap<>();
      error.put("status", HttpStatus.BAD_REQUEST.value());
      error.put("error", "Bad Request");
      error.put("message", "Invalid JSON format: " + e.getMessage());
      error.put("path", "/api/rewards/ingest");
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
      throw e; // Let GatewayErrorAdvice handle it
    } catch (org.springframework.web.reactive.function.client.WebClientException e) {
      Map<String, Object> error = new HashMap<>();
      error.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
      error.put("error", "Service Unavailable");
      error.put("message", "Rewards service is currently unavailable: " + e.getMessage());
      error.put("path", "/api/rewards/ingest");
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }
  }

  @GetMapping("/citizens/{id}")
  public ResponseEntity<String> getTotals(@PathVariable("id") String id) {
    final URI uri = URI.create(upstreams.getRewards() + "/rewards/citizens/" + id);
    try {
      return web.get().uri(uri).retrieve().toEntity(String.class).block();
    } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
      throw e; // Let GatewayErrorAdvice handle it
    } catch (org.springframework.web.reactive.function.client.WebClientException e) {
      throw e; // Let GatewayErrorAdvice handle it
    }
  }

  @GetMapping("/leaderboard")
  public ResponseEntity<?> leaderboard(
      @RequestParam(name = "authority", required = false) String authority,
      @RequestParam(name = "limit", defaultValue = "3") int limit) {
    
    // Validate limit parameter
    if (limit < 1 || limit > 50) {
      Map<String, Object> error = new HashMap<>();
      error.put("status", HttpStatus.BAD_REQUEST.value());
      error.put("error", "Bad Request");
      error.put("message", "Invalid limit parameter. Must be between 1 and 50.");
      error.put("path", "/api/rewards/leaderboard");
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    // Use default authority if not provided
    if (authority == null || authority.isEmpty()) {
      authority = "authority-c";
    }

    final URI uri =
        UriComponentsBuilder.fromHttpUrl(upstreams.getRewards())
            .path("/rewards/leaderboard")
            .queryParam("authority", authority)
            .queryParam("limit", limit)
            .build(true)
            .toUri();

    try {
      String responseJson = web.get().uri(uri).retrieve().bodyToMono(String.class).block();
      
      // Transform response to contract format
      JsonNode leaderboardArray = objectMapper.readTree(responseJson);
      List<Map<String, Object>> response = new ArrayList<>();
      
      if (leaderboardArray.isArray()) {
        int rank = 1;
        for (JsonNode entry : leaderboardArray) {
          Map<String, Object> transformed = new HashMap<>();
          transformed.put("contributorId", entry.has("citizenId") 
              ? entry.get("citizenId").asText() 
              : "");
          transformed.put("points", entry.has("points") ? entry.get("points").asLong() : 0);
          transformed.put("rank", rank++);
          response.add(transformed);
        }
      }
      
      return ResponseEntity.ok(response);
    } catch (WebClientResponseException.ServiceUnavailable | 
             WebClientResponseException.GatewayTimeout e) {
      Map<String, Object> error = new HashMap<>();
      error.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
      error.put("error", "Service Unavailable");
      error.put("message", "Rewards service is currently unavailable");
      error.put("path", "/api/rewards/leaderboard");
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
      throw e; // Let GatewayErrorAdvice handle it
    } catch (org.springframework.web.reactive.function.client.WebClientException e) {
      throw e; // Let GatewayErrorAdvice handle it
    } catch (Exception e) {
      Map<String, Object> error = new HashMap<>();
      error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
      error.put("error", "Internal Server Error");
      error.put("message", "Failed to retrieve leaderboard: " + e.getMessage());
      error.put("path", "/api/rewards/leaderboard");
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
  }
}
