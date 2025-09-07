package nm.common.grid.repo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.extern.slf4j.Slf4j;
import nm.common.grid.builder.DsSqlQueryBuilder;
import nm.common.grid.builder.GridResponseBuilder;
import nm.common.grid.request.DefaultParam;
import nm.common.grid.request.GridRequest;
import nm.common.grid.response.GridResponse;

/**
 * Builds SQL queries from an GridRequest.
 *
 * @author toog
 * @email tooktogi@gmail.com
 * @date 20190825
 */
@Repository("gridRepo")
@Slf4j
public class GridRepo {

    private final JdbcTemplate template;
    private final DsSqlQueryBuilder queryBuilder;

    @Value("${spring.datasource.url}")
    public String dataSourceUrl;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public GridRepo(JdbcTemplate template) {
        this.template = template;
        queryBuilder = new DsSqlQueryBuilder();
    }

    public GridResponse getDatatable(String view, GridRequest request, Boolean isPaginate) {
        String table = "( " + view + " ) tt";
        List<Map<String, Object>> list = new ArrayList<>();

        DsSqlQueryBuilder.QueryResult qr = queryBuilder.createDatatableSql(request, table, dataSourceUrl);
        log.info("query: {} count: {}", qr.getQuery(), qr.getCntQuery());

        try {
            List<Map<String, Object>> rows;
            Long total;
            List<DefaultParam> defaultParamList = request.getDefaultParams();
            if (defaultParamList == null || defaultParamList.isEmpty()) {
                defaultParamList = new ArrayList<>();
            }

            defaultParamList.addAll(qr.getParams());

            MapSqlParameterSource params = new MapSqlParameterSource();
            for (DefaultParam defaultParam : defaultParamList) {
                params.addValue(defaultParam.getKey(), defaultParam.getValue());
            }

            rows = namedParameterJdbcTemplate.queryForList(qr.getQuery(), params);
            total = Long.valueOf(rows.size());

            if (isPaginate) {
                total = namedParameterJdbcTemplate.queryForObject(qr.getCntQuery(), params, Long.class);
            }

            GridResponse response = null;
            response = GridResponseBuilder.createResponseDatatable(request, rows, total);

            return response;
        } catch (Exception e) {
            log.error("GRID_ERROR: ", e);
            return GridResponseBuilder.createResponseDatatable(request, list, 0L);
        }
    }

    public GridResponse getDatatableSub(String view, String subView, GridRequest request, Boolean isPaginate) {
        String table = "( " + view + " ) tt";
        List<Map<String, Object>> list = new ArrayList<>();

        DsSqlQueryBuilder.QueryResult qr = queryBuilder.createDatatableSql(request, table, dataSourceUrl);
        log.info("query: {} sub: {}", qr.getQuery(), subView.replace("#SUB_VIEW", qr.getQuery()));

        try {
            List<Map<String, Object>> rows;
            Long total;
            List<DefaultParam> defaultParamList = request.getDefaultParams();
            if (defaultParamList == null || defaultParamList.isEmpty()) {
                defaultParamList = new ArrayList<>();
            }

            defaultParamList.addAll(qr.getParams());

            MapSqlParameterSource params = new MapSqlParameterSource();
            for (DefaultParam defaultParam : defaultParamList) {
                params.addValue(defaultParam.getKey(), defaultParam.getValue());
            }

            rows = namedParameterJdbcTemplate.queryForList(subView.replace("#SUB_VIEW", qr.getQuery()), params);
            total = Long.valueOf(rows.size());

            if (isPaginate) {
                total = namedParameterJdbcTemplate.queryForObject(qr.getCntQuery(), params, Long.class);
            }

            GridResponse response = null;
            response = GridResponseBuilder.createResponseDatatable(request, rows, total);

            return response;
        } catch (Exception e) {
            log.error("GRID_ERROR: ", e);
            return GridResponseBuilder.createResponseDatatable(request, list, 0L);
        }
    }

    public List<Map<String, Object>> getList(String view, GridRequest request) {
        String table = "( " + view + " ) tt";
        List<Map<String, Object>> list = new ArrayList<>();

        DsSqlQueryBuilder.QueryResult qr = queryBuilder.createDatatableSql(request, table, dataSourceUrl);
        log.info("query: {}", qr.getQuery());

        try {
            List<Map<String, Object>> rows;
            List<DefaultParam> defaultParamList = request.getDefaultParams();
            if (defaultParamList == null || defaultParamList.isEmpty()) {
                defaultParamList = new ArrayList<>();
            }
            defaultParamList.addAll(qr.getParams());

            MapSqlParameterSource params = new MapSqlParameterSource();
            for (DefaultParam defaultParam : defaultParamList) {
                params.addValue(defaultParam.getKey(), defaultParam.getValue());
            }

            rows = namedParameterJdbcTemplate.queryForList(qr.getQuery(), params);

            return rows;
        } catch (Exception e) {
            log.error("GRID_ERROR: ", e);
            return list;
        }
    }

    public Map<String, Object> getObject(String view, GridRequest request) {
        String table = "( " + view + " ) tt";

        DsSqlQueryBuilder.QueryResult qr = queryBuilder.createDatatableSql(request, table, dataSourceUrl);
        log.info("query: {}", qr.getQuery());

        try {
            Map<String, Object> row;
            List<DefaultParam> defaultParamList = request.getDefaultParams();
            if (defaultParamList == null || defaultParamList.isEmpty()) {
                defaultParamList = new ArrayList<>();
            }

            defaultParamList.addAll(qr.getParams());

            MapSqlParameterSource params = new MapSqlParameterSource();
            for (DefaultParam defaultParam : defaultParamList) {
                params.addValue(defaultParam.getKey(), defaultParam.getValue());
            }

            row = namedParameterJdbcTemplate.queryForMap(qr.getQuery(), params);

            return row;
        } catch (Exception e) {
            log.error("GRID_ERROR: ", e);
            return null;
        }
    }
}
