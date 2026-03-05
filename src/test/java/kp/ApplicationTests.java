package kp;

import kp.destinations.KpDestination;
import kp.models.Department;
import kp.models.Employee;
import kp.models.Information;
import kp.originators.KpOriginator;
import kp.selectors.KpSelector;
import kp.utils.Marker;
import kp.utils.Utils;
import org.apache.pulsar.client.admin.PulsarAdmin;
import org.apache.pulsar.client.api.*;
import org.apache.pulsar.common.policies.data.TenantInfo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.pulsar.PulsarContainer;
import org.testcontainers.utility.DockerImageName;

import java.lang.invoke.MethodHandles;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static kp.Constants.*;

/**
 * The integration test for the message exchange between {@link KpOriginator},
 * {@link KpSelector}, and {@link KpDestination}.
 * <p>
 * It uses the {@link PulsarContainer}.
 * </p>
 */
class ApplicationTests {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass().getName());
    private static final DockerImageName PULSAR_IMAGE =
            DockerImageName.parse("apachepulsar/pulsar:latest");
    private static final String TENANT = "kp-tenant";
    private static final String TENANT_NAMESPACE = "kp-tenant/kp-namespace";
    private static final int WAIT_AFTER_START = 5;
    private static final Function<Message<Information>, String> MESSAGE_FUN =
            message -> ("message: topic[%s], key[%s], sequenceId[%s], messageId[%s]").formatted(
                    message.getTopicName(), message.getKey(),
                    message.getSequenceId(), message.getMessageId());

    /**
     * The {@link PulsarContainer}.
     */
    @Container
    PulsarContainer pulsarContainer = new PulsarContainer(PULSAR_IMAGE);

    /**
     * Default constructor.
     */
    ApplicationTests() {
        // constructor is empty
    }

    /**
     * Runs before each test.
     *
     * @throws Exception the exception
     */
    @BeforeEach
    void initialize() throws Exception {

        pulsarContainer.start();
        Assertions.assertTrue(pulsarContainer.isRunning(), "Pulsar container is not running");
        try (PulsarAdmin pulsarAdmin = PulsarAdmin.builder().serviceHttpUrl(pulsarContainer.getHttpServiceUrl())
                .build()) {
            final TenantInfo tenantInfo = TenantInfo.builder().adminRoles(new HashSet<>(Collections.emptyList()))
                    .allowedClusters(new HashSet<>(pulsarAdmin.clusters().getClusters())).build();
            pulsarAdmin.tenants().createTenant(TENANT, tenantInfo);
            pulsarAdmin.namespaces().createNamespace(TENANT_NAMESPACE);
        }
        Utils.setRunLocally(true);
        Utils.setServiceUrl(pulsarContainer.getPulsarBrokerUrl());
    }

    /**
     * The {@link KpDestination} should respond to the {@link KpOriginator}.
     *
     * @throws Exception the exception
     */
    @Test
    @DisplayName("should respond to the originator")
    void shouldRespondToOriginator() throws Exception {
        // GIVEN
        // WHEN
        startThread(() -> new KpOriginator().process(TOPIC_ORIG_1, Marker.ODD));
        startThread(() -> new KpOriginator().process(TOPIC_ORIG_2, Marker.EVEN));
        startThread(() -> new KpSelector().process(TOPIC_SELECT_ORIG, TOPIC_ORIG_1, TOPIC_ORIG_2));
        startThread(() -> new KpSelector().process(TOPIC_SELECT_DEST, TOPIC_DEST_1, TOPIC_DEST_2));
        startThread(() -> new KpDestination().process(TOPIC_DEST_1));
        startThread(() -> new KpDestination().process(TOPIC_DEST_2));
        final CountDownLatch countDownLatch = new CountDownLatch(1);
        boolean flag = countDownLatch.await(WAIT_AFTER_START, TimeUnit.SECONDS);
        // THEN
        for (String topic : List.of(TOPIC_ORIG_1, TOPIC_ORIG_2)) {
            final Message<Information> message = readFromTopic(topic);
            Assertions.assertNotNull(message, MESSAGE_FUN.apply(message));
            checkInformation(message.getValue());
        }
        logger.info("shouldRespondToOriginator(): flag[{}]", flag);
    }

    /**
     * Starts the thread.
     *
     * @param task the task
     */
    private static void startThread(Runnable task) {
        new Thread(task).start();
    }

    /**
     * Reads the {@link Information} from the topic.
     *
     * @param topic the topic
     * @return the {@link Message}
     * @throws Exception the exception
     */
    private Message<Information> readFromTopic(String topic) throws Exception {

        try (PulsarClient pulsarClient = PulsarClient.builder().serviceUrl(Utils.getServiceUrl()).build();
             Reader<Information> reader = pulsarClient.newReader(Schema.JSON(Information.class))
                     .topic(topic).startMessageId(MessageId.earliest).create()) {
            return reader.readNext(READER_TIMEOUT, TimeUnit.MILLISECONDS);
        }
    }

    /**
     * Checks the {@link Information}.
     *
     * @param information the {@link Information}
     */
    private void checkInformation(Information information) {

        Assertions.assertNotNull(information, "Information");
        Assertions.assertTrue(information.getId() > 0, "Information id not positive");
        Assertions.assertNotNull(information.getApprovalStatus(), "Information approval status");
        final List<Department> departmentList = information.getDepartments();
        Assertions.assertNotNull(departmentList, "Department list");
        Assertions.assertFalse(departmentList.isEmpty(), "Department list is empty");
        departmentList.forEach(this::checkDepartment);
    }

    /**
     * Checks the {@link Department}.
     *
     * @param department the {@link Department}
     */
    private void checkDepartment(Department department) {

        Assertions.assertTrue(department.getId() > 0, "Department id not positive");
        Assertions.assertNotNull(department.getName(), "Department name");
        Assertions.assertFalse(department.getName().isBlank(), "Department name is blank");
        Assertions.assertNotNull(department.getBudget(), "Department budget");
        Assertions.assertNotNull(department.getCreatedAt(), "Department created at");
        Assertions.assertTrue(department.getCreatedAt().isAfter(OffsetDateTime.parse("2023-01-01T00:00:00+00:00")),
                "Department created at");
        final List<Employee> employeeList = department.getEmployees();
        Assertions.assertNotNull(employeeList, "Employee list");
        Assertions.assertFalse(employeeList.isEmpty(), "Employee list is empty");
        employeeList.forEach(this::checkEmployee);
    }

    /**
     * Checks the {@link Employee}.
     *
     * @param employee the {@link Employee}
     */
    private void checkEmployee(Employee employee) {

        Assertions.assertTrue(employee.getId() > 0, "Employee id not positive");
        Assertions.assertNotNull(employee.getFirstName(), "Employee first name");
        Assertions.assertFalse(employee.getFirstName().isBlank(), "Employee first name is blank");
        Assertions.assertNotNull(employee.getLastName(), "Employee last name");
        Assertions.assertFalse(employee.getLastName().isBlank(), "Employee last name is blank");
        Assertions.assertNotNull(employee.getTitle(), "Employee title");
    }

}
