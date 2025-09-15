package teatromoro;

import java.util.ArrayList;
import java.util.Scanner;

public class TeatroMoro {

    // Estadísticas globales
    static int totalEntradasVendidas = 0;
    static double totalIngresos = 0;
    static int entradasEstudiante = 0;
    static int entradasTerceraEdad = 0;
    static int entradasPublicoGeneral = 0;

    // Clase para almacenar cada entrada vendida
    static class Entrada {
        String fila;
        int asiento;
        int edad;
        String categoria;
        double precioBase;
        double descuento;
        double total;

        public Entrada(String fila, int asiento, int edad, String categoria, double precioBase, double descuento, double total) {
            this.fila = fila;
            this.asiento = asiento;
            this.edad = edad;
            this.categoria = categoria;
            this.precioBase = precioBase;
            this.descuento = descuento;
            this.total = total;
        }

        @Override
        public String toString() {
            return "Fila: " + fila + ", Asiento: " + asiento + ", Edad: " + edad +
                   ", Categoria: " + categoria + ", Precio Base: $" + precioBase +
                   ", Descuento: $" + descuento + ", Total: $" + total;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String[][] tarifas = {
                {"VIP","20000","35000"},
                {"PLATEA BAJA","15000","25000"},
                {"PLATEA ALTA","10000","15000"},
                {"PALCO","5000","11000"}
        };

        Boolean[] asientosVIP = new Boolean[10];
        Boolean[] asientosPlateaBaja = new Boolean[10];
        Boolean[] asientosPlateaAlta = new Boolean[10];
        Boolean[] asientosPalco = new Boolean[10];

        ArrayList<Entrada> entradasVendidas = new ArrayList<>();

        OUTER:
        while (true) {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1. Comprar entrada");
            System.out.println("2. Buscar entradas");
            System.out.println("3. Eliminar entrada");
                     System.out.println("4. Salir");
            System.out.print("Ingrese una opcion: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1" -> comprarEntradas(sc, tarifas, asientosVIP, asientosPlateaBaja, asientosPlateaAlta, asientosPalco, entradasVendidas);
                case "2" -> buscarEntradas(sc, entradasVendidas);
                case "3" -> eliminarEntrada(sc, entradasVendidas, asientosVIP, asientosPlateaBaja, asientosPlateaAlta, asientosPalco);
                case "4" -> { System.out.println("Hasta pronto."); break OUTER; }
                default -> System.out.println("Opcion invalida.");
            }
        }
    }

    // ---------- MÉTODOS ----------

    public static void mostrarPromociones() {
        System.out.println("\n--- PROMOCIONES ---");
        System.out.println("1. Estudiantes (<18 años): 10% descuento");
        System.out.println("2. Tercera Edad (60+): 15% descuento");
        System.out.println("3. Compra multiple (3+ entradas): 5% descuento adicional");
    }

    public static void mostrarPrecios(String[][] tarifas) {
        System.out.printf("%-15s %-20s %-20s%n", "Tipo Entrada", "Tarifa Estudiante", "Publico General");
        System.out.println("--------------------------------------------------------------");
        for (String[] t : tarifas)
            System.out.printf("%-15s %-20s %-20s%n", t[0], t[1], t[2]);
    }

    public static void mostrarAsientos(Boolean[] vip, Boolean[] baja, Boolean[] alta, Boolean[] palco) {
        System.out.println("\nLeyenda: [ ] Libre | [X] Ocupado");
        System.out.print("VIP: "); mostrarFila(vip,"A");
        System.out.print("Platea Baja: "); mostrarFila(baja,"B");
        System.out.print("Platea Alta: "); mostrarFila(alta,"C");
        System.out.print("Palco: "); mostrarFila(palco,"D");
    }

    public static void mostrarFila(Boolean[] fila, String letra) {
        for (int i=0;i<fila.length;i++) System.out.print(letra+(i+1)+(fila[i]==null?"[ ]":"[X]")+" ");
        System.out.println();
    }

    public static boolean validarAsiento(Boolean[] asientos, int num) {
        if (num<1 || num>asientos.length) { System.out.println("Asiento no existe."); return false; }
        if (asientos[num-1]!=null && asientos[num-1]) { System.out.println("Asiento no disponible."); return false; }
        return true;
    }

