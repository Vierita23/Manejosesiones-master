package models;

import java.util.Objects;

public class ItemCarro {

    private int cantidad;
    private Producto producto;

    public ItemCarro(int cantidad, Producto producto) {
        this.cantidad = cantidad;
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    // Metodo para calcular el subtotal de este ítem del carrito
    public double getSubtotal() {
        return cantidad * producto.getPrecio();
    }

    // Sobrescribimos equals para evitar productos duplicados en el carrito
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemCarro itemCarro = (ItemCarro) o;
        return Objects.equals(producto.getId(), itemCarro.producto.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(producto.getId());
    }
}
