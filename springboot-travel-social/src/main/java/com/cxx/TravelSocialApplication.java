package com.cxx;

import com.cxx.component.WebSocketServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

/**
 * @author cxx
 */
@SpringBootApplication
public class TravelSocialApplication implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public static void main(String[] args) {
        ConfigurableApplicationContext run = SpringApplication.run(TravelSocialApplication.class, args);
        WebSocketServer.setApplicationContext(run);
    }

    @Override
    public void run(String... args) throws Exception {
        // 检查并添加pay_status字段
        checkAndAddPayStatusColumn();
    }

    private void checkAndAddPayStatusColumn() {
        try {
            // 检查taxi_order表是否存在pay_status字段
            String checkSql = "SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'travel_social' AND TABLE_NAME = 'taxi_order' AND COLUMN_NAME = 'pay_status'";
            List<String> columns = jdbcTemplate.queryForList(checkSql, String.class);
            
            if (columns.isEmpty()) {
                // 添加pay_status字段
                String addSql = "ALTER TABLE taxi_order ADD COLUMN pay_status INT DEFAULT 0 COMMENT '支付状态：0-未支付 1-已支付 2-支付失败'";
                jdbcTemplate.execute(addSql);
                System.out.println("Successfully added pay_status column to taxi_order table");
            } else {
                System.out.println("pay_status column already exists in taxi_order table");
            }
        } catch (Exception e) {
            System.err.println("Error checking/adding pay_status column: " + e.getMessage());
        }
    }
}


