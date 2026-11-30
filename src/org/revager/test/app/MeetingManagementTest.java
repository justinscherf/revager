package org.revager.test.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.Application;
import org.revager.app.MeetingManagement;
import org.revager.app.model.Data;
import org.revager.app.model.schema.Meeting;
import org.revager.app.model.schema.Review;
import org.revager.app.model.schema.Severities;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MeetingManagementTest {

    private MeetingManagement meetMgmt;

    /*
     * Set a fresh review before each test
     */
    @BeforeEach
    public void setUp() {
        Review review = new Review();
        review.setSeverities(new Severities());
        review.getSeverities().getSeverities().addAll(Data.getDefLangSeverities());
        Data.getInstance().getResiData().setReview(review);

        meetMgmt = Application.getInstance().getMeetingMgmt();
    }

    /*
     * Test input of the meeting comment (findings list)
     */
    @Test
    public void testSetMeetingComment() {
        Meeting meet = new Meeting();

        meetMgmt.setMeetingComment("  Test Comment  ", meet);
        // should return the trimmed comment like the other setters
        assertEquals("Test Comment", meetMgmt.getMeetingComment(meet));
    }
}
