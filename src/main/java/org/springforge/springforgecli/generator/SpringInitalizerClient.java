package org.springforge.springforgecli.generator;

import org.springforge.springforgecli.model.Dependency;
import org.springforge.springforgecli.model.ProjectConfig;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.stream.Collectors;

public class SpringInitalizerClient {

    public URI buildURI(ProjectConfig config){
        String url = "https://start.spring.io/starter.zip"
                + "?type=" + config.getBuildTool()
                + "&language=" + config.getLanguage()
                + "&bootVersion=" + config.getSpringBootVersion()
                + "&baseDir=" + URLEncoder.encode(config.getProjectName(), StandardCharsets.UTF_8)
                + "&groupId=" + URLEncoder.encode(config.getGroupId(), StandardCharsets.UTF_8)
                + "&artifactId=" + URLEncoder.encode(config.getArtifactId(), StandardCharsets.UTF_8)
                + "&name=" + config.getProjectName()
                + "&packageName=" + config.getPackageName()
                + "&javaVersion=" + config.getJavaVersion()
                + "&dependencies=" + config.getDependencies().stream()
                .map(Dependency::getId)
                .collect(Collectors.joining(","));
        return URI.create(url);
    }
    public void callSpringInitalizer(ProjectConfig config) {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(buildURI(config))
                .build();

        try {
            HttpResponse<Path> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofFile(
                            Path.of(config.getProjectName() + ".zip")
                    )
            );
            if (response.statusCode() == 200) {
                System.out.println("Project downloaded successfully.");
            } else {
                System.out.println("Failed : " + response);
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
