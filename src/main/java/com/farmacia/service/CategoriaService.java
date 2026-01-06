package com.farmacia.service;

import com.farmacia.dto.CategoriaDTO;
import com.farmacia.entity.Categoria;
import com.farmacia.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoriaService {
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarTodas() {
        return categoriaRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public CategoriaDTO buscarPorId(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        return toDTO(categoria);
    }
    
    @Transactional
    public CategoriaDTO criar(CategoriaDTO dto) {
        if (categoriaRepository.existsByNome(dto.getNome())) {
            throw new RuntimeException("Já existe uma categoria com o nome: " + dto.getNome());
        }
        
        Categoria categoria = toEntity(dto);
        categoria = categoriaRepository.save(categoria);
        return toDTO(categoria);
    }
    
    @Transactional
    public void deletar(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        
        if (!categoria.getMedicamentos().isEmpty()) {
            throw new RuntimeException("Não é possível excluir a categoria pois ela possui medicamentos vinculados");
        }
        
        categoriaRepository.deleteById(id);
    }
    
    @Transactional
    public CategoriaDTO atualizar(Long id, CategoriaDTO dto) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
        
        // Verificar se o nome já existe em outra categoria
        if (categoriaRepository.existsByNomeAndIdNot(dto.getNome(), id)) {
            throw new RuntimeException("Já existe uma categoria com o nome: " + dto.getNome());
        }
        
        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        categoria.setAtivo(dto.getAtivo());
        
        categoria = categoriaRepository.save(categoria);
        return toDTO(categoria);
    }
    
    private CategoriaDTO toDTO(Categoria categoria) {
        CategoriaDTO dto = new CategoriaDTO();
        dto.setId(categoria.getId());
        dto.setNome(categoria.getNome());
        dto.setDescricao(categoria.getDescricao());
        dto.setAtivo(categoria.getAtivo());
        return dto;
    }
    
    private Categoria toEntity(CategoriaDTO dto) {
        Categoria categoria = new Categoria();
        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        categoria.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        return categoria;
    }
}

