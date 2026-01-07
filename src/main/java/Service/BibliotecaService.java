package Service;

import Dao.EjemplarDAO;
import Dao.LibroDAO;
import Dao.PrestamoDAO;
import Dao.UsuarioDAO;
import Entidades.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import static Entidades.EstadoEjemplar.Prestado;

public class BibliotecaService {

    private EjemplarDAO ejemplarDAO;
    private LibroDAO libroDAO;
    private UsuarioDAO usuarioDAO;
    private PrestamoDAO prestamoDAO;

    private final int diasPenalizacion = 15;

    public BibliotecaService(EjemplarDAO ejemplarDAO, LibroDAO libroDAO, UsuarioDAO usuarioDAO, PrestamoDAO prestamoDAO) {
        this.ejemplarDAO = ejemplarDAO;
        this.libroDAO = libroDAO;
        this.usuarioDAO = usuarioDAO;
        this.prestamoDAO = prestamoDAO;
    }

    public void registrarLibroBS (String isbn, String titulo, String autor) throws Exception {
        String isbnA13 = convertirIsbn(isbn);

        Libro libro = new Libro();
        libro.setIsbn(isbnA13);
        libro.setTitulo(titulo);
        libro.setAutor(autor);

        libroDAO.saveLibro(libro);
    }

    public String convertirIsbn(String isbn) {
        isbn = isbn.replace("-", "").trim();

        if (isbn.length() == 10) {
            return convertirIsbn10a13(isbn);

        } else if (isbn.length() == 13) {
            if (isbn.startsWith("978") || isbn.startsWith("979")) {
                return isbn;
            } else {
                throw new IllegalArgumentException("ISBN13 no válido");
            }

        } else {
            throw new IllegalArgumentException("ISBN no valido. Debe tener de 10 a 13 digitos");
        }
    }
    public String convertirIsbn10a13(String isbn10) { //cogido de chat
        String primeros9 = isbn10.substring(0, 9);
        String isbn12 = "978" + primeros9;

        int suma = 0;

        for (int i = 0; i < isbn12.length(); i++) {
            int numero = Character.getNumericValue(isbn12.charAt(i));

            if (i % 2 == 0) {
                suma += numero;
            } else {
                suma += numero * 3;
            }
        }
        int digitoControl = 10 - (suma % 10);
        if (digitoControl == 10) digitoControl = 0;

        return isbn12 + digitoControl;
    }

    public void registrarEjemplarBS (String isbnLibro, String estado) throws Exception{
        Libro libro = libroDAO.getLibroByIsbn(isbnLibro);
        if (libro == null){
            throw new Exception("Libro no encontrado");
        }

        Ejemplar ejemplar = new Ejemplar();
        ejemplar.setLibro(libro);
        ejemplar.setEstado(EstadoEjemplar.valueOf(estado)); //valueof para que coja el estado introducido en el registro

        ejemplarDAO.saveEjemplar(ejemplar);
    }

    public void registrarUsuarioBS (String dni, String nombre, String email, String password, TipoUsuario tipo) throws Exception{
        Usuario existente = usuarioDAO.getUsuarioByDNI(dni);

        if (existente != null) {
            throw new Exception("Ya existe un usuario con ese DNI");
        }

        Usuario usuario = new Usuario();
        usuario.setDni(dni);
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(password);
        usuario.setTipo(tipo);

        usuarioDAO.saveUsuario(usuario);
    }

