package org.revager.test.app.comparators;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.comparators.ProtocolComparator;
import org.revager.app.model.schema.Protocol;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProtocolComparatorTest {

    private ProtocolComparator protocolComparator;
    private Protocol prot1;
    private Protocol prot2;

    /*
     * Create two protocols with the same date and start before each test
     */
    @BeforeEach
    public void setUp() {
        protocolComparator = new ProtocolComparator();

        // date: 17.11.2026
        Calendar date = new GregorianCalendar(2026, Calendar.NOVEMBER, 17);

        // start: 08:30:00
        Calendar start = Calendar.getInstance();
        start.clear();                         // 1970-01-01 00:00:00.000
        start.set(Calendar.HOUR_OF_DAY, 8);
        start.set(Calendar.MINUTE, 30);
        start.set(Calendar.SECOND, 0);

        prot1 = new Protocol();
        prot1.setStart(start);
        prot1.setDate(date);

        prot2 = new Protocol(); // with same values as prot1
        prot2.setStart(prot1.getStart());
        prot2.setDate(prot1.getDate());
    }

    /*
     * Test compare-function with equal protocols
     */
    @Test
    public void testCompareEqual() {
        // should return 0 because prot1 equals prot2
        assertEquals(0, protocolComparator.compare(prot1, prot2));
    }

    /*
     * Test compare-function with different dates
     */
    @Test
    public void testCompareDifferentDate() {
        prot2.setDate(new GregorianCalendar(2026, Calendar.NOVEMBER, 16)); // change date of prot2
        // should return 1 because prot1 is later than prot2
        assertEquals(1, protocolComparator.compare(prot1, prot2));
    }
}
