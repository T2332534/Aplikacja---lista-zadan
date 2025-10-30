import React, { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { authAPI } from '../services/api';

function Verify() {
    const [code, setCode] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState(false);
    const location = useLocation();
    const navigate = useNavigate();
    
    const email = location.state?.email;
    const verificationCode = location.state?.verificationCode; 

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!code || !email) return;
        
        setLoading(true);
        setError('');
        try {

            const response = await authAPI.verifyEmail(email, code);
            if (response.data.success) {
                setSuccess(true);
                setTimeout(() => {
                    navigate('/login', { 
                        state: { message: 'Konto aktywowane! Możesz się zalogować.' } 
                    });
                }, 2000);
            } else {
                setError(response.data.message || 'Błąd weryfikacji');
            }
        } catch (error) {
            setError('Błąd połączenia z serwerem');
            console.error('Verify error:', error);
        } finally {
            setLoading(false);
        }
    };

    if (!email) {
        return (
            <div className="container mt-5">
                <div className="row justify-content-center">
                    <div className="col-md-6">
                        <div className="alert alert-danger">
                            Brak email do weryfikacji. Zarejestruj się ponownie.
                        </div>
                        <button 
                            className="btn btn-primary"
                            onClick={() => navigate('/register')}
                        >
                            Wróć do rejestracji
                        </button>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="container">
            <div className="row justify-content-center">
                <div className="col-md-6 col-lg-5">
                    <div className="card shadow mt-5">
                        <div className="card-body p-4">
                            <h2 className="text-center mb-4">Weryfikacja Konta</h2>
                            
                            {success ? (
                                <div className="alert alert-success text-center">
                                    <h4>✅ Konto aktywowane!</h4>
                                    <p>Przekierowuję do logowania...</p>
                                </div>
                            ) : (
                                <>
                                    <div className="alert alert-info">
                                        <h6>Email: <strong>{email}</strong></h6>
                                        <p className="mb-1">
                                            <strong>Krok 1:</strong> Sprawdź konsolę serwera Java
                                        </p>
                                        <p className="mb-0">
                                            <strong>Krok 2:</strong> Wpisz token weryfikacyjny
                                        </p>
                                        
                                        {/* Tylko dla development - pokazujemy token */}
                                        {verificationCode && (
                                            <div className="mt-2 p-2 bg-warning bg-opacity-25 rounded">
                                                <small>
                                                    <strong>Development:</strong> {verificationCode}
                                                </small>
                                            </div>
                                        )}
                                    </div>
                                    
                                    {error && (
                                        <div className="alert alert-danger">{error}</div>
                                    )}
                                    
                                    <form onSubmit={handleSubmit}>
                                        <div className="mb-3">
                                            <label htmlFor="code" className="form-label">
                                                Token Weryfikacyjny
                                            </label>
                                            <input
                                                type="text"
                                                className="form-control"
                                                id="code"
                                                value={code}
                                                onChange={(e) => setCode(e.target.value)}
                                                placeholder="Wklej token z konsoli serwera"
                                                required
                                                disabled={loading}
                                            />
                                            <div className="form-text">
                                                Token został wyświetlony w konsoli backendu Java
                                            </div>
                                        </div>
                                        
                                        <button 
                                            type="submit" 
                                            className="btn btn-primary w-100 py-2"
                                            disabled={loading || !code.trim()}
                                        >
                                            {loading ? (
                                                <>
                                                    <span className="spinner-border spinner-border-sm me-2"></span>
                                                    Weryfikacja...
                                                </>
                                            ) : (
                                                'Zweryfikuj konto'
                                            )}
                                        </button>
                                    </form>

                                    <div className="text-center mt-3">
                                        <button 
                                            className="btn btn-link text-decoration-none"
                                            onClick={() => navigate('/login')}
                                        >
                                            Wróć do logowania
                                        </button>
                                    </div>
                                </>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default Verify;