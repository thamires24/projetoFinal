package org.serratec.backend.DTO;

import java.util.HashSet;
import java.util.Set;

import org.serratec.backend.entity.Aluno;
import org.serratec.backend.entity.Turma;

public class AlunoResponseDTO {

    private Long id;
    private String nome;
    private String codMatricula;
    private String email;
    private boolean primeiroAcesso;
    private Set<Turma> turmas = new HashSet<>();

    public AlunoResponseDTO(Aluno aluno) {
        this.id = aluno.getId();
        this.nome = aluno.getNome();
        this.codMatricula = aluno.getCodMatricula();
        this.email = aluno.getUsuario().getEmail();
        this.primeiroAcesso = aluno.getPrimeiroAcesso();
        this.turmas = aluno.getTurmas();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

	public String getCodMatricula() {
		return codMatricula;
	}

	public void setCodMatricula(String codMatricula) {
		this.codMatricula = codMatricula;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public boolean isPrimeiroAcesso() {
		return primeiroAcesso;
	}

	public void setPrimeiroAcesso(boolean primeiroAcesso) {
		this.primeiroAcesso = primeiroAcesso;
	}

	public Set<Turma> getTurmas() {
		return turmas;
	}

	public void setTurmas(Set<Turma> turmas) {
		this.turmas = turmas;
	}
    
    
    
}