    public static void comprarEntradas(Scanner sc, String[][] tarifas,
                                       Boolean[] vip, Boolean[] baja, Boolean[] alta, Boolean[] palco,
                                       ArrayList<Entrada> entradasVendidas) {

        mostrarPromociones();
        mostrarPrecios(tarifas);
        mostrarAsientos(vip,baja,alta,palco);

        System.out.print("Cuantas entradas desea comprar? ");
        int cantidad;
        try { cantidad = Integer.parseInt(sc.nextLine().trim()); if (cantidad<1) { System.out.println("Debe comprar al menos 1 entrada."); return; } }
        catch(Exception e){ System.out.println("Numero invalido."); return; }

        System.out.print("Ingrese su edad: ");
        int edad;
        try { edad=Integer.parseInt(sc.nextLine().trim()); } catch(Exception e){ System.out.println("Edad invalida."); return; }

        ArrayList<Entrada> seleccionadas = new ArrayList<>();
        double totalCompra=0;

        for (int i=1;i<=cantidad;i++){
            System.out.print("Ingrese asiento #"+i+" (ej: A1): ");
            String sel=sc.nextLine().trim();
            if (sel.length()<2||sel.length()>3){ System.out.println("Codigo invalido"); i--; continue; }

            String fila = sel.substring(0,1).toUpperCase();
            int asiento;
            try { asiento=Integer.parseInt(sel.substring(1)); } catch(Exception e){ System.out.println("Asiento invalido"); i--; continue; }

            boolean valido = switch(fila){
                case "A" -> validarAsiento(vip,asiento);
                case "B" -> validarAsiento(baja,asiento);
                case "C" -> validarAsiento(alta,asiento);
                case "D" -> validarAsiento(palco,asiento);
                default -> { System.out.println("Fila invalida."); yield false; }
            };
            if (!valido){ i--; continue; }

            switch(fila){ case "A"->vip[asiento-1]=true; case "B"->baja[asiento-1]=true; case "C"->alta[asiento-1]=true; case "D"->palco[asiento-1]=true; }

            int pos = switch(fila){ case "A"->0; case "B"->1; case "C"->2; case "D"->3; default->-1; };
            double precioBase = Double.parseDouble(tarifas[pos][2]);
            double descuento = 0;
            String categoria;

            if (edad<18){ precioBase=Double.parseDouble(tarifas[pos][1]); descuento+=precioBase*0.10; categoria="Estudiante"; entradasEstudiante++; }
            else if (edad>=60){ descuento+=precioBase*0.15; categoria="Tercera Edad"; entradasTerceraEdad++; }
            else{ categoria="Publico General"; entradasPublicoGeneral++; }

            if (cantidad>=3) descuento+=precioBase*0.05;

            double totalEntrada = precioBase-descuento;
            totalCompra+=totalEntrada;

            seleccionadas.add(new Entrada(fila,asiento,edad,categoria,precioBase,descuento,totalEntrada));
        }

        System.out.println("\n--- RESUMEN COMPRA ---");
        for(Entrada e: seleccionadas) System.out.println(e);
        System.out.println("TOTAL A PAGAR: $"+totalCompra);

        System.out.print("Confirma compra? (S/N): ");
        if (sc.nextLine().trim().equalsIgnoreCase("S")) {
            entradasVendidas.addAll(seleccionadas);
            totalEntradasVendidas+=seleccionadas.size();
            totalIngresos+=totalCompra;
            System.out.println("Compra realizada con exito.");
        } else {
            System.out.println("Compra cancelada.");
            for(Entrada e: seleccionadas){ switch(e.fila){ case "A"->vip[e.asiento-1]=false; case "B"->baja[e.asiento-1]=false; case "C"->alta[e.asiento-1]=false; case "D"->palco[e.asiento-1]=false; } }
        }
    }

    public static void buscarEntradas(Scanner sc, ArrayList<Entrada> entradasVendidas){
        if (entradasVendidas.isEmpty()){ System.out.println("No hay entradas vendidas."); return; }
        System.out.println("Buscar por: 1. Fila 2. Número 3. Categoria"); System.out.print("Opcion: ");
        String op=sc.nextLine().trim();
        ArrayList<Entrada> res=new ArrayList<>();
        switch(op){
            case "1"-> { System.out.print("Fila (A-D): "); String f=sc.nextLine().trim().toUpperCase(); for(Entrada e: entradasVendidas) if(e.fila.equalsIgnoreCase(f)) res.add(e); }
            case "2"-> { System.out.print("Numero: "); int n; try{ n=Integer.parseInt(sc.nextLine().trim()); } catch(Exception ex){ System.out.println("Numero invalido"); return; } for(Entrada e: entradasVendidas) if(e.asiento==n) res.add(e); }
            case "3"-> { System.out.print("Categoria: "); String c=sc.nextLine().trim(); for(Entrada e: entradasVendidas) if(e.categoria.equalsIgnoreCase(c)) res.add(e); }
            default -> { System.out.println("Opcion invalida"); return; }
        }
        if(res.isEmpty()) System.out.println("No se encontraron entradas."); else { System.out.println("Resultados:"); res.forEach(System.out::println); }
    }

    public static void eliminarEntrada(Scanner sc, ArrayList<Entrada> entradasVendidas,
                                       Boolean[] vip, Boolean[] baja, Boolean[] alta, Boolean[] palco){
        if(entradasVendidas.isEmpty()){ System.out.println("No hay entradas."); return; }
        System.out.print("Fila de la entrada a eliminar (A-D): "); String fila=sc.nextLine().trim().toUpperCase();
        System.out.print("Numero de asiento: "); int asiento; try{ asiento=Integer.parseInt(sc.nextLine().trim()); } catch(Exception e){ System.out.println("Numero invalido"); return; }
        Entrada eEliminar=null;
        for(Entrada e: entradasVendidas) if(e.fila.equalsIgnoreCase(fila) && e.asiento==asiento){ eEliminar=e; break; }
        if(eEliminar==null){ System.out.println("No se encontró entrada."); return; }

        entradasVendidas.remove(eEliminar);
        totalEntradasVendidas--;
        totalIngresos-=eEliminar.total;
        switch(eEliminar.categoria){ case "Estudiante"->entradasEstudiante--; case "Tercera Edad"->entradasTerceraEdad--; case "Publico General"->entradasPublicoGeneral--; }
        switch(fila){ case "A"->vip[asiento-1]=false; case "B"->baja[asiento-1]=false; case "C"->alta[asiento-1]=false; case "D"->palco[asiento-1]=false; }
        System.out.println("Entrada eliminada correctamente.");
        mostrarAsientos(vip,baja,alta,palco);
    }

    public static void mostrarEstadisticas(){
        System.out.println("\n--- ESTADÍSTICAS ---");
        System.out.println("Total entradas vendidas: "+totalEntradasVendidas);
        System.out.println("Total ingresos: $"+totalIngresos);
        System.out.println("Estudiantes: "+entradasEstudiante);
        System.out.println("Tercera Edad: "+entradasTerceraEdad);
        System.out.println("Publico General: "+entradasPublicoGeneral);
    }
}

