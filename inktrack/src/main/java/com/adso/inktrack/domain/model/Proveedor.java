package com.adso.inktrack.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Proveedor extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String empresa;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String telefono;

    @Column(nullable = false, length = 500)
    private String direccion;

    @Column(nullable = false)
    private Boolean activo = true;

    // CLI Compatibility Fields
    @Column(nullable = true)
    private String nit;

    @Column(nullable = true)
    private String diaVisita;

    @Transient
    private List<Pedido> historialPedidos = new ArrayList<>();

    // Constructors
    public Proveedor() {}

    public Proveedor(String nombre, String empresa, String email, String telefono, String direccion, Boolean activo) {
        this.nombre = nombre;
        this.empresa = empresa;
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
        this.activo = activo;
    }

    // CLI Compatibility Constructor
    public Proveedor(String idProveedor, String nit, String nombre, String direccion, String telefono, String email, String diaVisita) {
        this.nit = nit;
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.diaVisita = diaVisita;
        this.empresa = nombre; // fallback value to make Vaadin views happy
        this.activo = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getDiaVisita() {
        return diaVisita;
    }

    public void setDiaVisita(String diaVisita) {
        this.diaVisita = diaVisita;
    }

    // CLI Compatibility Methods
    public void registrarPedido(String pedidoTexto) {
        Pedido nuevoPedido = new Pedido(pedidoTexto, "Pendiente");
        this.historialPedidos.add(nuevoPedido);
    }

    public List<Pedido> getHistorialCompleto() {
        return this.historialPedidos;
    }

    public boolean actualizarEstadoPedido(int indice, String nuevoEstado) {
        if (indice >= 0 && indice < this.historialPedidos.size()) {
            this.historialPedidos.get(indice).setEstado(nuevoEstado);
            return true;
        }
        return false;
    }
}
