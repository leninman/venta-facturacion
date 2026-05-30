package com.tecnodestrezaconsulting.venta_facturacion.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "division")
public class Division {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    // Opcional: lista de departamentos bajo esta división
    @OneToMany(mappedBy = "division")
    @JsonManagedReference
    //private List<Department> departments;
    private Set<Department> departments = new HashSet<>();

}