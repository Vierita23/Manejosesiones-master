package controllers;
/*
 * Clase LoginServlet
 *
 * Servlet encargado de gestionar el proceso de autenticación de usuarios.
 * Verifica las credenciales enviadas desde el formulario de login (login.jsp),
 * crea una sesión y una cookie si las credenciales son correctas,
 * y redirige al usuario a la sección de productos.
 * También muestra un mensaje de bienvenida si el usuario ya inició sesión.
 *
 * Autores: Erick Sanguña, Ian Morales, Jesus Viera
 * Fecha: 11/11/2025
 */
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import services.LoginServiceSessionImpl;
import services.LoginServices;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Optional;

@WebServlet({"/login", "/login.html"})
public class LoginServlet extends HttpServlet {

    // Credenciales predefinidas (modo demostración)
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "12345";

    // Servicio para manejar el login mediante sesión
    private final LoginServices loginService = new LoginServiceSessionImpl();

    /*
     * Metodo GET: muestra el formulario de login o la bienvenida si el usuario ya está autenticado.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Se intenta obtener el nombre de usuario desde el servicio de login
        Optional<String> userOptional = loginService.getUsername(req);

        if (userOptional.isPresent()) {
            // Si existe una sesión activa, mostrar mensaje de bienvenida
            mostrarBienvenida(resp, userOptional.get(), req.getContextPath());
        } else {
            // Si no hay sesión, redirigir al formulario de inicio de sesión
            getServletContext().getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    /*
     * Metodo POST: procesa las credenciales enviadas desde el formulario.
     * Si son correctas, crea sesión y cookie. Si no, muestra mensaje de error.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Obtener datos del formulario
        String username = req.getParameter("user");
        String password = req.getParameter("password");

        // Validación de credenciales
        if (USERNAME.equals(username) && PASSWORD.equals(password)) {

            // Crear sesión HTTP
            HttpSession session = req.getSession(true);
            session.setAttribute("username", username);

            // Crear cookie de usuario (1 hora de duración)
            Cookie cookie = new Cookie("username", username);
            cookie.setMaxAge(60 * 60);
            cookie.setPath("/");
            resp.addCookie(cookie);

            // Redirigir a la página de productos
            resp.sendRedirect(req.getContextPath() + "/producto");

        } else {
            // Si las credenciales no son válidas, mostrar mensaje de error
            resp.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = resp.getWriter()) {
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head><meta charset='UTF-8'><title>Error</title></head>");
                out.println("<body>");
                out.println("<h1>Credenciales incorrectas</h1>");
                out.println("<a href='" + req.getContextPath() + "/login'>Volver al login</a>");
                out.println("</body>");
                out.println("</html>");
            }
        }
    }

    /*
     * Metodo auxiliar que muestra un mensaje de bienvenida
     * al usuario autenticado y opciones para continuar.
     */
    private void mostrarBienvenida(HttpServletResponse resp, String user, String contextPath)
            throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head><meta charset='UTF-8'><title>Bienvenido</title></head>");
            out.println("<body>");
            out.println("<h1>Bienvenido " + user + "!</h1>");
            out.println("<a href='" + contextPath + "/producto'>Ver Productos</a><br>");
            out.println("<a href='" + contextPath + "/logout'>Cerrar sesión</a>");
            out.println("</body>");
            out.println("</html>");
        }
    }
}

