import axios from 'axios'

const API_BASE_URL = 'http://localhost:8080'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

export const authAPI = {
  register: (email, password) => 
    api.post('/register', { email, password }),
  
  login: (email, password) => 
    api.post('/login', { email, password }),
  
  resendVerification: (email) => 
    api.post('/resend-verification', { email })
}

export const tasksAPI = {
  getTasks: (email) => 
    api.get(`/tasks?email=${email}`),
  
  addTask: (email, text) => 
    api.post('/addTask', { email, text }),
  
  deleteTask: (email, taskId) => 
    api.delete('/deleteTask', { data: { email, taskId } }),
  
  updateTask: (email, taskId, done) => 
    api.put('/updateTask', { email, taskId, done })
}

export default api