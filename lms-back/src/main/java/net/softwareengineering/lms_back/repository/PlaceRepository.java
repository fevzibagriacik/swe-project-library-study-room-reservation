package net.softwareengineering.lms_back.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.PlaceType;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    List<Place> findAllByOrderByCodeAsc();

    List<Place> findByTypeOrderByCodeAsc(PlaceType type);

    List<Place> findByFloorOrderByCodeAsc(Floor floor);

    List<Place> findByTypeAndFloorOrderByCodeAsc(PlaceType type, Floor floor);

    Optional<Place> findByCode(String code);

    long countByType(PlaceType type);

    long countByFloor(Floor floor);

    long countByAccessibleTrue();
}
