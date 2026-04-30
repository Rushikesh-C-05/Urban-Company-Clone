package com.urbancompany.mapper;

import com.urbancompany.dto.request.ProviderUpdateRequest;
import com.urbancompany.dto.response.ProviderResponse;
import com.urbancompany.model.Provider;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProviderMapper {
    ProviderResponse toResponse(Provider provider);
    List<ProviderResponse> toResponseList(List<Provider> providers);
    void updateProviderFromRequest(ProviderUpdateRequest request, @MappingTarget Provider provider);
}
