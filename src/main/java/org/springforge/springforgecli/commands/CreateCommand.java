package org.springforge.springforgecli.commands;

import org.springforge.springforgecli.generator.ProjectGenerator;
import org.springforge.springforgecli.model.Metadata;
import org.springforge.springforgecli.model.ProjectConfig;
import org.springforge.springforgecli.service.MetadataService;
import org.springforge.springforgecli.wizard.ProjectWizard;
import picocli.CommandLine;

import java.io.IOException;

@CommandLine.Command(name = "create")
public class CreateCommand implements Runnable {

    @CommandLine.Parameters(index = "0", description = "Project Name")
    private String projectName;

    @Override
    public void run() {

        try {
            MetadataService metadataService = new MetadataService();
            ProjectConfig config = new ProjectConfig();
            ProjectGenerator generator = new ProjectGenerator();
            Metadata metadata = metadataService.fetchMetadata();
            ProjectWizard wizard = new ProjectWizard(metadata);
            config.setProjectName(projectName);
            config.setArtifactId(projectName);
            wizard.ask(config);
            generator.generateProject(config);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }


    }
}