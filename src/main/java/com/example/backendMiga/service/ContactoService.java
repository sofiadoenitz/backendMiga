package com.example.backendMiga.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.backendMiga.dto.ContactoRequest;
import com.example.backendMiga.dto.ContactoResponse;
import com.example.backendMiga.exception.RecursoNoEncontradoException;
import com.example.backendMiga.model.Contacto;
import com.example.backendMiga.repository.ContactoRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactoService {
    private final ContactoRepository contactoRepository;

    @Transactional
    public ContactoResponse enviar(ContactoRequest req) {
        Contacto contacto = Contacto.builder()
                .nombre(req.nombre().trim())
                .correo(req.correo() != null ? req.correo().trim().toLowerCase() : null)
                .comentario(req.comentario().trim())
                .build();
        return ContactoResponse.desde(contactoRepository.save(contacto));
    }

    public List<ContactoResponse> listar() {
        return contactoRepository.findAllByOrderByFechaDesc().stream().map(ContactoResponse::desde).toList();
    }

    @Transactional
    public ContactoResponse marcarLeido(Long id) {
        Contacto contacto = contactoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mensaje no encontrado: " + id));
        contacto.setLeido(true);
        return ContactoResponse.desde(contacto);
    }
}
