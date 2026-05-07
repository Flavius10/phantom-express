package com.phantomexpress.service;

import com.phantomexpress.model.Train;
import com.phantomexpress.repository.TrainRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainService {

    private final TrainRepository trainRepository;

    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    public Train getById(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Train not found with id: " + id));
    }

    public Train createTrain(String name, String code, int totalSeats, String description) {
        Train train = Train.builder()
                .name(name)
                .code(code)
                .totalSeats(totalSeats)
                .description(description)
                .build();
        return trainRepository.save(train);
    }

    public Train updateTrain(Long id, String name, String code, int totalSeats, String description) {
        Train train = getById(id);
        train.setName(name);
        train.setCode(code);
        train.setTotalSeats(totalSeats);
        train.setDescription(description);
        return trainRepository.save(train);
    }

    public void deleteTrain(Long id) {
        Train train = getById(id);
        trainRepository.delete(train);
    }
}
