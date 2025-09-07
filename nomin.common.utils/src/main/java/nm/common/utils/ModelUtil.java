/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package nm.common.utils;

import java.util.List;
import java.util.StringJoiner;

/**
 *
 * @author toog
 */
public class ModelUtil {

    public static String serializeList(List list) {
        if (list == null || list.isEmpty()) {
            return null;
        }

        boolean quote = list.get(0) instanceof String;
        return serializeList(list, quote);
    }

    public static String serializeList(List list, boolean quote) {
        if (list == null || list.isEmpty()) {
            return null;
        }

        StringJoiner joiner = quote
                ? new StringJoiner("','", "('", "')")
                : new StringJoiner(",", "(", ")");

        boolean modified = false;
        for (Object obj : list) {
            if (obj != null) {
                joiner.add(escapeSQL(String.valueOf(obj)));
                modified = true;
            }
        }

        return modified ? joiner.toString() : null;
    }

    // commons-lang-с хусагдсан method.
    // Уул нь бол PreparedStatement-г ашиглах ёстой.
    public static String escapeSQL(String value) {
        if (value == null) {
            return null;
        }

        return value.replace("'", "''");
    }

    public static String concatWhereTemplate(String where, String template, Object param) {
        if (param != null) {
            where = concatWhereClause(where, template.replace("?", param.toString().trim()));
        }

        return where;
    }

    public static String concatWhereClause(String whereClause, String additional) {
        return concatWhereClause(whereClause, additional, "and");
    }

    public static String concatWhereClause(String whereClause, String additional, String operator) {
        if (whereClause == null) {
            whereClause = "";
        }

        if ((additional == null) || (additional.trim().isEmpty())) {
            return whereClause;
        }

        if (!whereClause.equals("")) {
            whereClause += " " + operator + " ";
        }

        return whereClause + additional;
    }

}
