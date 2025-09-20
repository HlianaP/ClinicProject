package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.Set;

import util.PasswordUtil;

public class AddDoctorServlet extends HttpServlet {

    private static final Set<String> ALLOWED_SPECIALTIES = Set.of(
            "Παθολόγος", "Οφθαλμίατρος", "Ορθοπεδικός", "Καρδιολόγος", "ΩΡΛ"
    );

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // Μόνο admin:
        HttpSession session = req.getSession(false);
        String adminUsername = (session != null) ? (String) session.getAttribute("adminUsername") : null;
        if (adminUsername == null) {
            resp.sendRedirect("admin_login.html");
            return;
        }

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String name = req.getParameter("name");
        String surname = req.getParameter("surname");
        String specialty = req.getParameter("specialty");

        if (isBlank(username) || isBlank(password) || isBlank(name) || isBlank(surname) || isBlank(specialty)) {
            render(out, "Συμπληρώστε όλα τα πεδία.", "add_doctor.html", "Επιστροφή");
            return;
        }

        if (!ALLOWED_SPECIALTIES.contains(specialty)) {
            render(out, "Μη αποδεκτή ειδικότητα.", "add_doctor.html", "Επιστροφή");
            return;
        }

        String salt = PasswordUtil.getSalt();
        String hashed = PasswordUtil.hashPassword(password, salt);

        String sql = "INSERT INTO dbo.Doctors (username, password, salt, name, surname, specialty) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashed);
            ps.setString(3, salt);
            ps.setString(4, name);
            ps.setString(5, surname);
            ps.setString(6, specialty);

            ps.executeUpdate();

            renderSuccess(out, "Ο ιατρός προστέθηκε επιτυχώς.", "admin_menu.html", "Επιστροφή στο Μενού Διαχειριστή");

        } catch (SQLException e) {
            // unique violation για username
            String state = e.getSQLState();
            int code = e.getErrorCode();
            if ("23000".equals(state) && (code == 2627 || code == 2601)) {
                render(out, "Το username υπάρχει ήδη.", "add_doctor.html", "Επιστροφή");
            } else {
                // e.printStackTrace(out);
                render(out, "Σφάλμα βάσης δεδομένων. Προσπαθήστε ξανά.", "add_doctor.html", "Επιστροφή");
            }
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private void render(PrintWriter out, String msg, String href, String linkText) {
        out.println("<!DOCTYPE html><html lang='el'><head><meta charset='UTF-8'><title>Μήνυμα</title>");
        out.println("<style>body{font-family:Arial;background:#f4f6f8;display:flex;align-items:center;justify-content:center;height:100vh;margin:0;} .box{background:#fff;padding:30px;border-radius:12px;box-shadow:0 4px 12px rgba(0,0,0,.1);text-align:center;max-width:520px;} a.btn{display:inline-block;padding:10px 16px;background:#007bff;color:#fff;text-decoration:none;border-radius:6px;} a.btn:hover{background:#0056b3;}</style>");
        out.println("</head><body><div class='box'><p>" + escape(msg) + "</p><a class='btn' href='" + href + "'>" + escape(linkText) + "</a></div></body></html>");
    }

    private void renderSuccess(PrintWriter out, String msg, String href, String linkText) {
        out.println("<!DOCTYPE html><html lang='el'><head><meta charset='UTF-8'><title>Επιτυχία</title>");
        out.println("<style>body{font-family:Arial;background:#f4f6f8;display:flex;align-items:center;justify-content:center;height:100vh;margin:0;} .box{background:#fff;padding:30px;border-radius:12px;box-shadow:0 4px 12px rgba(0,0,0,.1);text-align:center;max-width:520px;} h2{color:#28a745;margin:0 0 12px 0;} a.btn{display:inline-block;margin-top:8px;padding:10px 16px;background:#007bff;color:#fff;text-decoration:none;border-radius:6px;} a.btn:hover{background:#0056b3;}</style>");
        out.println("</head><body><div class='box'><h2>✅ " + escape(msg) + "</h2><a class='btn' href='" + href + "'>" + escape(linkText) + "</a></div></body></html>");
    }

    private String escape(String s){
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
