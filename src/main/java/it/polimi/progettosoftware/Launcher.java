package it.polimi.progettosoftware;

import it.polimi.progettosoftware.client.ClientGUI;
import it.polimi.progettosoftware.server.Server;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Locale;
import java.util.regex.Pattern;


public class Launcher {
    private static final Pattern IP_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4][0-9]|[0-1]?[0-9][0-9]?)\\.){3}" +
                    "(25[0-5]|2[0-4][0-9]|[0-1]?[0-9][0-9]?)$"
    );

    private Launcher() {
        super();
    }

    private static boolean isValidIP(@NonNls final String ip) {
        return null != ip && Launcher.IP_PATTERN.matcher(ip.trim()).matches();
    }

    private static boolean isPartialMatch(@NotNull String input, @NotNull String option) {    // Method to check for partial matches between the input string and the available option
        final String lowerCase = input.toLowerCase(Locale.ROOT);
        return lowerCase.contains(option.toLowerCase(Locale.ROOT)) || option.toLowerCase(Locale.ROOT).contains(lowerCase);
    }

    public static void main(String[] args) {
        String mode = "gui"; // Default mode is GUI
        String ipAddress = "127.0.0.1"; // Default IP address
        try {
            if (null != args && 0 < args.length) {
                final String firstArg = args[0].trim();
                if (Launcher.isPartialMatch(firstArg, "server") || Launcher.isPartialMatch(firstArg, "gui")) {
                    mode = firstArg; // Use the first argument as mode
                    if (1 < args.length && Launcher.isValidIP(args[1])) {
                        ipAddress = args[1]; // Use the second argument as IP address if provided
                    }
                } else if (Launcher.isValidIP(args[0]))
                    ipAddress = args[0]; // Use the first argument as IP address if provided
                else
                    System.out.println("IP given doesn't exist, localhost will be used instead");
            }
            if (Launcher.isPartialMatch(mode, "gui") || mode.isEmpty())
                ClientGUI.launch(args, ipAddress);
            else if (Launcher.isPartialMatch(mode, "server"))
                Server.launch();
            else
                System.out.println("Invalid input. Please enter a valid mode.");
        } catch (final IOException | RuntimeException e) {
            //  Server.launch();

            System.out.println(e);
        }
    }


}