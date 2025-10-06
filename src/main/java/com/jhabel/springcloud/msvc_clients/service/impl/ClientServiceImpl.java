package com.jhabel.springcloud.msvc_clients.service.impl;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jhabel.springcloud.msvc_clients.client.UserFeignClient;
import com.jhabel.springcloud.msvc_clients.model.Client;
import com.jhabel.springcloud.msvc_clients.model.User;
import com.jhabel.springcloud.msvc_clients.service.ClientService;

@Service
public class ClientServiceImpl implements ClientService {

    @Autowired
    private UserFeignClient userFeignClient;

    private static final String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&*";
    private static final int LONGITUD_CONTRASENIA = 12;
    private final SecureRandom random = new SecureRandom();

    @Override
    public List<Client> findAll() {
        return userFeignClient.list().getBody().stream()
            .map(this::convertirUserAClient)
            .collect(Collectors.toList());
    }

    @Override
    public Optional<Client> findById(Long id) {
        User user = userFeignClient.detail(id).getBody();
        return Optional.of(convertirUserAClient(user));
    }

    private Client convertirUserAClient(User user) {
        String usuario = generarUsuario(user.nombres(), user.apellidos());
        String contrasenia = generarContraseniaRandom();
        
        return new Client(
            user.id(),
            user.dni(),
            user.nombres(),
            user.apellidos(),
            usuario,
            contrasenia,
            user.port()
        );
    }

    private String generarUsuario(String nombres, String apellidos) {
        // Tomar el primer nombre y primer apellido
        String primerNombre = nombres.split(" ")[0].toLowerCase();
        String primerApellido = apellidos.split(" ")[0].toLowerCase();
        
        // Concatenar con punto
        return primerNombre + "." + primerApellido;
    }

    private String generarContraseniaRandom() {
        StringBuilder contrasenia = new StringBuilder(LONGITUD_CONTRASENIA);
        
        for (int i = 0; i < LONGITUD_CONTRASENIA; i++) {
            int index = random.nextInt(CARACTERES.length());
            contrasenia.append(CARACTERES.charAt(index));
        }
        
        return contrasenia.toString();
    }

}
