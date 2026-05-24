package com.example.certificate.mapper;

import com.example.certificate.dto.CertificateResponseDto;
import com.example.certificate.entity.Certificate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CertificateMapper {

    @Mapping(source = "request.product.name",             target = "productName")
    @Mapping(source = "request.product.hsCode",           target = "hsCode")
    @Mapping(source = "request.product.originCountry",    target = "originCountry")
    @Mapping(source = "request.product.manufacturerName", target = "manufacturerName")
    @Mapping(source = "request.exporter.username",        target = "exporterUsername")
    @Mapping(source = "issuedBy.username",                target = "issuedByUsername")
    @Mapping(target = "qrCodeUrl", ignore = true)
    CertificateResponseDto toDto(Certificate certificate);
}
