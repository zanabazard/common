package nm.common.grid.builder;

import com.google.common.collect.Sets;

import nm.common.grid.filter.ColumnFilter;
import nm.common.grid.filter.DateColumnFilter;
import nm.common.grid.filter.NumberColumnFilter;
import nm.common.grid.filter.SetColumnFilter;
import nm.common.grid.filter.TextColumnFilter;
import nm.common.grid.request.ColumnVO;
import nm.common.grid.request.DefaultParam;
import nm.common.grid.request.GridRequest;
import nm.common.grid.request.SortModel;

import static com.google.common.collect.Streams.zip;
import static java.lang.Integer.MAX_VALUE;
import static java.lang.String.format;
import static java.lang.String.join;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import static java.util.stream.Collectors.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import static java.util.stream.Stream.concat;
import org.springframework.beans.factory.annotation.Value;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Builds SQL queries from an GridRequest.
 *
 * @author toog
 * @email tooktogi@gmail.com
 * @date 20190425
 */
public class DsSqlQueryBuilder {

    private Map<String, List<String>> pivotValues;

    public QueryResult createDatatableSql(GridRequest request, String tableName, String dataSourceUrl) {

        QueryResult qr = new QueryResult();

        List<ColumnVO> valueColumns = request.getValueCols();
        List<ColumnVO> pivotColumns = request.getPivotCols();
        List<String> groupKeys = request.getGroupKeys();
        List<ColumnVO> rowGroupCols = request.getRowGroupCols();
        boolean isPivotMode = request.isPivotMode();
        List<String> rowGroups = getRowGroups(rowGroupCols);
        List<String> rowGroupsToInclude = getRowGroupsToInclude(groupKeys, rowGroups);
        boolean isGrouping = rowGroups.size() > groupKeys.size();
        Map<String, ColumnFilter> filterModel = request.getFilterModel();
        List<SortModel> sortModel = request.getSortModel();
        int startRow = request.getStartRow();
        int endRow = request.getEndRow();
        List<DefaultParam> params = new ArrayList<>();

        String selectSql = selectSql(isGrouping, valueColumns, isPivotMode, pivotColumns, rowGroupsToInclude);
        String fromSql = fromSql(tableName);
        String whereSql = whereSql(params, filterModel, groupKeys, rowGroups);

        String tmpStr = selectSql + fromSql + whereSql + groupBySql(isGrouping, rowGroupsToInclude)
                + orderBySql(sortModel, groupKeys, rowGroups);
        String tmpCountStr = "SELECT COUNT(*)" + fromSql + whereSql;

        if (endRow != 0) {
            tmpStr += limitSql(startRow, endRow, dataSourceUrl);
        }

        qr.setQuery(tmpStr);
        qr.setCntQuery(tmpCountStr);
        qr.setParams(params);

        return qr;

    }

    private String selectSql(boolean isGrouping, List<ColumnVO> valueColumns, boolean isPivotMode,
            List<ColumnVO> pivotColumns, List<String> rowGroupsToInclude) {
        List<String> selectCols;
        if (isPivotMode && !pivotColumns.isEmpty()) {
            selectCols = concat(rowGroupsToInclude.stream(), extractPivotStatements(valueColumns)).collect(toList());
        } else {
            Stream<String> valueCols = valueColumns.stream()
                    .map(valueCol -> valueCol.getAggFunc() + '(' + valueCol.getField() + ") as " + valueCol.getField());

            selectCols = concat(rowGroupsToInclude.stream(), valueCols).collect(toList());
        }

        return isGrouping ? "SELECT " + join(", ", selectCols) : "SELECT *";
    }

    private String fromSql(String tableName) {
        return format(" FROM %s", tableName);
    }

    private String whereSql(List<DefaultParam> params, Map<String, ColumnFilter> filterModel, List<String> groupKeys,
            List<String> rowGroups) {
        String whereFilters = concat(getGroupColumns(groupKeys, rowGroups), getFilters(params, filterModel))
                .collect(joining(" AND "));

        return whereFilters.isEmpty() ? "" : format(" WHERE %s", whereFilters);
    }

    private String groupBySql(boolean isGrouping, List<String> rowGroupsToInclude) {
        return isGrouping ? " GROUP BY " + join(", ", rowGroupsToInclude) : "";
    }

