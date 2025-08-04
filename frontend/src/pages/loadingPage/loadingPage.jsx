import pizzaStockManagerLogo from "../../assets/pizzaStockManagerLogo.png";
import loadingPizza100 from "../../assets/loadingPizza100.svg";
import "./loadingPage.module.css";

export function LoadingPage() {
  return (
    <div className="loading-container">
      <img
        src={pizzaStockManagerLogo}
        alt="Logo do Jogo Pizza Stock Manager"
        className="loading-image"
      />
    </div>
  );
}

export function LoadingPizza() {
  return (
    <div className="loading-container">
      <img
        src={loadingPizza100}
        alt="Pizza girando"
        className="loading-pizza"
      />
    </div>
  );
}
