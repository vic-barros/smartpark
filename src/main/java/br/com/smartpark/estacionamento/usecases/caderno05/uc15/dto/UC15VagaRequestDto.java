package br.com.smartpark.estacionamento.usecases.caderno05.uc15.dto;

// vagaId preenchido atribui a vaga; vagaId nulo retira a atribuição
public record UC15VagaRequestDto(
        Integer vagaId
) {
}