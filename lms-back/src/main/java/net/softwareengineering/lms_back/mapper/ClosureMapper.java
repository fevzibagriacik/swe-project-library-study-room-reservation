package net.softwareengineering.lms_back.mapper;

import net.softwareengineering.lms_back.dto.ClosureDto;
import net.softwareengineering.lms_back.entity.Closure;

public class ClosureMapper {

    // FS-02 output and screen 07 list: the closure with who closed the place and when.
    public static ClosureDto mapToClosureDto(Closure closure) {
        return new ClosureDto(
                closure.getId(),
                closure.getPlace().getId(),
                closure.getPlace().getCode(),
                closure.getStart(),
                closure.getEnd(),
                closure.getClosedBy().fullName(),
                closure.getClosedAt());
    }
}
