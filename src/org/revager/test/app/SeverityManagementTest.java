package org.revager.test.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.Application;
import org.revager.app.SeverityManagement;
import org.revager.app.model.Data;
import org.revager.app.model.schema.Review;
import org.revager.app.model.schema.Severities;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SeverityManagementTest {

    private SeverityManagement sevMgmt;

    /*
     * Set a fresh review with the default severities before each test
     */
    @BeforeEach
    public void setUp() {
        Review review = new Review();
        review.setSeverities(new Severities());
        review.getSeverities().getSeverities().addAll(Data.getDefLangSeverities());
        Data.getInstance().getResiData().setReview(review);

        sevMgmt = Application.getInstance().getSeverityMgmt();
    }

    /*
     * Test input of a new severity (manage severities dialog)
     */
    @Test
    public void testAddSeverity() {
        int count = sevMgmt.getNumberOfSeverities();

        sevMgmt.addSeverity("  Test Severity  ");
        // should contain the trimmed severity
        assertTrue(sevMgmt.isSeverity("Test Severity"));
        // should contain one more severity
        assertEquals(count + 1, sevMgmt.getNumberOfSeverities());

        sevMgmt.addSeverity("Test Severity");
        // should not add the same severity twice
        assertEquals(count + 1, sevMgmt.getNumberOfSeverities());
    }

    /*
     * Test renaming of a severity (manage severities dialog)
     */
    @Test
    public void testEditSeverity() {
        String oldSev = sevMgmt.getSeverities().get(1);

        sevMgmt.editSeverity(oldSev, "  Test Severity  ");
        List<String> severities = sevMgmt.getSeverities();

        // should not contain the old severity anymore
        assertFalse(sevMgmt.isSeverity(oldSev));
        // should contain the trimmed new severity at the same position
        assertEquals("Test Severity", severities.get(1));
    }

    /*
     * Test that the last severity cannot be removed
     */
    @Test
    public void testIsSeverityRemovable() {
        List<String> severities = Data.getInstance().getResiData().getReview().getSeverities().getSeverities();
        severities.clear();
        severities.add("Test Severity");

        // should return false because it is the last severity
        assertFalse(sevMgmt.isSeverityRemovable("Test Severity"));

        severities.add("Test Severity 2");
        // should return true because there is another severity left
        assertTrue(sevMgmt.isSeverityRemovable("Test Severity"));
    }
}
