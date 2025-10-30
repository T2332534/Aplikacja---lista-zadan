import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'
import { tasksAPI } from '../services/api'

function Tasks() {
  const [tasks, setTasks] = useState([])
  const [newTask, setNewTask] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  useEffect(() => {
    if (user) {
      loadTasks()
    }
  }, [user])

  const loadTasks = async () => {
    try {
      const response = await tasksAPI.getTasks(user.email)
      if (response.data.success) {
        setTasks(response.data.tasks)
      }
    } catch (error) {
      setError('Błąd podczas ładowania zadań')
    }
  }

  const handleAddTask = async (e) => {
    e.preventDefault()
    if (!newTask.trim()) return

    setLoading(true)
    try {
      const response = await tasksAPI.addTask(user.email, newTask.trim())
      if (response.data.success) {
        setNewTask('')
        loadTasks() // Odśwież listę zadań
      }
    } catch (error) {
      setError('Błąd podczas dodawania zadania')
    } finally {
      setLoading(false)
    }
  }

  const handleDeleteTask = async (taskId) => {
    try {
      const response = await tasksAPI.deleteTask(user.email, taskId)
      if (response.data.success) {
        loadTasks() // Odśwież listę zadań
      }
    } catch (error) {
      setError('Błąd podczas usuwania zadania')
    }
  }

  const handleToggleTask = async (taskId, currentDone) => {
    try {
      const response = await tasksAPI.updateTask(user.email, taskId, !currentDone)
      if (response.data.success) {
        loadTasks() // Odśwież listę zadań
      }
    } catch (error) {
      setError('Błąd podczas aktualizacji zadania')
    }
  }

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <div className="container">
      <div className="row justify-content-center">
        <div className="col-md-8 col-lg-6">
          <div className="card shadow mt-4">
            <div className="card-header d-flex justify-content-between align-items-center">
              <h4 className="mb-0">Lista zadań</h4>
              <div>
                <span className="me-3">Witaj, {user?.email}</span>
                <button 
                  className="btn btn-outline-secondary btn-sm"
                  onClick={handleLogout}
                >
                  Wyloguj
                </button>
              </div>
            </div>
            
            <div className="card-body">
              {error && (
                <div className="alert alert-danger" role="alert">
                  {error}
                </div>
              )}

              <form onSubmit={handleAddTask} className="mb-4">
                <div className="input-group">
                  <input
                    type="text"
                    className="form-control"
                    placeholder="Dodaj nowe zadanie..."
                    value={newTask}
                    onChange={(e) => setNewTask(e.target.value)}
                    disabled={loading}
                  />
                  <button 
                    type="submit" 
                    className="btn btn-primary"
                    disabled={loading || !newTask.trim()}
                  >
                    {loading ? 'Dodawanie...' : 'Dodaj'}
                  </button>
                </div>
              </form>

              {tasks.length === 0 ? (
                <p className="text-center text-muted">Brak zadań. Dodaj swoje pierwsze zadanie!</p>
              ) : (
                <div className="list-group">
                  {tasks.map(task => (
                    <div key={task.id} className="list-group-item d-flex justify-content-between align-items-center">
                      <div className="d-flex align-items-center">
                        <input
                          type="checkbox"
                          className="form-check-input me-3"
                          checked={task.done}
                          onChange={() => handleToggleTask(task.id, task.done)}
                        />
                        <span 
                          className={task.done ? 'text-decoration-line-through text-muted' : ''}
                        >
                          {task.text}
                        </span>
                      </div>
                      <button
                        className="btn btn-outline-danger btn-sm"
                        onClick={() => handleDeleteTask(task.id)}
                      >
                        Usuń
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Tasks