package org.revager.test.app.comparators;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.revager.app.comparators.AttendeeComparator;
import org.revager.app.model.schema.Attendee;
import org.revager.app.model.schema.Role;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AttendeeComparatorTest {

    private AttendeeComparator attendeeComparator;
    private Attendee att1;
    private Attendee att2;

    /*
     * Create two attendees with the same values before each test
     */
    @BeforeEach
    public void setUp() {
        attendeeComparator = new AttendeeComparator();

        att1 = new Attendee();
        att1.setId("Test id 1");
        att1.setName("Test Name 1");
        att1.setContact("Test Contact 1");
        att1.setRole(Role.AUTHOR);

        att2 = new Attendee(); // with same values as att1
        att2.setId(att1.getId());
        att2.setName(att1.getName());
        att2.setContact(att1.getContact());
        att2.setRole(att1.getRole());
    }

    /*
     * Test compare-function with equal attendees
     */
    @Test
    public void testCompareEqual() {
        // should return 0 because att1 equals att2
        assertEquals(0, attendeeComparator.compare(att1, att2));
    }

    /*
     * Test compare-function with different roles
     */
    @Test
    public void testCompareDifferentRole() {
        att2.setRole(Role.REVIEWER); // change role of att2
        // should return 1 (enum order)
        assertEquals(1, attendeeComparator.compare(att1, att2));
    }

    /*
     * Test compare-function with different contacts
     */
    @Test
    public void testCompareDifferentContact() {
        att2.setContact("Test Contact 2"); // change contact of att2
        // should return -1 (difference of chars at last index of String)
        assertEquals(-1, attendeeComparator.compare(att1, att2));
    }

    /*
     * Test compare-function with different names
     */
    @Test
    public void testCompareDifferentName() {
        att2.setName("Test Name 2"); // change name of att2
        // should return -1 (difference of chars at last index of String)
        assertEquals(-1, attendeeComparator.compare(att1, att2));
    }
}
