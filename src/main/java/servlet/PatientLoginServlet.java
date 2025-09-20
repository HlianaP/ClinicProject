package servlet;

import dao.DBUtil;
import util.PasswordUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class PatientLoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try (Connection conn = DBUtil.getConnection()) {
            // Φέρνουμε και το id!
            String sql = "SELECT id, name, surname, amka, password, salt FROM patients WHERE username = ?";

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);

                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String dbPassword = rs.getString("password");
                    String salt = rs.getString("salt");
                    String inputHash = PasswordUtil.hashPassword(password, salt);

                    if (inputHash.equals(dbPassword)) {
                        // Φτιάχνουμε session
                        HttpSession session = request.getSession();
                        session.setAttribute("patientId", rs.getInt("id"));  // 👈 εδώ βάζουμε το id
                        session.setAttribute("username", username);
                        session.setAttribute("name", rs.getString("name"));
                        session.setAttribute("surname", rs.getString("surname"));
                        session.setAttribute("amka", rs.getString("amka"));

                        response.sendRedirect("patient_menu.html");
                    } else {
                        // Λάθος password
                        PrintWriter out = response.getWriter();
                        out.println("<h3>Λάθος κωδικός. <a href='patient_login.html'>Δοκιμάστε ξανά</a></h3>");
                    }
                } else {
                    // Δεν βρέθηκε χρήστης
                    PrintWriter out = response.getWriter();
                    out.println("<h3>Δεν βρέθηκε χρήστης. <a href='patient_login.html'>Δοκιμάστε ξανά</a></h3>");
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Σφάλμα σύνδεσης με τη βάση.", e);
        }
    }
}
