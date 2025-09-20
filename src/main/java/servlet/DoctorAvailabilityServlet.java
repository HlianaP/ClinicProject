package servlet;

import dao.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;


public class DoctorAvailabilityServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        PrintWriter out = response.getWriter();

        // Έλεγχος session (μόνο για γιατρούς)
        HttpSession session = request.getSession(false);
        String doctorUsername = (session != null) ? (String) session.getAttribute("doctorUsername") : null;
        if (doctorUsername == null || doctorUsername.isEmpty()) {
            out.println("<p>Πρέπει να συνδεθείτε ως γιατρός. <a href='doctor_login.html'>Σύνδεση</a></p>");
            return;
        }

        String dateStr  = request.getParameter("available_date");
        String startStr = request.getParameter("start_time");
        String endStr   = request.getParameter("end_time");

        if (dateStr == null || startStr == null || endStr == null ||
                dateStr.isEmpty() || startStr.isEmpty() || endStr.isEmpty()) {
            renderMessage(out,
                    "Λείπουν υποχρεωτικά πεδία (Ημερομηνία / Από ώρα / Έως ώρα).",
                    "doctor_availability.html",
                    "Επιστροφή");
            return;
        }

        LocalDate date;
        LocalTime start, end;
        try {
            date  = LocalDate.parse(dateStr);     // μορφή: YYYY-MM-DD (από <input type='date'>)
            start = LocalTime.parse(startStr);    // μορφή: HH:mm (από <input type='time'>)
            end   = LocalTime.parse(endStr);
        } catch (Exception e) {
            renderMessage(out,
                    "Λανθασμένη μορφή ημερομηνίας ή ώρας.",
                    "doctor_availability.html",
                    "Επιστροφή");
            return;
        }

        if (!start.isBefore(end)) {
            renderMessage(out,
                    "Η ώρα έναρξης πρέπει να είναι πριν από την ώρα λήξης.",
                    "doctor_availability.html",
                    "Επιστροφή");
            return;
        }

        // Μπλοκάρουμε παρελθοντικές ημερομηνίες
        if (date.isBefore(LocalDate.now())) {
            renderMessage(out,
                    "Δεν μπορείτε να ορίσετε διαθεσιμότητα σε παρελθοντική ημερομηνία.",
                    "doctor_availability.html",
                    "Επιστροφή");
            return;
        }

        //  Αν υπάρχει ήδη το ίδιο slot , δεν το αλλάζουμε – εμφανίζουμε μήνυμα “υπάρχει ήδη”.
        final String insertSql =
                "INSERT INTO dbo.DoctorAvailability " +
                        " (DoctorUsername, AvailableDate, StartTime, EndTime, IsAvailable) " +
                        "VALUES (?, ?, ?, ?, 1)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(insertSql)) {

            ps.setString(1, doctorUsername);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(start));
            ps.setTime(4, Time.valueOf(end));

            ps.executeUpdate();

            renderSuccess(out,
                    "Το slot διαθεσιμότητας καταχωρήθηκε επιτυχώς.",
                    "doctor_menu.html",
                    "Επιστροφή στο Μενού Ιατρού");

        } catch (SQLException e) {
            // SQL Server: 2627/2601 -> unique constraint/index violation (δηλαδή υπάρχει ήδη το slot)
            String sqlState = e.getSQLState(); // συνήθως "23000" για integrity
            int errorCode = e.getErrorCode();
            if ("23000".equals(sqlState) && (errorCode == 2627 || errorCode == 2601)) {
                renderMessage(out,
                        "Το συγκεκριμένο slot υπάρχει ήδη και δεν επιτρέπεται αλλαγή σύμφωνα με την εκφώνηση. " +
                                "Επιλέξτε διαφορετική ώρα ή ημερομηνία.",
                        "doctor_availability.html",
                        "Επιστροφή");
            } else {
                // για debugging μπορείς να δεις το stacktrace
                // e.printStackTrace(out);
                renderMessage(out,
                        "Προέκυψε σφάλμα βάσης δεδομένων. Προσπαθήστε ξανά.",
                        "doctor_availability.html",
                        "Επιστροφή");
            }
        }
    }

    private void renderMessage(PrintWriter out, String msg, String backHref, String backText) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='el'><head><meta charset='UTF-8'><title>Μήνυμα</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background-color: #f4f6f8; display:flex; align-items:center; justify-content:center; height:100vh; margin:0; }");
        out.println(".box { background:#fff; padding:30px; border-radius:12px; box-shadow:0 4px 12px rgba(0,0,0,0.1); text-align:center; max-width:520px; }");
        out.println("p { margin:0 0 20px 0; }");
        out.println("a.btn { display:inline-block; padding:10px 16px; background:#007bff; color:#fff; text-decoration:none; border-radius:6px; }");
        out.println("a.btn:hover { background:#0056b3; }");
        out.println("</style></head><body>");
        out.println("<div class='box'>");
        out.println("<p>" + escapeHtml(msg) + "</p>");
        out.println("<a class='btn' href='" + backHref + "'>" + escapeHtml(backText) + "</a>");
        out.println("</div></body></html>");
    }

    private void renderSuccess(PrintWriter out, String msg, String href, String linkText) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='el'><head><meta charset='UTF-8'><title>Επιτυχία</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background-color: #f4f6f8; display:flex; align-items:center; justify-content:center; height:100vh; margin:0; }");
        out.println(".box { background:#fff; padding:30px; border-radius:12px; box-shadow:0 4px 12px rgba(0,0,0,0.1); text-align:center; max-width:520px; }");
        out.println("h2 { color:#28a745; margin:0 0 12px 0; }");
        out.println("a.btn { display:inline-block; margin-top:8px; padding:10px 16px; background:#007bff; color:#fff; text-decoration:none; border-radius:6px; }");
        out.println("a.btn:hover { background:#0056b3; }");
        out.println("</style></head><body>");
        out.println("<div class='box'>");
        out.println("<h2>✅ " + escapeHtml(msg) + "</h2>");
        out.println("<a class='btn' href='" + href + "'>" + escapeHtml(linkText) + "</a>");
        out.println("</div></body></html>");
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
