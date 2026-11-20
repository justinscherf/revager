package org.revager.test.app.comparators;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.revager.app.comparators.ProtocolComparator;
import org.revager.app.model.schema.Protocol;

import java.util.Calendar;
import java.util.GregorianCalendar;

public class ProtocolComparatorTest {
    @Test
    void testCompare() {
        // planned-date: 17.11.2026
        Calendar date = new GregorianCalendar(2026, Calendar.NOVEMBER, 17);

        // planned-start: 08:30:00
        Calendar start = Calendar.getInstance();
        start.clear();                         // 1970-01-01 00:00:00.000
        start.set(Calendar.HOUR_OF_DAY, 8);
        start.set(Calendar.MINUTE, 30);
        start.set(Calendar.SECOND, 0);

        Protocol meet1 = new Protocol();
        meet1.setStart(start);
        meet1.setDate(date);

        Protocol meet2 = new Protocol();
        meet2.setStart(meet1.getStart());
        meet2.setDate((meet1.getDate()));

        ProtocolComparator ProtocolComparator = new ProtocolComparator();
        Assertions.assertEquals(0, ProtocolComparator.compare(meet1, meet2));

        GregorianCalendar plannedDate2 = new GregorianCalendar(2026, Calendar.NOVEMBER, 16);
        meet2.setDate(plannedDate2);

        Assertions.assertEquals(1, ProtocolComparator.compare(meet1, meet2));

    }
}