    public void registrarPrestamoBS (String dni, int idEjemplar) throws Exception {
        Usuario usuario = usuarioDAO.getUsuarioByDNI(dni);
        Ejemplar ejemplar = ejemplarDAO.getEjemplarById(idEjemplar);

        //compruebo si el usuario tiene mas de 3 prestamos
        List<Prestamo> prestamosActivos = prestamoDAO.getPrestamoActivosByUsuario(dni);
        if (prestamosActivos.size() >= 3) {
            System.out.println("No se puede registrar el prestamo porque el usuario tiene 3 prestamos activos");
            return;
        }

        //compruebo si el estado del ejemplar es disponible
        if (ejemplar.getEstado().equals(Prestado)){
            System.out.println("No es posible registar el prestamo porque el ejemplar no esta disponible");
            return;
        }

        //compruebo que el usuario este penalizado o no
        if (usuario.estaPenalizado()) {
            System.out.println("No es posible registrar el prestamo porque el usuario esta penalizado hasta " + usuario.getPenalizacionHasta());
            return;
        }
        System.out.println(" ");

        //creo el prestamo despues de las comprobaciones
        Prestamo prestamo = new Prestamo();
        prestamo.setUsuario(usuario);
        prestamo.setEjemplar(ejemplar);
        prestamo.setFechaInicio(LocalDate.now());
        prestamo.getFechaLimite();

        prestamoDAO.savePrestamo(prestamo);

        ejemplar.setEstado(EstadoEjemplar.Prestado);
        ejemplarDAO.updateEjemplar(ejemplar);
        System.out.println("La fecha limite para la devolucion es: " + prestamo.getFechaLimite());

    }

    public void registrarDevolucionBS (String dni) throws Exception {
        Scanner sc = new Scanner(System.in);
        List<Prestamo> prestamosActivos = prestamoDAO.getPrestamoActivosByUsuario(dni);

        if (prestamosActivos.isEmpty()) {
            System.out.println("El usuario no tiene préstamos activos.");
            return;
        }
        //muestro los prestamos para que pueda escribir el id
        System.out.println("Los prestamos activos del usuario son: ");
        for (Prestamo p : prestamosActivos) {
            System.out.println("ID: " + p.getId() + " | Libro: " + p.getEjemplar().getLibro().getTitulo() + " | Fecha limite: " + p.getFechaLimite());
        }

        System.out.println("Escribe el id del prestamo a devolver");
        int id = sc.nextInt();
        sc.nextLine();

        Prestamo prestamo = prestamoDAO.getPrestamoByIdConEjemplar(id);
        prestamo.setFechaDevolucion(LocalDate.now());

        Ejemplar ejemplar = prestamo.getEjemplar();
        ejemplar.setEstado(EstadoEjemplar.Disponible);
        ejemplarDAO.updateEjemplar(ejemplar);

        LocalDate hoy = LocalDate.now();

        //cuando la devolucion es fuera de plazo
        if (hoy.isAfter(prestamo.getFechaLimite())) {
            Usuario usuario = prestamo.getUsuario();
            usuario.registrarPenalizacion(diasPenalizacion);
            usuarioDAO.updateUsuario(usuario);
            System.out.println("El usuario ha sido penalizado por entrega fuera de plazo");
            System.out.println("Penalización hasta: " + usuario.getPenalizacionHasta());
        }
        prestamoDAO.updatePrestamo(prestamo);

    }

    public List<Prestamo> verPrestamosUsuarioBS(String dni) throws Exception {
        List<Prestamo> prestamos = prestamoDAO.getPrestamoActivosByUsuario(dni);

        if (prestamos.isEmpty()) {
            System.out.println("El usuario no tiene préstamos");
        }

        return prestamos;
    }

    public List<Prestamo> verTodosPrestamosBS() throws Exception {
        List<Prestamo> prestamos = prestamoDAO.getAllPrestamo();

        if (prestamos.isEmpty()) {
            System.out.println("No hay prestamos activos");
        }
        return prestamos;

    }

    public List<Libro> verTodosLibrosBS() throws Exception {
        List<Libro> libros = libroDAO.getAllLibros();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados");
        }
        return libros;
    }

    public int calcularEjemplaresDisponibles (String isbn) throws Exception {
        Libro libro = libroDAO.getLibroByIsbn(isbn);
        if (libro == null) {
            System.out.println("El libro no existe");
        }

        return ejemplarDAO.calcularStockEjemplaresDisponibles(isbn);
    }

    public List<Ejemplar> verEjemplaresDisponibles (String isbn) throws Exception {
        List<Ejemplar> ejemplares = ejemplarDAO.getEjemplaresDisponiblesByLibro(isbn);
        if (ejemplares.isEmpty()) {
            System.out.println("No hay ejemplares disponibles");
        }
        return ejemplares;
    }


}
