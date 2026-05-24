package com.example.certificate.mapper;

import com.example.certificate.dto.ProductRequestDto;
import com.example.certificate.entity.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product toEntity(ProductRequestDto dto);
}
