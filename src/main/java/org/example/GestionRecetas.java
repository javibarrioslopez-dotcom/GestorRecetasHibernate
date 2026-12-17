package org.example;

import org.hibernate.Session;
import java.util.List;
import java.util.Scanner;

public class GestionRecetas {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n1. Mostrar recetas");
            System.out.println("2. Buscar receta por ID");
            System.out.println("3. Añadir receta");
            System.out.println("4. Modificar receta");
            System.out.println("5. Eliminar receta");
            System.out.println("6. Mostrar recetas con categoría");
            System.out.println("7. Mostrar recetas de una categoría");
            System.out.println("8. Buscar por dificultad");
            System.out.println("9. Ordenar por tiempo");
            System.out.println("10. Contar recetas por categoría");
            System.out.println("11. Actualizar tiempo por categoría");
            System.out.println("12. Eliminar por tiempo");
            System.out.println("0. Salir");

            try {
                opcion = leerNumero("Opción:");
                switch (opcion) {
                    case 1 -> mostrarRecetas();
                    case 2 -> buscarReceta();
                    case 3 -> anadirReceta();
                    case 4 -> modificarReceta();
                    case 5 -> eliminarReceta();
                    case 6 -> mostrarConCategoria();
                    case 7 -> mostrarPorCategoria();
                    case 8 -> buscarPorDificultad();
                    case 9 -> ordenarPorTiempo();
                    case 10 -> contarPorCategoria();
                    case 11 -> actualizarTiempo();
                    case 12 -> eliminarPorTiempo();
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static String leerTexto(String mensaje) {
        System.out.println(mensaje);
        return sc.nextLine();
    }

    static int leerNumero(String mensaje) {
        return Integer.parseInt(leerTexto(mensaje));
    }

    static void mostrarRecetas() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Receta> recetas = session.createQuery("from Receta", Receta.class).list();
            recetas.forEach(System.out::println);
        }
    }

    static void buscarReceta() {
        int id = leerNumero("ID:");
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Receta receta = session.get(Receta.class, id);
            System.out.println(receta != null ? receta : "No existe");
        }
    }

    static void anadirReceta() {
        String nombre = leerTexto("Nombre:");
        int tiempo = leerNumero("Tiempo de preparación:");
        String dificultad = leerTexto("Dificultad:");
        int raciones = leerNumero("Raciones:");
        int idCategoria = leerNumero("ID de categoría:");

        HibernateUtil.getSessionFactory().inTransaction(session -> {
            Categoria categoria = session.get(Categoria.class, idCategoria);
            session.persist(new Receta(nombre, tiempo, dificultad, raciones, categoria));
        });
        System.out.println("Receta añadida");
    }

    static void modificarReceta() {
        int id = leerNumero("ID:");
        int tiempo = leerNumero("Tiempo de preparación:");
        int raciones = leerNumero("Raciones:");

        HibernateUtil.getSessionFactory().inTransaction(session -> {
            Receta receta = session.get(Receta.class, id);
            if (receta != null) {
                receta.setTiempoPreparacion(tiempo);
                receta.setRaciones(raciones);
                System.out.println("Receta modificada");
            } else {
                System.out.println("No existe");
            }
        });
    }

    static void eliminarReceta() {
        int id = leerNumero("ID:");

        HibernateUtil.getSessionFactory().inTransaction(session -> {
            Receta receta = session.get(Receta.class, id);
            if (receta != null) {
                session.remove(receta);
                System.out.println("Receta eliminada");
            } else {
                System.out.println("No existe");
            }
        });
    }

    static void mostrarConCategoria() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Receta> recetas = session.createQuery("from Receta", Receta.class).list();
            for (Receta receta : recetas) {
                System.out.println(receta + ", " + receta.getCategoria().getNombre());
            }
        }
    }

    static void mostrarPorCategoria() {
        int idCategoria = leerNumero("ID de categoría:");
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Receta> recetas = session
                    .createQuery("from Receta r where r.categoria.id = :id", Receta.class)
                    .setParameter("id", idCategoria)
                    .list();
            recetas.forEach(System.out::println);
        }
    }

    static void buscarPorDificultad() {
        String dificultad = leerTexto("Dificultad:");
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Receta> recetas = session
                    .createQuery("from Receta r where r.dificultad = :dificultad", Receta.class)
                    .setParameter("dificultad", dificultad)
                    .list();
            recetas.forEach(System.out::println);
        }
    }

    static void ordenarPorTiempo() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Receta> recetas = session
                    .createQuery("from Receta r order by r.tiempoPreparacion", Receta.class)
                    .list();
            recetas.forEach(System.out::println);
        }
    }

    static void contarPorCategoria() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Object[]> filas = session
                    .createQuery("select c.nombre, count(r) from Categoria c left join c.recetas r group by c.id, c.nombre", Object[].class)
                    .list();
            for (Object[] fila : filas) {
                System.out.println(fila[0] + ": " + fila[1]);
            }
        }
    }

    static void actualizarTiempo() {
        int idCategoria = leerNumero("ID de categoría:");
        int tiempo = leerNumero("Tiempo de preparación:");

        HibernateUtil.getSessionFactory().inTransaction(session -> {
            int filas = session
                    .createMutationQuery("update Receta r set r.tiempoPreparacion = :tiempo where r.categoria.id = :id")
                    .setParameter("tiempo", tiempo)
                    .setParameter("id", idCategoria)
                    .executeUpdate();
            System.out.println("Recetas actualizadas: " + filas);
        });
    }

    static void eliminarPorTiempo() {
        int tiempo = leerNumero("Tiempo máximo:");

        HibernateUtil.getSessionFactory().inTransaction(session -> {
            int filas = session
                    .createMutationQuery("delete from Receta r where r.tiempoPreparacion > :tiempo")
                    .setParameter("tiempo", tiempo)
                    .executeUpdate();
            System.out.println("Recetas eliminadas: " + filas);
        });
    }
}