    private String orderBySql(List<SortModel> sortModel, List<String> groupKeys, List<String> rowGroups) {
        Function<SortModel, String> orderByMapper = model -> model.getColId() + " " + model.getSort();

        boolean isDoingGrouping = rowGroups.size() > groupKeys.size();
        int num = isDoingGrouping ? groupKeys.size() + 1 : MAX_VALUE;

        List<String> orderByCols = sortModel.stream()
                .filter(model -> !isDoingGrouping || rowGroups.contains(model.getColId()))
                .map(orderByMapper)
                .limit(num)
                .collect(toList());

        return orderByCols.isEmpty() ? "" : " ORDER BY " + join(",", orderByCols);
    }

    private String limitSql(int startRow, int endRow, String dataSourceUrl) {
        int rowCount = endRow - startRow;
        if (dataSourceUrl != null
                && (dataSourceUrl.startsWith("jdbc:postgresql:") || dataSourceUrl.startsWith("jdbc:mysql:"))) {
            return " LIMIT " + rowCount + " OFFSET " + startRow;
        }
        return " OFFSET " + startRow + " ROWS FETCH NEXT " + rowCount + " ROWS ONLY";
    }

    private Stream<String> getFilters(List<DefaultParam> params, Map<String, ColumnFilter> filterModel) {
        Function<Map.Entry<String, ColumnFilter>, String> applyFilters = entry -> {
            String columnName = entry.getKey();
            ColumnFilter filter = entry.getValue();

            if (filter instanceof SetColumnFilter) {
                return setFilter(params).apply(columnName, (SetColumnFilter) filter);
            }

            if (filter instanceof TextColumnFilter) {
                return textFilter(params).apply(columnName, (TextColumnFilter) filter);
            }

            if (filter instanceof NumberColumnFilter) {
                return numberFilter(params).apply(columnName, (NumberColumnFilter) filter);
            }

            if (filter instanceof DateColumnFilter) {
                return dateFilter(params).apply(columnName, (DateColumnFilter) filter);
            }

            return "";
        };

        return filterModel.entrySet().stream().map(applyFilters);
    }

    private BiFunction<String, TextColumnFilter, String> textFilter(List<DefaultParam> params) {
        return (String columnName, TextColumnFilter filter) -> {

            String filterStr = "";

            String filterValue = filter.getFilter();

            switch (filter.getType()) {
                case "equals":
                    filterStr = "LOWER(" + columnName + ") = LOWER(:" + columnName + ")";
                    addToParam(params, columnName, filterValue);
                    break;
                case "notEqual":
                    filterStr = "LOWER(" + columnName + ") <> LOWER(:" + columnName + ")";
                    addToParam(params, columnName, filterValue);
                    break;
                case "startsWith":
                    filterStr = "LOWER(" + columnName + ") LIKE LOWER(:" + columnName + ")";
                    addToParam(params, columnName, filterValue + "%");
                    break;
                case "endsWith":
                    filterStr = "LOWER(" + columnName + ") LIKE LOWER(:" + columnName + ")";
                    addToParam(params, columnName, "%" + filterValue);
                    break;
                case "contains":
                    filterStr = "LOWER(" + columnName + ") LIKE LOWER(:" + columnName + ")";
                    addToParam(params, columnName, "%" + filterValue + "%");
                    break;
                case "notContains":
                    filterStr = "LOWER(" + columnName + ") NOT LIKE LOWER(:" + columnName + ")";
                    addToParam(params, columnName, "%" + filterValue + "%");
                    break;
                default:
                    break;
            }

            return filterStr;
        };
    }

    private BiFunction<String, SetColumnFilter, String> setFilter(List<DefaultParam> params) {
        return (String columnName, SetColumnFilter filter) -> {
            if (!filter.getValues().isEmpty()) {
                addToParam(params, columnName, filter.getValues());
                columnName += " IN(:" + columnName + ")";
            }
            return columnName;
        };
    }

