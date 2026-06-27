package com.zuvomo.signal_tracker.repository;

import com.zuvomo.signal_tracker.entity.Signal;
import com.zuvomo.signal_tracker.enums.SignalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SignalRepository extends JpaRepository<Signal, String> {
    List<Signal> findByStatus(SignalStatus status);
}