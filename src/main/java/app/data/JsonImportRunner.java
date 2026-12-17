package app.data;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.nio.file.*;
import java.util.*;

/** Importe les JSON de référence à l'identique par Id; l'opération peut être relancée. */
@Component
public class JsonImportRunner implements CommandLineRunner {
    private static final Map<String,String> TABLES=Map.of("Groups","pm_groups","Categories","pm_categories","Projects","pm_projects","TaskItems","pm_task_items");
    private final JdbcTemplate jdbc;private final ObjectMapper mapper;private final Path directory;private final boolean enabled;
    public JsonImportRunner(JdbcTemplate jdbc,ObjectMapper mapper,@Value("${app.import.directory:../json}")String directory,@Value("${app.import.enabled:true}")boolean enabled){this.jdbc=jdbc;this.mapper=mapper;this.directory=Path.of(directory);this.enabled=enabled;}
    @Override public void run(String... args)throws Exception{if(!enabled)return;for(var entry:TABLES.entrySet()){Path file=directory.resolve(entry.getKey()+".json");if(!Files.exists(file)){System.out.println("Import ignoré, fichier absent: "+file.toAbsolutePath());continue;}JsonNode rows=mapper.readTree(file.toFile());for(JsonNode row:rows)upsert(entry.getValue(),row);System.out.printf("Import Project-Flow-Api: %s (%d lignes)%n",entry.getKey(),rows.size());}}
    private void upsert(String table,JsonNode row){
        // Hibernate transforme les propriétés Java en colonnes snake_case; on applique
        // la même règle aux noms PascalCase des clés JSON (CreatedDate -> created_date).
        List<String> jsonCols=new ArrayList<>();row.fieldNames().forEachRemaining(jsonCols::add);
        if(!jsonCols.contains("Id"))throw new IllegalArgumentException("Ligne sans Id dans "+table);
        List<String> sqlCols=jsonCols.stream().map(JsonImportRunner::sqlColumn).toList();
        String names=String.join(",",sqlCols), marks=String.join(",",Collections.nCopies(sqlCols.size(),"?"));
        String updates=String.join(",",sqlCols.stream().filter(c->!c.equals("id")).map(c->c+"=VALUES("+c+")").toList());
        Object[] values=jsonCols.stream().map(c->{JsonNode v=row.get(c);return v==null||v.isNull()?null:v.isNumber()?v.numberValue():v.asText();}).toArray();
        jdbc.update("INSERT INTO "+table+" ("+names+") VALUES ("+marks+") ON DUPLICATE KEY UPDATE "+updates,values);
    }
    private static String sqlColumn(String name){return name.replaceAll("([a-z0-9])([A-Z])","$1_$2").toLowerCase(Locale.ROOT);}
}
