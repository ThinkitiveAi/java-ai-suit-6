import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Logo from '../Logo';
import NavItem from '../NavItem';
import { useAuth } from '../../context/AuthContext';
import './ProviderNavbar.css';

const ProviderNavbar: React.FC = () => {
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const toggleMenu = () => {
    setIsMenuOpen(!isMenuOpen);
  };

  const closeMenu = () => {
    setIsMenuOpen(false);
  };

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <nav className="provider-navbar">
      <div className="provider-navbar-container">
        {/* Logo */}
        <Logo />

        {/* Desktop Navigation */}
        <div className="provider-navbar-nav">
          <NavItem to="/provider/dashboard">Dashboard</NavItem>
          <NavItem to="/provider/patients">Patients</NavItem>
          <NavItem to="/provider/appointments">Appointments</NavItem>
          <NavItem to="/provider/availability">Availability</NavItem>
          <NavItem to="/provider/reports">Reports</NavItem>
          <NavItem to="/provider/settings">Settings</NavItem>
        </div>

        {/* User Section */}
        <div className="provider-user-section">
          <div className="user-info">
            <div className="user-avatar">
              {user?.name?.charAt(0) || 'P'}
            </div>
            <div className="user-details">
              <span className="user-name">{user?.name || 'Provider'}</span>
              <span className="user-role">Healthcare Provider</span>
            </div>
          </div>
          <button className="logout-button" onClick={handleLogout}>
            Logout
          </button>
        </div>

        {/* Mobile Menu Button */}
        <button className="mobile-menu-button" onClick={toggleMenu}>
          <div className="mobile-menu-icon">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </button>
      </div>

      {/* Mobile Menu */}
      <div className={`mobile-menu ${isMenuOpen ? 'open' : ''}`}>
        <div className="mobile-nav">
          <NavItem to="/provider/dashboard" onClick={closeMenu}>Dashboard</NavItem>
          <NavItem to="/provider/patients" onClick={closeMenu}>Patients</NavItem>
          <NavItem to="/provider/appointments" onClick={closeMenu}>Appointments</NavItem>
          <NavItem to="/provider/availability" onClick={closeMenu}>Availability</NavItem>
          <NavItem to="/provider/reports" onClick={closeMenu}>Reports</NavItem>
          <NavItem to="/provider/settings" onClick={closeMenu}>Settings</NavItem>
          <div className="mobile-user-section">
            <div className="user-info">
              <div className="user-avatar">
                {user?.name?.charAt(0) || 'P'}
              </div>
              <div className="user-details">
                <span className="user-name">{user?.name || 'Provider'}</span>
                <span className="user-role">Healthcare Provider</span>
              </div>
            </div>
            <button className="logout-button" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default ProviderNavbar; 