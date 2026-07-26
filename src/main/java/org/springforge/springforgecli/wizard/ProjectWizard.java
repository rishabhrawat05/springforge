package org.springforge.springforgecli.wizard;

import org.springforge.springforgecli.model.Dependency;
import org.springforge.springforgecli.model.Metadata;
import org.springforge.springforgecli.model.ProjectConfig;
import org.springforge.springforgecli.terminal.*;

import java.util.List;
import java.util.stream.Collectors;

public final class ProjectWizard {

    private final Metadata metadata;

    public ProjectWizard(Metadata metadata) {
        this.metadata = metadata;
    }

    public ProjectConfig ask(ProjectConfig config, TerminalController terminal) {
        terminal.writeLine(Theme.title("^-^", "Thank you for using SpringForge"));
        terminal.writeLine(Theme.muted("Create a new Spring Boot project"));

        String projectName = TextInput.of("Project Name")
                .withPlaceholder(config.getProjectName() != null ? config.getProjectName() : "demo")
                .withValidator(v -> v.isBlank() ? "Project name is required" : null)
                .run(terminal);
        config.setProjectName(projectName);

        String groupId = TextInput.of("Group ID")
                .withPlaceholder("org." + (config.getProjectName() != null ? config.getProjectName() : "demo"))
                .withValidator(v -> v.isBlank() ? "Group ID is required" : null)
                .run(terminal);
        config.setGroupId(groupId);
        config.setPackageName(groupId + "." + projectName.replace("-", ""));

        String buildTool = new SelectMenu<>("Build Tool", buildToolOptions()).run(terminal);
        config.setBuildTool(buildTool);

        String javaVersion = new SelectMenu<>("Java Version", asOptions(metadata.getJavaVersions()))
                .run(terminal);
        config.setJavaVersion(javaVersion);

        String springBootVersion = new SelectMenu<>("Spring Boot Version", asOptions(metadata.getBootVersions()))
                .run(terminal);
        config.setSpringBootVersion(springBootVersion);

        List<Dependency> preselected = metadata.getDependencies().stream()
                .filter(d -> config.getPresetDependencyIds().contains(d.getId()))
                .toList();

        List<Dependency> selectedDependencies = new SearchableMultiSelect<>(
                "Dependencies",
                metadata.getDependencies(),
                Dependency::getName,
                preselected
        ).run(terminal);
        config.setDependencies(selectedDependencies);

        boolean confirmed = new ConfirmationDialog(
                "Create " + projectName + " with these settings?", true
        ).run(terminal);

        if (!confirmed) {
            throw new WizardCancelledException("Confirmation");
        }

        return config;
    }

    private List<SelectOption<String>> asOptions(List<String> values) {
        return values.stream()
                .map(value -> SelectOption.of(value, value))
                .collect(Collectors.toList());
    }

    /**
     * Spring Initializr's "type" ids look like "gradle-project-kotlin" - prettify for display.
     */
    private List<SelectOption<String>> buildToolOptions() {
        return metadata.getBuildTools().stream()
                .map(id -> SelectOption.of(prettify(id), id))
                .collect(Collectors.toList());
    }

    private String prettify(String id) {
        String[] parts = id.split("-");
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }
}
