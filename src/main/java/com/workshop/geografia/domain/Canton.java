package com.workshop.geografia.domain;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cantones")
public class Canton {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "provincia_id", nullable = false)
    private Provincia provincia;


    @OneToMany(mappedBy = "canton", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Distrito> distritos = new ArrayList<>();

    public Canton() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Provincia getProvincia() { return provincia; }
    public void setProvincia(Provincia provincia) { this.provincia = provincia; }

    public List<Distrito> getDistritos() { return distritos; }
    public void setDistritos(List<Distrito> distritos) { this.distritos = distritos; }
}
