package nm.common.grid.filter;

import java.util.List;

/**
 * @author toog
 * @email tooktogi@gmail.com
 * @date 20190722
 */
public class SetColumnFilter extends ColumnFilter {

    private List<String> values;

    public SetColumnFilter() {
    }

    public SetColumnFilter(List<String> values) {
        this.values = values;
    }

    public List<String> getValues() {
        return values;
    }

    @Override
    public String toString() {
        return "SetColumnFilter{" + "values=" + values + '}';
    }

}
