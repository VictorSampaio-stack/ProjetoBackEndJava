package com.farmacia.service;

import com.farmacia.dto.ItemVendaDTO;
import com.farmacia.dto.VendaCriadaDTO;
import com.farmacia.dto.VendaListagemDTO;
import com.farmacia.dto.VendaDTO;
import com.farmacia.entity.Cliente;
import com.farmacia.entity.ItemVenda;
import com.farmacia.entity.Medicamento;
import com.farmacia.entity.MovimentacaoEstoque;
import com.farmacia.entity.Venda;
import com.farmacia.repository.ClienteRepository;
import com.farmacia.repository.MedicamentoRepository;
import com.farmacia.repository.MovimentacaoEstoqueRepository;
import com.farmacia.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VendaService {
    
    @Autowired
    private VendaRepository vendaRepository;
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private MedicamentoRepository medicamentoRepository;
    
    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    
    @Transactional(readOnly = true)
    public List<VendaListagemDTO> listarTodas() {
        return vendaRepository.findAll().stream()
                .map(this::toListagemDTO)
                .collect(Collectors.toList());
    }
    
    private VendaListagemDTO toListagemDTO(Venda venda) {
        VendaListagemDTO dto = new VendaListagemDTO();
        dto.setId(venda.getId());
        dto.setClienteId(venda.getCliente().getId());
        dto.setValorTotal(venda.getValorTotal());
        dto.setItens(venda.getItens().stream()
                .map(this::toItemDTO)
                .collect(Collectors.toList()));
        return dto;
    }
    
    @Transactional(readOnly = true)
    public VendaDTO buscarPorId(Long id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada"));
        return toDTO(venda);
    }
    
    @Transactional
    public VendaCriadaDTO criar(VendaDTO dto) {
        // Validar que venda tem pelo menos um item
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new RuntimeException("Venda deve conter pelo menos um item");
        }
        
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
        
        // Validar que cliente tem mais de 18 anos
        java.time.LocalDate hoje = java.time.LocalDate.now();
        java.time.Period periodo = java.time.Period.between(cliente.getDataNascimento(), hoje);
        if (periodo.getYears() < 18) {
            throw new RuntimeException("Cliente deve ter mais de 18 anos para realizar compras. Idade atual: " + periodo.getYears() + " anos");
        }
        
        Venda venda = new Venda();
        venda.setCliente(cliente);
        venda.setDataVenda(LocalDateTime.now());
        
        // Valor total será calculado no backend, ignora qualquer valor enviado
        // Definir como ZERO temporariamente para passar na validação @NotNull
        BigDecimal valorTotal = BigDecimal.ZERO;
        venda.setValorTotal(valorTotal);
        
        // Salvar venda primeiro para ter ID
        venda = vendaRepository.save(venda);
        
        for (ItemVendaDTO itemDTO : dto.getItens()) {
            Medicamento medicamento = medicamentoRepository.findById(itemDTO.getMedicamentoId())
                    .orElseThrow(() -> new RuntimeException("Medicamento não encontrado"));
            
            // Validar medicamento ativo
            if (medicamento.getAtivo() == null || !medicamento.getAtivo()) {
                throw new RuntimeException("Não é possível vender medicamento inativo: " + medicamento.getNome());
            }
            
            // Validar medicamento não vencido
            if (medicamento.getDataValidade() != null && medicamento.getDataValidade().isBefore(java.time.LocalDate.now())) {
                throw new RuntimeException("Não é possível vender medicamento vencido: " + medicamento.getNome() + 
                        " (Validade: " + medicamento.getDataValidade() + ")");
            }
            
            // Preço unitário e subtotal são calculados automaticamente pelo backend
            // Ignora qualquer valor enviado no request
            BigDecimal precoUnitario = medicamento.getPreco();
            BigDecimal subtotal = precoUnitario.multiply(BigDecimal.valueOf(itemDTO.getQuantidade()));
            
            Integer estoqueAnterior = medicamento.getQuantidadeEstoque();
            
            // Validação: Estoque nunca pode ficar negativo
            if (estoqueAnterior < itemDTO.getQuantidade()) {
                throw new RuntimeException("Estoque insuficiente para o medicamento: " + medicamento.getNome() + 
                        ". Disponível: " + estoqueAnterior + ", Solicitado: " + itemDTO.getQuantidade());
            }
            
            Integer novoEstoque = estoqueAnterior - itemDTO.getQuantidade();
            
            // Validação adicional: Garantir que novo estoque não seja negativo
            if (novoEstoque < 0) {
                throw new RuntimeException("Operação resultaria em estoque negativo para o medicamento: " + medicamento.getNome());
            }
            
            ItemVenda item = new ItemVenda();
            item.setVenda(venda);
            item.setMedicamento(medicamento);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(precoUnitario);
            item.setSubtotal(subtotal);
            
            venda.getItens().add(item);
            valorTotal = valorTotal.add(item.getSubtotal());
            
            // Atualizar estoque
            medicamento.setQuantidadeEstoque(novoEstoque);
            medicamentoRepository.save(medicamento);
            
            // Validação final: Garantir que estoque não ficou negativo
            if (medicamento.getQuantidadeEstoque() < 0) {
                throw new RuntimeException("Erro: Estoque ficou negativo após operação. Operação revertida.");
            }
            
            // Registrar movimentação de estoque
            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
            movimentacao.setMedicamento(medicamento);
            movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.VENDA);
            movimentacao.setQuantidade(itemDTO.getQuantidade());
            movimentacao.setDataMovimentacao(LocalDateTime.now());
            movimentacao.setObservacao("Venda ID: " + venda.getId());
            movimentacaoEstoqueRepository.save(movimentacao);
        }
        
        venda.setValorTotal(valorTotal);
        venda = vendaRepository.save(venda);
        
        return toVendaCriadaDTO(venda);
    }
    
    private VendaCriadaDTO toVendaCriadaDTO(Venda venda) {
        VendaCriadaDTO dto = new VendaCriadaDTO();
        dto.setId(venda.getId());
        dto.setClienteId(venda.getCliente().getId());
        dto.setValorTotal(venda.getValorTotal());
        dto.setItens(venda.getItens().stream()
                .map(this::toItemDTO)
                .collect(Collectors.toList()));
        return dto;
    }
    
    @Transactional(readOnly = true)
    public List<VendaDTO> buscarPorCliente(Long clienteId) {
        return vendaRepository.findByClienteId(clienteId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public VendaDTO atualizar(Long id, VendaDTO dto) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada"));
        
        // Validar que venda tem pelo menos um item
        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new RuntimeException("Venda deve conter pelo menos um item");
        }
        
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
        
        // Validar que cliente tem mais de 18 anos
        java.time.LocalDate hoje = java.time.LocalDate.now();
        java.time.Period periodo = java.time.Period.between(cliente.getDataNascimento(), hoje);
        if (periodo.getYears() < 18) {
            throw new RuntimeException("Cliente deve ter mais de 18 anos para realizar compras. Idade atual: " + periodo.getYears() + " anos");
        }
        
        // Reverter estoque dos itens antigos (adicionar de volta ao estoque)
        for (ItemVenda itemAntigo : venda.getItens()) {
            Medicamento medicamento = itemAntigo.getMedicamento();
            Integer estoqueAtual = medicamento.getQuantidadeEstoque();
            Integer novoEstoque = estoqueAtual + itemAntigo.getQuantidade();
            
            medicamento.setQuantidadeEstoque(novoEstoque);
            medicamentoRepository.save(medicamento);
            
            // Registrar movimentação de estoque para reverter
            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
            movimentacao.setMedicamento(medicamento);
            movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.ENTRADA);
            movimentacao.setQuantidade(itemAntigo.getQuantidade());
            movimentacao.setDataMovimentacao(LocalDateTime.now());
            movimentacao.setObservacao("Reversão de venda ID: " + venda.getId());
            movimentacaoEstoqueRepository.save(movimentacao);
        }
        
        // Limpar itens antigos
        venda.getItens().clear();
        
        // Atualizar cliente
        venda.setCliente(cliente);
        
        // Valor total será calculado no backend, ignora qualquer valor enviado
        BigDecimal valorTotal = BigDecimal.ZERO;
        
        // Processar novos itens
        for (ItemVendaDTO itemDTO : dto.getItens()) {
            Medicamento medicamento = medicamentoRepository.findById(itemDTO.getMedicamentoId())
                    .orElseThrow(() -> new RuntimeException("Medicamento não encontrado"));
            
            // Validar medicamento ativo
            if (medicamento.getAtivo() == null || !medicamento.getAtivo()) {
                throw new RuntimeException("Não é possível vender medicamento inativo: " + medicamento.getNome());
            }
            
            // Validar medicamento não vencido
            if (medicamento.getDataValidade() != null && medicamento.getDataValidade().isBefore(java.time.LocalDate.now())) {
                throw new RuntimeException("Não é possível vender medicamento vencido: " + medicamento.getNome() + 
                        " (Validade: " + medicamento.getDataValidade() + ")");
            }
            
            // Preço unitário e subtotal são calculados automaticamente pelo backend
            // Ignora qualquer valor enviado no request
            BigDecimal precoUnitario = medicamento.getPreco();
            BigDecimal subtotal = precoUnitario.multiply(BigDecimal.valueOf(itemDTO.getQuantidade()));
            
            Integer estoqueAnterior = medicamento.getQuantidadeEstoque();
            
            // Validação: Estoque nunca pode ficar negativo
            if (estoqueAnterior < itemDTO.getQuantidade()) {
                throw new RuntimeException("Estoque insuficiente para o medicamento: " + medicamento.getNome() + 
                        ". Disponível: " + estoqueAnterior + ", Solicitado: " + itemDTO.getQuantidade());
            }
            
            Integer novoEstoque = estoqueAnterior - itemDTO.getQuantidade();
            
            // Validação adicional: Garantir que novo estoque não seja negativo
            if (novoEstoque < 0) {
                throw new RuntimeException("Operação resultaria em estoque negativo para o medicamento: " + medicamento.getNome());
            }
            
            ItemVenda item = new ItemVenda();
            item.setVenda(venda);
            item.setMedicamento(medicamento);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setPrecoUnitario(precoUnitario);
            item.setSubtotal(subtotal);
            
            venda.getItens().add(item);
            valorTotal = valorTotal.add(item.getSubtotal());
            
            // Atualizar estoque
            medicamento.setQuantidadeEstoque(novoEstoque);
            medicamentoRepository.save(medicamento);
            
            // Validação final: Garantir que estoque não ficou negativo
            if (medicamento.getQuantidadeEstoque() < 0) {
                throw new RuntimeException("Erro: Estoque ficou negativo após operação. Operação revertida.");
            }
            
            // Registrar movimentação de estoque
            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
            movimentacao.setMedicamento(medicamento);
            movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.VENDA);
            movimentacao.setQuantidade(itemDTO.getQuantidade());
            movimentacao.setDataMovimentacao(LocalDateTime.now());
            movimentacao.setObservacao("Venda ID: " + venda.getId());
            movimentacaoEstoqueRepository.save(movimentacao);
        }
        
        venda.setValorTotal(valorTotal);
        venda = vendaRepository.save(venda);
        
        return toDTO(venda);
    }
    
    @Transactional
    public void deletar(Long id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada"));
        
        // Reverter estoque de todos os itens (adicionar de volta ao estoque)
        for (ItemVenda item : venda.getItens()) {
            Medicamento medicamento = item.getMedicamento();
            Integer estoqueAtual = medicamento.getQuantidadeEstoque();
            Integer novoEstoque = estoqueAtual + item.getQuantidade();
            
            medicamento.setQuantidadeEstoque(novoEstoque);
            medicamentoRepository.save(medicamento);
            
            // Registrar movimentação de estoque para reverter
            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
            movimentacao.setMedicamento(medicamento);
            movimentacao.setTipo(MovimentacaoEstoque.TipoMovimentacao.ENTRADA);
            movimentacao.setQuantidade(item.getQuantidade());
            movimentacao.setDataMovimentacao(LocalDateTime.now());
            movimentacao.setObservacao("Cancelamento de venda ID: " + venda.getId());
            movimentacaoEstoqueRepository.save(movimentacao);
        }
        
        // Deletar a venda (cascade vai deletar os itens automaticamente)
        vendaRepository.delete(venda);
    }
    
    private VendaDTO toDTO(Venda venda) {
        VendaDTO dto = new VendaDTO();
        dto.setId(venda.getId());
        dto.setClienteId(venda.getCliente().getId());
        dto.setDataVenda(venda.getDataVenda());
        dto.setValorTotal(venda.getValorTotal());
        dto.setItens(venda.getItens().stream()
                .map(this::toItemDTO)
                .collect(Collectors.toList()));
        return dto;
    }
    
    private ItemVendaDTO toItemDTO(ItemVenda item) {
        ItemVendaDTO dto = new ItemVendaDTO();
        dto.setId(item.getId());
        dto.setMedicamentoId(item.getMedicamento().getId());
        dto.setQuantidade(item.getQuantidade());
        dto.setPrecoUnitario(item.getPrecoUnitario());
        dto.setSubtotal(item.getSubtotal());
        return dto;
    }
}

