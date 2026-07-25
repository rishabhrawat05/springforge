package org.springforge.springforgecli.model;

import java.util.ArrayList;
import java.util.List;

public class Metadata {

    private List<String> bootVersions = new ArrayList<>();
    private List<String> javaVersions = new ArrayList<>();
    private List<String> buildTools = new ArrayList<>();
    private List<Dependency> dependencies = new ArrayList<>();

    public List<String> getBootVersions() {
        return bootVersions;
    }

    public void setBootVersions(List<String> bootVersions) {
        this.bootVersions = bootVersions;
    }

    public List<String> getBuildTools() {
        return buildTools;
    }

    public void setBuildTools(List<String> buildTools) {
        this.buildTools = buildTools;
    }

    public List<Dependency> getDependencies() {
        return dependencies;
    }

    public void setDependencies(List<Dependency> dependencies) {
        this.dependencies = dependencies;
    }

    public List<String> getJavaVersions() {
        return javaVersions;
    }

    public void setJavaVersions(List<String> javaVersions) {
        this.javaVersions = javaVersions;
    }
}