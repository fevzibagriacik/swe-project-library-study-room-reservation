package net.softwareengineering.lms_back.rules;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.InvalidGroupException;

// REQ-S-14 (SQ-10), KAN-40: each email appears only once in a group list. The size and the
// name and email checks are tested through the service in GroupBookingIntegrationTest.
class GroupMemberRulesTest {

    private static final int CAPACITY = 4;
    private static final GroupMemberRequest AYSE = new GroupMemberRequest("Ayşe Yılmaz", "ayse.yilmaz@library.test");
    private static final GroupMemberRequest ALI = new GroupMemberRequest("Ali Demir", "ali.demir@library.test");
    private static final GroupMemberRequest ZEYNEP = new GroupMemberRequest("Zeynep Kaya", "zeynep.kaya@library.test");
    private static final GroupMemberRequest EMRE = new GroupMemberRequest("Emre Çelik", "emre.celik@library.test");

    private final GroupMemberRules rules = new GroupMemberRules();

    private void assertRejected(BookingRejectionReason reason, List<GroupMemberRequest> group) {
        InvalidGroupException ex = assertThrows(InvalidGroupException.class,
                () -> rules.validate(CAPACITY, group));
        assertEquals(reason, ex.getReason());
    }

    @Test
    void acceptsFourDifferentEmails() {
        assertDoesNotThrow(() -> rules.validate(CAPACITY, List.of(AYSE, ALI, ZEYNEP, EMRE)));
    }

    // KAN-40 acceptance criterion: the same email twice is rejected with DUPLICATE_GROUP_MEMBER.
    @Test
    void rejectsSamePersonTwice() {
        assertRejected(BookingRejectionReason.DUPLICATE_GROUP_MEMBER, List.of(AYSE, ALI, ZEYNEP, ALI));
    }

    // The email identifies the person, so another name does not help.
    @Test
    void rejectsSameEmailWithAnotherName() {
        assertRejected(BookingRejectionReason.DUPLICATE_GROUP_MEMBER,
                List.of(AYSE, ALI, ZEYNEP, new GroupMemberRequest("Emre Çelik", ALI.getEmail())));
    }

    // DT-01 (R8 before R9): the second entry of the same email has no name.
    @Test
    void invalidMemberComesBeforeDuplicate() {
        assertRejected(BookingRejectionReason.INVALID_GROUP_MEMBER,
                List.of(AYSE, ALI, ZEYNEP, new GroupMemberRequest("", ALI.getEmail())));
    }
}
