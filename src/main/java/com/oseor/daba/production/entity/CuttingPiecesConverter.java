package com.oseor.daba.production.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CuttingPiecesConverter implements AttributeConverter<CuttingPieces, String> {

    private final static ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(CuttingPieces attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting CuttingPieces to JSON string", e);
        }
    }

    @Override
    public CuttingPieces convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(dbData, CuttingPieces.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting JSON string to CuttingPieces", e);
        }
    }
}
