package kp.utils;

import kp.models.*;
import org.apache.pulsar.client.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandles;
import java.math.BigDecimal;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static kp.Constants.*;

/**
 * Utility class for various helper methods.
 */
public final class Utils {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass().getName());
    private static String serviceUrl = "pulsar://pulsar:6650";
    private static boolean runLocally = false;
    private static final Random RANDOM;

    static {
        try {
            RANDOM = SecureRandom.getInstanceStrong();
        } catch (NoSuchAlgorithmException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Private constructor to prevent instantiation.
     */
    private Utils() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Retrieves the Pulsar service URL.
     *
     * @return the service URL
     */
    public static String getServiceUrl() {
        return serviceUrl;
    }

    /**
     * Sets the Pulsar service URL.
     *
     * @param serviceUrl the new service URL
     */
    public static void setServiceUrl(String serviceUrl) {
        Utils.serviceUrl = serviceUrl;
    }

    /**
     * Checks if running locally.
     *
     * @return true if running locally, false otherwise
     */
    public static boolean isRunLocally() {
        return runLocally;
    }

    /**
     * Sets the 'run locally' flag.
     *
     * @param runLocally the new value for the 'run locally' flag
     */
    public static void setRunLocally(boolean runLocally) {
        Utils.runLocally = runLocally;
    }

    /**
     * Creates a new {@link PulsarClient} instance.
     *
     * @return a new {@link PulsarClient}
     * @throws PulsarClientException if there is an error creating the client
     */
    public static PulsarClient createPulsarClient() throws PulsarClientException {
        return PulsarClient.builder().serviceUrl(serviceUrl).build();
    }

    /**
     * Creates a new {@link Producer} for the specified topic.
     *
     * @param pulsarClient the {@link PulsarClient} instance
     * @param topic        the topic for the producer
     * @return a new {@link Producer}
     * @throws PulsarClientException if there is an error creating the {@link Producer}
     */
    public static Producer<Information> createProducer(PulsarClient pulsarClient, String topic)
            throws PulsarClientException {

        return pulsarClient.newProducer(Schema.JSON(Information.class)).topic(topic).create();
    }

    /**
     * Creates a new {@link Consumer} with a {@link MessageListener} and subscribes to it.
     *
     * @param pulsarClient    the {@link PulsarClient} instance
     * @param topic           the topic for the {@link Consumer}
     * @param messageListener the {@link MessageListener} for the {@link Consumer}
     * @return a new {@link Consumer}
     * @throws PulsarClientException if there is an error creating the {@link Consumer}
     */
    public static Consumer<Information> createConsumer(PulsarClient pulsarClient, String topic,
                                                       MessageListener<Information> messageListener)
            throws PulsarClientException {

        return pulsarClient.newConsumer(Schema.JSON(Information.class))
                .subscriptionName(KP_SUBSCRIPTION).topic(topic).messageListener(messageListener).subscribe();
    }

    /**
     * Creates a new {@link Consumer} and subscribes to it.
     *
     * @param pulsarClient the {@link PulsarClient} instance
     * @param topic        the topic for the {@link Consumer}
     * @return a new {@link Consumer}
     * @throws PulsarClientException if there is an error creating the {@link Consumer}
     */
    public static Consumer<Information> createConsumer(PulsarClient pulsarClient, String topic)
            throws PulsarClientException {

        return pulsarClient.newConsumer(Schema.JSON(Information.class))
                .subscriptionName(KP_SUBSCRIPTION).topic(topic).subscribe();
    }

    /**
     * Creates a new {@link Consumer} with <i>Failover</i> {@link SubscriptionType} and subscribes to it.
     *
     * @param pulsarClient the {@link PulsarClient} instance
     * @param topic        the topic for the {@link Consumer}
     * @return a new {@link Consumer}
     * @throws PulsarClientException if there is an error creating the {@link Consumer}
     */
    public static Consumer<Information> createConsumerWithFailover(PulsarClient pulsarClient, String topic)
            throws PulsarClientException {

        return pulsarClient.newConsumer(Schema.JSON(Information.class))
                .subscriptionName(KP_SUBSCRIPTION).topic(topic)
                .subscriptionType(SubscriptionType.Failover).subscribe();
    }

    /**
     * Creates a new {@link Reader}.
     *
     * @param pulsarClient the {@link PulsarClient} instance
     * @param topic        the topic for the {@link Reader}
     * @return a new {@link Reader}
     * @throws PulsarClientException if there is an error creating the {@link Reader}
     */
    public static Reader<Information> createReader(PulsarClient pulsarClient, String topic)
            throws PulsarClientException {

        return pulsarClient.newReader(Schema.JSON(Information.class))
                .topic(topic).startMessageId(MessageId.earliest).create();
    }

    /**
     * Creates a new {@link Reader} for a list of topics.
     *
     * @param pulsarClient the {@link PulsarClient} instance
     * @param topicList    the list of topics for the {@link Reader}
     * @param messageId    the start message id for the {@link Reader}
     * @return a new {@link Reader}
     * @throws PulsarClientException if there is an error creating the {@link Reader}
     */
    public static Reader<Information> createReader(PulsarClient pulsarClient, List<String> topicList,
                                                   MessageId messageId) throws PulsarClientException {

        return pulsarClient.newReader(Schema.JSON(Information.class))
                .topics(topicList).startMessageId(messageId).create();
    }

    /**
     * Creates a new {@link Information} instance.
     *
     * @param id    the id of the {@link Information}
     * @param label the label of the {@link Information}
     * @return a new {@link Information} instance
     */
    public static Information createInformation(long id, String label) {

        return new Information(id, label, ApprovalStatus.OPEN, createDepartments(id));
    }

    /**
     * Creates the list of {@link Department}s.
     *
     * @param informationId the {@link Information} id
     * @return the list of {@link Department}s
     */
    private static List<Department> createDepartments(long informationId) {

        return IntStream.rangeClosed(1, 2).mapToObj(i -> {
            final long id = 10 * informationId + i;
            final BigDecimal budget = BigDecimal.valueOf(RANDOM.nextLong())
                    .add(BigDecimal.valueOf(RANDOM.nextDouble()));
            return new Department(id, "name-" + id, budget, createEmployees(id));
        }).toList();
    }

    /**
     * Creates the list of {@link Employee}s.
     *
     * @param departmentId the {@link Department} id
     * @return the list of {@link Employee}s.
     */
    private static List<Employee> createEmployees(long departmentId) {

        return IntStream.rangeClosed(1, 3).mapToObj(i -> {
            long id = 10 * departmentId + i;
            return new Employee(id, "f-name-" + id, "l-name-" + id, Title.values()[i - 1]);
        }).toList();
    }

    /**
     * Pauses execution for a default number of milliseconds.
     *
     * @return true if the pause was successful, false if interrupted
     */
    public static boolean sleepMillis() {
        return sleepMillis(MILLIS_TO_SLEEP);
    }

    /**
     * Pauses execution for a specified number of milliseconds.
     *
     * @param milliseconds the number of milliseconds to pause
     * @return true if the pause was successful, false if interrupted
     */
    public static boolean sleepMillis(long milliseconds) {

        try {
            TimeUnit.MILLISECONDS.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Preserve interrupt status
            logger.error("sleepMillis(): InterruptedException[{}]", e.getMessage());
            return false;
        }
        return true;
    }

    /**
     * Pauses execution for a default number of seconds.
     *
     * @return true if the pause was successful, false if interrupted
     */
    public static boolean sleepSeconds() {

        try {
            TimeUnit.SECONDS.sleep(SECONDS_TO_SLEEP);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Preserve interrupt status
            logger.error("sleepSeconds(): InterruptedException[{}]", e.getMessage());
            return false;
        }
        return true;
    }

    /**
     * Creates a random label.
     *
     * @return a random label
     */
    public static String createLabel() {
        return "%03d".formatted(RANDOM.nextInt(999));
    }

}
