package org.springforge.springforgecli.commands;

import org.springforge.springforgecli.generator.ProjectGenerator;
import org.springforge.springforgecli.model.DependencyPresets;
import org.springforge.springforgecli.model.Metadata;
import org.springforge.springforgecli.model.ProjectConfig;
import org.springforge.springforgecli.service.MetadataService;
import org.springforge.springforgecli.terminal.TerminalController;
import org.springforge.springforgecli.wizard.ProjectWizard;
import picocli.CommandLine;

import java.io.IOException;
import java.util.List;

@CommandLine.Command(name = "create")
public class CreateCommand implements Runnable {

    @CommandLine.Parameters(index = "0", description = "Project Name")
    private String projectName;

    @CommandLine.Option(names = "--web", description = "Preselect Spring Web")
    private boolean web;

    @CommandLine.Option(names = "--jwt", description = "Add JWT support (post-processed, not an Initializr dependency)")
    private boolean jwt;

    @CommandLine.Option(names = "--db", description = "Preselect a database driver: postgres, mysql, h2, mongodb")
    private String db;

    @Override
    public void run() {

        try(TerminalController terminal = new TerminalController()) {
            MetadataService metadataService = new MetadataService();
            ProjectConfig config = new ProjectConfig();
            ProjectGenerator generator = new ProjectGenerator();
            Metadata metadata = metadataService.fetchMetadata();
            ProjectWizard wizard = new ProjectWizard(metadata);

            config.setProjectName(projectName);
            config.setArtifactId(projectName);

            List<String> presetIds = DependencyPresets.resolve(db, metadata);
            config.setPresetDependencyIds(presetIds);

            wizard.ask(config, terminal);
            generator.generateProject(config, terminal);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}