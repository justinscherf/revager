package org.revager.test.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.Application;
import org.revager.app.FindingManagement;
import org.revager.app.model.Data;
import org.revager.app.model.schema.Finding;
import org.revager.app.model.schema.Review;
import org.revager.app.model.schema.Severities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FindingManagementTest {

    private FindingManagement findMgmt;

    /*
     * Set a fresh review before each test
     */
    @BeforeEach
    public void setUp() {
        Review review = new Review();
        review.setSeverities(new Severities());
        review.getSeverities().getSeverities().addAll(Data.getDefLangSeverities());
        Data.getInstance().getResiData().setReview(review);

        findMgmt = Application.getInstance().getFindingMgmt();
    }

    /*
     * Test the check of the finding description (marks the input field in the findings list)
     */
    @Test
    public void testIsFindingNotComplete() {
        Finding find = new Finding();

        find.setDescription("");
        // should return true because the description is empty
        assertTrue(findMgmt.isFindingNotComplete(find));

        find.setDescription("   ");
        // should return true because the description contains only whitespaces
        assertTrue(findMgmt.isFindingNotComplete(find));

        find.setDescription("Test Description");
        // should return false because the description is set
        assertFalse(findMgmt.isFindingNotComplete(find));
    }

    /*
     * Test the check if a finding is empty
     */
    @Test
    public void testIsFindingEmpty() {
        Finding find = new Finding();

        find.setDescription("");
        // should return true because nothing is set
        assertTrue(findMgmt.isFindingEmpty(find));

        find.setDescription("Test Description");
        // should return false because the description is set
        assertFalse(findMgmt.isFindingEmpty(find));
    }
}
