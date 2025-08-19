package org.ccpinji.newpinji.test;

import org.ccpinji.newpinji.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 数据库连接测试类
 */
public class DatabaseTest {
    
    public static void main(String[] args) {
        System.out.println("开始测试数据库连接...");
        
        try {
            // 测试数据库连接
            Connection connection = DatabaseUtil.getConnection();
            System.out.println("✓ 数据库连接成功");
            
            // 测试查询
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT 1 as test");
            
            if (resultSet.next()) {
                System.out.println("✓ 数据库查询测试成功");
            }
            
            // 测试users表是否存在
            try {
                resultSet = statement.executeQuery("SELECT COUNT(*) FROM users");
                if (resultSet.next()) {
                    int count = resultSet.getInt(1);
                    System.out.println("✓ users表存在，当前记录数: " + count);
                }
            } catch (Exception e) {
                System.out.println("✗ users表不存在或查询失败: " + e.getMessage());
                System.out.println("请先执行 database_init.sql 脚本创建数据库表");
            }
            
            // 关闭资源
            resultSet.close();
            statement.close();
            DatabaseUtil.closeConnection(connection);
            
            System.out.println("✓ 数据库测试完成");
            
        } catch (Exception e) {
            System.err.println("✗ 数据库测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 