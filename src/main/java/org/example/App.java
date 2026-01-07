package org.example;

import Dao.*;
import Entidades.*;
import Service.BibliotecaService;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Hello world!
 *
 */
public class App {

    private static final Scanner sc = new Scanner(System.in);

    public static void main( String[] args ) throws Exception {

        EjemplarDAO ejemplarDAO = new EjemplarDAOImpl();
        LibroDAO libroDAO = new LibroDAOImpl();
        PrestamoDAO prestamoDAO = new PrestamoDAOImpl();
        UsuarioDAO usuarioDAO = new UsuarioDAOImpl();

        BibliotecaService bibliotecaService = new BibliotecaService(ejemplarDAO, libroDAO,usuarioDAO, prestamoDAO);

        System.out.println("** BIENVENID@ A LA BIBLIOTECA **");
        String dni = comprobarDNI().trim();

        Usuario usuario = usuarioDAO.getUsuarioByDNI(dni);

        if (usuario == null) {
            System.out.println("No existe el usuario con dni: " + dni);
            return;
        }

        if (usuario.getTipo() == TipoUsuario.administrador) {
            menuAdministrador(bibliotecaService);
        } else {
            menuNormal(dni, bibliotecaService);
        }
    }

    public static void menuAdministrador(BibliotecaService bibliotecaService) throws Exception {
        int opcion;

        do {
            System.out.println(" ");
            System.out.println("** MENU ADMINISTRADOR **");
            System.out.println("1. Registrar libro");
            System.out.println("2. Registrar ejemplar");
            System.out.println("3. Registrar usuario");
            System.out.println("4. Registrar prestamo");
            System.out.println("5. Registrar devolucion");
            System.out.println("6. Ver prestamos de un usuario");
            System.out.println("7. Ver todos los prestamos");
            System.out.println("8. Stock de ejemplares de un libro");
            System.out.println("0. Salir");

            opcion = sc.nextInt();
            sc.nextLine();
            switch (opcion) {
                case 1:
                    registrarLibro(bibliotecaService);
                    break;
                case 2:
                    registrarEjemplar(bibliotecaService);
                    break;
                case 3:
                    registrarUsuario(bibliotecaService);
                    break;
                case 4:
                    registrarPrestamo(bibliotecaService);
                    break;
                case 5:
                    registrarDevolucion(bibliotecaService);
                    break;
                case 6:
                    verPrestamosUsuario(bibliotecaService);
                    break;
                case 7:
                    verTodosPrestamos(bibliotecaService);
                    break;
                case 8:
                    consultarStockEjemplar(bibliotecaService);
                    break;
                case 0:
                    System.out.println("Saliendo...");
                    break;
                default:
                    System.out.println("Opcion no valida");
            }
        } while (opcion != 0);
    }

