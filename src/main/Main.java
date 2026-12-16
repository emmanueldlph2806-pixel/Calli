/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package main;

import vista.FrmInicio_sesion;

public class Main {
    public static void main(String[] args) {
        // Al arrancar el programa, únicamente instanciamos y mostramos el Login
        FrmInicio_sesion login = new FrmInicio_sesion();
        login.setLocationRelativeTo(null); // Centrar en la pantalla
        login.setVisible(true);
    }
}