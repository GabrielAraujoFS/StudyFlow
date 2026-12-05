package com.studyflow.service;

import com.studyflow.dto.Dtos.HistoricoResponse;
import com.studyflow.exception.RegraNegocioException;
import com.studyflow.model.RegistroOperacao;
import com.studyflow.model.Usuario;
import com.studyflow.repository.RegistroOperacaoRepository;
import com.studyflow.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class AuditoriaService {
    private final RegistroOperacaoRepository logs;
    private final UsuarioRepository usuarios;

    public AuditoriaService(RegistroOperacaoRepository logs, UsuarioRepository usuarios) {
        this.logs = logs; this.usuarios = usuarios;
    }

    /** Invocado na mesma transação da alteração, para evitar logs de operações revertidas. */
    public void registrar(Long usuarioId, String acao, String entidade, Long registroId, String descricao) {
        RegistroOperacao log = new RegistroOperacao();
        log.setUsuario(usuarios.getReferenceById(usuarioId));
        log.setAcao(acao);
        log.setEntidade(entidade);
        log.setRegistroId(registroId);
        log.setDescricao(descricao.length() > 300 ? descricao.substring(0, 300) : descricao);
        logs.save(log);
    }

    @Transactional(readOnly = true)
    public List<HistoricoResponse> consultar(Long usuarioId, String busca, String acao,
                                             LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && inicio.isAfter(fim))
            throw new RegraNegocioException("A data inicial não pode ser posterior à data final.");
        return logs.consultar(usuarioId, busca == null || busca.isBlank() ? null : busca.trim(),
                acao == null || acao.isBlank() ? null : acao,
                inicio == null ? null : inicio.atStartOfDay(),
                fim == null ? null : fim.plusDays(1).atStartOfDay(), PageRequest.of(0, 500))
                .stream().map(HistoricoResponse::de).toList();
    }
}
