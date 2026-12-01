package com.ecoreno.config;

import com.ecoreno.util.EncryptDecryptUtil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.context.annotation.Configuration;

@Configuration
@Converter
public class EncryptDecryptConverter implements AttributeConverter<String, String> {
    private final EncryptDecryptUtil encryptDecryptUtil;

    public EncryptDecryptConverter(EncryptDecryptUtil encryptDecryptUtil) {
        this.encryptDecryptUtil = encryptDecryptUtil;
    }

    @Override
    public String convertToDatabaseColumn(String s) {
        return encryptDecryptUtil.encrypt(s);
    }

    @Override
    public String convertToEntityAttribute(String s) {
        return encryptDecryptUtil.decrypt(s);
    }
}
