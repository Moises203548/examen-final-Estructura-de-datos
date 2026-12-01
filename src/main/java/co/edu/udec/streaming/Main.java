package co.edu.udec.streaming;

import co.edu.udec.streaming.service.CargadorDatos;
import co.edu.udec.streaming.service.SistemaStreaming;
import co.edu.udec.streaming.ui.MenuConsola;

public class Main {
    public static void main(String[] args) {
        SistemaStreaming sistema = new SistemaStreaming();
        CargadorDatos.cargar(sistema);
        new MenuConsola(sistema).iniciar();
    }
}
