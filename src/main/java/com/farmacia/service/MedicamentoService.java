package com.farmacia.service;

import com.farmacia.dto.MedicamentoDTO;
import com.farmacia.entity.Categoria;
import com.farmacia.entity.Medicamento;
import com.farmacia.repository.CategoriaRepository;
import com.farmacia.repository.MedicamentoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável pelas regras de negócio relacionadas a medicamentos.
 * Gerencia operações CRUD, validações e consultas de medicamentos.
 * 
 * @author Sistema de Farmácia
 * @version 1.0.0
 */
@Service
public class MedicamentoService {
    
    private static final Logger logger = LoggerFactory.getLogger(MedicamentoService.class);
    
    @Autowired
    private MedicamentoRepository medicamentoRepository;
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    /**
     * Lista todos os medicamentos no sistema, incluindo os inativos.
     * 
     * @return Lista de todos os medicamentos (ativos e inativos)
     */
    @Transactional(readOnly = true)
    public List<MedicamentoDTO> listarTodos() {
        logger.debug("Listando todos os medicamentos (incluindo inativos)");
        return medicamentoRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Lista todos os medicamentos, incluindo os inativos.
     * 
     * @return Lista completa de medicamentos
     */
    @Transactional(readOnly = true)
    public List<MedicamentoDTO> listarTodosIncluindoInativos() {
        logger.debug("Listando todos os medicamentos (incluindo inativos)");
        return medicamentoRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Busca um medicamento pelo ID.
     * 
     * @param id ID do medicamento
     * @return DTO do medicamento encontrado
     * @throws RuntimeException se o medicamento não for encontrado
     */
    @Transactional(readOnly = true)
    public MedicamentoDTO buscarPorId(Long id) {
        logger.debug("Buscando medicamento com ID: {}", id);
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Medicamento não encontrado com ID: {}", id);
                    return new RuntimeException("Medicamento não encontrado");
                });
        return toDTO(medicamento);
    }
    
