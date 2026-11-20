package org.revager.test.app.comparators;

import org.junit.jupiter.api.Test;
import org.revager.app.comparators.AspectComparator;
import org.revager.app.comparators.AttendeeComparator;
import org.revager.app.model.schema.Aspect;
import org.revager.app.model.schema.Attendee;
import org.revager.app.model.schema.Role;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AttendeeComparatorTest {
    /*
     * Test overwritten compare-function
     */
    @Test
    public void testCompare() {
        AttendeeComparator aspectComparator = new AttendeeComparator();

        Attendee att1 = new Attendee();
        att1.setId("Test id 1");
        att1.setName("Test Name 1");
        att1.setContact("Test Contact 1");
        att1.setRole(Role.AUTHOR);

        Attendee att2 = new Attendee(); // with same values as att1
        att2.setId(att1.getId());
        att2.setName(att1.getName());
        att2.setContact(att1.getContact());
        att2.setRole(att1.getRole());

        // should return 0 because att1 equals att2
        assertEquals(0, aspectComparator.compare(att1, att2));

        att2.setRole(Role.REVIEWER); // change role of att2
        // should return 1 (enum order)
        assertEquals(1, aspectComparator.compare(att1, att2));

        att2.setContact("Test Contact 2"); // change contact of att2
        // should return -1 (difference of chars at last index of String)
        assertEquals(-1, aspectComparator.compare(att1, att2));

        att2.setName("Test Name 2"); // change directive of att2
        // should return -1 (difference of chars at last index of String)
        assertEquals(-1, aspectComparator.compare(att1, att2));
    }
}
