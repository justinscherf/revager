package org.revager.test.app.comparators;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.revager.app.comparators.MeetingComparator;
import org.revager.app.model.schema.Meeting;

import java.util.Calendar;
import java.util.GregorianCalendar;

public class MeetingComparatorTest {
    @Test
    void testCompare() {
        // planned-date: 17.11.2026
        Calendar plannedDate = new GregorianCalendar(2026, Calendar.NOVEMBER, 17);

        // planned-start: 08:30:00
        Calendar plannedStart = Calendar.getInstance();
        plannedStart.clear();                         // 1970-01-01 00:00:00.000
        plannedStart.set(Calendar.HOUR_OF_DAY, 8);
        plannedStart.set(Calendar.MINUTE, 30);
        plannedStart.set(Calendar.SECOND, 0);

        Meeting meet1 = new Meeting();
        meet1.setPlannedStart(plannedStart);
        meet1.setPlannedDate(plannedDate);

        Meeting meet2 = new Meeting();
        meet2.setPlannedStart(meet1.getPlannedStart());
        meet2.setPlannedDate((meet1.getPlannedDate()));

        MeetingComparator meetingComparator = new MeetingComparator();
        Assertions.assertEquals(0, meetingComparator.compare(meet1, meet2));

        GregorianCalendar plannedDate2 = new GregorianCalendar(2026, Calendar.NOVEMBER, 16);
        meet2.setPlannedDate(plannedDate2);

        Assertions.assertEquals(1, meetingComparator.compare(meet1, meet2));

    }
}
