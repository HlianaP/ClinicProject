package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

public class AppointmentsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("amka") == null) {
            out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Σφάλμα</title></head><body>");
            out.println("<h3>Δεν είστε συνδεδεμένος. <a href='patient_login.html'>Σύνδεση</a></h3>");
            out.println("</body></html>");
            return;
        }

        String amka = (String) session.getAttribute("amka");

        out.println("<!DOCTYPE html>");
        out.println("<html lang='el'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Ιστορικό Ραντεβού</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background-color: #eef2f7; padding: 40px; }");
        out.println(".container { max-width: 700px; margin: auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
        out.println("h2 { color: #2c3e50; margin-bottom: 20px; }");
        out.println("ul { list-style-type: none; padding-left: 0; }");
        out.println("li { background-color: #f8f9fa; padding: 12px; border: 1px solid #ccc; border-radius: 5px; margin-bottom: 10px; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container'>");

        out.println("<h2>Ιστορικό ραντεβού για ΑΜΚΑ: " + amka + "</h2>");

        try (Connection conn = DBUtil.getConnection()) {
            // Βρες το patient_id με βάση το AMKA
            int patientId = -1;
            String findIdQuery = "SELECT id FROM patients WHERE amka = ?";
            try (PreparedStatement stmt = conn.prepareStatement(findIdQuery)) {
                stmt.setString(1, amka);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    patientId = rs.getInt("id");
                } else {
                    out.println("<p>Δεν βρέθηκε χρήστης με αυτό το ΑΜΚΑ.</p>");
                    out.println("</div></body></html>");
                    return;
                }
            }

            // Πάρε τα ραντεβού και στοιχεία γιατρού
            String sql = "SELECT a.date, a.time, d.name AS doctor_name, d.specialty " +
                    "FROM appointments a " +
                    "JOIN doctors d ON a.doctor_id = d.id " +
                    "WHERE a.patient_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, patientId);
                ResultSet rs = stmt.executeQuery();

                boolean hasAppointments = false;
                out.println("<ul>");
                while (rs.next()) {
                    hasAppointments = true;
                    String date = rs.getString("date");
                    String time = rs.getString("time").substring(0, 5); // HH:mm
                    String doctor = rs.getString("doctor_name");
                    String specialty = rs.getString("specialty");

                    out.println("<li>📅 " + date + " ⏰ " + time +
                            " — 👨‍⚕️ " + doctor +
                            " (" + specialty + ")</li>");
                }
                out.println("</ul>");

                if (!hasAppointments) {
                    out.println("<p>Δεν υπάρχουν ραντεβού για αυτόν τον ασθενή.</p>");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<p>Σφάλμα κατά την ανάκτηση των ραντεβού: " + e.getMessage() + "</p>");
        }

        out.println("</div></body></html>");
    }
}
