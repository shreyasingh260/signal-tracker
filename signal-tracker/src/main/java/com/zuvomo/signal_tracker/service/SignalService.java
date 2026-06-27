package com.zuvomo.signal_tracker.service;

import com.zuvomo.signal_tracker.client.BinanceClient;
import com.zuvomo.signal_tracker.dto.SignalRequest;
import com.zuvomo.signal_tracker.dto.SignalResponse;
import com.zuvomo.signal_tracker.entity.Signal;
import com.zuvomo.signal_tracker.enums.SignalStatus;
import com.zuvomo.signal_tracker.exception.SignalNotFoundException;
import com.zuvomo.signal_tracker.repository.SignalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SignalService {

    private final SignalRepository signalRepository;
    private final BinanceClient binanceClient;
    private final SignalValidatorService validatorService;
    private final SignalEvaluatorService evaluatorService;

    public SignalResponse createSignal(SignalRequest request) {
        validatorService.validate(request);

        Signal signal = Signal.builder()
                .symbol(request.getSymbol().toUpperCase())
                .direction(request.getDirection())
                .entryPrice(request.getEntryPrice())
                .stopLoss(request.getStopLoss())
                .targetPrice(request.getTargetPrice())
                .entryTime(request.getEntryTime())
                .expiryTime(request.getExpiryTime())
                .build();

        Signal saved = signalRepository.save(signal);
        return buildResponse(saved);
    }

    public List<SignalResponse> getAllSignals() {
        return signalRepository.findAll()
                .stream()
                .map(this::buildResponse)
                .toList();
    }

    public SignalResponse getSignalById(String id) {
        Signal signal = signalRepository.findById(id)
                .orElseThrow(() -> new SignalNotFoundException(id));
        return buildResponse(signal);
    }

    public void deleteSignal(String id) {
        if (!signalRepository.existsById(id)) {
            throw new SignalNotFoundException(id);
        }
        signalRepository.deleteById(id);
    }

    private SignalResponse buildResponse(Signal signal) {
        BigDecimal currentPrice = null;
        BigDecimal roi = null;

        try {
            currentPrice = binanceClient.getLivePrice(signal.getSymbol());
            SignalStatus newStatus = evaluatorService.evaluate(signal, currentPrice);

            if (newStatus != signal.getStatus()) {
                signal.setStatus(newStatus);
                roi = evaluatorService.calculateRoi(signal, currentPrice);
                signal.setRealizedRoi(roi);
                signalRepository.save(signal);
            } else {
                roi = evaluatorService.calculateRoi(signal, currentPrice);
            }
        } catch (Exception ignored) {
            // If Binance is unreachable, return last known state
        }

        return SignalResponse.builder()
                .id(signal.getId())
                .symbol(signal.getSymbol())
                .direction(signal.getDirection())
                .entryPrice(signal.getEntryPrice())
                .stopLoss(signal.getStopLoss())
                .targetPrice(signal.getTargetPrice())
                .entryTime(signal.getEntryTime())
                .expiryTime(signal.getExpiryTime())
                .createdAt(signal.getCreatedAt())
                .status(signal.getStatus())
                .realizedRoi(roi != null ? roi : signal.getRealizedRoi())
                .currentPrice(currentPrice)
                .build();
    }
}