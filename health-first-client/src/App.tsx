import React from 'react';
import { BrowserRouter as Router, useLocation } from 'react-router-dom';
import Navbar from './components/Navbar';
import ProviderNavbar from './components/provider/ProviderNavbar';
import PatientNavbar from './components/patient/PatientNavbar';
import AppRoutes from './routes';
import { AuthProvider } from './context/AuthContext';
import './App.css';

// Component to conditionally render navbar
const AppContent: React.FC = () => {
  const location = useLocation();
  const isPortalSelection = location.pathname === '/';
  const isProviderLogin = location.pathname === '/provider/login';
  const isProviderRegistration = location.pathname === '/provider/register';
  const isPatientLogin = location.pathname === '/patient/login';
  const isPatientRegistration = location.pathname === '/patient/register';
  const isProviderRoute = location.pathname.startsWith('/provider/');
  const isPatientRoute = location.pathname.startsWith('/patient/');

  // Don't show navbar on portal selection, login, or registration pages
  const shouldShowNavbar = !isPortalSelection && !isProviderLogin && !isProviderRegistration && !isPatientLogin && !isPatientRegistration;

  return (
    <div className="app">
      {shouldShowNavbar && (
        isProviderRoute ? <ProviderNavbar /> : 
        isPatientRoute ? <PatientNavbar /> : 
        <Navbar />
      )}
      <main className={`main-content ${!shouldShowNavbar ? 'full-height' : ''}`}>
        <AppRoutes />
      </main>
    </div>
  );
};

function App() {
  return (
    <AuthProvider>
      <Router>
        <AppContent />
      </Router>
    </AuthProvider>
  );
}

export default App;
