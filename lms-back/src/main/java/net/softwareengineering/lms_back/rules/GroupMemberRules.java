package net.softwareengineering.lms_back.rules;

import java.util.List;
import java.util.regex.Pattern;

import net.softwareengineering.lms_back.dto.GroupMemberRequest;
import net.softwareengineering.lms_back.exception.BookingRejectionReason;
import net.softwareengineering.lms_back.exception.InvalidGroupException;

// REQ-S-14, REQ-S-22 step 7: the checks of a group member list that need no stored data
// (AD-03), in the order of DT-01 (C7, C8). The booker is one of the listed people.
public class GroupMemberRules {

    // One @, no spaces and a dot in the domain, for example ali.demir@library.test.
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

    public void validate(int capacity, List<GroupMemberRequest> groupMembers) {
        requireGroupSize(capacity, groupMembers);
        requireNamesAndEmails(groupMembers);
    }

    private void requireGroupSize(int capacity, List<GroupMemberRequest> groupMembers) {
        int people = groupMembers == null ? 0 : groupMembers.size();
        if (people != capacity) {
            throw new InvalidGroupException(BookingRejectionReason.INVALID_GROUP_SIZE,
                    "The group must have " + capacity + " people.");
        }
    }

    private void requireNamesAndEmails(List<GroupMemberRequest> groupMembers) {
        for (GroupMemberRequest member : groupMembers) {
            if (member == null || !hasName(member) || !hasValidEmail(member)) {
                throw new InvalidGroupException(BookingRejectionReason.INVALID_GROUP_MEMBER,
                        "Every group member needs a name and a valid email.");
            }
        }
    }

    private boolean hasName(GroupMemberRequest member) {
        return member.getName() != null && !member.getName().isBlank();
    }

    private boolean hasValidEmail(GroupMemberRequest member) {
        return member.getEmail() != null && EMAIL.matcher(member.getEmail()).matches();
    }
}
