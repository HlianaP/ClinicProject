package servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import dao.DBUtil;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import util.PasswordUtil;


public class RegisterPatientServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String name = request.getParameter("name");
        String surname = request.getParameter("surname");
        String amka = request.getParameter("amka");

        String salt = PasswordUtil.getSalt();
        String hashedPassword = PasswordUtil.hashPassword(password, salt);

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "INSERT INTO patients (username, password, salt, name, surname, amka) VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, hashedPassword);
                stmt.setString(3, salt);
                stmt.setString(4, name);
                stmt.setString(5, surname);
                stmt.setString(6, amka);

                int rowsInserted = stmt.executeUpdate();

                if (rowsInserted > 0) {
                    out.println("<!DOCTYPE html>");
                    out.println("<html lang='el'>");
                    out.println("<head>");
                    out.println("<meta charset='UTF-8'>");
                    out.println("<title>Εγγραφή Επιτυχής</title>");
                    out.println("<style>");
                    out.println("body { font-family: Arial, sans-serif; background-color: #f0f2f5; display: flex; justify-content: center; align-items: center; height: 100vh; }");
                    out.println(".container { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 0 15px rgba(0,0,0,0.1); text-align: center; }");
                    out.println("h2 { color: #28a745; margin-bottom: 20px; }");
                    out.println("button { padding: 12px 20px; background-color: #007bff; color: white; border: none; border-radius: 5px; font-size: 16px; cursor: pointer; }");
                    out.println("button:hover { background-color: #0056b3; }");
                    out.println("</style>");
                    out.println("</head>");
                    out.println("<body>");
                    out.println("<div class='container'>");
                    out.println("<h2>Ο λογαριασμός δημιουργήθηκε με επιτυχία!</h2>");
                    out.println("<form action='admin_menu.html' method='get'>");
                    out.println("<button type='submit'>Συνέχεια</button>");
                    out.println("</form>");
                    out.println("</div>");
                    out.println("</body>");
                    out.println("</html>");

                } else {
                    out.println("<h3>Η εγγραφή του απέτυχε.</h3>");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<h3>Σφάλμα κατά την αποθήκευση στη βάση δεδομένων: " + e.getMessage() + "</h3>");
        }
    }
}
