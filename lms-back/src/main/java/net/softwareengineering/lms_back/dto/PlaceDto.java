package net.softwareengineering.lms_back.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.PlaceType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlaceDto {

    private Long id;
    private String code;
    private PlaceType type;
    private Floor floor;
    private int capacity;
    private boolean accessible;
}
