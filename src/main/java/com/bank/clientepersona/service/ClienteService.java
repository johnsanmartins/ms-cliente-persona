package com.bank.clientepersona.service;

import com.bank.clientepersona.dto.ClienteDTO;

import java.util.List;

public interface ClienteService {

    ClienteDTO crear(ClienteDTO clienteDTO);

    ClienteDTO obtenerPorId(Long id);

    List<ClienteDTO> obtenerTodos();

    ClienteDTO actualizar(Long id, ClienteDTO clienteDTO);

    void eliminar(Long id);

    ClienteDTO obtenerPorIdentificacion(String identificacion);
}
