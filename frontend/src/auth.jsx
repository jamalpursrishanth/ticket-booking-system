import { createContext, useContext, useState } from 'react';
import { api, getSession } from './api.js';

const AuthContext = createContext(null);
export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(getSession());

  async function authenticate(mode, email, password) {
    const data = await api(`/auth/${mode}`, { method: 'POST', body: { email, password }, auth: false });
    localStorage.setItem('session', JSON.stringify(data));
    setSession(data);
  }
  function logout() {
    localStorage.removeItem('session');
    setSession(null);
  }

  return (
    <AuthContext.Provider value={{ session, authenticate, logout, isAdmin: session?.role === 'ADMIN' }}>
      {children}
    </AuthContext.Provider>
  );
}
