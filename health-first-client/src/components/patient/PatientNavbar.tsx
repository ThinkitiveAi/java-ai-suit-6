import React, { useState } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './PatientNavbar.css';

const PatientNavbar: React.FC = () => {
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const closeMobileMenu = () => {
    setIsMobileMenuOpen(false);
  };

  return (
    <nav className="patient-navbar">
      <div className="patient-navbar-container">
        <div className="patient-navbar-brand">
          <div className="logo-section">
            <div className="logo-icon">
              <span>HF</span>
            </div>
            <div className="logo-text">Health First</div>
          </div>
        </div>

        <div className="patient-navbar-nav">
          <NavLink 
            to="/patient/dashboard" 
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Dashboard
          </NavLink>
          <NavLink 
            to="/patient/appointments" 
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Appointments
          </NavLink>
          <NavLink 
            to="/patient/records" 
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Medical Records
          </NavLink>
          <NavLink 
            to="/patient/messages" 
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Messages
          </NavLink>
          <NavLink 
            to="/patient/profile" 
            className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Profile
          </NavLink>
        </div>

        <div className="patient-user-section">
          <div className="user-info">
            <div className="user-avatar">
              <span>👤</span>
            </div>
            <div className="user-details">
              <div className="user-name">{user?.name || 'Patient'}</div>
              <div className="user-role">Patient</div>
            </div>
          </div>
          <button className="logout-button" onClick={handleLogout}>
            Logout
          </button>
        </div>

        <button 
          className="mobile-menu-button"
          onClick={() => setIsMobileMenuOpen(!isMobileMenuOpen)}
        >
          <span></span>
          <span></span>
          <span></span>
        </button>
      </div>

      {/* Mobile Menu */}
      {isMobileMenuOpen && (
        <div className="mobile-menu">
          <NavLink 
            to="/patient/dashboard" 
            className={({ isActive }) => `mobile-nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Dashboard
          </NavLink>
          <NavLink 
            to="/patient/appointments" 
            className={({ isActive }) => `mobile-nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Appointments
          </NavLink>
          <NavLink 
            to="/patient/records" 
            className={({ isActive }) => `mobile-nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Medical Records
          </NavLink>
          <NavLink 
            to="/patient/messages" 
            className={({ isActive }) => `mobile-nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Messages
          </NavLink>
          <NavLink 
            to="/patient/profile" 
            className={({ isActive }) => `mobile-nav-link ${isActive ? 'active' : ''}`}
            onClick={closeMobileMenu}
          >
            Profile
          </NavLink>
          
          <div className="mobile-user-section">
            <div className="user-info">
              <div className="user-avatar">
                <span>👤</span>
              </div>
              <div className="user-details">
                <div className="user-name">{user?.name || 'Patient'}</div>
                <div className="user-role">Patient</div>
              </div>
            </div>
            <button className="logout-button" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </div>
      )}
    </nav>
  );
};

export default PatientNavbar; 