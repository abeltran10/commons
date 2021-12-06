package com.abeltran.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Model extends HashMap<String, Object>{

    private static Logger log = LoggerFactory.getLogger(Model.class);


    public Model() {
        super();

    }

    public Model(Map<String, Object> m) {
        super(m);
    }

    public <T> Model(T m) throws Exception {

        try {
            for (Field field : m.getClass().getDeclaredFields()) {
                String getMethodName = "get" + field.getName();
                System.out.println(field.getName());
                for (Method method : m.getClass().getDeclaredMethods()) {
                    System.out.println(method.getName());
                    if (getMethodName.equalsIgnoreCase(method.getName())) {

                        super.put(field.getName(), method.invoke(m, null));
                        break;
                    }
                }
            }
        } catch (InvocationTargetException | IllegalAccessException e) {
                throw new Exception("No se puede convertir el modelo " + m.getClass().getName());
        }
    }

    public <T> T getModel(Class<T> m) throws Exception{
        T c = null;
        try {
            c = m.getConstructor().newInstance();

            for (String prop : super.keySet()) {
                String field = m.getDeclaredField(prop).getName();
                String setMethodName ="set" + field;

                for (Method method : m.getDeclaredMethods()) {
                    if (field != null && setMethodName.equalsIgnoreCase(method.getName())) {
                        method.invoke(c, super.get(prop));
                        break;
                    }
                }
            }
        } catch (NoSuchFieldException | InstantiationException | IllegalAccessException | NoSuchMethodException
                | InvocationTargetException e) {
            throw new Exception("No es un modelo valido " + m.getName());
        }

        return c;

    }
}
