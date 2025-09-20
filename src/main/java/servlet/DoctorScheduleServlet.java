package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class DoctorScheduleServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html; charset=UTF-8");
        PrintWriter out = res.getWriter();

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("doctorUsername") == null) {
            out.println("<p>Δεν είστε συνδεδεμένος. <a href='doctor_login.html'>Σύνδεση</a></p>");
            return;
        }

        String username = (String) session.getAttribute("doctorUsername");

        try (Connection conn = DBUtil.getConnection()) {

            // Βρες ID του γιατρού με βάση το username
            int doctorId = -1;
            PreparedStatement findId = conn.prepareStatement("SELECT id FROM doctors WHERE username = ?");
            findId.setString(1, username);
            ResultSet rs = findId.executeQuery();
            if (rs.next()) {
                doctorId = rs.getInt("id");
            } else {
                out.println("<p>Δεν βρέθηκε ο γιατρός στη βάση.</p>");
                return;
            }

            // Προβολή ραντεβού
            String sql = "SELECT a.id, a.date, a.time, p.name, p.surname " +
                    "FROM appointments a " +
                    "JOIN patients p ON a.patient_id = p.id " +
                    "WHERE a.doctor_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, doctorId);
            rs = stmt.executeQuery();

            out.println("<!DOCTYPE html>");
            out.println("<html lang='el'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Πρόγραμμα Ραντεβού</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background-color: #f4f6f8; display: flex; justify-content: center; padding-top: 50px; }");
            out.println(".container { background-color: #fff; padding: 30px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 600px; }");
            out.println("h2 { text-align: center; color: #333; margin-bottom: 20px; }");
            out.println(".appointment { padding: 15px; border-bottom: 1px solid #ddd; display: flex; justify-content: space-between; align-items: center; }");
            out.println(".info { display: flex; gap: 15px; font-size: 16px; }");
            out.println("a { display: block; margin-top: 25px; text-align: center; text-decoration: none; color: #007bff; font-weight: bold; }");
            out.println("a:hover { color: #0056b3; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");
            out.println("<h2>📅 Πρόγραμμα Ραντεβού</h2>");

            boolean hasAppointments = false;
            while (rs.next()) {
                hasAppointments = true;
                String date = rs.getString("date");
                String time = rs.getString("time").substring(0, 5);
                String patient = rs.getString("name") + " " + rs.getString("surname");

                out.println("<div class='appointment'>");
                out.println("<div class='info'>");
                out.println("📅 " + date + " ⏰ " + time + " 👤 " + patient);
                out.println("</div>");
                out.println("</div>");
            }

            if (!hasAppointments) {
                out.println("<p style='text-align:center;'>Δεν υπάρχουν ραντεβού.</p>");
            }

            out.println("<a href='doctor_menu.html'>⮐ Επιστροφή στο μενού</a>");
            out.println("</div></body></html>");

        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<p>Σφάλμα κατά την προβολή ραντεβού: " + e.getMessage() + "</p>");
        }
    }
}
