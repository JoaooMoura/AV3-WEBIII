package com.autobots.automanager.servicos;

import java.util.Date;
import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autobots.automanager.entidades.Credencial;
import com.autobots.automanager.entidades.CredencialCodigoBarra;
import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.excecoes.VerificarNuloExecao;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

@Service
public class UsuarioServico {
	private final UsuarioRepositorio usuarioRepositorio;

	public UsuarioServico(UsuarioRepositorio usuarioRepositorio) {
		this.usuarioRepositorio = usuarioRepositorio;
	}

	@Transactional(readOnly = true)
	public List<Usuario> listar() {
		return usuarioRepositorio.findAll();
	}

	@Transactional(readOnly = true)
	public Usuario buscarPorId(Long usuarioId) {
		return usuarioRepositorio.findById(usuarioId)
				.orElseThrow(() -> new VerificarNuloExecao("Usuario com id " + usuarioId + " nao foi encontrado."));
	}

	@Transactional
	public Usuario cadastrar(Usuario usuario) {
		usuario.setId(null);
		garantirColecoes(usuario);
		return usuarioRepositorio.save(usuario);
	}

	@Transactional
	public Usuario atualizar(Long usuarioId, Usuario atualizacao) {
		Usuario usuario = buscarPorId(usuarioId);

		if (textoValido(atualizacao.getNome())) {
			usuario.setNome(atualizacao.getNome());
		}
		if (textoValido(atualizacao.getNomeSocial())) {
			usuario.setNomeSocial(atualizacao.getNomeSocial());
		}
		if (atualizacao.getPerfis() != null && !atualizacao.getPerfis().isEmpty()) {
			usuario.setPerfis(atualizacao.getPerfis());
		}
		if (atualizacao.getEndereco() != null) {
			usuario.setEndereco(atualizacao.getEndereco());
		}
		if (atualizacao.getTelefones() != null && !atualizacao.getTelefones().isEmpty()) {
			usuario.setTelefones(atualizacao.getTelefones());
		}
		if (atualizacao.getDocumentos() != null && !atualizacao.getDocumentos().isEmpty()) {
			usuario.setDocumentos(atualizacao.getDocumentos());
		}
		if (atualizacao.getEmails() != null && !atualizacao.getEmails().isEmpty()) {
			usuario.setEmails(atualizacao.getEmails());
		}

		return usuarioRepositorio.save(usuario);
	}

	@Transactional
	public void excluir(Long usuarioId) {
		Usuario usuario = buscarPorId(usuarioId);
		usuarioRepositorio.delete(usuario);
	}

	@Transactional(readOnly = true)
	public Credencial buscarCredencial(Long usuarioId, Long credencialId) {
		Usuario usuario = buscarPorId(usuarioId);
		garantirColecoes(usuario);

		return usuario.getCredenciais().stream()
				.filter(credencial -> credencial.getId() != null && credencial.getId().equals(credencialId))
				.findFirst()
				.orElseThrow(() -> new VerificarNuloExecao(
						"Credencial com id " + credencialId + " nao foi encontrada para o usuario " + usuarioId + "."));
	}

	@Transactional(readOnly = true)
	public List<Credencial> listarCredenciais(Long usuarioId) {
		Usuario usuario = buscarPorId(usuarioId);
		garantirColecoes(usuario);
		return usuario.getCredenciais().stream().toList();
	}

	@Transactional
	public CredencialUsuarioSenha cadastrarCredencialUsuarioSenha(Long usuarioId, CredencialUsuarioSenha credencial) {
		Usuario usuario = buscarPorId(usuarioId);
		garantirColecoes(usuario);
		prepararCredencial(credencial);
		usuario.getCredenciais().add(credencial);
		usuarioRepositorio.save(usuario);
		return credencial;
	}

	@Transactional
	public CredencialCodigoBarra cadastrarCredencialCodigoBarra(Long usuarioId, CredencialCodigoBarra credencial) {
		Usuario usuario = buscarPorId(usuarioId);
		garantirColecoes(usuario);
		prepararCredencial(credencial);
		usuario.getCredenciais().add(credencial);
		usuarioRepositorio.save(usuario);
		return credencial;
	}