    /**
     * Cria um novo medicamento no sistema.
     * Valida nome único e data de validade futura.
     * 
     * @param dto DTO contendo os dados do medicamento
     * @return DTO do medicamento criado
     * @throws RuntimeException se o nome já existir ou data de validade for passada
     */
    @Transactional
    public MedicamentoDTO criar(MedicamentoDTO dto) {
        logger.info("Criando medicamento: {}", dto.getNome());
        
        if (medicamentoRepository.findByNome(dto.getNome()).isPresent()) {
            logger.error("Tentativa de criar medicamento com nome duplicado: {}", dto.getNome());
            throw new RuntimeException("Já existe um medicamento com o nome: " + dto.getNome());
        }
        
        // Validar data de validade futura
        if (dto.getDataValidade() != null && dto.getDataValidade().isBefore(LocalDate.now())) {
            logger.error("Tentativa de criar medicamento com data de validade passada: {}", dto.getDataValidade());
            throw new RuntimeException("Data de validade deve ser futura");
        }
        
        Medicamento medicamento = toEntity(dto);
        
        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> {
                        logger.error("Categoria não encontrada com ID: {}", dto.getCategoriaId());
                        return new RuntimeException("Categoria não encontrada");
                    });
            medicamento.setCategoria(categoria);
        }
        
        medicamento = medicamentoRepository.save(medicamento);
        logger.info("Medicamento criado com sucesso. ID: {}", medicamento.getId());
        return toDTO(medicamento);
    }
    
    @Transactional
    public MedicamentoDTO atualizar(Long id, MedicamentoDTO dto) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicamento não encontrado"));
        
        // Verificar se o nome já existe em outro medicamento
        medicamentoRepository.findByNome(dto.getNome()).ifPresent(existente -> {
            if (!existente.getId().equals(id)) {
                throw new RuntimeException("Já existe um medicamento com o nome: " + dto.getNome());
            }
        });
        
        // Validar data de validade futura
        if (dto.getDataValidade() != null && dto.getDataValidade().isBefore(LocalDate.now())) {
            throw new RuntimeException("Data de validade deve ser futura");
        }
        
        medicamento.setNome(dto.getNome());
        medicamento.setFabricante(dto.getFabricante());
        medicamento.setPrincipioAtivo(dto.getPrincipioAtivo());
        medicamento.setPreco(dto.getPreco());
        medicamento.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        medicamento.setDataValidade(dto.getDataValidade());
        medicamento.setRequerReceita(dto.getRequerReceita());
        medicamento.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        
        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));
            medicamento.setCategoria(categoria);
        } else {
            medicamento.setCategoria(null);
        }
        
        medicamento = medicamentoRepository.save(medicamento);
        return toDTO(medicamento);
    }
    
    @Transactional
    public void deletar(Long id) {
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicamento não encontrado"));
        
        // Soft delete - marcar como inativo
        medicamento.setAtivo(false);
        medicamentoRepository.save(medicamento);
    }
    
    /**
     * Atualiza o status (ativo/inativo) de um medicamento.
     * 
     * @param id ID do medicamento
     * @param ativo Novo status do medicamento
     * @return DTO do medicamento atualizado
     */
    @Transactional
    public MedicamentoDTO atualizarStatus(Long id, Boolean ativo) {
        logger.info("Atualizando status do medicamento ID: {} para: {}", id, ativo);
        Medicamento medicamento = medicamentoRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Medicamento não encontrado com ID: {}", id);
                    return new RuntimeException("Medicamento não encontrado");
                });
        
        medicamento.setAtivo(ativo);
        medicamento = medicamentoRepository.save(medicamento);
        logger.info("Status do medicamento atualizado. ID: {}, Ativo: {}", id, ativo);
        return toDTO(medicamento);
    }
    
    /**
     * Reativa um medicamento que estava inativo.
     * 
     * @param id ID do medicamento a ser ativado
     * @return DTO do medicamento ativado
     */
    @Transactional
    public MedicamentoDTO ativar(Long id) {
        return atualizarStatus(id, true);
    }
    
    @Transactional(readOnly = true)
    public List<MedicamentoDTO> buscarPorNome(String nome) {
        return medicamentoRepository.findByNomeContaining(nome).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<MedicamentoDTO> buscarEstoqueBaixo(Integer quantidadeMinima) {
        return medicamentoRepository.findEstoqueBaixoAtivos(quantidadeMinima).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<MedicamentoDTO> buscarMedicamentosVencidos() {
        return medicamentoRepository.findMedicamentosVencidosAtivos(LocalDate.now()).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    private MedicamentoDTO toDTO(Medicamento medicamento) {
        MedicamentoDTO dto = new MedicamentoDTO();
        dto.setId(medicamento.getId());
        dto.setNome(medicamento.getNome());
        dto.setFabricante(medicamento.getFabricante());
        dto.setPrincipioAtivo(medicamento.getPrincipioAtivo());
        dto.setPreco(medicamento.getPreco());
        dto.setQuantidadeEstoque(medicamento.getQuantidadeEstoque());
        dto.setDataValidade(medicamento.getDataValidade());
        dto.setRequerReceita(medicamento.getRequerReceita());
        dto.setAtivo(medicamento.getAtivo());
        dto.setCategoriaId(medicamento.getCategoria() != null ? medicamento.getCategoria().getId() : null);
        return dto;
    }
    
    private Medicamento toEntity(MedicamentoDTO dto) {
        Medicamento medicamento = new Medicamento();
        medicamento.setNome(dto.getNome());
        medicamento.setFabricante(dto.getFabricante());
        medicamento.setPrincipioAtivo(dto.getPrincipioAtivo());
        medicamento.setPreco(dto.getPreco());
        medicamento.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        medicamento.setDataValidade(dto.getDataValidade());
        medicamento.setRequerReceita(dto.getRequerReceita());
        medicamento.setAtivo(dto.getAtivo() != null ? dto.getAtivo() : true);
        return medicamento;
    }
}

