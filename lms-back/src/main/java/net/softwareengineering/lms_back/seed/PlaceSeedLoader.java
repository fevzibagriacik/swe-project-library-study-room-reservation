package net.softwareengineering.lms_back.seed;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import net.softwareengineering.lms_back.entity.Floor;
import net.softwareengineering.lms_back.entity.Place;
import net.softwareengineering.lms_back.entity.PlaceType;
import net.softwareengineering.lms_back.repository.PlaceRepository;

/**
 * Populates the 324 synthetic library places from client profile Section 1.5
 * on application startup when the places table is empty.
 */
@Component
public class PlaceSeedLoader implements ApplicationRunner {

    private static final int TOTAL_SEATS = 288;
    private static final int GROUND_SEAT_MAX = 154;
    private static final int ACCESSIBLE_SEAT_MIN = 95;
    private static final int ACCESSIBLE_SEAT_MAX = 100;
    private static final int TOTAL_INDIVIDUAL_ROOMS = 20;
    private static final int TOTAL_GROUP_ROOMS = 16;

    private final PlaceRepository placeRepository;

    public PlaceSeedLoader(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (placeRepository.count() > 0) {
            return;
        }

        List<Place> places = new ArrayList<>(TOTAL_SEATS + TOTAL_INDIVIDUAL_ROOMS + TOTAL_GROUP_ROOMS);
        long nextId = 1L;

        for (int i = 1; i <= TOTAL_SEATS; i++) {
            String code = String.format("S-%03d", i);
            Floor floor = (i <= GROUND_SEAT_MAX) ? Floor.GROUND : Floor.FIRST;
            boolean accessible = (i >= ACCESSIBLE_SEAT_MIN && i <= ACCESSIBLE_SEAT_MAX);
            places.add(new Place(nextId++, code, PlaceType.SEAT, floor, 1, accessible));
        }

        for (int i = 1; i <= TOTAL_INDIVIDUAL_ROOMS; i++) {
            String code = String.format("I-%02d", i);
            places.add(new Place(nextId++, code, PlaceType.INDIVIDUAL_ROOM, Floor.GROUND, 1, false));
        }

        for (int i = 1; i <= TOTAL_GROUP_ROOMS; i++) {
            String code = String.format("G-%02d", i);
            places.add(new Place(nextId++, code, PlaceType.GROUP_ROOM, Floor.FIRST, groupRoomCapacity(i), false));
        }

        placeRepository.saveAll(places);
    }

    private int groupRoomCapacity(int roomNumber) {
        if (roomNumber == 1 || roomNumber == 16) {
            return 8;
        }
        if (roomNumber == 2 || roomNumber == 15) {
            return 6;
        }
        return 4;
    }
}
