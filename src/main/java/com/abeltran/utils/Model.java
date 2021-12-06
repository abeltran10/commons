package com.abeltran.utils;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;

public class Model {

    private Map<String, String> modelo;

    public Model() {
    }

    public Map<String, String> getModelo() {
        return modelo;
    }

    public void setModelo(Map<String, String> modelo) {
        this.modelo = modelo;
    }

    public <T> T get(Class<T> m) {
        T c = null;
        try {
            c = m.getConstructor().newInstance();

            for(String prop : modelo.keySet()) {
                c.getClass().getMethod("set"+prop.substring(0,1).toUpperCase() + prop.substring(1).toLowerCase(), Object.class)
                        .invoke(modelo.get(prop));
            }
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException e) {
            throw new Exception("No es un modelo valido " + m.getClass().getName());
        } finally {
            return c;
        }


    }
}
