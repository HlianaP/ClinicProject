package servlet;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        res.setContentType("text/html; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");
        PrintWriter out = res.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='el'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Πίνακας Διαχειριστή</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background-color: #f2f4f7; display: flex; justify-content: center; align-items: center; height: 100vh; }");
        out.println(".admin-container { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); text-align: center; width: 400px; }");
        out.println("h2 { color: #333; margin-bottom: 20px; }");
        out.println(".menu a { display: block; margin: 10px 0; padding: 12px; background-color: #007bff; color: white; text-decoration: none; border-radius: 5px; font-weight: bold; }");
        out.println(".menu a:hover { background-color: #0056b3; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");

        if (session == null || session.getAttribute("adminUsername") == null) {
            out.println("<div class='admin-container'>");
            out.println("<h3>Δεν είστε συνδεδεμένος ως διαχειριστής.</h3>");
            out.println("<a class='menu' href='admin_login.html'>🔐 Σύνδεση</a>");
            out.println("</div>");
        } else {
            out.println("<div class='admin-container'>");
            out.println("<h2>Καλώς ήρθατε, διαχειριστή!</h2>");
            out.println("<div class='menu'>");
            out.println("<a href='register.html'>➕ Προσθήκη Ασθενούς</a>");
            out.println("<a href='add_doctor.html'>➕ Προσθήκη Γιατρού</a>");
            out.println("<a href='delete_doctor.html'>❌ Διαγραφή Γιατρού</a>");
            out.println("<a href='logout'>🚪 Αποσύνδεση</a>");
            out.println("</div>");
            out.println("</div>");
        }

        out.println("</body>");
        out.println("</html>");
    }
}
