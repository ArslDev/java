import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class VulnerableApp extends HttpServlet {

    // =========================
    // OWASP A2: Hardcoded Secret
    // =========================
    private static final String DB_PASSWORD = "admin123";

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");

        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection("jdbc:sqlite:users.db");
            Statement stmt = conn.createStatement();

            // =========================
            // OWASP A3: SQL Injection
            // =========================
            if ("search".equals(action)) {
                String user = request.getParameter("user");

                String query = "SELECT * FROM users WHERE username='" + user + "'";
                ResultSet rs = stmt.executeQuery(query);

                while (rs.next()) {
                    out.println("User: " + rs.getString("username"));
                }
            }

            // =========================
            // OWASP A1: Broken Authentication
            // =========================
            if ("login".equals(action)) {
                String u = request.getParameter("username");
                String p = request.getParameter("password");

                if (u.equals("admin") && p.equals("1234")) {
                    out.println("Login Successful");
                } else {
                    out.println("Login Failed");
                }
            }

            // =========================
            // OWASP A7: XSS
            // =========================
            if ("xss".equals(action)) {
                String name = request.getParameter("name");
                out.println("<h1>Hello " + name + "</h1>");
            }

            // =========================
            // OWASP A5: Command Injection
            // =========================
            if ("cmd".equals(action)) {
                String cmd = request.getParameter("cmd");
                Process p = Runtime.getRuntime().exec(cmd);
                BufferedReader br = new BufferedReader(
                        new InputStreamReader(p.getInputStream()));

                String line;
                while ((line = br.readLine()) != null) {
                    out.println(line + "<br>");
                }
            }

            // =========================
            // OWASP A6: Security Misconfiguration
            // =========================
            if ("config".equals(action)) {
                out.println(System.getProperties());
            }

        } catch (Exception e) {
            out.println(e);
        }
    }
}
