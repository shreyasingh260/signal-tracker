package com.zuvomo.signal_tracker;

import com.zuvomo.signal_tracker.entity.Signal;
import com.zuvomo.signal_tracker.enums.Direction;
import com.zuvomo.signal_tracker.enums.SignalStatus;
import com.zuvomo.signal_tracker.service.SignalEvaluatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SignalEvaluatorServiceTest {

    private SignalEvaluatorService evaluatorService;

    @BeforeEach
    void setUp() {
        evaluatorService = new SignalEvaluatorService();
    }

    @Test
    void buySignal_priceHitsTarget_shouldReturnTargetHit() {
        Signal signal = buildSignal(Direction.BUY, "100", "90", "120", SignalStatus.OPEN);
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("120"));
        assertEquals(SignalStatus.TARGET_HIT, result);
    }

    @Test
    void buySignal_priceHitsStopLoss_shouldReturnStopLossHit() {
        Signal signal = buildSignal(Direction.BUY, "100", "90", "120", SignalStatus.OPEN);
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("90"));
        assertEquals(SignalStatus.STOPLOSS_HIT, result);
    }

    @Test
    void buySignal_priceBetween_shouldRemainOpen() {
        Signal signal = buildSignal(Direction.BUY, "100", "90", "120", SignalStatus.OPEN);
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("105"));
        assertEquals(SignalStatus.OPEN, result);
    }

    @Test
    void sellSignal_priceHitsTarget_shouldReturnTargetHit() {
        Signal signal = buildSignal(Direction.SELL, "100", "110", "80", SignalStatus.OPEN);
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("80"));
        assertEquals(SignalStatus.TARGET_HIT, result);
    }

    @Test
    void sellSignal_priceHitsStopLoss_shouldReturnStopLossHit() {
        Signal signal = buildSignal(Direction.SELL, "100", "110", "80", SignalStatus.OPEN);
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("110"));
        assertEquals(SignalStatus.STOPLOSS_HIT, result);
    }

    @Test
    void targetHitSignal_shouldNeverChange() {
        Signal signal = buildSignal(Direction.BUY, "100", "90", "120", SignalStatus.TARGET_HIT);
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("50"));
        assertEquals(SignalStatus.TARGET_HIT, result);
    }

    @Test
    void stopLossHitSignal_shouldNeverChange() {
        Signal signal = buildSignal(Direction.BUY, "100", "90", "120", SignalStatus.STOPLOSS_HIT);
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("200"));
        assertEquals(SignalStatus.STOPLOSS_HIT, result);
    }

    @Test
    void openSignal_pastExpiry_shouldReturnExpired() {
        Signal signal = buildSignal(Direction.BUY, "100", "90", "120", SignalStatus.OPEN);
        signal.setExpiryTime(LocalDateTime.now().minusHours(1));
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("105"));
        assertEquals(SignalStatus.EXPIRED, result);
    }

    @Test
    void expiredSignal_shouldNeverChange() {
        Signal signal = buildSignal(Direction.BUY, "100", "90", "120", SignalStatus.EXPIRED);
        signal.setExpiryTime(LocalDateTime.now().minusHours(1));
        SignalStatus result = evaluatorService.evaluate(signal, new BigDecimal("120"));
        assertEquals(SignalStatus.EXPIRED, result);
    }

    @Test
    void buyRoi_shouldCalculateCorrectly() {
        Signal signal = buildSignal(Direction.BUY, "100", "90", "120", SignalStatus.OPEN);
        BigDecimal roi = evaluatorService.calculateRoi(signal, new BigDecimal("110"));
        assertEquals(new BigDecimal("10.00"), roi);
    }

    @Test
    void sellRoi_shouldCalculateCorrectly() {
        Signal signal = buildSignal(Direction.SELL, "100", "110", "80", SignalStatus.OPEN);
        BigDecimal roi = evaluatorService.calculateRoi(signal, new BigDecimal("90"));
        assertEquals(new BigDecimal("10.00"), roi);
    }

    private Signal buildSignal(Direction direction,
                                String entry, String stopLoss,
                                String target, SignalStatus status) {
        Signal signal = new Signal();
        signal.setDirection(direction);
        signal.setEntryPrice(new BigDecimal(entry));
        signal.setStopLoss(new BigDecimal(stopLoss));
        signal.setTargetPrice(new BigDecimal(target));
        signal.setStatus(status);
        signal.setExpiryTime(LocalDateTime.now().plusHours(24));
        return signal;
    }
}