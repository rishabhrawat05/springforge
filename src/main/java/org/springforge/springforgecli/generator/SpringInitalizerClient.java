package org.springforge.springforgecli.generator;

import org.springforge.springforgecli.model.Dependency;
import org.springforge.springforgecli.model.ProjectConfig;
import org.springforge.springforgecli.terminal.TerminalController;
import org.springforge.springforgecli.terminal.Theme;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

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
    public void callSpringInitalizer(ProjectConfig config, TerminalController terminal) {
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
                terminal.writeLine(Theme.success("Project downloaded successfully."));
                Path destDir = Path.of(config.getProjectName());
                terminal.writeLine(Theme.muted("Extracting to " + destDir + "..."));
                unzip(response.body(), destDir);
                terminal.writeLine(Theme.success("Project extracted successfully."));
            } else {

                terminal.writeLine(Theme.error("Failed: " + response));
            }
        } catch (IOException | InterruptedException e) {
            terminal.writeLine(Theme.error("Error: " + e.getMessage()));
            throw new RuntimeException(e);
        }
    }

    private void unzip(Path zipPath, Path destDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path resolvedPath = destDir.resolve(entry.getName()).normalize();
                if (!resolvedPath.startsWith(destDir)) {
                    throw new IOException("Zip entry outside target dir: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(resolvedPath);
                } else {
                    Files.createDirectories(resolvedPath.getParent());
                    Files.copy(zis, resolvedPath, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
        Files.deleteIfExists(zipPath);
    }
}
