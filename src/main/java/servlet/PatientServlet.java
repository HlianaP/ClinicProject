package servlet;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

public class PatientServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect("patient_login.html");
            return;
        }
        response.setContentType("text/html; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='el'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Προφίλ Ασθενούς</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; background-color: #f0f2f5; display: flex; justify-content: center; align-items: center; height: 100vh; }");
        out.println(".profile-container { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); width: 400px; text-align: center; }");
        out.println("h2 { color: #333; }");
        out.println("a.button { display: inline-block; margin-top: 20px; padding: 10px 20px; background-color: #007bff; color: white; text-decoration: none; border-radius: 5px; }");
        out.println("a.button:hover { background-color: #0056b3; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='profile-container'>");

        if (session == null || session.getAttribute("username") == null) {
            out.println("<h3>Δεν είστε συνδεδεμένος.</h3>");
            out.println("<a class='button' href='patient_login.html'>Σύνδεση</a>");
        } else {
            String name = (String) session.getAttribute("name");
            String amka = (String) session.getAttribute("amka");

            out.println("<h2>Καλώς ήρθες, " + name + "!</h2>");
            out.println("<p>Το ΑΜΚΑ σου είναι: <strong>" + amka + "</strong></p>");
            out.println("<a class='button' href='appointments'>📅 Ιστορικό Ραντεβού</a>");
        }

        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }
}
