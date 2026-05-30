package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.DebitNote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DebitNoteRepository extends JpaRepository<DebitNote, Long> {}
