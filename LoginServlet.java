package placementcell;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.security.MessageDigest;
import java.util.Base64;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private boolean verifyPassword(
            String password, String storedHash) throws Exception {

        String[] parts = storedHash.split(":");

        if (parts.length != 2) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);

        byte[] actualHash =
                md.digest(password.getBytes("UTF-8"));

        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try (PrintWriter out = response.getWriter()) {

            String sql = "SELECT USERNAME, PASSWORD_HASH "
                    + "FROM EXERCISE_USERS WHERE EMAIL = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);

                try (ResultSet rs = ps.executeQuery()) {

                    out.println("<html><body style='text-align:center;"
                            + "font-family:Arial;margin-top:100px;'>");

                    if (rs.next() && password != null &&
                            verifyPassword(password,
                                    rs.getString("PASSWORD_HASH"))) {

                        out.println("<h2>Login Successful!</h2>");
                        out.println("<h3>Welcome, "
                                + rs.getString("USERNAME") + "</h3>");

                    } else {
                        out.println("<h2>Invalid Email or Password!</h2>");
                        out.println("<a href='"
                                + request.getContextPath()
                                + "/exercise4/login.html'>Try Again</a>");
                    }

                    out.println("</body></html>");
                }

            } catch (Exception e) {
                log("Login processing failed", e);
                throw new ServletException("Login failed", e);
            }
        }
    }
}