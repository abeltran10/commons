package com.abeltran.utils;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

@Converter
public class BooleanToSiNoConverter implements AttributeConverter<Boolean, String> {


    @Override
    public String convertToDatabaseColumn(Boolean aBoolean) {
        return aBoolean ? "Si" : "No";
    }

    @Override
    public Boolean convertToEntityAttribute(String s) {
        return s.equalsIgnoreCase("Si") ? true : false;
    }
}
