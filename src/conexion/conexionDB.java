/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package conexion;
import java.sql.*;
public class conexionDB {

    // Configuracion de conexion (se puede sobreescribir con variables de entorno DB_URL, DB_USER, DB_PASS)
    private static final String URL = System.getenv("DB_URL") != null
            ? System.getenv("DB_URL")
            : "jdbc:mysql://localhost:3306/InmobiliariaCalli";
    private static final String USER = System.getenv("DB_USER") != null
            ? System.getenv("DB_USER")
            : "root";
    private static final String PASS = System.getenv("DB_PASS") != null
            ? System.getenv("DB_PASS")
            : "";
    
    //Metodo para realizar la conexion
    public static Connection conexion(){
        
        Connection conn = null;
        
        
        //MANEJAR EL ERROR EN LA CONEXION CON LA BASE DE DATOS
        try{
            
            //GUARDAR CONEXIÓN EN EL OBJETO CONNECTION
            conn = DriverManager.getConnection(URL, USER, PASS);
            System.out.print("Conexión exitosa: ");
            
        }catch(SQLException e){
            
            //MANEJAR EL ERROR DE SQL
            System.out.print("Error en la conexión: " + e.getMessage());
        }
     
        return conn;
    }
    
}
