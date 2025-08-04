import { Routes, Route } from 'react-router-dom';
import Login from '../pages/login/login';
// import LoadingPage from '../pages/loadingPage/loadingPage';
import HomeProfessor from '../pages/HomeProfessor/homeProfessor';
import Jogo from '../pages/jogo/jogo';

export default function AppRoutes() {

  return (
    <Routes>
      <Route path="/" element={<Login />} />
      {/* <Route path="/login" element={<Login />} /> */}
      {/* <Route path="/loading" element={<LoadingPage />} /> */}
      <Route path="/professor" element={<HomeProfessor />} />
      <Route path="/teste-jogo" element={<Jogo />} />
    </Routes>
  );
}
