import org.apache.commons.cli.*;

import java.util.concurrent.ConcurrentHashMap;

public class Main {
    public static void main(String[] args) throws ParseException {

        //Arguments Command Line
        Options options = new Options();
        options.addOption("p", "port", true, "Port");
        options.addOption("o", "origin", true, "Origin");
        options.addOption("c", "clear-cache", false, "Clear Cache");

        CommandLineParser parser = new DefaultParser();
        CommandLine cmd = parser.parse(options, args);

        String port =  cmd.getOptionValue("port");
        String origin = cmd.getOptionValue("origin");

        if (cmd.hasOption("c")) {
            CacheHandler.clearCache();
        } else {
            CacheHandler.runServer(Integer.parseInt(port), origin);
        }

    }
}
