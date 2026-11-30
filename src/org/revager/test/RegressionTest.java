package org.revager.test;

import org.junit.jupiter.api.BeforeAll;
import org.revager.app.model.ResiData;
import org.revager.app.model.schema.Review;

public class RegressionTest {
    @BeforeAll
    void generateMeetings() {
        /*
        * generate 1000 meetings
        */
        ResiData resiData = new ResiData();
        for(int i = 0; i < 1000; i++) {
            resiData.setReview(new Review());
        }
    }
}
