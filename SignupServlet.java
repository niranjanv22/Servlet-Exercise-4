package placementcell;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SignupServlet")
public class SignupServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private String hashPassword(String password) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        byte[] hash = md.digest(password.getBytes("UTF-8"));

        return Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try (PrintWriter out = response.getWriter()) {

            if (username == null || email == null ||
                    password == null || username.trim().isEmpty() ||
                    email.trim().isEmpty() || password.isEmpty()) {

                out.println("<h2>Please fill all fields.</h2>");
                return;
            }

            String passwordHash = hashPassword(password);

            String sql = "INSERT INTO EXERCISE_USERS "
                    + "(USERNAME, EMAIL, PASSWORD_HASH) "
                    + "VALUES (?, ?, ?)";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username.trim());
                ps.setString(2, email.trim());
                ps.setString(3, passwordHash);

                int result = ps.executeUpdate();

                out.println("<html><body style='text-align:center;"
                        + "font-family:Arial;margin-top:100px;'>");

                if (result > 0) {
                    out.println("<h2>Signup Successful!</h2>");
                    out.println("<a href='"
                            + request.getContextPath()
                            + "/exercise4/login.html'>Go to Login</a>");
                }

                out.println("</body></html>");

            } catch (java.sql.SQLException e) {
                out.println("<h2>Signup failed.</h2>");
                out.println("<p>Please check the database connection "
                        + "and whether this email is already registered.</p>");
                log("Signup database error", e);
            }

        } catch (Exception e) {
            throw new ServletException("Signup processing failed", e);
        }
    }
}