    private BiFunction<String, NumberColumnFilter, String> numberFilter(List<DefaultParam> params) {
        return (String columnName, NumberColumnFilter filter) -> {
            BigDecimal filterValue = filter.getFilter();
            String filerType = filter.getType();
            String operator = operatorMap.get(filerType);

            if (filerType.equals("inRange")) {
                addToParam(params, columnName, filterValue);
                addToParam(params, columnName + "dsEnd", filter.getFilterTo());
                columnName += " BETWEEN :" + columnName + " " + " AND :" + columnName + "dsEnd ";
            } else {
                addToParam(params, columnName, filterValue);
                columnName += " " + operator + " :" + columnName + " ";
            }

            return columnName;
        };
    }

    private BiFunction<String, DateColumnFilter, String> dateFilter(List<DefaultParam> params) {
        return (String columnName, DateColumnFilter filter) -> {
            String filterValue = filter.getFilter();
            String filerType = filter.getType();
            String operator = operatorMap.get(filerType);

            if (filerType.equals("inRange")) {
                addToParam(params, columnName, filterValue);
                addToParam(params, columnName + "dsEnd", filter.getFilterTo());
                columnName += " BETWEEN :" + columnName + " " + " AND :" + columnName + "dsEnd ";
            } else {
                addToParam(params, columnName, filterValue);
                columnName += " " + operator + " :" + columnName + " ";
            }

            return columnName;
        };
    }

    private void addToParam(List<DefaultParam> params, String columnName, Object filterValue) {
        params.add(new DefaultParam(columnName, filterValue));
    }

    private Stream<String> extractPivotStatements(List<ColumnVO> valueColumns) {

        List<Set<Pair<String, String>>> pivotPairs = pivotValues.entrySet().stream()
                .map(e -> e.getValue().stream()
                        .map(pivotValue -> Pair.of(e.getKey(), pivotValue))
                        .collect(toCollection(LinkedHashSet::new)))
                .collect(toList());

        return Sets.cartesianProduct(pivotPairs)
                .stream()
                .flatMap(pairs -> {
                    String pivotColStr = pairs.stream()
                            .map(Pair::getRight)
                            .collect(joining("_"));

                    String decodeStr = pairs.stream()
                            .map(pair -> "DECODE(" + pair.getLeft() + ", '" + pair.getRight() + "'")
                            .collect(joining(", "));

                    String closingBrackets = IntStream
                            .range(0, pairs.size() + 1)
                            .mapToObj(i -> ")")
                            .collect(joining(""));

                    return valueColumns.stream()
                            .map(valueCol -> valueCol.getAggFunc() + "(" + decodeStr + ", " + valueCol.getField()
                                    + closingBrackets + " \"" + pivotColStr + "_" + valueCol.getField() + "\"");
                });
    }

    private List<String> getRowGroupsToInclude(List<String> groupKeys, List<String> rowGroups) {
        return rowGroups.stream()
                .limit(groupKeys.size() + 1)
                .collect(toList());
    }

    private Stream<String> getGroupColumns(List<String> groupKeys, List<String> rowGroups) {
        return zip(groupKeys.stream(), rowGroups.stream(), (key, group) -> group + " = '" + key + "'");
    }

    private List<String> getRowGroups(List<ColumnVO> rowGroupCols) {
        return rowGroupCols.stream()
                .map(ColumnVO::getField)
                .collect(toList());
    }

    private String asString(List<String> l) {
        return "(" + l.stream().map(s -> "\'" + s + "\'").collect(joining(", ")) + ")";
    }

    private final Map<String, String> operatorMap = new HashMap<String, String>() {
        {
            put("equals", "=");
            put("notEqual", "<>");
            put("lessThan", "<");
            put("lessThanOrEqual", "<=");
            put("greaterThan", ">");
            put("greaterThanOrEqual", ">=");
        }
    };

    public static class QueryResult {

        private String query;
        private String cntQuery;
        private List<DefaultParam> params;

        public String getQuery() {
            return query;
        }

        public void setQuery(String query) {
            this.query = query;
        }

        public String getCntQuery() {
            return cntQuery;
        }

        public void setCntQuery(String cntQuery) {
            this.cntQuery = cntQuery;
        }

        public List<DefaultParam> getParams() {
            return params;
        }

        public void setParams(List<DefaultParam> params) {
            this.params = params;
        }

    }
}
