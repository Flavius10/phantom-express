package com.phantomexpress.service;

import com.phantomexpress.model.Station;
import com.phantomexpress.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StationService {

    private final StationRepository stationRepository;

    public List<Station> getAllStations() {
        return stationRepository.findAll();
    }

    public Station getById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Station not found with id: " + id));
    }

    public Station createStation(String name, String code, String description) {
        if (stationRepository.findByCode(code.toUpperCase()).isPresent()) {
            throw new IllegalArgumentException("A station with code '" + code + "' already exists.");
        }
        Station station = Station.builder()
                .name(name)
                .code(code.toUpperCase())
                .description(description)
                .build();
        return stationRepository.save(station);
    }

    public Station updateStation(Long id, String name, String code, String description) {
        Station station = getById(id);
        station.setName(name);
        station.setCode(code.toUpperCase());
        station.setDescription(description);
        return stationRepository.save(station);
    }

    public void deleteStation(Long id) {
        Station station = getById(id);
        stationRepository.delete(station);
    }
}
