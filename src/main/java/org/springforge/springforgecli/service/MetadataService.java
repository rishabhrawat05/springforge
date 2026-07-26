package org.springforge.springforgecli.service;

import org.springforge.springforgecli.model.DependencyPresets;
import org.springforge.springforgecli.model.Metadata;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springforge.springforgecli.model.Dependency;

public class MetadataService {

    private static final String METADATA_URL =
            "https://start.spring.io/metadata/client";

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public Metadata fetchMetadata() throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(METADATA_URL))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Unable to fetch Spring Initializr metadata. Status: "
                            + response.statusCode()
            );
        }

        JsonNode root = mapper.readTree(response.body());

        Metadata metadata = new Metadata();

        parseBootVersions(root, metadata);
        parseJavaVersions(root, metadata);
        parseBuildTools(root, metadata);
        parseDependencies(root, metadata);

        return metadata;
    }

    private void parseBootVersions(JsonNode root, Metadata metadata) {

        JsonNode versions = root.path("bootVersion").path("values");

        for (JsonNode version : versions) {
            metadata.getBootVersions()
                    .add(version.path("id").asText());
        }
    }

    private void parseJavaVersions(JsonNode root, Metadata metadata) {

        JsonNode versions = root.path("javaVersion").path("values");

        for (JsonNode version : versions) {
            metadata.getJavaVersions()
                    .add(version.path("id").asText());
        }
    }

    private void parseBuildTools(JsonNode root, Metadata metadata) {

        JsonNode types = root.path("type").path("values");

        for (JsonNode type : types) {
            metadata.getBuildTools()
                    .add(type.path("id").asText());
        }
    }

    private void parseDependencies(JsonNode root, Metadata metadata) {

        JsonNode groups = root.path("dependencies").path("values");

        for (JsonNode group : groups) {

            String category = group.path("name").asText();
            for (JsonNode dependency : group.path("values")) {

                Dependency dep = new Dependency();

                dep.setId(dependency.path("id").asText());
                dep.setName(dependency.path("name").asText());
                dep.setDescription(dependency.path("description").asText());
                dep.setCategory(category);

                metadata.getDependencies().add(dep);
            }
        }
    }
}