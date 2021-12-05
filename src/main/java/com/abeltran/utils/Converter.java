package com.abeltran.utils;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class Converter {

    public static <T> List<T> convertList(List<?> list, Class<T> object)  {
        List<T> convert = new ArrayList<>();

        for(Object l : list) {
            T o = null;
            try {
                o = (T) object.getConstructor(list.get(0).getClass()).newInstance(l);
            } catch (InstantiationException e) {
                e.printStackTrace();
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            }
            convert.add(o);
        }

        return convert;
    }

}
