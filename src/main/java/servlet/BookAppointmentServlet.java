package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/BookAppointmentServlet")
public class BookAppointmentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // Πάρε τον patient από το session
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("patientId") == null) {
            resp.sendRedirect("patient_login.html");
            return;
        }
        int patientId = (int) session.getAttribute("patientId");

        String doctorUsername = req.getParameter("doctorUsername");
        String dateStr = req.getParameter("date");
        String timeStr = req.getParameter("time");

        if (doctorUsername == null || dateStr == null || timeStr == null) {
            resp.sendRedirect("search_appointments.html");
            return;
        }

        try (Connection con = DBUtil.getConnection()) {

            // Βρες το doctor_id με βάση το username
            int doctorId = -1;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM dbo.Doctors WHERE username = ?")) {
                ps.setString(1, doctorUsername);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        doctorId = rs.getInt("id");
                    }
                }
            }

            if (doctorId == -1) {
                out.println("<h3>❌ Ο γιατρός δεν βρέθηκε (" + doctorUsername + ")</h3>");
                return;
            }

            // Κάνε INSERT στο Appointments
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO dbo.Appointments (patient_id, doctor_id, date, time) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, patientId);
                ps.setInt(2, doctorId);
                ps.setDate(3, java.sql.Date.valueOf(dateStr));
                ps.setTime(4, java.sql.Time.valueOf(timeStr + ":00"));

                int rowsInserted = ps.executeUpdate(); // ✅ ΜΟΝΟ ΜΙΑ ΦΟΡΑ

                if (rowsInserted > 0) {
                    out.println("<!DOCTYPE html>");
                    out.println("<html lang='el'>");
                    out.println("<head>");
                    out.println("<meta charset='UTF-8'>");
                    out.println("<title>Επιτυχία</title>");
                    out.println("<style>");
                    out.println("body { font-family: Arial, sans-serif; background-color: #f0f2f5; "
                            + "display: flex; justify-content: center; align-items: center; height: 100vh; }");
                    out.println(".container { background: white; padding: 40px; border-radius: 12px; "
                            + "box-shadow: 0 0 15px rgba(0,0,0,0.1); text-align: center; }");
                    out.println("h2 { color: #28a745; margin-bottom: 20px; }");
                    out.println("a { display: inline-block; margin-top: 20px; padding: 12px 20px; "
                            + "background-color: #007bff; color: white; border-radius: 5px; text-decoration: none; font-size: 16px; }");
                    out.println("a:hover { background-color: #0056b3; }");
                    out.println(".back { display:block; margin-top:15px; color:#007bff; font-size:14px; text-decoration:none; }");
                    out.println(".back:hover { text-decoration:underline; }");
                    out.println("</style>");
                    out.println("</head>");
                    out.println("<body>");
                    out.println("<div class='container'>");
                    out.println("<h2>✅ Το ραντεβού σας καταχωρήθηκε με επιτυχία!</h2>");
                    out.println("<a href='patient_menu.html'>Μετάβαση στο μενού</a>");
                    out.println("</div>");
                    out.println("</body>");
                    out.println("</html>");
                } else {
                    out.println("<h3>Η δέσμευση του ραντεβού απέτυχε.</h3>");
                }
            }

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
