package com.infinitygym;

/**
 * Lanzador auxiliar no-Application útil si se ejecuta desde JAR sombreado o configuraciones sin module-path.
 */
public class Launcher {
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
