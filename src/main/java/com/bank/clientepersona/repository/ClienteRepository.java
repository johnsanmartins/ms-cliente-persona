package com.bank.clientepersona.repository;

import com.bank.clientepersona.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByIdentificacion(String identificacion);

    Optional<Cliente> findByNombre(String nombre);

    boolean existsByIdentificacion(String identificacion);
}
