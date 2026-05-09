package com.autobots.automanager.servicos;

import java.util.Date;
import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autobots.automanager.entidades.Empresa;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.excecoes.VerificarNuloExecao;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

@Service
public class EmpresaServico {
	private final EmpresaRepositorio empresaRepositorio;
	private final UsuarioRepositorio usuarioRepositorio;

	public EmpresaServico(EmpresaRepositorio empresaRepositorio, UsuarioRepositorio usuarioRepositorio) {
		this.empresaRepositorio = empresaRepositorio;
		this.usuarioRepositorio = usuarioRepositorio;
	}

	@Transactional(readOnly = true)
	public List<Empresa> listar() {
		return empresaRepositorio.findAll();
	}

	@Transactional(readOnly = true)
	public Empresa buscarPorId(Long empresaId) {
		return empresaRepositorio.findById(empresaId)
				.orElseThrow(() -> new VerificarNuloExecao("Empresa com id " + empresaId + " nao foi encontrada."));
	}

	@Transactional
	public Empresa cadastrar(Empresa empresa) {
		empresa.setId(null);
		garantirColecoes(empresa);

		if (empresa.getCadastro() == null) {
			empresa.setCadastro(new Date());
		}

		return empresaRepositorio.save(empresa);
	}

	@Transactional
	public Empresa atualizar(Long empresaId, Empresa atualizacao) {
		Empresa empresa = buscarPorId(empresaId);

		if (textoValido(atualizacao.getRazaoSocial())) {
			empresa.setRazaoSocial(atualizacao.getRazaoSocial());
		}
		if (textoValido(atualizacao.getNomeFantasia())) {
			empresa.setNomeFantasia(atualizacao.getNomeFantasia());
		}
		if (atualizacao.getCadastro() != null) {
			empresa.setCadastro(atualizacao.getCadastro());
		}
		if (atualizacao.getEndereco() != null) {
			empresa.setEndereco(atualizacao.getEndereco());
		}
		if (atualizacao.getTelefones() != null && !atualizacao.getTelefones().isEmpty()) {
			empresa.setTelefones(atualizacao.getTelefones());
		}

		return empresaRepositorio.save(empresa);
	}

	@Transactional
	public void excluir(Long empresaId) {
		Empresa empresa = buscarPorId(empresaId);
		empresaRepositorio.delete(empresa);
	}

	@Transactional
	public Empresa associarUsuario(Long empresaId, Long usuarioId) {
		Empresa empresa = buscarPorId(empresaId);
		Usuario usuario = usuarioRepositorio.findById(usuarioId)
				.orElseThrow(() -> new VerificarNuloExecao("Usuario com id " + usuarioId + " nao foi encontrado."));
		garantirColecoes(empresa);
		empresa.getUsuarios().add(usuario);
		return empresaRepositorio.save(empresa);
	}

	@Transactional
	public Empresa removerUsuario(Long empresaId, Long usuarioId) {
		Empresa empresa = buscarPorId(empresaId);
		garantirColecoes(empresa);
		boolean removido = empresa.getUsuarios().removeIf(usuario -> usuario.getId() != null && usuario.getId().equals(usuarioId));

		if (!removido) {
			throw new VerificarNuloExecao("Usuario com id " + usuarioId + " nao esta associado a empresa " + empresaId + ".");
		}

		return empresaRepositorio.save(empresa);
	}

	private void garantirColecoes(Empresa empresa) {
		if (empresa.getTelefones() == null) {
			empresa.setTelefones(new HashSet<>());
		}
		if (empresa.getUsuarios() == null) {
			empresa.setUsuarios(new HashSet<>());
		}
		if (empresa.getMercadorias() == null) {
			empresa.setMercadorias(new HashSet<>());
		}
		if (empresa.getServicos() == null) {
			empresa.setServicos(new HashSet<>());
		}
		if (empresa.getVendas() == null) {
			empresa.setVendas(new HashSet<>());
		}
	}

	private boolean textoValido(String valor) {
		return valor != null && !valor.trim().isEmpty();
	}
}
