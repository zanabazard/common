/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package nm.common.utils;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 *
 * @author toog
 */
public class ValRsc {
    public static final Map<String, String> rscMap = new HashMap<>();
    static {
        try {
            Properties prop = new Properties();
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            InputStream stream = loader.getResourceAsStream("validation.properties");
            prop.load(stream);

            for (Object key : prop.keySet()) {
                String _key = key.toString();
                rscMap.put(_key, prop.getProperty(_key));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
