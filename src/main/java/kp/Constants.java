package kp;

/**
 * Contains constant values used across the application.
 */
public final class Constants {

    /**
     * Key for messages.
     */
    public static final String KP_KEY = "kp-key";

    /**
     * Subscription topic.
     */
    public static final String KP_SUBSCRIPTION = "kp-subscription";

    /**
     * Prefix for topic types, tenant, and namespace.
     */
    private static final String TYPE_TENANT_NAMESPACE = "persistent://kp-tenant/kp-namespace/";

    /**
     * First originator topic.
     */
    public static final String TOPIC_ORIG_1 = TYPE_TENANT_NAMESPACE + "orig-1";

    /**
     * Second originator topic.
     */
    public static final String TOPIC_ORIG_2 = TYPE_TENANT_NAMESPACE + "orig-2";

    /**
     * Destination selector topic.
     */
    public static final String TOPIC_SELECT_DEST = TYPE_TENANT_NAMESPACE + "select-dest";

    /**
     * Originator selector topic.
     */
    public static final String TOPIC_SELECT_ORIG = TYPE_TENANT_NAMESPACE + "select-orig";

    /**
     * First destination topic.
     */
    public static final String TOPIC_DEST_1 = TYPE_TENANT_NAMESPACE + "dest-1";

    /**
     * Second destination topic.
     */
    public static final String TOPIC_DEST_2 = TYPE_TENANT_NAMESPACE + "dest-2";

    /**
     * Number of seconds to sleep.
     */
    public static final long SECONDS_TO_SLEEP = 5;

    /**
     * Number of milliseconds to sleep.
     */
    public static final long MILLIS_TO_SLEEP = 100;

    /**
     * Reader timeout in milliseconds.
     */
    public static final int READER_TIMEOUT = 100;

    /**
     * Maximum number of retries for reading the latest message.
     */
    public static final int READ_LATEST_MAX_RETRIES = 3;

    /**
     * Thin line used for separation.
     */
    public static final String THIN_LINE = "-".repeat(50);

    /**
     * Private constructor to prevent instantiation.
     */
    private Constants() {
        throw new IllegalStateException("Utility class");
    }
}