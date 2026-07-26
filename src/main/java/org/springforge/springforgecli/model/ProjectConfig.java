package org.springforge.springforgecli.model;

import java.util.List;

public class ProjectConfig {

    private String projectName;
    private String groupId;
    private String packageName;
    private String artifactId;
    private String javaVersion;
    private String springBootVersion;
    private String buildTool = "gradle-project";
    private String language = "java";
    private List<Dependency> dependencies;
    private List<String> presetDependencyIds;

    public String getArtifactId() {
        return artifactId;
    }

    public void setArtifactId(String artifactId) {
        this.artifactId = artifactId;
    }

    public String getBuildTool() {
        return buildTool;
    }

    public void setBuildTool(String buildTool) {
        this.buildTool = buildTool;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getJavaVersion() {
        return javaVersion;
    }

    public void setJavaVersion(String javaVersion) {
        this.javaVersion = javaVersion;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getSpringBootVersion() {
        return springBootVersion;
    }

    public void setSpringBootVersion(String springBootVersion) {
        this.springBootVersion = springBootVersion;
    }
    public List<Dependency> getDependencies() {
        return dependencies;
    }
    public void setDependencies(List<Dependency> dependencies) {
        this.dependencies = dependencies;
    }

    public List<String> getPresetDependencyIds() {
        return presetDependencyIds;
    }
    public void setPresetDependencyIds(List<String> presetDependencyIds) {
        this.presetDependencyIds = presetDependencyIds;
    }
}
