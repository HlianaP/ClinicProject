package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/DeleteDoctorServlet")
public class DeleteDoctorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.sendRedirect("admin_menu.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        // Μόνο admin
        HttpSession session = request.getSession(false);
        String adminUsername = (session != null) ? (String) session.getAttribute("adminUsername") : null;
        if (adminUsername == null) {
            response.sendRedirect("admin_login.html");
            return;
        }

        String username = request.getParameter("username");
        if (username == null || username.trim().isEmpty()) {
            try (PrintWriter out = response.getWriter()) {
                render(out, "Συμπληρώστε το username γιατρού.", "delete_doctor.html", "Επιστροφή");
            }
            return;
        }
        username = username.trim();

        String sql = "DELETE FROM dbo.Doctors WHERE username = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             PrintWriter out = response.getWriter()) {

            stmt.setString(1, username);
            int rows = stmt.executeUpdate();

            String titleMsg = (rows > 0)
                    ? "✅ Ο γιατρός με username <strong>" + escape(username) + "</strong> διαγράφηκε επιτυχώς."
                    : "⚠️ Δεν βρέθηκε γιατρός με username <strong>" + escape(username) + "</strong>.";

            renderSuccess(out, titleMsg, "admin_menu.html", "⮐ Επιστροφή στο μενού διαχειριστή");

        } catch (SQLException e) {
            // Αν η διαγραφή αποτύχει λόγω ξένων κλειδιών (π.χ. ραντεβού) δείξε φιλικό μήνυμα
            String userMsg = "Σφάλμα κατά τη διαγραφή.";
            // SQL Server FK violation = 547
            if (e.getErrorCode() == 547) {
                userMsg = "Η διαγραφή δεν επιτρέπεται: υπάρχουν συνδεδεμένα ραντεβού ή δεδομένα για τον γιατρό.";
            }
            try (PrintWriter out = response.getWriter()) {
                render(out, userMsg, "admin_menu.html", "Επιστροφή");
            }
        }
    }

    private void render(PrintWriter out, String msg, String href, String linkText) {
        out.println("<!DOCTYPE html><html lang='el'><head><meta charset='UTF-8'><title>Μήνυμα</title>");
        out.println("<style>body{font-family:Arial;background:#f8f9fa;display:flex;justify-content:center;align-items:center;height:100vh;margin:0;} .box{background:#fff;padding:40px;border-radius:12px;box-shadow:0 0 15px rgba(0,0,0,0.1);text-align:center;width:520px;} a.btn{display:inline-block;margin-top:20px;text-decoration:none;color:#fff;background:#007bff;padding:10px 16px;border-radius:6px;} a.btn:hover{background:#0056b3;}</style>");
        out.println("</head><body><div class='box'>");
        out.println("<p>" + escape(msg) + "</p>");
        out.println("<a class='btn' href='" + href + "'>" + escape(linkText) + "</a>");
        out.println("</div></body></html>");
    }

    private void renderSuccess(PrintWriter out, String htmlMsg, String href, String linkText) {
        out.println("<!DOCTYPE html><html lang='el'><head><meta charset='UTF-8'><title>Διαγραφή Γιατρού</title>");
        out.println("<style>body{font-family:Arial;background:#f8f9fa;display:flex;justify-content:center;align-items:center;height:100vh;margin:0;} .box{background:#fff;padding:40px;border-radius:12px;box-shadow:0 0 15px rgba(0,0,0,0.1);text-align:center;width:520px;} h2{margin-bottom:20px;color:#28a745;} a.btn{display:inline-block;margin-top:20px;text-decoration:none;color:#fff;background:#007bff;padding:10px 16px;border-radius:6px;} a.btn:hover{background:#0056b3;}</style>");
        out.println("</head><body><div class='box'>");
        out.println("<h2>" + htmlMsg + "</h2>");
        out.println("<a class='btn' href='" + href + "'>" + escape(linkText) + "</a>");
        out.println("</div></body></html>");
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
