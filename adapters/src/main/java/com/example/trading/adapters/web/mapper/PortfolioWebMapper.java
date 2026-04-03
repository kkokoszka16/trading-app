package com.example.trading.adapters.web.mapper;

import com.example.trading.adapters.web.dto.PortfolioResponse;
import com.example.trading.core.model.PortfolioEntry;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PortfolioWebMapper {

    PortfolioResponse toResponse(PortfolioEntry entry);

    List<PortfolioResponse> toResponseList(List<PortfolioEntry> entries);
}
