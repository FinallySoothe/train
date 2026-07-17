import java.nio.file.*;
import java.sql.*;

/** 简易 SQL 执行器：java -cp <mysql驱动jar> SqlRun.java <jdbc-url> <user> <pass> <sql文件> */
public class SqlRun {
    public static void main(String[] args) throws Exception {
        String url = args[0], user = args[1], pass = args[2];
        String raw = Files.readString(Path.of(args[3]));
        StringBuilder cleaned = new StringBuilder();
        for (String line : raw.split("\r?\n")) {
            String t = line.trim();
            if (t.startsWith("--") || t.isEmpty()) continue;
            cleaned.append(line).append('\n');
        }
        try (Connection c = DriverManager.getConnection(url, user, pass)) {
            for (String stmt : cleaned.toString().split(";")) {
                stmt = stmt.trim();
                if (stmt.isEmpty()) continue;
                try (Statement s = c.createStatement()) {
                    if (s.execute(stmt)) {
                        try (ResultSet rs = s.getResultSet()) {
                            ResultSetMetaData md = rs.getMetaData();
                            int n = md.getColumnCount();
                            StringBuilder h = new StringBuilder();
                            for (int i = 1; i <= n; i++) h.append(md.getColumnLabel(i)).append('\t');
                            System.out.println(h);
                            while (rs.next()) {
                                StringBuilder row = new StringBuilder();
                                for (int i = 1; i <= n; i++) row.append(rs.getString(i)).append('\t');
                                System.out.println(row);
                            }
                        }
                    } else {
                        System.out.println("OK rows=" + s.getUpdateCount() + "  <- " +
                                stmt.substring(0, Math.min(60, stmt.length())).replace('\n', ' '));
                    }
                }
            }
        }
    }
}
