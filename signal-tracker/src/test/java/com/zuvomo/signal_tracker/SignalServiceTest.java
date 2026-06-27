package com.zuvomo.signal_tracker;

import com.zuvomo.signal_tracker.client.BinanceClient;
import com.zuvomo.signal_tracker.dto.SignalRequest;
import com.zuvomo.signal_tracker.dto.SignalResponse;
import com.zuvomo.signal_tracker.entity.Signal;
import com.zuvomo.signal_tracker.enums.Direction;
import com.zuvomo.signal_tracker.enums.SignalStatus;
import com.zuvomo.signal_tracker.exception.SignalNotFoundException;
import com.zuvomo.signal_tracker.repository.SignalRepository;
import com.zuvomo.signal_tracker.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SignalServiceTest {

    @Mock private SignalRepository signalRepository;
    @Mock private BinanceClient binanceClient;
    @Mock private SignalValidatorService validatorService;
    @Mock private SignalEvaluatorService evaluatorService;

    @InjectMocks
    private SignalService signalService;

    @Test
    void createSignal_validRequest_shouldReturnResponse() {
        SignalRequest request = buildRequest();
        Signal saved = buildSignal();

        when(signalRepository.save(any())).thenReturn(saved);
        when(binanceClient.getLivePrice("BTCUSDT")).thenReturn(new BigDecimal("50000"));
        when(evaluatorService.evaluate(any(), any())).thenReturn(SignalStatus.OPEN);
        when(evaluatorService.calculateRoi(any(), any())).thenReturn(new BigDecimal("5.00"));

        SignalResponse response = signalService.createSignal(request);

        assertNotNull(response);
        assertEquals("BTCUSDT", response.getSymbol());
        verify(validatorService).validate(request);
    }

    @Test
    void getSignalById_existingId_shouldReturnResponse() {
        Signal signal = buildSignal();
        when(signalRepository.findById("test-id")).thenReturn(Optional.of(signal));
        when(binanceClient.getLivePrice("BTCUSDT")).thenReturn(new BigDecimal("50000"));
        when(evaluatorService.evaluate(any(), any())).thenReturn(SignalStatus.OPEN);
        when(evaluatorService.calculateRoi(any(), any())).thenReturn(new BigDecimal("5.00"));

        SignalResponse response = signalService.getSignalById("test-id");

        assertNotNull(response);
        assertEquals("BTCUSDT", response.getSymbol());
    }

    @Test
    void getSignalById_missingId_shouldThrowNotFound() {
        when(signalRepository.findById("bad-id")).thenReturn(Optional.empty());
        assertThrows(SignalNotFoundException.class,
                () -> signalService.getSignalById("bad-id"));
    }

    @Test
    void deleteSignal_existingId_shouldDelete() {
        when(signalRepository.existsById("test-id")).thenReturn(true);
        assertDoesNotThrow(() -> signalService.deleteSignal("test-id"));
        verify(signalRepository).deleteById("test-id");
    }

    @Test
    void deleteSignal_missingId_shouldThrowNotFound() {
        when(signalRepository.existsById("bad-id")).thenReturn(false);
        assertThrows(SignalNotFoundException.class,
                () -> signalService.deleteSignal("bad-id"));
    }

    private SignalRequest buildRequest() {
        SignalRequest r = new SignalRequest();
        r.setSymbol("BTCUSDT");
        r.setDirection(Direction.BUY);
        r.setEntryPrice(new BigDecimal("48000"));
        r.setStopLoss(new BigDecimal("45000"));
        r.setTargetPrice(new BigDecimal("52000"));
        r.setEntryTime(LocalDateTime.now().minusMinutes(5));
        r.setExpiryTime(LocalDateTime.now().plusHours(24));
        return r;
    }

    private Signal buildSignal() {
        Signal s = new Signal();
        s.setId("test-id");
        s.setSymbol("BTCUSDT");
        s.setDirection(Direction.BUY);
        s.setEntryPrice(new BigDecimal("48000"));
        s.setStopLoss(new BigDecimal("45000"));
        s.setTargetPrice(new BigDecimal("52000"));
        s.setEntryTime(LocalDateTime.now().minusMinutes(5));
        s.setExpiryTime(LocalDateTime.now().plusHours(24));
        s.setCreatedAt(LocalDateTime.now());
        s.setStatus(SignalStatus.OPEN);
        return s;
    }
}