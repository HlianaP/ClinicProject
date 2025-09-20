package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;

public class CancelAppointmentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("amka") == null) {
            out.println("<p>Πρέπει να συνδεθείτε πρώτα. <a href='patient_login.html'>Σύνδεση</a></p>");
            return;
        }

        String amka = (String) session.getAttribute("amka");

        try (Connection conn = DBUtil.getConnection()) {
            int patientId = -1;
            PreparedStatement findId = conn.prepareStatement("SELECT id FROM patients WHERE amka = ?");
            findId.setString(1, amka);
            ResultSet rs = findId.executeQuery();
            if (rs.next()) {
                patientId = rs.getInt("id");
            } else {
                out.println("<p>Δεν βρέθηκε ο ασθενής.</p>");
                return;
            }

            LocalDate threshold = LocalDate.now().plusDays(3);
            String sql = "SELECT a.id, a.date, a.time, d.name FROM appointments a " +
                    "JOIN doctors d ON a.doctor_id = d.id " +
                    "WHERE a.patient_id = ? AND a.date >= ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, patientId);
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
                String doctorName = rs.getString("name");

                out.println("<li>📅 " + date + " ⏰ " + time + " 👨‍⚕️ " + doctorName +
                        " <form action='cancelAppointment' method='post'>" +
                        "<input type='hidden' name='appointmentId' value='" + appointmentId + "'>" +
                        "<button type='submit'>Ακύρωση</button></form></li>");
            }

            if (!found) {
                out.println("<li>Δεν υπάρχουν ραντεβού για ακύρωση.</li>");
            }

            out.println("</ul>");
            out.println("<a href='patient_menu.html' class='back'>🔙 Επιστροφή στο μενού</a>");
            out.println("</div></body></html>");

        } catch (SQLException e) {
            out.println("<p>Σφάλμα: " + e.getMessage() + "</p>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int appointmentId = Integer.parseInt(request.getParameter("appointmentId"));

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM appointments WHERE id = ?");
            stmt.setInt(1, appointmentId);
            int rows = stmt.executeUpdate();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='el'><head><meta charset='UTF-8'><title>Ακύρωση</title>");
            out.println("<meta http-equiv='refresh' content='2;URL=cancelAppointment' />");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background-color: #f8f9fa; display: flex; justify-content: center; align-items: center; height: 100vh; }");
            out.println(".box { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 15px rgba(0,0,0,0.1); text-align: center; }");
            out.println(".success { color: #28a745; }");
            out.println(".fail { color: #dc3545; }");
            out.println("</style></head><body>");
            out.println("<div class='box'>");

            if (rows > 0) {
                out.println("<h3 class='success'>✅ Το ραντεβού ακυρώθηκε επιτυχώς.</h3>");
            } else {
                out.println("<h3 class='fail'>❌ Δεν βρέθηκε το ραντεβού.</h3>");
            }

            out.println("</div></body></html>");

        } catch (SQLException e) {
            throw new ServletException("Σφάλμα κατά τη διαγραφή ραντεβού", e);
        }
    }
}
