package org.revager.test.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.Application;
import org.revager.app.ReviewManagement;
import org.revager.app.model.Data;
import org.revager.app.model.ResiData;
import org.revager.app.model.schema.Review;
import org.revager.app.model.schema.Severities;

import java.util.Observer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReviewManagementTest {

    private ReviewManagement revMgmt;

    /*
     * Set a fresh review before each test
     */
    @BeforeEach
    public void setUp() {
        Review review = new Review();
        review.setSeverities(new Severities());
        review.getSeverities().getSeverities().addAll(Data.getDefLangSeverities());
        Data.getInstance().getResiData().setReview(review);

        revMgmt = Application.getInstance().getReviewMgmt();
    }

    /*
     * Test input of the review name (main frame)
     */
    @Test
    public void testSetReviewName() {
        revMgmt.setReviewName("  Test Review  ");
        // should return the trimmed name
        assertEquals("Test Review", revMgmt.getReviewName());
    }

    /*
     * Test input of null as review name
     */
    @Test
    public void testSetReviewNameNull() {
        // should throw NullPointerException because the name is trimmed without null check
        assertThrows(NullPointerException.class, () -> revMgmt.setReviewName(null));
    }

    /*
     * Test input of the review description (main frame)
     */
    @Test
    public void testSetReviewDescription() {
        revMgmt.setReviewDescription("  Test Description  ");
        // should return the trimmed description
        assertEquals("Test Description", revMgmt.getReviewDescription());
    }

    /*
     * Test input of the review comments
     */
    @Test
    public void testSetReviewComments() {
        revMgmt.setReviewComments("  Test Comments  ");
        // should return the trimmed comments
        assertEquals("Test Comments", revMgmt.getReviewComments());
    }

    /*
     * Test input of the impression (main frame and findings list)
     */
    @Test
    public void testSetImpression() {
        revMgmt.setImpression("  Test Impression  ");
        // should return the trimmed impression
        assertEquals("Test Impression", revMgmt.getImpression());
    }

    /*
     * Test input of the recommendation (main frame and findings list)
     */
    @Test
    public void testSetRecommendation() {
        revMgmt.setRecommendation("  Accepted  ");
        // should return the trimmed recommendation
        assertEquals("Accepted", revMgmt.getRecommendation());
    }

    /*
     * Test that an input is synchronized to the observers of the resi data
     */
    @Test
    public void testFireDataChanged() {
        ResiData resiData = Data.getInstance().getResiData();
        boolean[] notified = {false};
        Observer observer = (o, arg) -> notified[0] = true;

        resiData.addObserver(observer);
        try {
            revMgmt.setReviewName("Test Review");
        } finally {
            resiData.deleteObserver(observer);
        }

        // should notify the observer about the changed data
        assertTrue(notified[0]);
    }
}
