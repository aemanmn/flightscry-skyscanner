package com.hoen.scanner;

import io.dropwizard.Application;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import com.fasterxml.jackson.annotation.JsonProperty;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

// Main Application Class
public class HoenScannerApplication extends Application<HoenScannerConfiguration> {
    private List<SearchResult> searchResults;

    public static void main(String[] args) throws Exception {
        new HoenScannerApplication().run(args);
    }

    @Override
    public void initialize(Bootstrap<HoenScannerConfiguration> bootstrap) {
        // Initialization if needed
    }

    @Override
    public void run(HoenScannerConfiguration configuration, Environment environment) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        List<SearchResult> hotels = objectMapper.readValue(Files.readAllBytes(Paths.get("resources/hotels.json")), new TypeReference<>() {});
        List<SearchResult> rentalCars = objectMapper.readValue(Files.readAllBytes(Paths.get("resources/rental_cars.json")), new TypeReference<>() {});
        
        searchResults = hotels;
        searchResults.addAll(rentalCars);

        environment.jersey().register(new SearchResource(searchResults));
    }
}

// Configuration Class
class HoenScannerConfiguration extends io.dropwizard.Configuration {
}

// Search Class
class Search {
    @JsonProperty
    private String city;

    public String getCity() {
        return city;
    }
}

// Search Result Class
class SearchResult {
    @JsonProperty
    private String city;
    @JsonProperty
    private String kind;
    @JsonProperty
    private String title;

    public String getCity() {
        return city;
    }
    public String getKind() {
        return kind;
    }
    public String getTitle() {
        return title;
    }
}

// Search Resource - API Endpoint
@Path("/search")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
class SearchResource {
    private final List<SearchResult> searchResults;

    public SearchResource(List<SearchResult> searchResults) {
        this.searchResults = searchResults;
    }

    @POST
    public List<SearchResult> search(Search search) {
        return searchResults.stream()
                .filter(result -> result.getCity().equalsIgnoreCase(search.getCity()))
                .collect(Collectors.toList());
    }
}
