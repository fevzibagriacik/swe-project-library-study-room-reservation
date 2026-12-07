package net.softwareengineering.lms_back.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "places")
public class Place {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlaceType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Floor floor;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private boolean accessible;

    public Place(String code, PlaceType type, Floor floor, int capacity, boolean accessible) {
        this.code = code;
        this.type = type;
        this.floor = floor;
        this.capacity = capacity;
        this.accessible = accessible;
    }
}
