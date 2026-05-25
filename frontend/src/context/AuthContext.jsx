import { createContext, useContext, useEffect, useState } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const token = localStorage.getItem('jwtToken');
    const storedUser = localStorage.getItem('userProfile');
    if (token && storedUser) {
      setUser(JSON.parse(storedUser));
      setIsAuthenticated(true);
    }
    setLoading(false);
  }, []);

  const saveSession = (token, profile) => {
    localStorage.setItem('jwtToken', token);
    localStorage.setItem('userProfile', JSON.stringify(profile));
    setUser(profile);
    setIsAuthenticated(true);
  };

  const login = async (email, password) => {
    setError(null);
    try {
      const response = await api.post('/auth/login', { email, password });
      const { accessToken, id, name, email: returnedEmail, role } = response.data;
      saveSession(accessToken, { id, name, email: returnedEmail, role });
      return response.data;
    } catch (loginError) {
      setError(loginError.response?.data?.message || 'Login failed.');
      throw loginError;
    }
  };

  const register = async (name, email, password, role = 'ROLE_USER') => {
    setError(null);
    try {
      const response = await api.post('/auth/register', { name, email, password, role });
      const { accessToken, id, name: returnedName, email: returnedEmail, role: returnedRole } = response.data;
      saveSession(accessToken, { id, name: returnedName, email: returnedEmail, role: returnedRole });
      return response.data;
    } catch (registerError) {
      setError(registerError.response?.data?.message || 'Registration failed.');
      throw registerError;
    }
  };

  const logout = () => {
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('userProfile');
    setUser(null);
    setIsAuthenticated(false);
  };

  return (
    <AuthContext.Provider value={{ user, isAuthenticated, loading, error, login, register, logout, setError }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
