package com.farmacia.service;

import com.farmacia.dto.AlertaEstoqueDTO;
import com.farmacia.dto.AlertaValidadeDTO;
import com.farmacia.entity.Medicamento;
import com.farmacia.repository.MedicamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertaService {
    
    @Autowired
    private MedicamentoRepository medicamentoRepository;
    
    // Valor padrão para estoque baixo (pode ser configurável)
    private static final Integer QUANTIDADE_MINIMA_PADRAO = 10;
    
    // Valor padrão para dias até validade próxima (pode ser configurável)
    private static final Integer DIAS_VALIDADE_PROXIMA_PADRAO = 30;
    
    @Transactional(readOnly = true)
    public List<AlertaEstoqueDTO> buscarMedicamentosEstoqueBaixo(Integer quantidadeMinima) {
        // Se não informado, usa o padrão
        Integer limite = quantidadeMinima != null ? quantidadeMinima : QUANTIDADE_MINIMA_PADRAO;
        
        List<Medicamento> medicamentos = medicamentoRepository.findEstoqueBaixoOrdenado(limite);
        
        return medicamentos.stream()
                .map(m -> {
                    AlertaEstoqueDTO dto = new AlertaEstoqueDTO();
                    dto.setMedicamentoId(m.getId());
                    dto.setNome(m.getNome());
                    dto.setQuantidadeEstoque(m.getQuantidadeEstoque());
                    dto.setQuantidadeMinima(limite);
                    dto.setPreco(m.getPreco());
                    dto.setCategoria(m.getCategoria() != null ? m.getCategoria().getNome() : null);
                    return dto;
                })
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<AlertaValidadeDTO> buscarMedicamentosValidadeProxima(Integer dias) {
        // Se não informado, usa o padrão
        Integer diasLimite = dias != null ? dias : DIAS_VALIDADE_PROXIMA_PADRAO;
        
        LocalDate hoje = LocalDate.now();
        LocalDate dataLimite = hoje.plusDays(diasLimite);
        
        List<Medicamento> medicamentos = medicamentoRepository.findMedicamentosValidadeProxima(hoje, dataLimite);
        
        return medicamentos.stream()
                .map(m -> {
                    AlertaValidadeDTO dto = new AlertaValidadeDTO();
                    dto.setMedicamentoId(m.getId());
                    dto.setNome(m.getNome());
                    dto.setDataValidade(m.getDataValidade());
                    
                    // Calcular dias até vencimento
                    if (m.getDataValidade() != null) {
                        long diasAteVencimento = ChronoUnit.DAYS.between(hoje, m.getDataValidade());
                        dto.setDiasAteVencimento((int) diasAteVencimento);
                    }
                    
                    dto.setQuantidadeEstoque(m.getQuantidadeEstoque());
                    dto.setPreco(m.getPreco());
                    dto.setCategoria(m.getCategoria() != null ? m.getCategoria().getNome() : null);
                    return dto;
                })
                .collect(Collectors.toList());
    }
}

