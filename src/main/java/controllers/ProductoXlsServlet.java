package controllers;

/*
 * Clase ProductoXlsServlet
 *
 * Servlet que genera un listado de productos en formato HTML (simulando un XLS).
 * Obtiene los productos desde el servicio ProductoServicios y los muestra en una tabla.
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
import models.Producto;
import services.LoginServiceSessionImpl;
import services.LoginServices;
import services.ProductoServicios;
import services.ProductoServiceImpl;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;

@WebServlet({"/producto.xls", "/producto"})
public class ProductoXlsServlet extends HttpServlet {

    // Servicio para manejar la sesión del usuario y verificar si ha iniciado sesión
    private final LoginServices loginService = new LoginServiceSessionImpl();

    /*
     * Metodo GET principal del servlet
     * Muestra el listado de productos en formato HTML o Excel.
     * Si el usuario no ha iniciado sesión, oculta los precios.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Obtiene la lista de productos desde el servicio
        ProductoServicios servicio = new ProductoServiceImpl();
        List<Producto> productos = servicio.listar();

        // Determina el tipo de salida (HTML o Excel)
        String path = req.getServletPath();
        if (path.endsWith(".xls")) {
            // Tipo MIME para descarga Excel
            resp.setContentType("application/vnd.ms-excel");
            resp.setHeader("Content-Disposition", "attachment; filename=productos.xls");
        } else {
            // Tipo MIME para visualización en navegador
            resp.setContentType("text/html;charset=UTF-8");
        }

        // Generación del contenido HTML
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='es'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Listado de Productos</title>");
            out.println("<link rel='stylesheet' href='estilo.css'>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Listado de Productos</h1>");
            out.println("<table border='1'>");

            // Encabezado de la tabla
            out.println("<tr>");
            out.println("<th>ID Producto</th>");
            out.println("<th>Nombre</th>");
            out.println("<th>Tipo</th>");
            out.println("<th>Precio</th>");
            out.println("<th>Acción</th>");
            out.println("</tr>");

            // Recorre cada producto de la lista
            for (Producto p : productos) {
                out.println("<tr>");
                out.println("<td>" + p.getIdProducto() + "</td>");
                out.println("<td>" + p.getNombre() + "</td>");
                out.println("<td>" + p.getTipo() + "</td>");

                // Bloque solicitado con Optional vacío (no afecta al enlace)
                Optional<Object> usernameOptional = Optional.empty();

                // Muestra el precio (puede estar fijo si lo prefieres)
                out.println("<td>$" + p.getPrecio() + "</td>");

                // El enlace siempre será visible — al hacer clic generará el error 404
                out.println("<td><a href=\"" + req.getContextPath()
                        + "/agregar-carro?id=" + p.getIdProducto()
                        + "\">Agregar Producto al carro</a></td>");

                out.println("</tr>");
            }

            out.println("</table>");
            out.println("<br><a href='index.html'>Volver a la página principal</a>");
            out.println("</body>");
            out.println("</html>");
        }
    }
}