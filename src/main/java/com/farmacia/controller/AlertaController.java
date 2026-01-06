package com.farmacia.controller;

import com.farmacia.dto.AlertaEstoqueDTO;
import com.farmacia.dto.AlertaValidadeDTO;
import com.farmacia.service.AlertaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alertas")
@Tag(name = "Alertas", description = "API para alertas de estoque baixo e validade próxima de medicamentos")
public class AlertaController {
    
    @Autowired
    private AlertaService alertaService;
    
    @GetMapping("/estoque-baixo")
    @Operation(
        summary = "Listar medicamentos com estoque baixo", 
        description = "Retorna lista de medicamentos ativos com estoque abaixo do limite configurado. " +
                     "Parâmetro opcional 'quantidadeMinima' define o limite (padrão: 10 unidades). " +
                     "Apenas medicamentos ativos são considerados."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de medicamentos com estoque baixo retornada com sucesso",
                    content = @Content(schema = @Schema(implementation = AlertaEstoqueDTO.class)))
    })
    public ResponseEntity<List<AlertaEstoqueDTO>> buscarEstoqueBaixo(
            @Parameter(description = "Quantidade mínima de estoque para alerta (padrão: 10)", example = "10")
            @RequestParam(required = false) Integer quantidadeMinima) {
        return ResponseEntity.ok(alertaService.buscarMedicamentosEstoqueBaixo(quantidadeMinima));
    }
    
    @GetMapping("/validade-proxima")
    @Operation(
        summary = "Listar medicamentos com validade próxima", 
        description = "Retorna lista de medicamentos ativos que vencem nos próximos X dias. " +
                     "Parâmetro opcional 'dias' define o período (padrão: 30 dias). " +
                     "Apenas medicamentos ativos e com validade futura são considerados."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de medicamentos com validade próxima retornada com sucesso",
                    content = @Content(schema = @Schema(implementation = AlertaValidadeDTO.class)))
    })
    public ResponseEntity<List<AlertaValidadeDTO>> buscarValidadeProxima(
            @Parameter(description = "Número de dias para considerar validade próxima (padrão: 30)", example = "30")
            @RequestParam(required = false) Integer dias) {
        return ResponseEntity.ok(alertaService.buscarMedicamentosValidadeProxima(dias));
    }
}

