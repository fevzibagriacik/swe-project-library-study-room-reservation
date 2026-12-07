package net.softwareengineering.lms_back.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;

import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.PlaceType;
import net.softwareengineering.lms_back.repository.PlaceRepository;

@SpringBootTest
class PlaceSeedIntegrationTest {

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private PlaceSeedLoader placeSeedLoader;

    @Test
    void loadsAll324PlacesWithExpectedCountsCapacitiesAndAccessibility() {
        assertEquals(324L, placeRepository.count());
        assertEquals(288L, placeRepository.countByType(PlaceType.SEAT));
        assertEquals(20L, placeRepository.countByType(PlaceType.INDIVIDUAL_ROOM));
        assertEquals(16L, placeRepository.countByType(PlaceType.GROUP_ROOM));

        assertEquals(174L, placeRepository.countByFloor(Floor.GROUND));
        assertEquals(150L, placeRepository.countByFloor(Floor.FIRST));

        int totalCapacity = placeRepository.findAll().stream()
                .mapToInt(Place::getCapacity)
                .sum();
        assertEquals(384, totalCapacity);

        assertEquals(6L, placeRepository.countByAccessibleTrue());

        Place seat94 = placeRepository.findByCode("S-094").orElseThrow();
        assertFalse(seat94.isAccessible());
        assertEquals(Floor.GROUND, seat94.getFloor());

        Place seat95 = placeRepository.findByCode("S-095").orElseThrow();
        assertNotNull(seat95.getId());
        assertTrue(seat95.isAccessible());
        assertEquals(Floor.GROUND, seat95.getFloor());

        Place seat100 = placeRepository.findByCode("S-100").orElseThrow();
        assertTrue(seat100.isAccessible());
        assertEquals(Floor.GROUND, seat100.getFloor());

        Place seat101 = placeRepository.findByCode("S-101").orElseThrow();
        assertFalse(seat101.isAccessible());
        assertEquals(Floor.GROUND, seat101.getFloor());

        Place seat154 = placeRepository.findByCode("S-154").orElseThrow();
        assertEquals(Floor.GROUND, seat154.getFloor());

        Place seat155 = placeRepository.findByCode("S-155").orElseThrow();
        assertEquals(Floor.FIRST, seat155.getFloor());

        Place individualFirst = placeRepository.findByCode("I-01").orElseThrow();
        assertEquals(PlaceType.INDIVIDUAL_ROOM, individualFirst.getType());
        assertEquals(Floor.GROUND, individualFirst.getFloor());
        assertEquals(1, individualFirst.getCapacity());
        assertFalse(individualFirst.isAccessible());

        Place individualLast = placeRepository.findByCode("I-20").orElseThrow();
        assertEquals(PlaceType.INDIVIDUAL_ROOM, individualLast.getType());
        assertEquals(Floor.GROUND, individualLast.getFloor());
        assertEquals(1, individualLast.getCapacity());
        assertFalse(individualLast.isAccessible());

        assertGroupRoom("G-01", 8);
        assertGroupRoom("G-16", 8);
        assertGroupRoom("G-02", 6);
        assertGroupRoom("G-15", 6);
        assertGroupRoom("G-03", 4);
        assertGroupRoom("G-14", 4);
    }

    @Test
    void runningSeedTwiceDoesNotDuplicatePlaces() throws Exception {
        placeSeedLoader.run(new DefaultApplicationArguments());
        assertEquals(324L, placeRepository.count());
    }

    private void assertGroupRoom(String code, int expectedCapacity) {
        Place room = placeRepository.findByCode(code).orElseThrow();
        assertEquals(PlaceType.GROUP_ROOM, room.getType());
        assertEquals(Floor.FIRST, room.getFloor());
        assertEquals(expectedCapacity, room.getCapacity());
        assertFalse(room.isAccessible());
    }
}
