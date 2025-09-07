package nm.common.grid.request;

import java.io.Serializable;

/**
 * @author toog
 * @email tooktogi@gmail.com
 * @date 20210115
 */
public class DefaultParam implements Serializable {

    private String key;
    private Object value;

    public DefaultParam() {
    }

    public DefaultParam(String key, Object value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

}