	@Transactional
	public CredencialUsuarioSenha atualizarCredencialUsuarioSenha(Long usuarioId, Long credencialId, CredencialUsuarioSenha atualizacao) {
		Credencial credencial = buscarCredencial(usuarioId, credencialId);

		if (!(credencial instanceof CredencialUsuarioSenha)) {
			throw new IllegalArgumentException("A credencial informada nao e do tipo usuario e senha.");
		}

		CredencialUsuarioSenha usuarioSenha = (CredencialUsuarioSenha) credencial;
		atualizarDadosCredencial(usuarioSenha, atualizacao);

		if (textoValido(atualizacao.getNomeUsuario())) {
			usuarioSenha.setNomeUsuario(atualizacao.getNomeUsuario());
		}
		if (textoValido(atualizacao.getSenha())) {
			usuarioSenha.setSenha(atualizacao.getSenha());
		}

		usuarioRepositorio.save(buscarPorId(usuarioId));
		return usuarioSenha;
	}

	@Transactional
	public CredencialCodigoBarra atualizarCredencialCodigoBarra(Long usuarioId, Long credencialId, CredencialCodigoBarra atualizacao) {
		Credencial credencial = buscarCredencial(usuarioId, credencialId);

		if (!(credencial instanceof CredencialCodigoBarra)) {
			throw new IllegalArgumentException("A credencial informada nao e do tipo codigo de barra.");
		}

		CredencialCodigoBarra codigoBarra = (CredencialCodigoBarra) credencial;
		atualizarDadosCredencial(codigoBarra, atualizacao);
		codigoBarra.setCodigo(atualizacao.getCodigo());
		usuarioRepositorio.save(buscarPorId(usuarioId));
		return codigoBarra;
	}

	@Transactional
	public void excluirCredencial(Long usuarioId, Long credencialId) {
		Usuario usuario = buscarPorId(usuarioId);
		garantirColecoes(usuario);
		boolean removido = usuario.getCredenciais()
				.removeIf(credencial -> credencial.getId() != null && credencial.getId().equals(credencialId));

		if (!removido) {
			throw new VerificarNuloExecao(
					"Credencial com id " + credencialId + " nao foi encontrada para o usuario " + usuarioId + ".");
		}

		usuarioRepositorio.save(usuario);
	}

	private void prepararCredencial(Credencial credencial) {
		credencial.setId(null);

		if (credencial.getCriacao() == null) {
			credencial.setCriacao(new Date());
		}
	}

	private void atualizarDadosCredencial(Credencial credencial, Credencial atualizacao) {
		if (atualizacao.getCriacao() != null) {
			credencial.setCriacao(atualizacao.getCriacao());
		}
		if (atualizacao.getUltimoAcesso() != null) {
			credencial.setUltimoAcesso(atualizacao.getUltimoAcesso());
		}
		credencial.setInativo(atualizacao.isInativo());
	}

	private void garantirColecoes(Usuario usuario) {
		if (usuario.getPerfis() == null) {
			usuario.setPerfis(new HashSet<>());
		}
		if (usuario.getTelefones() == null) {
			usuario.setTelefones(new HashSet<>());
		}
		if (usuario.getDocumentos() == null) {
			usuario.setDocumentos(new HashSet<>());
		}
		if (usuario.getEmails() == null) {
			usuario.setEmails(new HashSet<>());
		}
		if (usuario.getCredenciais() == null) {
			usuario.setCredenciais(new HashSet<>());
		}
		if (usuario.getMercadorias() == null) {
			usuario.setMercadorias(new HashSet<>());
		}
		if (usuario.getVendas() == null) {
			usuario.setVendas(new HashSet<>());
		}
		if (usuario.getVeiculos() == null) {
			usuario.setVeiculos(new HashSet<>());
		}
	}

	private boolean textoValido(String valor) {
		return valor != null && !valor.trim().isEmpty();
	}
}
