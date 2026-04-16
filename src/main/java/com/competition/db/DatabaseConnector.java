package com.competition.db;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * 数据库连接工具类
 * <p>
 * 这是一个单例模式的实现，确保整个应用程序中只有一个数据库连接管理器。
 * 它负责从 config.properties 文件加载配置并建立数据库连接。
 */
public class DatabaseConnector {

    private static final Properties properties = new Properties();
    private static final String CONFIG_FILE = "config.properties";

    // 静态代码块，在类加载时执行一次，用于加载配置文件
    static {
        try (InputStream input = DatabaseConnector.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                System.out.println("Sorry, unable to find " + CONFIG_FILE);
                // 在实际应用中，这里应该抛出异常而不是仅打印信息
            }
            // 从输入流加载一个 properties 文件
            properties.load(input);
            // 加载MySQL驱动
            Class.forName(properties.getProperty("db.driver"));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出运行时异常，因为如果数据库配置加载失败，程序无法继续运行
            throw new RuntimeException("Failed to load database properties or driver.", e);
        }
    }

    /**
     * 获取数据库连接
     *
     * @return 返回一个有效的数据库连接对象
     */
    public static Connection getConnection() {
        Connection connection = null;
        try {
            // 使用加载的配置信息来获取数据库连接
            connection = DriverManager.getConnection(
                    properties.getProperty("db.url"),
                    properties.getProperty("db.username"),
                    properties.getProperty("db.password")
            );
        } catch (Exception e) {
            e.printStackTrace();
            // 在实际应用中，这里应该有更完善的错误处理机制
        }
        return connection;
    }

    /**
     * 主函数，用于快速测试数据库连接是否成功
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("数据库连接成功！");
            try {
                conn.close(); // 测试完毕后关闭连接
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("数据库连接失败！");
        }
    }
}