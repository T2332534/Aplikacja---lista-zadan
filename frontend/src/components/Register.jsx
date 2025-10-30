import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { authAPI } from '../services/api'

function Register() {
  const [formData, setFormData] = useState({
    email: '',
    password: '',
    confirmPassword: ''
  })
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)
  const [registeredEmail, setRegisteredEmail] = useState('')
  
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
    setSuccess('')

    if (formData.password !== formData.confirmPassword) {
      setError('Hasła nie są identyczne')
      return
    }

    if (formData.password.length < 3) {
      setError('Hasło musi mieć co najmniej 3 znaki')
      return
    }

    setLoading(true)

    try {
      const response = await authAPI.register(formData.email, formData.password)
      
      if (response.data.success) {
        setRegisteredEmail(formData.email)
        const message = response.data.data.emailSent ?
          'Rejestracja udana! Wysłaliśmy email weryfikacyjny.' :
          'Rejestracja udana, ale nie udało się wysłać emaila weryfikacyjnego.'
        setSuccess(message)
        
        // Auto redirect po 3 sekundach
        setTimeout(() => {
          navigate('/login', { 
            state: { message: message, email: formData.email } 
          })
        }, 3000)
      } else {
        setError(response.data.message)
      }
    } catch (error) {
      setError(error.response?.data?.message || 'Błąd rejestracji. Spróbuj ponownie.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="container">
      <div className="row justify-content-center">
        <div className="col-md-6 col-lg-4">
          <div className="card shadow mt-5">
            <div className="card-body p-4">
              <h2 className="text-center mb-4">Rejestracja</h2>
              
              {error && (
                <div className="alert alert-danger" role="alert">
                  {error}
                </div>
              )}

              {success && (
                <div className="alert alert-success" role="alert">
                  {success}
                  {registeredEmail && (
                    <div className="mt-2">
                      <small>Email: {registeredEmail}</small>
                    </div>
                  )}
                  <div className="mt-2">
                    <small>Przekierowanie do logowania za 3 sekundy...</small>
                  </div>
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
                    disabled={loading || success}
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
                    disabled={loading || success}
                  />
                </div>

                <div className="mb-3">
                  <label htmlFor="confirmPassword" className="form-label">Potwierdź hasło</label>
                  <input
                    type="password"
                    className="form-control"
                    id="confirmPassword"
                    name="confirmPassword"
                    value={formData.confirmPassword}
                    onChange={handleChange}
                    required
                    disabled={loading || success}
                  />
                </div>

                <button 
                  type="submit" 
                  className="btn btn-primary w-100"
                  disabled={loading || success}
                >
                  {loading ? 'Rejestracja...' : 'Zarejestruj'}
                </button>
              </form>

              <div className="text-center mt-3">
                <span>Masz już konto? </span>
                <Link to="/login">Zaloguj się</Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Register