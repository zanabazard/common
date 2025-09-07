package nm.common.utils;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author toog
 */
public class BooleanUtil {

    public static boolean isTrue(Object value) {
        if (value == null) {
            return false;
        }
        return "1".equals(String.valueOf(value));
    }

}
