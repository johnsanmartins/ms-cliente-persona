package com.bank.clientepersona.service;

import com.bank.clientepersona.dto.ClienteDTO;
import com.bank.clientepersona.entity.Cliente;
import com.bank.clientepersona.exception.BusinessException;
import com.bank.clientepersona.exception.ResourceNotFoundException;
import com.bank.clientepersona.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias para ClienteService")
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private ClienteDTO clienteDTO;
    private Cliente cliente;

    @BeforeEach
    void setUp() {
        clienteDTO = ClienteDTO.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(true)
                .build();

        cliente = Cliente.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(true)
                .build();
        cliente.setClienteId(1L);
    }

    @Test
    @DisplayName("Debe crear un cliente exitosamente")
    void crearCliente_Exitoso() {
        when(clienteRepository.existsByIdentificacion(anyString())).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(cliente);

        ClienteDTO resultado = clienteService.crear(clienteDTO);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Jose Lema");
        assertThat(resultado.getIdentificacion()).isEqualTo("1234567890");
        assertThat(resultado.getEstado()).isTrue();

        verify(clienteRepository, times(1)).save(any(Cliente.class));
        verify(rabbitTemplate, times(1)).convertAndSend(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Debe lanzar excepción al crear cliente con identificación duplicada")
    void crearCliente_IdentificacionDuplicada() {
        when(clienteRepository.existsByIdentificacion("1234567890")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.crear(clienteDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Ya existe un cliente con la identificación");

        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Debe obtener cliente por ID exitosamente")
    void obtenerPorId_Exitoso() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        ClienteDTO resultado = clienteService.obtenerPorId(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getClienteId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Jose Lema");
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando cliente no existe")
    void obtenerPorId_NoEncontrado() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.obtenerPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Cliente no encontrado");
    }

    @Test
    @DisplayName("Debe listar todos los clientes")
    void obtenerTodos_Exitoso() {
        Cliente cliente2 = Cliente.builder()
                .nombre("Marianela Montalvo")
                .genero("Femenino")
                .edad(28)
                .identificacion("0987654321")
                .direccion("Amazonas y NNUU")
                .telefono("097548965")
                .contrasena("5678")
                .estado(true)
                .build();
        cliente2.setClienteId(2L);

        when(clienteRepository.findAll()).thenReturn(Arrays.asList(cliente, cliente2));

        List<ClienteDTO> resultado = clienteService.obtenerTodos();

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Jose Lema");
        assertThat(resultado.get(1).getNombre()).isEqualTo("Marianela Montalvo");
    }

    @Test
    @DisplayName("Debe actualizar un cliente exitosamente")
    void actualizarCliente_Exitoso() {
        clienteDTO.setNombre("Jose Lema Actualizado");
        clienteDTO.setDireccion("Nueva dirección");

        Cliente clienteActualizado = Cliente.builder()
                .nombre("Jose Lema Actualizado")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Nueva dirección")
                .telefono("098254785")
                .contrasena("1234")
                .estado(true)
                .build();
        clienteActualizado.setClienteId(1L);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteActualizado);

        ClienteDTO resultado = clienteService.actualizar(1L, clienteDTO);

        assertThat(resultado.getNombre()).isEqualTo("Jose Lema Actualizado");
        assertThat(resultado.getDireccion()).isEqualTo("Nueva dirección");
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Debe eliminar un cliente exitosamente")
    void eliminarCliente_Exitoso() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        doNothing().when(clienteRepository).delete(any(Cliente.class));

        clienteService.eliminar(1L);

        verify(clienteRepository, times(1)).delete(cliente);
    }

    @Test
    @DisplayName("Debe lanzar excepción al eliminar cliente inexistente")
    void eliminarCliente_NoEncontrado() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.eliminar(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(clienteRepository, never()).delete(any(Cliente.class));
    }
}
