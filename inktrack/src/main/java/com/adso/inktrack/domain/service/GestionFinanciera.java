package com.adso.inktrack.domain.service;
import com.adso.inktrack.domain.model.Ingreso;
import com.adso.inktrack.domain.model.MovimientoFinanciero;
import com.adso.inktrack.domain.model.Egreso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestionFinanciera {

    private List<MovimientoFinanciero> listaMovimientos;

    public GestionFinanciera() {
        this.listaMovimientos = new ArrayList<>();
    }

    public void registrarIngreso(double monto, String descripcion, String origen, String fecha) {
        Ingreso nuevoIngreso = new Ingreso(monto, descripcion, origen, fecha);
        this.listaMovimientos.add(nuevoIngreso);
        System.out.println("¡Ingreso registrado con éxito!");
    }

    public void registrarEgreso(double monto, String descripcion, String categoria, String fecha) {
        Egreso nuevoEgreso = new Egreso(monto, descripcion, categoria, fecha);
        this.listaMovimientos.add(nuevoEgreso);
        System.out.println("¡Egreso registrado con éxito!");
    }

    public void mostrarTodos() {
        if (this.listaMovimientos.isEmpty()) {
            System.out.println("No hay movimientos registrados.");
            return;
        }

        System.out.println("--- Historial de Movimientos ---");

       
        Collections.sort(listaMovimientos, (m1, m2) -> m2.getFecha().compareTo(m1.getFecha()));

        for (MovimientoFinanciero mov : listaMovimientos) {
            System.out.println(mov.toString());
        }
    }

    public double calcularBalance() {
        double totalIngresos = 0.0;
        double totalEgresos = 0.0;

        for (MovimientoFinanciero mov : this.listaMovimientos) {
            if (mov instanceof Ingreso) {
                totalIngresos += mov.getMonto();
            } else if (mov instanceof Egreso) {
                totalEgresos += mov.getMonto();
            }
        }

        double balance = totalIngresos - totalEgresos;

        System.out.println("\n=== 💰 BALANCE GENERAL ===");
        System.out.printf("Total Ingresos:  $%,.2f%n", totalIngresos);
        System.out.printf("Total Egresos:   $%,.2f%n", totalEgresos);
        System.out.println("--------------------------");

        if (balance >= 0) {
            System.out.printf("RESULTADO:       $%,.2f (Saldo a Favor)%n", balance);
        } else {
            System.out.printf("RESULTADO:       $%,.2f (Déficit)%n", balance);
        }

        return balance;
    }
}