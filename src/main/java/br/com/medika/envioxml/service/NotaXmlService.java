package br.com.medika.envioxml.service;

import java.util.List;

import br.com.medika.envioxml.model.NotaXmlInfo;
import br.com.medika.envioxml.repository.NotaRepository;

public class NotaXmlService {

    public static NotaXmlInfo buscarDadosNota(Integer nuNota) throws Exception {
        return NotaRepository.buscarNotaParaEnvio(nuNota);
    }

    public static List<NotaXmlInfo> buscarNotasPendentes() throws Exception {
        return NotaRepository.buscarNotasPendentesEnvio();
    }
}