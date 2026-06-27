package com.zuvomo.signal_tracker;

import com.zuvomo.signal_tracker.dto.SignalRequest;
import com.zuvomo.signal_tracker.enums.Direction;
import com.zuvomo.signal_tracker.exception.ValidationException;
import com.zuvomo.signal_tracker.service.SignalValidatorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SignalValidatorServiceTest {

    private SignalValidatorService validatorService;

    @BeforeEach
    void setUp() {
        validatorService = new SignalValidatorService();
    }

    @Test
    void buySignal_validRequest_shouldPass() {
        SignalRequest request = buildRequest(
                Direction.BUY,
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("120")
        );
        assertDoesNotThrow(() -> validatorService.validate(request));
    }

    @Test
    void buySignal_stopLossAboveEntry_shouldFail() {
        SignalRequest request = buildRequest(
                Direction.BUY,
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("120")
        );
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validatorService.validate(request));
        assertTrue(ex.getMessage().contains("stop loss must be less than entry price"));
    }

    @Test
    void buySignal_targetBelowEntry_shouldFail() {
        SignalRequest request = buildRequest(
                Direction.BUY,
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("80")
        );
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validatorService.validate(request));
        assertTrue(ex.getMessage().contains("target price must be greater than entry price"));
    }

    @Test
    void sellSignal_validRequest_shouldPass() {
        SignalRequest request = buildRequest(
                Direction.SELL,
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("80")
        );
        assertDoesNotThrow(() -> validatorService.validate(request));
    }

    @Test
    void sellSignal_stopLossBelowEntry_shouldFail() {
        SignalRequest request = buildRequest(
                Direction.SELL,
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("80")
        );
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validatorService.validate(request));
        assertTrue(ex.getMessage().contains("stop loss must be greater than entry price"));
    }

    @Test
    void sellSignal_targetAboveEntry_shouldFail() {
        SignalRequest request = buildRequest(
                Direction.SELL,
                new BigDecimal("100"),
                new BigDecimal("110"),
                new BigDecimal("120")
        );
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validatorService.validate(request));
        assertTrue(ex.getMessage().contains("target price must be less than entry price"));
    }

    @Test
    void entryTime_moreThan24HoursInPast_shouldFail() {
        SignalRequest request = buildRequest(
                Direction.BUY,
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("120")
        );
        request.setEntryTime(LocalDateTime.now().minusHours(25));
        request.setExpiryTime(LocalDateTime.now().plusHours(1));
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validatorService.validate(request));
        assertTrue(ex.getMessage().contains("24 hours in the past"));
    }

    @Test
    void expiryTime_beforeEntryTime_shouldFail() {
        SignalRequest request = buildRequest(
                Direction.BUY,
                new BigDecimal("100"),
                new BigDecimal("90"),
                new BigDecimal("120")
        );
        request.setEntryTime(LocalDateTime.now());
        request.setExpiryTime(LocalDateTime.now().minusHours(1));
        ValidationException ex = assertThrows(ValidationException.class,
                () -> validatorService.validate(request));
        assertTrue(ex.getMessage().contains("Expiry time must be after entry time"));
    }

    private SignalRequest buildRequest(Direction direction,
                                       BigDecimal entry,
                                       BigDecimal stopLoss,
                                       BigDecimal target) {
        SignalRequest request = new SignalRequest();
        request.setSymbol("BTCUSDT");
        request.setDirection(direction);
        request.setEntryPrice(entry);
        request.setStopLoss(stopLoss);
        request.setTargetPrice(target);
        request.setEntryTime(LocalDateTime.now().minusMinutes(10));
        request.setExpiryTime(LocalDateTime.now().plusHours(24));
        return request;
    }
}