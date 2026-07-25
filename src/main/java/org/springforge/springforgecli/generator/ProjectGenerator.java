package org.springforge.springforgecli.generator;

import org.springforge.springforgecli.model.ProjectConfig;

public class ProjectGenerator {

    public void generateProject(ProjectConfig config) {
        SpringInitalizerClient client = new SpringInitalizerClient();
        client.callSpringInitalizer(config);
    }
}
