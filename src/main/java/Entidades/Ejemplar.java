package Entidades;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "ejemplar")
public class Ejemplar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "isbn", nullable = false)
    private Libro libro;

//    @ColumnDefault("'Disponible'")
//    @Lob
//    @Column(name = "estado")
//    private String estado;

    @Enumerated(EnumType.STRING)  //sustituyo la de por defecto por esta que es una enumenacion, creando una clase de tipo enumeracion
    @Column(name = "estado", nullable = false)
    private EstadoEjemplar estado;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Libro getLibro() {
        return libro; //actualizo esto ante el cambio de nombre a libro
    }

    public void setLibro(Libro libro) {
        this.libro = libro; //actualizo esto ante el cambio de nombre a libro
    }

    public EstadoEjemplar getEstado() { //actualizo esto con EstadoEjemplar
        return estado;
    }

    public void setEstado(EstadoEjemplar estado) { //actualizo esto con EstadoEjemplar
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "Ejemplar { " + "id=" + id + " | estado=" + estado + "}";
    }

}