package com.farmacia.service;

import com.farmacia.dto.EstoqueAtualDTO;
import com.farmacia.dto.HistoricoEstoqueDTO;
import com.farmacia.dto.MovimentacaoEstoqueDTO;
import com.farmacia.entity.Medicamento;
import com.farmacia.entity.MovimentacaoEstoque;
import com.farmacia.repository.MedicamentoRepository;
import com.farmacia.repository.MovimentacaoEstoqueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EstoqueService {
    
    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoRepository;
    
    @Autowired
    private MedicamentoRepository medicamentoRepository;
    
    @Transactional
    public MovimentacaoEstoqueDTO registrarEntrada(MovimentacaoEstoqueDTO dto) {
        Medicamento medicamento = medicamentoRepository.findById(dto.getMedicamentoId())
                .orElseThrow(() -> new RuntimeException("Medicamento não encontrado"));
        
        // Tipo é definido automaticamente pelo endpoint, ignora qualquer valor enviado
        
        Integer estoqueAnterior = medicamento.getQuantidadeEstoque();
        Integer novoEstoque = estoqueAnterior + dto.getQuantidade();
        
        // Validar que estoque não fica negativo (proteção adicional)
        if (novoEstoque < 0) {
            throw new RuntimeException("Operação resultaria em estoque negativo");
        }
        
        // Criar e salvar movimentação primeiro
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setMedicamento(medicamento);
        movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.ENTRADA);
        movimentacao.setQuantidade(dto.getQuantidade());
        movimentacao.setDataMovimentacao(LocalDateTime.now());
        movimentacao.setObservacao(dto.getObservacao());
        
        movimentacao = movimentacaoRepository.save(movimentacao);
        
        // Atualizar estoque após registrar movimentação (auditável)
        medicamento.setQuantidadeEstoque(novoEstoque);
        medicamentoRepository.save(medicamento);
        
        // Validar estoque final (proteção adicional)
        if (medicamento.getQuantidadeEstoque() < 0) {
            throw new RuntimeException("Erro: Estoque ficou negativo após operação");
        }
        
        MovimentacaoEstoqueDTO resultado = toDTO(movimentacao);
        resultado.setEstoqueAnterior(estoqueAnterior);
        resultado.setEstoqueAtual(medicamento.getQuantidadeEstoque());
        
        return resultado;
    }
    
    @Transactional
    public MovimentacaoEstoqueDTO registrarSaida(MovimentacaoEstoqueDTO dto) {
        Medicamento medicamento = medicamentoRepository.findById(dto.getMedicamentoId())
                .orElseThrow(() -> new RuntimeException("Medicamento não encontrado"));
        
        // Tipo é definido automaticamente pelo endpoint, ignora qualquer valor enviado
        
        Integer estoqueAnterior = medicamento.getQuantidadeEstoque();
        
        // Validação: Estoque nunca pode ficar negativo
        if (estoqueAnterior < dto.getQuantidade()) {
            throw new RuntimeException("Estoque insuficiente. Disponível: " + estoqueAnterior + ", Solicitado: " + dto.getQuantidade());
        }
        
        Integer novoEstoque = estoqueAnterior - dto.getQuantidade();
        
        // Validação adicional: Garantir que novo estoque não seja negativo
        if (novoEstoque < 0) {
            throw new RuntimeException("Operação resultaria em estoque negativo. Disponível: " + estoqueAnterior + ", Solicitado: " + dto.getQuantidade());
        }
        
        // Criar e salvar movimentação primeiro (auditável)
        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setMedicamento(medicamento);
        movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.SAIDA);
        movimentacao.setQuantidade(dto.getQuantidade());
        movimentacao.setDataMovimentacao(LocalDateTime.now());
        movimentacao.setObservacao(dto.getObservacao());
        
        movimentacao = movimentacaoRepository.save(movimentacao);
        
        // Atualizar estoque após registrar movimentação
        medicamento.setQuantidadeEstoque(novoEstoque);
        medicamentoRepository.save(medicamento);
        
        // Validação final: Garantir que estoque não ficou negativo
        if (medicamento.getQuantidadeEstoque() < 0) {
            throw new RuntimeException("Erro: Estoque ficou negativo após operação. Operação revertida.");
        }
        
        MovimentacaoEstoqueDTO resultado = toDTO(movimentacao);
        resultado.setEstoqueAnterior(estoqueAnterior);
        resultado.setEstoqueAtual(medicamento.getQuantidadeEstoque());
        
        return resultado;
    }
    
    @Transactional(readOnly = true)
    public List<HistoricoEstoqueDTO> consultarHistorico(Long medicamentoId) {
        return movimentacaoRepository.findHistoricoPorMedicamento(medicamentoId).stream()
                .map(this::toHistoricoDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public EstoqueAtualDTO consultarEstoqueAtual(Long medicamentoId) {
        Medicamento medicamento = medicamentoRepository.findById(medicamentoId)
                .orElseThrow(() -> new RuntimeException("Medicamento não encontrado"));
        
        EstoqueAtualDTO dto = new EstoqueAtualDTO();
        dto.setMedicamentoId(medicamento.getId());
        dto.setEstoqueAtual(medicamento.getQuantidadeEstoque());
        
        MovimentacaoEstoque ultimaMovimentacao = movimentacaoRepository
                .findHistoricoPorMedicamento(medicamentoId)
                .stream()
                .findFirst()
                .orElse(null);
        
        if (ultimaMovimentacao != null) {
            dto.setDataMovimentacao(ultimaMovimentacao.getDataMovimentacao());
            dto.setTipo(ultimaMovimentacao.getTipo());
        }
        
        return dto;
    }
    
    private HistoricoEstoqueDTO toHistoricoDTO(MovimentacaoEstoque movimentacao) {
        HistoricoEstoqueDTO dto = new HistoricoEstoqueDTO();
        dto.setMedicamentoId(movimentacao.getMedicamento().getId());
        dto.setTipo(movimentacao.getTipo());
        dto.setQuantidade(movimentacao.getQuantidade());
        dto.setDataMovimentacao(movimentacao.getDataMovimentacao());
        dto.setObservacao(movimentacao.getObservacao());
        return dto;
    }
    
    private MovimentacaoEstoqueDTO toDTO(MovimentacaoEstoque movimentacao) {
        MovimentacaoEstoqueDTO dto = new MovimentacaoEstoqueDTO();
        dto.setId(movimentacao.getId());
        dto.setMedicamentoId(movimentacao.getMedicamento().getId());
        dto.setTipo(movimentacao.getTipo());
        dto.setQuantidade(movimentacao.getQuantidade());
        dto.setDataMovimentacao(movimentacao.getDataMovimentacao());
        dto.setObservacao(movimentacao.getObservacao());
        return dto;
    }
}

