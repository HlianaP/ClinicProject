package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@WebServlet("/SearchAppointmentsServlet")
public class SearchAppointmentsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String specialty = trim(req.getParameter("specialty"));
        String doctorUsername = trim(req.getParameter("doctorUsername"));
        String dateStr = trim(req.getParameter("date"));

        // MODE A: specialty -> επιστρέφει JSON με γιατρούς
        if (specialty != null && doctorUsername == null) {
            resp.setContentType("application/json; charset=UTF-8");
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "SELECT username, name, surname " +
                                 "FROM dbo.Doctors WHERE specialty = ? ORDER BY surname, name")) {
                ps.setString(1, specialty);
                try (ResultSet rs = ps.executeQuery();
                     PrintWriter out = resp.getWriter()) {
                    out.print("[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) out.print(",");
                        out.printf("{\"username\":\"%s\",\"name\":\"%s\",\"surname\":\"%s\"}",
                                esc(rs.getString("username")),
                                esc(rs.getString("name")),
                                esc(rs.getString("surname")));
                        first = false;
                    }
                    out.print("]");
                }
            } catch (SQLException e) {
                resp.getWriter().write("[]");
            }
            return;
        }

        // MODE B: doctorUsername + date -> επιστρέφει JSON slots
        if (doctorUsername != null && dateStr != null) {
            resp.setContentType("application/json; charset=UTF-8");
            try (PrintWriter out = resp.getWriter();
                 Connection con = DBUtil.getConnection()) {

                LocalDate date = LocalDate.parse(dateStr);

                // διαθέσιμα παράθυρα για τον γιατρό
                List<LocalTime> windowsStart = new ArrayList<>();
                List<LocalTime> windowsEnd = new ArrayList<>();

                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT StartTime, EndTime FROM dbo.DoctorAvailability " +
                                "WHERE DoctorUsername = ? AND AvailableDate = ?")) {
                    ps.setString(1, doctorUsername);
                    ps.setDate(2, java.sql.Date.valueOf(date));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            windowsStart.add(rs.getTime(1).toLocalTime());
                            windowsEnd.add(rs.getTime(2).toLocalTime());
                        }
                    }
                }

                if (windowsStart.isEmpty()) { out.print("[]"); return; }

                // βρες τα ήδη κλεισμένα slots
                Set<LocalTime> booked = new HashSet<>();
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT a.time " +
                                "FROM dbo.Appointments a " +
                                "JOIN dbo.Doctors d ON d.id = a.doctor_id " +
                                "WHERE d.username = ? AND a.date = ?")) {
                    ps.setString(1, doctorUsername);
                    ps.setDate(2, java.sql.Date.valueOf(date));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            booked.add(rs.getTime(1).toLocalTime());
                        }
                    }
                }

                LocalTime now = LocalTime.now();
                LocalDate today = LocalDate.now();
                List<String> result = new ArrayList<>();

                for (int i=0; i<windowsStart.size(); i++) {
                    LocalTime st = windowsStart.get(i);
                    LocalTime en = windowsEnd.get(i);

                    LocalTime t = st;
                    while (t.plusMinutes(30).compareTo(en) <= 0) {
                        LocalTime aligned = align30(t);
                        if (aligned.plusMinutes(30).compareTo(en) <= 0) {
                            if (!booked.contains(aligned)) {
                                if (!date.equals(today) || aligned.isAfter(now)) {
                                    result.add(aligned.toString().substring(0,5)); // HH:mm
                                }
                            }
                        }
                        t = t.plusMinutes(30);
                    }
                }

                // επιστροφή JSON
                out.print("[");
                for (int i=0;i<result.size();i++) {
                    if (i>0) out.print(",");
                    out.print("\"" + esc(result.get(i)) + "\"");
                }
                out.print("]");

            } catch (Exception e) {
                resp.getWriter().write("[]");
            }
            return;
        }

        // default
        resp.sendRedirect("search_appointments.html");
    }

    private static LocalTime align30(LocalTime t){
        int m = t.getMinute();
        if (m==0 || m==30) return t;
        return (m<30) ? t.withMinute(30) : t.withMinute(0).plusHours(1);
    }

    private static String trim(String s){ return s==null?null:s.trim().isEmpty()?null:s.trim(); }
    private static String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}