    public static void menuNormal(String dni, BibliotecaService bibliotecaService) throws Exception {
        int opcion;

        do {
            System.out.println(" ");
            System.out.println("** MENU NORMAL **");
            System.out.println("1. Ver mis prestamos");
            System.out.println("0. Salir");

            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    System.out.println(" ");
                    System.out.println("VER MIS PRESTAMOS");
                    bibliotecaService.verPrestamosUsuarioBS(dni).forEach(System.out::println);
                    break;
                case 0:
                    System.out.println("Saliendo...");
                    break;
                default:
                    System.out.println("Opcion no valida");
            }
        }  while (opcion != 0);
    }

    //--------------------------------------------------------------------------------------------------

    public static void registrarLibro (BibliotecaService bibliotecaService) throws Exception {
        System.out.println(" ");
        System.out.println("REGISTRAR LIBRO");
        System.out.println("Escribe el isbn13");
        String isbn = sc.nextLine();
        System.out.println("Escribe el titulo");
        String titulo = sc.nextLine();
        System.out.println("Escribe el autor");
        String autor = sc.nextLine();

        bibliotecaService.registrarLibroBS(isbn, titulo, autor);
        System.out.println("Libro registrado correctamente");
    }

    public static void registrarEjemplar (BibliotecaService bibliotecaService) throws Exception {
        System.out.println(" ");
        System.out.println("REGISTRAR EJEMPLAR");

        List<Libro> libros = bibliotecaService.verTodosLibrosBS();
        libros.forEach(System.out::println);

        System.out.println("Escribe el isbn del libro");
        String isbn = sc.nextLine();
        System.out.println("Escribe el estado del ejemplar: Disponible, Prestado, Dañado");
        String estado = sc.nextLine();

        if (estado.isEmpty()) {
            System.out.println("El estado no puede estar vacío");
            return;
        }

        estado = estado.substring(0, 1).toUpperCase() + estado.substring(1).toLowerCase(); //siempre la primera la ponga mayuscula

        bibliotecaService.registrarEjemplarBS(isbn,estado);
        System.out.println("Ejemplar registrado correctamente");
    }

    public static void registrarUsuario (BibliotecaService bibliotecaService) throws Exception {
        System.out.println(" ");
        System.out.println("REGISTRAR USUARIO");
        System.out.println("Escribe el dni del usuario");
        String dni = sc.nextLine();
        System.out.println("Escribe el nombre del usuario");
        String nombre = sc.nextLine();
        System.out.println("Escribe el email del usuario");
        String email = sc.nextLine();
        System.out.println("Escribe el password del usuario");
        String password = sc.nextLine();
        System.out.println("Escribe el tipo de usuario: ADMINISTRADOR o USUARIO");
        String usuario = sc.nextLine().trim().toLowerCase();

        TipoUsuario tipoU;

        if (usuario.equals("usuario")) {
            tipoU = TipoUsuario.normal;
        } else if (usuario.equals("administrador")) {
            tipoU = TipoUsuario.administrador;
        } else {
            throw new IllegalArgumentException("Tipo de usuario no válido");
        }

        bibliotecaService.registrarUsuarioBS(dni,nombre,email,password,tipoU);
        System.out.println("Usuario registrado correctamente");
    }

    public static void registrarPrestamo(BibliotecaService bibliotecaService) throws Exception {
        System.out.println(" ");
        System.out.println("REGISTRAR PRESTAMO");
        System.out.println("Escribe el dni del usuario del prestamo");
        String dni = sc.nextLine();

        System.out.println("Busca el isbn libro");
        List<Libro> libros = bibliotecaService.verTodosLibrosBS();
        libros.forEach(System.out::println);
        System.out.println("Escribe el isbn del libro");
        String isbn = sc.nextLine();
        System.out.println(" ");

        System.out.println("Busca el id del ejemplar para el prestamo");
        List<Ejemplar> ejemplares = bibliotecaService.verEjemplaresDisponibles(isbn);
        ejemplares.forEach(System.out::println);
        System.out.println("Escribe el id del ejemplar para el prestamo");
        int ejemplarId = sc.nextInt();
        System.out.println(" ");

        bibliotecaService.registrarPrestamoBS(dni, ejemplarId);

        System.out.println("Prestamo registrado correctamente");

    }

    public static void registrarDevolucion(BibliotecaService bibliotecaService) throws Exception {
        System.out.println(" ");
        System.out.println("DEVOLUCION");
        System.out.println("Escribe el dni del usuario del prestamo");
        String dni = sc.nextLine();

        bibliotecaService.registrarDevolucionBS(dni);

        System.out.println("Devolucion registrada correctamente");

    }

    public static void verPrestamosUsuario(BibliotecaService bibliotecaService) throws Exception {
        System.out.println(" ");
        System.out.println("VER PRESTAMOS USUARIO");
        System.out.println("Escribe el dni del usuario del prestamo");
        String dni = sc.nextLine();

        List<Prestamo> prestamos = bibliotecaService.verPrestamosUsuarioBS(dni);

        System.out.println("Los prestamos del usuario " + dni + " son: ");
        prestamos.forEach(System.out::println);

    }

    public static void verTodosPrestamos (BibliotecaService bibliotecaService) throws Exception {
        System.out.println("VER TODOS LOS PRESTAMOS");

        List<Prestamo> prestamos = bibliotecaService.verTodosPrestamosBS();
        prestamos.forEach(System.out::println);

//        for (Prestamo p : prestamos) {
//            System.out.println("ID: " + p.getId() + " | Libro: " + p.getEjemplar().getLibro().getTitulo() + " | Fecha limite: " + p.getFechaLimite());
//        }
    }

    public static void consultarStockEjemplar (BibliotecaService bibliotecaService) throws Exception {
        System.out.println("CONSULTAR STOCK EJEMPLARES DE LIBRO");

        List<Libro> libros = bibliotecaService.verTodosLibrosBS();
        libros.forEach(System.out::println);

        System.out.println("Escribe el isbn del libro");
        String isbn = sc.nextLine();

        int cantidad = bibliotecaService.calcularEjemplaresDisponibles(isbn);
        System.out.println("Cantidad de ejemplares disponibles: " + cantidad);

    }

    public static String comprobarDNI (){
        String dni;
        do {
            System.out.println("Escribe el DNI: ");
            dni = sc.nextLine();

            if (dni == null || !dni.matches("\\d{8}[A-Za-z]")) { //codigo de chat
                System.out.println("DNI incorrecto. Debe tener 8 numeros y una letra. Escribelo de nuevo.");
            }
        } while (dni == null || !dni.matches("\\d{8}[A-Za-z]"));

        return dni;

    }

}
