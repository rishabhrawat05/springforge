package org.springforge.springforgecli;

import org.springforge.springforgecli.commands.CreateCommand;
import picocli.CommandLine;

@CommandLine.Command(
        name = "springforge",
        subcommands = CreateCommand.class,
        mixinStandardHelpOptions = true,
        version = "0.0.1"
)
public class SpringForgeCLI implements Runnable {

    @Override
    public void run() {
        System.out.println("Welcome to SpringForge ^-^");
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new SpringForgeCLI()).execute(args);
        System.exit(exitCode);
    }
}