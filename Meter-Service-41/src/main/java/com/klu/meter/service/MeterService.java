
package com.klu.meter.service;

import com.klu.meter.entity.Meter;
import com.klu.meter.repository.MeterRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MeterService {

    private final MeterRepository meterRepository;

    public MeterService(MeterRepository meterRepository) {
        this.meterRepository = meterRepository;
    }

    // Add new meter
    public Meter addMeter(Meter meter) {
        return meterRepository.save(meter);
    }

    // Create meter - used by JUnit tests
    public Meter createMeter(Meter meter) {
        return meterRepository.save(meter);
    }

    // Get all meters
    public List<Meter> getAllMeters() {
        return meterRepository.findAll();
    }

    // Get meter by ID
    public Optional<Meter> getMeterById(Long meterId) {
        return meterRepository.findById(meterId);
    }

    // Update meter
    public Meter updateMeter(Long meterId, Meter meter) {

        Meter existingMeter =
                meterRepository.findById(meterId)
                        .orElseThrow(() ->
                                new RuntimeException("Meter not found"));

        existingMeter.setUserId(meter.getUserId());
        existingMeter.setLocation(meter.getLocation());
        existingMeter.setStatus(meter.getStatus());

        return meterRepository.save(existingMeter);
    }

    // Delete meter
    public void deleteMeter(Long meterId) {

        if (!meterRepository.existsById(meterId)) {
            throw new RuntimeException("Meter not found");
        }

        meterRepository.deleteById(meterId);
    }

    // New: Update meter heartbeat
    public Meter updateHeartbeat(Long meterId) {

        Meter meter = meterRepository.findById(meterId)
                .orElseThrow(() ->
                        new RuntimeException("Meter not found"));

        meter.setLastSeenAt(LocalDateTime.now());
        meter.setCommunicationStatus("ONLINE");

        return meterRepository.save(meter);
    }

    // New: Mark meters offline
    public void markOfflineMeters() {

        LocalDateTime cutoffTime =
                LocalDateTime.now().minusMinutes(5);

        List<Meter> meters =
                meterRepository
                        .findByLastSeenAtBeforeOrLastSeenAtIsNull(cutoffTime);

        for (Meter meter : meters) {
            meter.setCommunicationStatus("OFFLINE");
        }

        meterRepository.saveAll(meters);
    }

    // Check meter status manually
    public String checkMeterStatus(Long meterId) {

        Meter meter = meterRepository.findById(meterId)
                .orElseThrow(() ->
                        new RuntimeException("Meter not found"));

        if (meter.getLastSeenAt() == null) {
            meter.setCommunicationStatus("OFFLINE");
        } else {
            LocalDateTime cutoffTime =
                    LocalDateTime.now().minusMinutes(5);

            if (meter.getLastSeenAt().isBefore(cutoffTime)) {
                meter.setCommunicationStatus("OFFLINE");
            } else {
                meter.setCommunicationStatus("ONLINE");
            }
        }

        meterRepository.save(meter);

        return meter.getCommunicationStatus();
    }

}
