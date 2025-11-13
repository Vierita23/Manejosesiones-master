package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import models.DetalleCarro;
import models.ItemCarro;
import models.Producto;
import services.ProductoServiceImpl;
import services.ProductoServicios;

import java.io.IOException;
import java.util.Optional;


@WebServlet("/agregar-carro")
public class AgregarCarroServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idParam = req.getParameter("id");

        // Corregir: validar que no sea nulo o vacío
        if (idParam == null || idParam.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/ver-carro");
            return;
        }

        Long id = Long.parseLong(idParam); // ahora seguro de parsear

        ProductoServicios service = new ProductoServiceImpl();
        Optional<Producto> producto = service.porId(id);

        if (producto.isPresent()) {
            ItemCarro item = new ItemCarro(1, producto.get());

            HttpSession session = req.getSession();
            DetalleCarro detalleCarro = (DetalleCarro) session.getAttribute("carro");

            if (session.getAttribute("carro") == null) {
                detalleCarro = new DetalleCarro();
                session.setAttribute("carro", detalleCarro);
            } else {
                detalleCarro = (DetalleCarro) session.getAttribute("carro");
            }

            detalleCarro.addItemCarro(item);
        }

        resp.sendRedirect(req.getContextPath() + "/producto");
    }
}
