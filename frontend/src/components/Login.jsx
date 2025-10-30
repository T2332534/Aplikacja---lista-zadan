import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { authAPI } from '../services/api'

function Login() {
  const [formData, setFormData] = useState({
    email: '',
    password: ''
  })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [showResendVerification, setShowResendVerification] = useState(false)
  const [resendLoading, setResendLoading] = useState(false)
  const [resendMessage, setResendMessage] = useState('')
  
  const { login } = useAuth()
  const navigate = useNavigate()

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    })
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    setShowResendVerification(false)

    try {
      const response = await authAPI.login(formData.email, formData.password)
      
      if (response.data.success) {
        if (response.data.data.emailVerified) {
          login({ email: formData.email })
          navigate('/tasks')
        } else {
          setShowResendVerification(true)
          setError('Zweryfikuj swój email przed logowaniem')
        }
      } else {
        setError(response.data.message)
      }
    } catch (error) {
      if (error.response?.data?.message === "Email niezweryfikowany") {
        setShowResendVerification(true)
      }
      setError(error.response?.data?.message || 'Błąd logowania. Spróbuj ponownie.')
    } finally {
      setLoading(false)
    }
  }

  const handleResendVerification = async () => {
    setResendLoading(true)
    setResendMessage('')
    
    try {
      const response = await authAPI.resendVerification(formData.email)
      if (response.data.success) {
        setResendMessage(response.data.data.emailSent ? 
          'Wysłano nowy email weryfikacyjny' : 
          'Nie udało się wysłać emaila'
        )
      }
    } catch (error) {
      setResendMessage('Błąd podczas wysyłania emaila')
    } finally {
      setResendLoading(false)
    }
  }

  return (
    <div className="container">
      <div className="row justify-content-center">
        <div className="col-md-6 col-lg-4">
          <div className="card shadow mt-5">
            <div className="card-body p-4">
              <h2 className="text-center mb-4">Logowanie</h2>
              
              {error && (
                <div className={`alert ${showResendVerification ? 'alert-warning' : 'alert-danger'}`} role="alert">
                  {error}
                </div>
              )}

              {showResendVerification && (
                <div className="alert alert-info">
                  <p className="mb-2">Twój email nie jest zweryfikowany.</p>
                  <button 
                    className="btn btn-outline-primary btn-sm"
                    onClick={handleResendVerification}
                    disabled={resendLoading}
                  >
                    {resendLoading ? 'Wysyłanie...' : 'Wyślij ponownie email weryfikacyjny'}
                  </button>
                  {resendMessage && (
                    <p className="mt-2 mb-0 text-small">{resendMessage}</p>
                  )}
                </div>
              )}

              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label htmlFor="email" className="form-label">Email</label>
                  <input
                    type="email"
                    className="form-control"
                    id="email"
                    name="email"
                    value={formData.email}
                    onChange={handleChange}
                    required
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="password" className="form-label">Hasło</label>
                  <input
                    type="password"
                    className="form-control"
                    id="password"
                    name="password"
                    value={formData.password}
                    onChange={handleChange}
                    required
                  />
                </div>

                <button 
                  type="submit" 
                  className="btn btn-primary w-100"
                  disabled={loading}
                >
                  {loading ? 'Logowanie...' : 'Zaloguj'}
                </button>
              </form>

              <div className="text-center mt-3">
                <span>Nie masz konta? </span>
                <Link to="/register">Zarejestruj się</Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Login