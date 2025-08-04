import React, { useState } from 'react'
import LoginForm from './LoginForm';
import styles from './login.module.css'
import RecuperarSenha from './RecuperarSenha';
import { ResquestUserAPI } from '../../service/RequestUserAPI';
import pizzaStockManagerLogo from '../../assets/pizzaStockManagerLogo.png';

export default function Login() {
    const [tipoUsuario, setTipoUsuario] = useState('aluno');
    const [recuperarSenha, setRecuperarSenha] = useState(false);
    const [email, setEmail] = useState('');
    const [senha, setSenha] = useState('');

    const authentication = async () => {
        const response = await ResquestUserAPI(email, senha)
        if (response.status === 200) {
            console.log("Autenticação bem sucedida! 🤙🏻")
        } else {
            console.log("❌ Falha.")
        }
    }

    return (
        <div className={styles.loginContainer}>
            <img
                src={pizzaStockManagerLogo}
                alt="Logo do Jogo Pizza Stock Manager"
                className={styles.loadingImage}
            />
            <div>
                <div className={styles.loginBox}>
                    {!recuperarSenha ? (
                        <>
                            <div className={styles.abas}>
                                <button
                                    className={`${styles.aba} ${tipoUsuario === 'aluno' ? styles.active : ''}`}
                                    onClick={() => setTipoUsuario('aluno')}
                                >
                                    Aluno
                                </button>

                                <button
                                    className={`${styles.aba} ${tipoUsuario === 'professor' ? styles.active : ''}`}
                                    onClick={() => setTipoUsuario('professor')}
                                >
                                    Professor
                                </button>
                            </div>

                            <h1>LOGIN</h1>
                            <LoginForm tipoUsuario={tipoUsuario} />
                            <div className={styles.recuperarSenha}>
                                <a href="#" onClick={() => setRecuperarSenha(true)}>
                                    Esqueceu sua senha?
                                </a>
                            </div>
                        </>
                    ) : (
                        <>
                            <RecuperarSenha />
                            <button
                                className={styles.voltarLogin}
                                type="button"
                                onClick={() => setRecuperarSenha(false)}
                            >
                                Voltar para Login
                            </button>
                        </>
                    )}
                </div>
            </div>
        </div>
    )
}
