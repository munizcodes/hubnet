package com.hubnet.cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "Informe o nome do cliente.")
        @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres.")
        String nome,

        @NotBlank(message = "Informe o documento fictício ou código do cliente.")
        @Size(max = 30, message = "O documento pode ter no máximo 30 caracteres.")
        String documento,

        @NotBlank(message = "Informe o telefone de contato.")
        @Size(max = 30, message = "O telefone pode ter no máximo 30 caracteres.")
        String telefone,

        @NotBlank(message = "Informe o endereço.")
        @Size(max = 200, message = "O endereço pode ter no máximo 200 caracteres.")
        String endereco,

        @NotBlank(message = "Informe o bairro.")
        @Size(max = 80, message = "O bairro pode ter no máximo 80 caracteres.")
        String bairro,

        @NotNull(message = "Selecione um plano.")
        Long planoId,

        @NotNull(message = "Selecione a situação da conexão.")
        SituacaoConexao situacaoConexao
) {
}
