package org.revager.test;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.revager.app.Application;
import org.revager.app.FindingManagement;
import org.revager.app.MeetingManagement;
import org.revager.app.ProtocolManagement;
import org.revager.app.SeverityManagement;
import org.revager.app.comparators.MeetingComparator;
import org.revager.app.model.Data;
import org.revager.app.model.schema.Finding;
import org.revager.app.model.schema.Meeting;
import org.revager.app.model.schema.Protocol;
import org.revager.app.model.schema.Review;
import org.revager.app.model.schema.Severities;

import java.time.Duration;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RegressionTest {

    private static final int NUMBER_OF_MEETINGS = 1000;
    private static final int MIN_FINDINGS = 5;
    private static final int MAX_FINDINGS = 200;
    private static final Duration MAX_DURATION = Duration.ofMillis(100);

    private final Random random = new Random(42); // fixed seed -> reproducible

    private MeetingManagement meetMgmt;
    private FindingManagement findMgmt;
    private SeverityManagement sevMgmt;

    private int expectedFindings = 0;

    /*
     * Generate one review with 1000 meetings, each with a protocol and 5 - 200 findings
     */
    @BeforeAll
    public void generateMeetings() {
        Review review = new Review();
        review.setSeverities(new Severities());
        review.getSeverities().getSeverities().addAll(Data.getDefLangSeverities());
        Data.getInstance().getResiData().setReview(review);

        meetMgmt = Application.getInstance().getMeetingMgmt();
        findMgmt = Application.getInstance().getFindingMgmt();
        sevMgmt = Application.getInstance().getSeverityMgmt();
        ProtocolManagement protMgmt = Application.getInstance().getProtocolMgmt();

        List<String> severities = sevMgmt.getSeverities();
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < NUMBER_OF_MEETINGS; i++) {
            // date: 01.01.2026 + i days
            Calendar date = new GregorianCalendar(2026, Calendar.JANUARY, 1);
            date.add(Calendar.DAY_OF_MONTH, i);

            // start: 09:00, end: 11:00
            Calendar start = (Calendar) date.clone();
            start.set(Calendar.HOUR_OF_DAY, 9);
            Calendar end = (Calendar) date.clone();
            end.set(Calendar.HOUR_OF_DAY, 11);

            String location = "Test Location " + i;

            // meeting and protocol have to exist before the findings are added (review-wide ids)
            Meeting meet = meetMgmt.addMeeting(date, start, end, location);
            Protocol prot = protMgmt.setProtocol(date, start, end, location, meet);

            int numberOfFindings = MIN_FINDINGS + random.nextInt(MAX_FINDINGS - MIN_FINDINGS + 1);
            for (int j = 0; j < numberOfFindings; j++) {
                String severity = severities.get(j % severities.size());
                findMgmt.addFinding("Test Finding " + i + "-" + j, severity, prot);
            }

            expectedFindings += numberOfFindings;
        }

        System.out.println("Generated " + NUMBER_OF_MEETINGS + " meetings with " + expectedFindings
                + " findings in " + (System.currentTimeMillis() - startTime) + " ms");
    }

    /*
     * Test the number of meetings in the review
     */
    @Test
    public void testNumberOfMeetings() {
        assertTimeout(MAX_DURATION, () -> {
            // should contain all generated meetings
            assertEquals(NUMBER_OF_MEETINGS, meetMgmt.getMeetings().size());
        });
    }

    /*
     * Test the number of findings per protocol and in total
     */
    @Test
    public void testNumberOfFindings() {
        assertTimeout(MAX_DURATION, () -> {
            int totalFindings = 0;

            for (Meeting meet : meetMgmt.getMeetings()) {
                int numberOfFindings = findMgmt.getNumberOfFindings(meet.getProtocol());
                // should have between 5 and 200 findings
                assertTrue(numberOfFindings >= MIN_FINDINGS && numberOfFindings <= MAX_FINDINGS);
                totalFindings += numberOfFindings;
            }

            // should contain all generated findings
            assertEquals(expectedFindings, totalFindings);
        });
    }

    /*
     * Test that the meetings have plausible values
     */
    @Test
    public void testMeetingValues() {
        assertTimeout(MAX_DURATION, () -> {
            MeetingComparator meetingComparator = new MeetingComparator();
            List<Meeting> meetings = meetMgmt.getMeetings();

            for (int i = 0; i < meetings.size(); i++) {
                Meeting meet = meetings.get(i);
                Protocol prot = meet.getProtocol();

                // should have a protocol with date, start, end and location
                assertNotNull(prot);
                assertNotNull(prot.getDate());
                assertNotNull(prot.getStart());
                assertNotNull(prot.getEnd());
                assertFalse(prot.getLocation().trim().isEmpty());

                // should end after start
                assertTrue(meet.getPlannedEnd().after(meet.getPlannedStart()));
                assertTrue(prot.getEnd().after(prot.getStart()));

                // should be sorted by date
                if (i > 0) {
                    assertTrue(meetingComparator.compare(meetings.get(i - 1), meet) <= 0);
                }
            }
        });
    }

    /*
     * Test that the findings have plausible values
     */
    @Test
    public void testFindingValues() {
        assertTimeout(MAX_DURATION, () -> {
            for (Meeting meet : meetMgmt.getMeetings()) {
                for (Finding find : findMgmt.getFindings(meet.getProtocol())) {
                    // should have a description
                    assertFalse(findMgmt.isFindingNotComplete(find));
                    // should have a valid severity
                    assertTrue(sevMgmt.isSeverity(find.getSeverity()));
                    // should have a positive id
                    assertTrue(find.getId() > 0);
                }
            }
        });
    }

    /*
     * Test that the finding ids are unique in the whole review
     */
    @Test
    public void testFindingIdsUnique() {
        assertTimeout(MAX_DURATION, () -> { // test fails if MAX_DURATION is reached
            Set<Integer> ids = new HashSet<>(); // important for saving every id only once

            for (Meeting meet : meetMgmt.getMeetings()) {
                for (Finding find : findMgmt.getFindings(meet.getProtocol())) {
                    ids.add(find.getId());
                }
            }

            // should have one unique id per finding
            assertEquals(expectedFindings, ids.size());
            // should return the highest id
            assertEquals(expectedFindings, findMgmt.getLastId());
        });
    }
}
