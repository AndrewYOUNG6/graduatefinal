package com.stylelab.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.util.HexFormat;

@Component
@ConditionalOnProperty(name="stylelab.demo.enabled",havingValue="true")
public class DemoDataSeeder implements ApplicationRunner {
    private static final Logger log=LoggerFactory.getLogger(DemoDataSeeder.class);
    private final JdbcTemplate jdbc;private final DatabaseStatusService database;private final ConfigurableApplicationContext context;
    private final Path storageRoot;
    @Value("${stylelab.demo.clean:false}") private boolean clean;
    @Value("${stylelab.demo.exit-after-run:false}") private boolean exitAfterRun;
    public DemoDataSeeder(JdbcTemplate jdbc,DatabaseStatusService database,ConfigurableApplicationContext context,@Value("${stylelab.storage.local-root:./data/uploads}") String root){this.jdbc=jdbc;this.database=database;this.context=context;this.storageRoot=Paths.get(root).toAbsolutePath().normalize();}

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if(!Boolean.TRUE.equals(database.status().get("isTiDB")))throw new IllegalStateException("演示数据只能写入 TiDB Cloud");
        if(clean){clean();log.info("TiDB demo data removed");}
        else{seed();log.info("TiDB demo data ready: {} users, {} tasks, {} works, {} comments",count("users"),count("tasks"),count("works"),count("comments"));}
        if(exitAfterRun)SpringApplication.exit(context,()->0);
    }
    private void seed() throws Exception {
        Path directory=storageRoot.resolve("demo").normalize();if(!directory.startsWith(storageRoot))throw new IllegalStateException("非法演示图片目录");Files.createDirectories(directory);
        ImageMeta content=createImage(directory.resolve("demo-content.png"),new Color(55,79,68),new Color(224,184,119),"CONTENT");
        ImageMeta original=createImage(directory.resolve("demo-original.png"),new Color(69,45,67),new Color(230,159,125),"MODEL ORIGINAL");
        ImageMeta edited=createImage(directory.resolve("demo-edited.png"),new Color(32,58,47),new Color(215,231,215),"EDITED RESULT");
        upsertImage("demo-img-content","demo-user-1","content","demo/demo-content.png",content);
        upsertImage("demo-img-original","demo-user-1","result","demo/demo-original.png",original);
        upsertImage("demo-img-edited","demo-user-1","edited_result","demo/demo-edited.png",edited);
        try(Connection connection=jdbc.getDataSource().getConnection()){ScriptUtils.executeSqlScript(connection,new EncodedResource(new ClassPathResource("db/demo-tidb.sql"),StandardCharsets.UTF_8));}
    }
    private void clean() throws Exception {
        for(String table:new String[]{"work_likes","task_favorites","work_reviews","comments","audit_logs","image_edits","works","tasks","image_resources","users"}){
            String column=table.equals("audit_logs")?"target_id":"id";if(table.equals("work_likes"))column="work_id";if(table.equals("task_favorites"))column="task_id";if(table.equals("work_reviews"))column="work_id";jdbc.update("DELETE FROM "+table+" WHERE "+column+" LIKE 'demo-%'");
        }
        Path directory=storageRoot.resolve("demo").normalize();if(directory.startsWith(storageRoot)&&Files.isDirectory(directory)){try(var paths=Files.list(directory)){for(Path path:paths.toList())Files.deleteIfExists(path);}Files.deleteIfExists(directory);}
    }
    private void upsertImage(String id,String owner,String type,String relative,ImageMeta meta){jdbc.update("INSERT INTO image_resources(id,owner_id,resource_type,original_name,storage_path,content_type,size_bytes,width,height,sha256,status,created_at) VALUES(?,?,?,?,?,'image/png',?,?,?,?, 'active',CURRENT_TIMESTAMP) ON DUPLICATE KEY UPDATE storage_path=VALUES(storage_path),size_bytes=VALUES(size_bytes),sha256=VALUES(sha256),status='active'",id,owner,type,Paths.get(relative).getFileName().toString(),relative,meta.size(),640,480,meta.sha256());}
    private ImageMeta createImage(Path target,Color start,Color end,String label) throws Exception {BufferedImage image=new BufferedImage(640,480,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();g.setPaint(new GradientPaint(0,0,start,640,480,end));g.fillRect(0,0,640,480);g.setColor(new Color(255,255,255,220));g.setFont(new Font("SansSerif",Font.BOLD,34));g.drawString("StyleLab",40,70);g.setFont(new Font("SansSerif",Font.PLAIN,22));g.drawString(label,40,108);g.setStroke(new BasicStroke(5));g.drawOval(380,100,180,240);g.dispose();ByteArrayOutputStream out=new ByteArrayOutputStream();ImageIO.write(image,"png",out);byte[] bytes=out.toByteArray();Files.write(target,bytes,StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);return new ImageMeta(bytes.length,HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));}
    private long count(String table){return jdbc.queryForObject("SELECT COUNT(*) FROM "+table+" WHERE id LIKE 'demo-%'",Long.class);}
    private record ImageMeta(long size,String sha256){}
}
