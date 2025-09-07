package nm.common.grid.builder;

import com.google.common.collect.Sets;

import nm.common.grid.request.ColumnVO;
import nm.common.grid.request.GridRequest;
import nm.common.grid.response.GridResponse;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static java.util.stream.Collectors.*;

import org.apache.commons.lang3.tuple.Pair;

/**
 * @author toog
 * @email tooktogi@gmail.com
 * @date 20240220
 */
public class GridResponseBuilder {

    public static GridResponse createResponse(
            GridRequest request,
            List<Map<String, Object>> rows,
            Map<String, List<String>> pivotValues) {

        int currentLastRow = request.getStartRow() + rows.size();
        int lastRow = currentLastRow <= request.getEndRow() ? currentLastRow : -1;

        List<ColumnVO> valueColumns = request.getValueCols();

        return new GridResponse(rows, lastRow, getSecondaryColumns(pivotValues, valueColumns), 0L);
    }

    public static GridResponse createResponseDatatable(
            GridRequest request,
            List<Map<String, Object>> rows,
            Long total) {

        int currentLastRow = request.getStartRow() + rows.size();
        int lastRow = currentLastRow <= request.getEndRow() ? currentLastRow : -1;

        return new GridResponse(rows, lastRow, null, total);
    }

    private static List<String> getSecondaryColumns(Map<String, List<String>> pivotValues,
            List<ColumnVO> valueColumns) {

        // create pairs of pivot col and pivot value i.e. (DEALTYPE,Financial),
        // (BIDTYPE,Sell)...
        List<Set<Pair<String, String>>> pivotPairs = pivotValues.entrySet().stream()
                .map(e -> e.getValue().stream()
                        .map(pivotValue -> Pair.of(e.getKey(), pivotValue))
                        .collect(toCollection(LinkedHashSet::new)))
                .collect(toList());

        // create cartesian product of pivot and value columns i.e.
        // Financial_Sell_CURRENTVALUE, Physical_Buy_CURRENTVALUE...
        return Sets.cartesianProduct(pivotPairs)
                .stream()
                .flatMap(pairs -> {
                    // collect pivot cols, i.e. Financial_Sell
                    String pivotCol = pairs.stream()
                            .map(Pair::getRight)
                            .collect(joining("_"));

                    // append value cols, i.e. Financial_Sell_CURRENTVALUE,
                    // Financial_Sell_PREVIOUSVALUE
                    return valueColumns.stream()
                            .map(valueCol -> pivotCol + "_" + valueCol.getField());
                })
                .collect(toList());
    }
}
