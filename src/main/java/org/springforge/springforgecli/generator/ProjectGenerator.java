package org.springforge.springforgecli.generator;

import org.springforge.springforgecli.model.ProjectConfig;
import org.springforge.springforgecli.terminal.TerminalController;

public class ProjectGenerator {

    public void generateProject(ProjectConfig config, TerminalController terminal) {
        SpringInitalizerClient client = new SpringInitalizerClient();
        client.callSpringInitalizer(config, terminal);
    }
}
