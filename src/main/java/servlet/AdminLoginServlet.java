package servlet;

import dao.DBUtil;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class AdminLoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try (Connection conn = DBUtil.getConnection()) {
            String sql = "SELECT * FROM admins WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password); // ΠΡΟΣΟΧΗ: plain text
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                HttpSession session = request.getSession();
                session.setAttribute("adminUsername", username);
                response.sendRedirect("admin_menu.html");
            } else {
                out.println("<h3>Λάθος όνομα χρήστη ή κωδικός. <a href='admin_login.html'>Δοκιμάστε ξανά</a></h3>");
            }

        } catch (SQLException e) {
            out.println("<p>Σφάλμα βάσης: " + e.getMessage() + "</p>");
            e.printStackTrace();
        }
    }
}
