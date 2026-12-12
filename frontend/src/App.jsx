import { Routes, Route } from "react-router";

import Layout from "./components/Layout";
import RequireLogin from "./components/RequireLogin";

import StartPage from "./pages/StartPage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import NotFoundPage from "./pages/NotFoundPage";
import LeaderboardPage from "./pages/LeaderboardPage";
import VehiclesPage from "./pages/VehiclesPage";
import BookingsPage from "./pages/BookingsPage";
import TripHistoryPage from "./pages/TripHistoryPage";

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<StartPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        <Route element={<RequireLogin />}>
          <Route path="/vehicles" element={<VehiclesPage />} />
          <Route path="/bookings" element={<BookingsPage />} />
          <Route path="/history" element={<TripHistoryPage />} />
          <Route path="/leaderboard" element={<LeaderboardPage />} />
        </Route>

        <Route
          path="*"
          element={<NotFoundPage />}
        />
      </Route>
    </Routes>
  );
}

export default App;