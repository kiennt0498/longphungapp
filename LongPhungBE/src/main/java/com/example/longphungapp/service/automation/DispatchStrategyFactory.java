package com.example.longphungapp.service.automation;

import com.example.longphungapp.Interface.DispatchStrategy;
import com.example.longphungapp.fileEnum.LoaiCongDoan;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DispatchStrategyFactory {

    private final Map<LoaiCongDoan, DispatchStrategy> strategies;

    public DispatchStrategyFactory(List<DispatchStrategy> strategyList) {

        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(
                        DispatchStrategy::getType,
                        Function.identity()
                ));

    }

    public DispatchStrategy getStrategy(LoaiCongDoan type) {

        DispatchStrategy strategy = strategies.get(type);

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Không tìm thấy DispatchStrategy: " + type
            );
        }

        return strategy;

    }

}