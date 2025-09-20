package servlet;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

public class DoctorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        res.setContentType("text/html; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");
        PrintWriter out = res.getWriter();

        if (session == null || session.getAttribute("doctorUsername") == null) {
            out.println("<h3>Δεν είστε συνδεδεμένος ως γιατρός. <a href='doctor_login.html'>Σύνδεση</a></h3>");
            return;
        }

        String name = (String) session.getAttribute("doctorName");

        out.println("<!DOCTYPE html>");
        out.println("<html lang='el'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Πίνακας Γιατρού</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; background: #f0f2f5; padding: 40px; }");
        out.println(".container { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); max-width: 600px; margin: auto; }");
        out.println("h2 { color: #333; }");
        out.println(".menu a { display: inline-block; margin: 10px 10px 0 0; padding: 10px 15px; background: #007bff; color: white; text-decoration: none; border-radius: 5px; }");
        out.println(".menu a:hover { background: #0056b3; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container'>");

        out.println("<h2>Καλώς ήρθατε, Δρ. " + name + "</h2>");
        out.println("<p>Επιλέξτε μία ενέργεια:</p>");

        out.println("<div class='menu'>");

        out.println("<a href='doctor_availability.html'>📅 Καταχώρηση διαθεσιμότητας για ραντεβού (ανά μήνα)</a>");
        out.println("<a href='doctor_schedule'>📋 Προβολή πίνακα ραντεβού</a>");
        out.println("<a href='doctor_cancel'>❌ Ακύρωση ραντεβού (τουλάχιστον 3 ημέρες μετά)</a>");
        out.println("<a href='logout'>🚪 Αποσύνδεση</a>");



        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
}
