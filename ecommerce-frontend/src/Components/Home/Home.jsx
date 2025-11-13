import React from "react";
import { useNavigate } from "react-router-dom";
import "./Home.css";

function Home() {
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem("token"); // 🔒 remove o token do usuário
    navigate("/"); // redireciona pro login
  };

  const handleUpdate = () => {
    navigate("/atualizar"); // futuramente criamos essa tela
  };

  return (
    <div className="home-container">
      <h1>Bem-vindo(a) ao Fangirl 💫</h1>

      <div className="buttons">
        <button onClick={handleUpdate} className="btn update">
          Atualizar Cadastro
        </button>
        <button onClick={handleLogout} className="btn logout">
          Logout
        </button>
      </div>
    </div>
  );
}

export default Home;
