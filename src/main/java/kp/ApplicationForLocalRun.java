package kp;

import kp.destinations.KpDestination;
import kp.originators.KpOriginator;
import kp.reporters.KpReporter;
import kp.selectors.KpSelector;
import kp.utils.Marker;
import kp.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandles;
import java.util.Optional;

import static kp.Constants.*;

/**
 * This application should be executed locally, not in Docker.
 */
public class ApplicationForLocalRun {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass().getName());

    /**
     * Private constructor to prevent instantiation.
     */
    private ApplicationForLocalRun() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * The primary entry point for launching the application.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {

        Utils.setRunLocally(true);
        Utils.setServiceUrl("pulsar://localhost:6650");
        final String selection = Optional.ofNullable(args)
                .filter(arg -> arg.length > 0).map(arg -> arg[0]).orElse("");

        if ("reporter".equals(selection)) {
            startThread(new KpReporter()::process);
        } else {
            startThread(() -> new KpDestination().process(TOPIC_DEST_1));
            startThread(() -> new KpDestination().process(TOPIC_DEST_2));
            startThread(() -> new KpSelector().process(TOPIC_SELECT_ORIG, TOPIC_ORIG_1, TOPIC_ORIG_2));
            startThread(() -> new KpSelector().process(TOPIC_SELECT_DEST, TOPIC_DEST_1, TOPIC_DEST_2));
            startThread(() -> new KpOriginator().process(TOPIC_ORIG_1, Marker.ODD));
            startThread(() -> new KpOriginator().process(TOPIC_ORIG_2, Marker.EVEN));
        }
        logger.info("main():");
    }

    /**
     * Starts the thread.
     *
     * @param task the task
     */
    private static void startThread(Runnable task) {
        new Thread(task).start();
    }
}
