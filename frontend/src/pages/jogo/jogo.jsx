import { useState, useEffect } from "react";
import styles from "./jogo.module.css";
import logo from "../../assets/pizzaStockManagerLogo.png";
import mascotePadrao from "../../assets/mascoteHappy.png";
import mascoteChoro from "../../assets/pizzo06.webp";
import mascoteFeliz from "../../assets/pizzo01.webp";
import iconEstoque from "../../assets/iconEstoque.svg";
import iconEncomenda from "../../assets/iconEncomenda.svg";
import iconConfig from "../../assets/iconConfig.svg";
import UFF from "../../assets/logoUFF1.svg";
import Encomendas from "../../components/encomendas/encomendas";
import ModalEstoque from "../../components/modalEstoque/modalEstoque";

// Ícones do Lucide
import {
  Clock,
  RefreshCcw,
  Menu,
  Pause,
  Play,
  Pizza,
  Trophy,
} from "lucide-react";

export default function Jogo() {
  const [menuAberto, setMenuAberto] = useState(false);
  const [emPausa, setEmPausa] = useState(true);
  const [tempoPedido, setTempoPedido] = useState(84);

  const [mascoteImg, setMascoteImg] = useState(mascotePadrao);

  const TEMPO_TOTAL = 84;

  const progressoPercentual = ((TEMPO_TOTAL - tempoPedido) / TEMPO_TOTAL) * 100;

  const [mensagemMascote, setMensagemMascote] = useState("");

  const [modalEncomendasAberto, setModalEncomendasAberto] = useState(false);
  const [encomendas, setEncomendas] = useState([
    { ingrediente: "Queijo", tempoRestante: 20 },
    { ingrediente: "Molho", tempoRestante: 30 },
  ]);

  const [modalEstoqueAberto, setModalEstoqueAberto] = useState(false);
  const [ingredientes, setIngredientes] = useState([]);

  useEffect(() => {
    const dadosSalvos = localStorage.getItem("ingredientesEstoque");

    if (dadosSalvos) {
      setIngredientes(JSON.parse(dadosSalvos));
    } else {
      // Dados padrão para início do jogo
      const estoqueInicial = [
        { nome: "Queijo", quantidade: 10 },
        { nome: "Molho", quantidade: 10 },
        { nome: "Tomate", quantidade: 10 },
        { nome: "Presunto", quantidade: 10 },
        { nome: "Orégano", quantidade: 10 },
        { nome: "Farinha", quantidade: 10 },
      ];
      localStorage.setItem("ingredientesEstoque", JSON.stringify(estoqueInicial));
      setIngredientes(estoqueInicial);
    }
  }, []);

  const itensEstoque = [
    { nome: "Molho", quantidade: 4 },
    { nome: "Queijo", quantidade: 7 },
    { nome: "Molho", quantidade: 4 },
    { nome: "Tomate", quantidade: 18 },
    { nome: "Presunto", quantidade: 12 },
    { nome: "Tomate", quantidade: 18 },
    { nome: "Orégano", quantidade: 21 },
    { nome: "Farinha", quantidade: 23 },
    { nome: "Orégano", quantidade: 21 },
    { nome: "Farinha", quantidade: 23 },
  ];

  // const [estoqueMinimo, setEstoqueMinimo] = useState(10);
  const estoqueMinimo = 10;
  const classificarEstoque = (quantidade) => {
    if (quantidade < estoqueMinimo) return styles.perigo;
    if (quantidade < estoqueMinimo + 5) return styles.alerta;
    return styles.ok;
  };

  useEffect(() => {
    if (emPausa) return;

    const intervalo = setInterval(() => {
      setTempoPedido((prev) => (prev > 0 ? prev - 1 : 0));
    }, 1000);

    return () => clearInterval(intervalo);
  }, [emPausa]);
  useEffect(() => {
    if (mensagemMascote) {
      const timer = setTimeout(() => {
        setMensagemMascote("");
      }, 5000); // esconde depois de 5 segundos
      return () => clearTimeout(timer);
    }
  }, [mensagemMascote]);

  useEffect(() => {
    const intervalo = setInterval(() => {
      setEncomendas((prev) =>
        prev.map((e) => {
          if (e.tempoRestante > 1) {
            return { ...e, tempoRestante: e.tempoRestante - 1 };
          } else if (e.tempoRestante === 1) {
            // Quando chegar a 0, mostra a mensagem
            setMensagemMascote(
              "✅ Seu pedido de " + e.ingrediente + " chegou!"
            );
            return { ...e, tempoRestante: 0 };
          } else {
            return e;
          }
        })
      );
    }, 1000);
    return () => clearInterval(intervalo);
  }, []);

  const formatarTempo = (segundos) => {
    const min = String(Math.floor(segundos / 60)).padStart(2, "0");
    const sec = String(segundos % 60).padStart(2, "0");
    return `${min}:${sec}`;
  };

  function mudarImagemMascoteTemp(img) {
    setMascoteImg(img);

    setTimeout(() => {
      setMascoteImg(mascotePadrao);
    }, 5000);
  }

  const consumirIngredientes = () => {
    const novosIngredientes = ingredientes.map((item) => {
      const novaQuantidade = Math.max(item.quantidade - 1, 0);
      return { ...item, quantidade: novaQuantidade };
    });
    setIngredientes(novosIngredientes);
    localStorage.setItem("ingredientesEstoque", JSON.stringify(novosIngredientes));

    novosIngredientes.forEach((item) => {
      if (item.quantidade < 3 && !item.alertado) {
        alert(`⚠️ Atenção! O ingrediente "${item.nome}" está com estoque baixo.`);
        item.alertado = true; // evita alertas duplicados
      }
    });
  };

  return (
    <div className={styles.containerJogo}>
      <header className={styles.cabecalho}>
        <div className={styles.infoCabecalho}>
          <div className={styles.cartaoTempo}>
            <Clock className={styles.iconeLucide} />
            <div className={styles.infoCartao}>
              <span className={styles.label}>Tempo de Jogo</span>
              <strong>04:52</strong>
            </div>
          </div>

          <div className={styles.cartaoCiclo}>
            <RefreshCcw className={styles.iconeLucide} />
            <div className={styles.infoCartao}>
              <span className={styles.label}>Ciclo Atual</span>
              <span className={styles.subLabel}>Dia 1 / 5</span>
            </div>
          </div>
        </div>

        <div className={styles.blocoLogo}>
          <img
            src={logo}
            alt="Logo PizzaStock Manager"
            className={styles.logo}
          />
        </div>

        {/* MENU HAMBURGUER */}
        <button
          className={styles.menuHamburguer}
          onClick={() => setMenuAberto(!menuAberto)}
        >
          <Menu />
        </button>

        <nav
          className={`${styles.iconesCabecalho} ${menuAberto ? styles.menuVisivel : ""
            }`}
        >
          {/* BOTÕES DA BARRA DE NAVEGAÇÃO */}
          <button
            className={styles.botaoCabecalho}
            onClick={() => setModalEstoqueAberto(true)}
          />
          <button
            className={styles.botaoCabecalho}
            onClick={() => setModalEstoqueAberto(true)}
          >
            <img
              src={iconEstoque}
              alt="Ícone Estoque"
              className={styles.iconeImg}
            />
            <span className={styles.texto}>ESTOQUE</span>
          </button>

          <button
            className={styles.botaoCabecalho}
            onClick={() => setModalEncomendasAberto(true)}
          >
            <img
              src={iconEncomenda}
              alt="Ícone Encomenda"
              className={styles.iconeImg}
            />
            <span className={styles.texto}>ENCOMENDAS</span>
          </button>

          <button className={styles.botaoCabecalho}>
            <img
              src={iconConfig}
              alt="Ícone Configurações"
              className={styles.iconeImg}
            />
            <span className={styles.texto}>CONFIGURAÇÕES</span>
          </button>
        </nav>
      </header>

      <main className={styles.areaPrincipal}>
        {/* pedido */}
        <section className={styles.pedido}>
          <header className={styles.cabecalhoPedido}>Pedido 001</header>

          <div className={styles.infoPedido}>
            <h3>Pizzas de Calabresa</h3>
            <h1>20</h1>

            <div className={styles.controleTempo}>
              <span>{formatarTempo(tempoPedido)}</span>
              <button
                className={styles.botaoTempo}
                onClick={() => setEmPausa((prev) => !prev)}
                aria-label={emPausa ? "Iniciar" : "Pausar"}
              >
                {emPausa ? (
                  <Play className={styles.iconeLucide} />
                ) : (
                  <Pause className={styles.iconeLucide} />
                )}
              </button>
            </div>
            <div className={styles.barraProgresso}>
              <div
                className={styles.progresso}
                style={{ width: `${progressoPercentual}%` }}
              ></div>
            </div>

            <div className={styles.botoesPedido}>
              <button
                className={styles.botaoProduzir}
                onClick={() => {
                  setMensagemMascote("✅ Pedido aceito! Produzindo...");
                  consumirIngredientes();
                }}
              >
                Produzir
              </button>

              <button
                className={styles.botaoRejeitar}
                onClick={() => {
                  setMensagemMascote("❌ Você rejeitou o pedido.");
                  mudarImagemMascoteTemp(mascoteChoro);
                }}
              >
                Rejeitar
              </button>
            </div>
          </div>
        </section>

        {/* mascote */}
        <section className={styles.mascoteContainer}>
          {mensagemMascote && (
            <div className={styles.balaoFala}>{mensagemMascote}</div>
          )}
          <img src={mascoteImg} alt="Mascote" className={styles.mascote} />
        </section>

        {/* estoque baixo */}
        <section className={styles.secaoEstoque}>
          <div className={styles.titulo}>
            <h2>Estoque Baixo</h2>
          </div>
          <ul className={styles.listaEstoque}>
            {itensEstoque
              .sort((a, b) => a.quantidade - b.quantidade)
              .slice(0, 12)
              .map((item, index) => (
                <li key={index} className={classificarEstoque(item.quantidade)}>
                  {item.nome} - {item.quantidade} un
                </li>
              ))}
          </ul>
        </section>
      </main>
      <footer className={styles.rodape}>
        <div className={styles.infoEsquerda}>
          <div className={styles.cartaoTotal}>
            <Pizza className={styles.iconeLucide} />
            <div className={styles.infoCartao}>
              <span className={styles.label}>Capacidade Total</span>
              <strong>150</strong>
            </div>
          </div>

          <div className={styles.cartaoPonto}>
            <Trophy className={styles.iconeLucide} />
            <div className={styles.infoCartao}>
              <span className={styles.label}>Pontuação</span>
              <strong>0</strong>
            </div>
          </div>
        </div>

        <div className={styles.logoUFF}>
          <img src={UFF} alt="Logo da UFF" />
        </div>
      </footer>
      <Encomendas
        isOpen={modalEncomendasAberto}
        onClose={() => setModalEncomendasAberto(false)}
        encomendas={encomendas}
      />
      <ModalEstoque
        isOpen={modalEstoqueAberto}
        onClose={() => setModalEstoqueAberto(false)}
        estoque={ingredientes}
      />
    </div>
  );
}
