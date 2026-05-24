package com.example.certificate.mapper;

import com.example.certificate.dto.CertificateRequestDto;
import com.example.certificate.entity.CertificateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CertificateRequestMapper {

    @Mapping(source = "product.name",             target = "productName")
    @Mapping(source = "product.hsCode",           target = "hsCode")
    @Mapping(source = "product.originCountry",    target = "originCountry")
    @Mapping(source = "product.manufacturerName", target = "manufacturerName")
    @Mapping(source = "exporter.username",        target = "exporterUsername")
    @Mapping(source = "rejectionReason",          target = "rejectionReason")
    CertificateRequestDto toDto(CertificateRequest request);
}
