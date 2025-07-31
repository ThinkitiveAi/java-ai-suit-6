import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Logo from './Logo';
import NavItem from './NavItem';
import { useAuth } from '../context/AuthContext';
import './Navbar.css';

const Navbar: React.FC = () => {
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
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        {/* Logo */}
        <Logo />

        {/* Desktop Navigation */}
        <div className="navbar-nav">
          <NavItem to="/dashboard">Dashboard</NavItem>
          <NavItem to="/patients">Patients</NavItem>
          <NavItem to="/appointments">Appointments</NavItem>
          <NavItem to="/reports">Reports</NavItem>
          <NavItem to="/settings">Settings</NavItem>
          
          {/* User Info and Logout */}
          <div className="user-section">
            <span className="user-name">{user?.name}</span>
            <button className="nav-button logout-button" onClick={handleLogout}>
              Logout
            </button>
          </div>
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
          <NavItem to="/dashboard" onClick={closeMenu}>Dashboard</NavItem>
          <NavItem to="/patients" onClick={closeMenu}>Patients</NavItem>
          <NavItem to="/appointments" onClick={closeMenu}>Appointments</NavItem>
          <NavItem to="/reports" onClick={closeMenu}>Reports</NavItem>
          <NavItem to="/settings" onClick={closeMenu}>Settings</NavItem>
          
          {/* Mobile User Info */}
          <div className="mobile-user-section">
            <span className="user-name">{user?.name}</span>
            <button className="nav-button logout-button" onClick={handleLogout}>
              Logout
            </button>
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar; 