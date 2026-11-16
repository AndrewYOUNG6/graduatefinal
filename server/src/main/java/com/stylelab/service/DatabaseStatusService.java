package com.stylelab.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import jakarta.annotation.PostConstruct;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DatabaseStatusService {
    private final DataSource dataSource;
    private final Environment environment;
    @Value("${stylelab.database.require-tidb:false}") private boolean requireTiDB;
    public DatabaseStatusService(DataSource dataSource,Environment environment) { this.dataSource = dataSource;this.environment=environment; }

    @PostConstruct
    public void verifyRequiredDatabase(){if(requireTiDB&&!Boolean.TRUE.equals(status().get("isTiDB")))throw new IllegalStateException("当前配置要求 TiDB Cloud，但实际数据库不是 TiDB。请使用 tidb-local Profile 并检查连接配置。");}

    public Map<String,Object> status() {
        Map<String,Object> result = new LinkedHashMap<>();
        try (Connection connection = dataSource.getConnection()) {
            var metadata = connection.getMetaData();
            boolean h2=metadata.getDatabaseProductName().toLowerCase().contains("h2");
            result.put("connected", connection.isValid(3));
            result.put("product", metadata.getDatabaseProductName());
            result.put("version", metadata.getDatabaseProductVersion());
            result.put("database", connection.getCatalog() == null ? "" : connection.getCatalog());
            String serverVersion="";
            if(!h2){
                try(Statement statement=connection.createStatement();var rows=statement.executeQuery("SELECT VERSION()")){if(rows.next())serverVersion=rows.getString(1);}
            }
            boolean tidb=serverVersion!=null&&serverVersion.toLowerCase().contains("tidb");
            result.put("serverVersion",serverVersion);
            result.put("isTiDB",tidb);
            result.put("isH2",h2);
            result.put("requiredTiDB",requireTiDB);
            result.put("profiles",Arrays.asList(environment.getActiveProfiles()));
        } catch (Exception exception) {
            result.put("connected", false);
            result.put("message", "数据库连接不可用");
            result.put("isTiDB",false);
        }
        return result;
    }
}
