import React, { useState } from 'react';
import styles from './login.module.css'
import { ResquestUserAPI } from '../../service/RequestUserAPI';
import { useNavigate } from 'react-router-dom';

export default function LoginForm({ tipoUsuario }) {
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [mensagem, setMensagem] = useState('');
  const navigate = useNavigate();

  const handleSubmit = async () => {
    const response = await ResquestUserAPI(email, senha);
    if (response.status === 200) {
      setMensagem(`Login feito com sucesso! Token: ${response.data.token}`);
      localStorage.setItem('token', response.data.token);
      navigate(`/home/${tipoUsuario}`);
    } else {
      setMensagem('Falha no login');
    }
  };

  // const handleSubmit = async (e) => {
  //     e.preventDefault();

  //     const url = `https://dummyjson.com/auth/login`;

  //     try {
  //         const response = await axios.post(url, { email: email, password: senha,
  //         });

  //         setMensagem(`Login feito com sucesso! Token: ${response.data.token}`);

  //         localStorage.setItem('token', response.data.token);

  //         navigate(`/home/${tipoUsuario}`);

  //     } catch (err) {
  //         setMensagem('Falha no login' + err.response);
  //     }
  // };

  return (
    <form onSubmit={handleSubmit}>
      <label className={styles.label}>Email</label>
      <input
        className={styles.input}
        type="email"
        placeholder={`E-mail ${tipoUsuario}`}
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        required
      />

      <label className={styles.label}>Senha</label>
      <input
        className={styles.input}
        type="password"
        placeholder="Digite sua senha"
        value={senha}
        onChange={(e) => setSenha(e.target.value)}
        required
      />

      <button type="submit" className={styles.botaoLogin}>
        Entrar como {tipoUsuario}
      </button>

      {mensagem && <div className={styles.mensagem}>{mensagem}</div>}
    </form>

  );
}
