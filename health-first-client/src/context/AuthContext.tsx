import React, { createContext, useContext, useState } from 'react';
import type { ReactNode } from 'react';

interface User {
  id: string;
  email: string;
  name: string;
  type: 'provider' | 'patient';
}

interface AuthContextType {
  user: User | null;
  login: (email: string, password: string, userType: 'provider' | 'patient') => Promise<void>;
  logout: () => void;
  isAuthenticated: boolean;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

interface AuthProviderProps {
  children: ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);

  const login = async (email: string, password: string, userType: 'provider' | 'patient') => {
    // Simulate API call
    return new Promise<void>((resolve) => {
      setTimeout(() => {
        // Mock user data based on type
        const mockUser: User = {
          id: '1',
          email,
          name: userType === 'provider' ? 'Dr. John Smith' : 'Jane Doe',
          type: userType,
        };
        setUser(mockUser);
        resolve();
      }, 1000);
    });
  };

  const logout = () => {
    setUser(null);
  };

  const value = {
    user,
    login,
    logout,
    isAuthenticated: !!user,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}; 