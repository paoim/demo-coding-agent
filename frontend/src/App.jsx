import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import CodingAgentDashboard from './components/CodingAgentDashboard';

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<CodingAgentDashboard />} />
        <Route path="/tasks/:taskId" element={<CodingAgentDashboard />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
