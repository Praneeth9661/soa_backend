
package com.klu.meter.repository;

import com.klu.meter.entity.Meter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface MeterRepository extends JpaRepository<Meter, Long> {

    List<Meter> findByLastSeenAtBeforeOrLastSeenAtIsNull(
            LocalDateTime time
    );

}
