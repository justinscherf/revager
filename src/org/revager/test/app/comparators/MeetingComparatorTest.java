package org.revager.test.app.comparators;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.comparators.MeetingComparator;
import org.revager.app.model.schema.Meeting;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MeetingComparatorTest {

    private MeetingComparator meetingComparator;
    private Meeting meet1;
    private Meeting meet2;

    /*
     * Create two meetings with the same planned date and start before each test
     */
    @BeforeEach
    public void setUp() {
        meetingComparator = new MeetingComparator();

        // planned-date: 17.11.2026
        Calendar plannedDate = new GregorianCalendar(2026, Calendar.NOVEMBER, 17);

        // planned-start: 08:30:00
        Calendar plannedStart = Calendar.getInstance();
        plannedStart.clear();                         // 1970-01-01 00:00:00.000
        plannedStart.set(Calendar.HOUR_OF_DAY, 8);
        plannedStart.set(Calendar.MINUTE, 30);
        plannedStart.set(Calendar.SECOND, 0);

        meet1 = new Meeting();
        meet1.setPlannedStart(plannedStart);
        meet1.setPlannedDate(plannedDate);

        meet2 = new Meeting(); // with same values as meet1
        meet2.setPlannedStart(meet1.getPlannedStart());
        meet2.setPlannedDate(meet1.getPlannedDate());
    }

    /*
     * Test compare-function with equal meetings
     */
    @Test
    public void testCompareEqual() {
        // should return 0 because meet1 equals meet2
        assertEquals(0, meetingComparator.compare(meet1, meet2));
    }

    /*
     * Test compare-function with different planned dates
     */
    @Test
    public void testCompareDifferentPlannedDate() {
        meet2.setPlannedDate(new GregorianCalendar(2026, Calendar.NOVEMBER, 16)); // change planned date of meet2
        // should return 1 because meet1 is planned later than meet2
        assertEquals(1, meetingComparator.compare(meet1, meet2));
    }
}
