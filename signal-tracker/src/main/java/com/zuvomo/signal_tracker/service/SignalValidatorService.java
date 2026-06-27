package com.zuvomo.signal_tracker.service;

import com.zuvomo.signal_tracker.dto.SignalRequest;
import com.zuvomo.signal_tracker.enums.Direction;
import com.zuvomo.signal_tracker.exception.ValidationException;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class SignalValidatorService {

    public void validate(SignalRequest request) {
        validateTimes(request);
        validatePrices(request);
    }

    private void validateTimes(SignalRequest request) {
        LocalDateTime now = LocalDateTime.now();

        if (request.getEntryTime().isBefore(now.minusHours(24))) {
            throw new ValidationException(
                    "Entry time cannot be more than 24 hours in the past");
        }

        if (!request.getExpiryTime().isAfter(request.getEntryTime())) {
            throw new ValidationException(
                    "Expiry time must be after entry time");
        }
    }

    private void validatePrices(SignalRequest request) {
        if (request.getDirection() == Direction.BUY) {
            if (request.getStopLoss().compareTo(request.getEntryPrice()) >= 0) {
                throw new ValidationException(
                        "BUY signal: stop loss must be less than entry price");
            }
            if (request.getTargetPrice().compareTo(request.getEntryPrice()) <= 0) {
                throw new ValidationException(
                        "BUY signal: target price must be greater than entry price");
            }
        } else {
            if (request.getStopLoss().compareTo(request.getEntryPrice()) <= 0) {
                throw new ValidationException(
                        "SELL signal: stop loss must be greater than entry price");
            }
            if (request.getTargetPrice().compareTo(request.getEntryPrice()) >= 0) {
                throw new ValidationException(
                        "SELL signal: target price must be less than entry price");
            }
        }
    }
}