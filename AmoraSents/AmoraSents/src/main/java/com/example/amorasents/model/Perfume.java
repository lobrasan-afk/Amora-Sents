package com.example.amorasents.model;

public abstract class Perfume implements GestionInventario {

    public static final String DISPONIBLE = "Disponible";
    public static final String AGOTADO = "Agotado";
    public static final String DESCONTINUADO = "Descontinuado";

    // descuento
    public static final int PERFUMES_PARA_DESCUENTO = 3;
    public static final double DESCUENTO_PROVEEDOR = 0.10;

    private final String codigo;
    private String nombre, marca, estado, rutProveedor;
    private int mililitros, stock;
    private double precioCompra;
    private double descuento;

    protected Perfume(String codigo, String nombre, String marca, int mililitros,
                      double precioCompra, int stock, String rutProveedor) {
        if (codigo == null) {
            throw new IllegalArgumentException("para el código use 3 letras mayúsculas y 3 números (ej: PER001 o DUP002).");
        }
        this.codigo = codigo.trim();
        setNombre(nombre);
        setMarca(marca);
        setMililitros(mililitros);
        setPrecioCompra(precioCompra);
        if (stock < 0) {
            throw new IllegalArgumentException("el stock no puede ser negativo.");
        }
        this.stock = stock;
        this.estado = DISPONIBLE;
        setRutProveedor(rutProveedor);
    }

    //tipo
    public abstract String getTipo();

    public abstract double getMargen();

    //precios
    public double getPrecioVentaBase() {
        return precioCompra * (1 + getMargen());
    }

    public double getPrecioVenta() {
        return getPrecioVentaBase() * (1 - descuento);
    }

    public double getGananciaEstimada() {
        return getPrecioVenta() - precioCompra;
    }

    //stock
    @Override
    public int consultarStock() {
        return stock;
    }

    @Override
    public void actualizarStock(int nuevaCantidad) {
        if (nuevaCantidad < 0) {
            throw new IllegalArgumentException("el stock debe ser 0 o mayor.");
        }
        if (DESCONTINUADO.equals(estado)) {
            throw new IllegalArgumentException("Un perfume Descontinuado no puede volver a comercializarse.");
        }
        this.stock = nuevaCantidad;
        if (nuevaCantidad == 0) {
            this.estado = AGOTADO;
        } else {
            this.estado = DISPONIBLE;
        }
    }

    public void descontinuar() {
        if (DESCONTINUADO.equals(estado)) {
            throw new IllegalArgumentException("El perfume " + codigo + " ya está Descontinuado.");
        }
        this.estado = DESCONTINUADO;
    }

    public void setEstado(String nuevoEstado) {
        if (!DISPONIBLE.equals(nuevoEstado) && !AGOTADO.equals(nuevoEstado) && !DESCONTINUADO.equals(nuevoEstado)) {
            throw new IllegalArgumentException("El estado debe ser Disponible, Agotado o Descontinuado.");
        }
        if (DESCONTINUADO.equals(estado) && !DESCONTINUADO.equals(nuevoEstado)) {
            throw new IllegalArgumentException("Un perfume Descontinuado no puede volver a comercializarse.");
        }
        if (DISPONIBLE.equals(nuevoEstado) && stock == 0) {
            throw new IllegalArgumentException("Un perfume Disponible debe tener stock mayor que 0.");
        }
        if (AGOTADO.equals(nuevoEstado) && stock > 0) {
            throw new IllegalArgumentException("Un perfume Agotado debe tener stock 0.");
        }
        this.estado = nuevoEstado;
    }

    //Getters y setters
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("el nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("la marca es obligatorio.");
        }
        this.marca = marca.trim();
    }

    public int getMililitros() {
        return mililitros;
    }

    public void setMililitros(int mililitros) {
        if (mililitros < 1 || mililitros > 1000) {
            throw new IllegalArgumentException("el tamaño debe estar entre 1 y 1000.");
        }
        this.mililitros = mililitros;
    }

    public double getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(double precioCompra) {
        if (precioCompra <= 0) {
            throw new IllegalArgumentException("el precio de compra debe ser mayor que $0.");
        }
        this.precioCompra = precioCompra;
    }

    public int getStock() {
        return stock;
    }

    public String getEstado() {
        return estado;
    }

    public String getRutProveedor() {
        return rutProveedor;
    }

    public void setRutProveedor(String rutProveedor) {
        if (rutProveedor == null || rutProveedor.isBlank()) {
            throw new IllegalArgumentException("seleccione un proveedor.");
        }
        this.rutProveedor = rutProveedor.trim();
    }

    public double getDescuento() {
        return descuento;
    }
    // mensaje descuento
    public String getDescuentoTexto() {
        if (descuento > 0) {
            return "10 %";
        }
        return "-";
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }
}
