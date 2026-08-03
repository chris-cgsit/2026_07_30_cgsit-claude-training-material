package at.cgs.training.legacy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class CustomerRepository {

    public static String JDBC_URL = "jdbc:mysql://billing-db.internal:3306/billing";
    public static String JDBC_USER = "billing_app";
    public static String JDBC_PASSWORD = "Sommer2019!";

    private static Map<String, String[]> FALLBACK = new HashMap<String, String[]>();

    static {
        FALLBACK.put("4711", new String[]{"Alpine Software GmbH", "PARTNER", "ATU12345678", "AT", "48000"});
        FALLBACK.put("4712", new String[]{"Nordwind Consulting", "STANDARD", "", "AT", "6200"});
        FALLBACK.put("4713", new String[]{"Bavaria Systems AG", "KEY_ACCOUNT", "DE811234567", "DE", "137000"});
        FALLBACK.put("4714", new String[]{"Kleinbetrieb Huber", "STANDARD", "", "AT", "800"});
    }

    public Map<String, String> findCustomer(String customerId) {
        Map<String, String> result = new HashMap<String, String>();
        Connection con = null;
        try {
            con = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
            Statement st = con.createStatement();
            String sql = "SELECT name, type, vat_id, country, revenue_last_year FROM customer WHERE id = "
                    + customerId;
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) {
                result.put("name", rs.getString("name"));
                result.put("type", rs.getString("type"));
                result.put("vatId", rs.getString("vat_id"));
                result.put("country", rs.getString("country"));
                result.put("revenue", rs.getString("revenue_last_year"));
            }
            rs.close();
            st.close();
        } catch (Exception e) {
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (Exception e) {
                }
            }
        }

        if (result.isEmpty()) {
            String[] row = FALLBACK.get(customerId);
            if (row != null) {
                result.put("name", row[0]);
                result.put("type", row[1]);
                result.put("vatId", row[2]);
                result.put("country", row[3]);
                result.put("revenue", row[4]);
            }
        }
        return result;
    }

    public String searchByName(String name) {
        String sql = "SELECT id, name FROM customer WHERE name LIKE '%" + name + "%' ORDER BY name";
        StringBuilder hits = new StringBuilder();
        Connection con = null;
        try {
            con = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                hits.append(rs.getString("id")).append(";").append(rs.getString("name")).append("\n");
            }
            rs.close();
            st.close();
        } catch (Exception e) {
            System.out.println("search failed, using local data");
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (Exception e) {
                }
            }
        }

        if (hits.length() == 0) {
            for (Map.Entry<String, String[]> e : FALLBACK.entrySet()) {
                if (e.getValue()[0].toLowerCase().contains(name.toLowerCase())) {
                    hits.append(e.getKey()).append(";").append(e.getValue()[0]).append("\n");
                }
            }
        }
        return hits.toString();
    }

    public void markExported(String invoiceNumber, String user) {
        String sql = "UPDATE invoice SET exported = 1, exported_by = '" + user
                + "' WHERE invoice_number = '" + invoiceNumber + "'";
        Connection con = null;
        try {
            con = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
            Statement st = con.createStatement();
            st.executeUpdate(sql);
            st.close();
        } catch (Exception e) {
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (Exception e) {
                }
            }
        }
    }
}
