package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;

public class DoctorCancelServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("doctorUsername") == null) {
            out.println("<p>Δεν είστε συνδεδεμένος. <a href='doctor_login.html'>Σύνδεση</a></p>");
            return;
        }

        String username = (String) session.getAttribute("doctorUsername");

        try (Connection conn = DBUtil.getConnection()) {
            int doctorId = -1;
            PreparedStatement findId = conn.prepareStatement("SELECT id FROM doctors WHERE username = ?");
            findId.setString(1, username);
            ResultSet rs = findId.executeQuery();
            if (rs.next()) {
                doctorId = rs.getInt("id");
            } else {
                out.println("<p>Δεν βρέθηκε ο γιατρός.</p>");
                return;
            }

            LocalDate threshold = LocalDate.now().plusDays(3);
            String sql = "SELECT a.id, a.date, a.time, p.name, p.surname FROM appointments a " +
                    "JOIN patients p ON a.patient_id = p.id " +
                    "WHERE a.doctor_id = ? AND a.date >= ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, doctorId);
            stmt.setDate(2, Date.valueOf(threshold));
            rs = stmt.executeQuery();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='el'><head><meta charset='UTF-8'>");
            out.println("<title>Ακύρωση Ραντεβού</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background-color: #f7f9fc; padding: 20px; }");
            out.println(".container { background: white; max-width: 600px; margin: auto; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
            out.println("h2 { color: #dc3545; margin-bottom: 20px; }");
            out.println("ul { list-style: none; padding: 0; }");
            out.println("li { margin-bottom: 15px; font-size: 16px; }");
            out.println("form { display: inline; }");
            out.println("button { background-color: #dc3545; color: white; padding: 6px 12px; border: none; border-radius: 4px; cursor: pointer; }");
            out.println("button:hover { background-color: #c82333; }");
            out.println("a.back { display: inline-block; margin-top: 20px; text-decoration: none; color: #007bff; font-weight: bold; }");
            out.println("a.back:hover { text-decoration: underline; }");
            out.println("</style></head><body>");
            out.println("<div class='container'>");
            out.println("<h2>Ακύρωση Ραντεβού</h2>");
            out.println("<ul>");

            boolean found = false;
            while (rs.next()) {
                found = true;
                int appointmentId = rs.getInt("id");
                String date = rs.getString("date");
                String time = rs.getString("time").substring(0,5);
                String patientName = rs.getString("name") + " " + rs.getString("surname");

                out.println("<li>📅 " + date + " ⏰ " + time + " 👤 " + patientName +
                        " <form action='doctor_cancel' method='post'>" +
                        "<input type='hidden' name='id' value='" + appointmentId + "'>" +
                        "<button type='submit'>Ακύρωση</button></form></li>");
            }

            if (!found) {
                out.println("<li>Δεν υπάρχουν ραντεβού για ακύρωση.</li>");
            }

            out.println("</ul>");
            out.println("<a href='doctor_menu.html' class='back'>🔙 Επιστροφή στο μενού</a>");
            out.println("</div></body></html>");

        } catch (SQLException e) {
            out.println("<p>Σφάλμα: " + e.getMessage() + "</p>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = Integer.parseInt(request.getParameter("id"));

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM appointments WHERE id = ?");
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='el'><head><meta charset='UTF-8'><title>Ακύρωση</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background-color: #f8f9fa; display: flex; justify-content: center; align-items: center; height: 100vh; }");
            out.println(".box { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 15px rgba(0,0,0,0.1); text-align: center; }");
            out.println(".success { color: #28a745; }");
            out.println(".fail { color: #dc3545; }");
            out.println("a { display: inline-block; margin-top: 20px; color: #007bff; text-decoration: none; font-weight: bold; }");
            out.println("a:hover { text-decoration: underline; }");
            out.println("</style></head><body>");
            out.println("<div class='box'>");

            if (rows > 0) {
                out.println("<h3 class='success'>✅ Το ραντεβού ακυρώθηκε επιτυχώς.</h3>");
            } else {
                out.println("<h3 class='fail'>❌ Δεν βρέθηκε το ραντεβού.</h3>");
            }

            out.println("<a href='doctor_cancel'>🔙 Επιστροφή</a>");
            out.println("</div></body></html>");

        } catch (SQLException e) {
            throw new ServletException("Σφάλμα κατά τη διαγραφή ραντεβού", e);
        }
    }
}
