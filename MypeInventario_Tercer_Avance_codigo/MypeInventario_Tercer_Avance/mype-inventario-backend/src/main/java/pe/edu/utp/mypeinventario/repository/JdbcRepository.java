package pe.edu.utp.mypeinventario.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * DAO JDBC genérico sobre el esquema normalizado: cada atributo escalar de la
 * entidad es una columna de su tabla. Las colecciones derivadas de claves
 * foráneas (por ejemplo, las variantes de un producto) se cargan mediante un
 * gancho {@link Hook} posterior a la lectura, y se guardan con otro gancho
 * cuando la colección pertenece a la propia entidad.
 */
public class JdbcRepository<T> implements Repository<T> {

    /** Acción adicional sobre una entidad ya leída o recién guardada. */
    @FunctionalInterface
    public interface Hook<T> {
        void apply(JdbcTemplate jdbc, T entity);
    }

    /** Correspondencia entre una columna SQL y un campo de la clase. */
    public record Col(String column, String field) {
        /** Deriva la columna en snake_case a partir del campo en camelCase. */
        public static Col of(String field) {
            return new Col(field.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT), field);
        }
    }

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final Class<T> type;
    private final String table;
    private final List<Col> cols;
    private final String columnList;
    private Hook<T> afterLoad;
    private Hook<T> afterSave;

    public JdbcRepository(JdbcTemplate jdbc, ObjectMapper mapper, Class<T> type, String table, List<String> fields) {
        this.jdbc = jdbc;
        this.mapper = mapper;
        this.type = type;
        this.table = table;
        List<Col> list = new ArrayList<>();
        list.add(new Col("id", "id"));
        for (String f : fields) {
            list.add(Col.of(f));
        }
        this.cols = Collections.unmodifiableList(list);
        this.columnList = String.join(",", cols.stream().map(Col::column).toList());
    }

    public JdbcRepository<T> afterLoad(Hook<T> hook) {
        this.afterLoad = hook;
        return this;
    }

    public JdbcRepository<T> afterSave(Hook<T> hook) {
        this.afterSave = hook;
        return this;
    }

    // ---- escritura --------------------------------------------------------

    public T add(String id, T entity) {
        JsonNode tree = mapper.valueToTree(entity);
        List<Object> values = new ArrayList<>();
        values.add(id);
        for (Col c : cols.subList(1, cols.size())) {
            values.add(sqlValue(tree.get(c.field())));
        }
        String marks = String.join(",", Collections.nCopies(values.size(), "?"));
        jdbc.update("MERGE INTO " + table + " (" + columnList + ") KEY(id) VALUES (" + marks + ")", values.toArray());
        if (afterSave != null) {
            afterSave.apply(jdbc, entity);
        }
        return entity;
    }

    private static Object sqlValue(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isNumber()) {
            return node.decimalValue();
        }
        if (node.isBoolean()) {
            return node.booleanValue();
        }
        return node.asText();
    }

    // ---- lectura ----------------------------------------------------------

    private T decode(ResultSet rs) throws SQLException {
        ObjectNode node = mapper.createObjectNode();
        for (Col c : cols) {
            putValue(node, c.field(), rs.getObject(c.column()));
        }
        try {
            return mapper.treeToValue(node, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("No se pudo leer " + table, e);
        }
    }

    private static void putValue(ObjectNode node, String field, Object value) {
        if (value == null) {
            node.putNull(field);
        } else if (value instanceof Integer i) {
            node.put(field, i);
        } else if (value instanceof Long l) {
            node.put(field, l);
        } else if (value instanceof BigDecimal d) {
            node.put(field, d);
        } else if (value instanceof Boolean b) {
            node.put(field, b);
        } else {
            node.put(field, value.toString());
        }
    }

    private List<T> query(String where, Object... args) {
        List<T> rows = jdbc.query("SELECT " + columnList + " FROM " + table + where, (rs, n) -> decode(rs), args);
        if (afterLoad != null) {
            rows.forEach(e -> afterLoad.apply(jdbc, e));
        }
        return rows;
    }

    private T first(List<T> rows) {
        return rows.isEmpty() ? null : rows.get(0);
    }

    public T getById(String id) {
        return first(query(" WHERE id=?", id));
    }

    public T lock(String id) {
        return first(query(" WHERE id=? FOR UPDATE", id));
    }

    public List<T> getAll() {
        return query(" ORDER BY id");
    }

    public boolean delete(String id) {
        return jdbc.update("DELETE FROM " + table + " WHERE id=?", id) > 0;
    }
}
