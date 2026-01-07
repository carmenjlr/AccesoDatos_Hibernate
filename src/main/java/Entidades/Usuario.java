package Entidades;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "dni", nullable = false, length = 15)
    private String dni;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

//    @Lob
//    @Column(name = "tipo", nullable = false)
//    private String tipo;

    @Enumerated(EnumType.STRING) //sustituyo la de por defecto por esta que es una enumenacion, creando una clase de tipo enumeracion
    @Column (name = "tipo", nullable = false)
    private TipoUsuario tipo;

    @Column(name = "penalizacionHasta")
    private LocalDate penalizacionHasta;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public TipoUsuario getTipo() { //actualizo esto con TipoUsuario
        return tipo;
    }

    public void setTipo(TipoUsuario tipo) { //actualizo esto con TipoUsuario
        this.tipo = tipo;
    }

    public LocalDate getPenalizacionHasta() {
        return penalizacionHasta;
    }

    public void setPenalizacionHasta(LocalDate penalizacionHasta) {
        this.penalizacionHasta = penalizacionHasta;
    }

    public void registrarPenalizacion (int dias) { //registro penalización
        if (penalizacionHasta == null || penalizacionHasta.isBefore(LocalDate.now())) {
            penalizacionHasta = LocalDate.now().plusDays(dias);
        } else {
            penalizacionHasta = penalizacionHasta.plusDays(dias); //se acumulan días de penalizacion por cada libro
        }
    }

    public boolean estaPenalizado () { //saber si esta penalizado o no
        return penalizacionHasta != null && penalizacionHasta.isAfter(LocalDate.now());
    }

    @Override
    public String toString() {
        return "Usuario { " + "id=" + id + " | dni='" + dni + " | nombre='" + nombre + " | email='" + email + " | password='" + password + " | tipo=" + tipo + " | penalizacionHasta=" + penalizacionHasta + "}";
    }
}