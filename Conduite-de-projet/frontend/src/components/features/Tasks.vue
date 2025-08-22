<template>
  <div class="task-layout">
    <AppSidebar />
    <div class="main-content">
      <AppHeader />
      <div class="task">
        <h1 class="title">Gestion des tâches</h1>
        
        <!-- Floating Add Task Button -->
        <button class="add-task-button" @click="openModal">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
        </button>

        <div v-if="error" class="error">{{ error }}</div>

        <!-- Modal to Create Task -->
        <div v-if="isModalOpen" class="modal-overlay" @click="closeModal">
          <div class="modal" @click.stop>
            <h2>
              Créer une nouvelle tâche
              <button class="modal-close" @click="closeModal">&times;</button>
            </h2>
            <form @submit.prevent="addTask" class="task-form">
              <div class="form-group">
                <label for="title">Titre de la tâche</label>
                <input 
                  v-model="newTask.title" 
                  id="title" 
                  type="text" 
                  placeholder="Saisir un titre" 
                  class="task-input" 
                  required 
                />
              </div>
              <div class="form-group">
                <label for="description">Description</label>
                <textarea 
                  v-model="newTask.description" 
                  id="description" 
                  placeholder="Ajouter une description"
                  class="task-textarea"
                ></textarea>
              </div>
              <div class="form-group">
                <label for="status">Statut</label>
                <select v-model="newTask.status" id="status" class="task-select">
                  <option disabled value="">Sélectionner un statut</option>
                  <option value="PENDING">En attente</option>
                  <option value="IN_PROGRESS">En cours</option>
                  <option value="COMPLETED">Terminé</option>
                </select>
              </div>
              <div class="form-group">
                <label for="deadline">Échéance</label>
                <input 
                  v-model="newTask.deadline" 
                  id="deadline" 
                  type="datetime-local" 
                  class="task-input" 
                />
              </div>
              <div class="form-group">
                <label for="user">Utilisateur</label>
                <select v-model="selectedUserId" id="userDeveloping" class="task-select">
                  <option disabled value="">Sélectionner un utilisateur</option>
                  <option value="">Aucun</option>
                  <option v-for="user in users" :key="user.id" :value="user.id">{{ user.username }}</option>
                </select>
              </div>
              <div class="modal-actions">
                <button type="submit" class="button">Ajouter la tâche</button>
                <button type="button" @click="closeModal" class="button-danger">Annuler</button>
              </div>
            </form>
          </div>
        </div>

        <!-- Modal to Edit Task -->
        <div v-if="isEditModalOpen" class="modal-overlay" @click="closeEditModal">
          <div class="modal" @click.stop>
            <h2>
              Modifier la tâche
              <button class="modal-close" @click="closeEditModal">&times;</button>
            </h2>
            <form @submit.prevent="editTask" class="task-form">
              <div class="form-group">
                <label for="edit-title">Titre de la tâche</label>
                <input 
                  v-model="editingTask.title" 
                  id="edit-title" 
                  type="text" 
                  placeholder="Modifier le titre" 
                  class="task-input" 
                  required 
                />
              </div>
              <div class="form-group">
                <label for="edit-description">Description</label>
                <textarea 
                  v-model="editingTask.description" 
                  id="edit-description" 
                  placeholder="Modifier la description"
                  class="task-textarea"
                ></textarea>
              </div>
              <div class="form-group">
                <label for="edit-status">Statut</label>
                <select v-model="editingTask.status" id="edit-status" class="task-select">
                  <option disabled value="">Sélectionner un statut</option>
                  <option value="PENDING">En attente</option>
                  <option value="IN_PROGRESS">En cours</option>
                  <option value="COMPLETED">Terminé</option>
                </select>
              </div>
              <div class="form-group">
                <label for="edit-deadline">Échéance</label>
                <input 
                  v-model="editingTask.deadline" 
                  id="edit-deadline" 
                  type="datetime-local" 
                  class="task-input" 
                />
              </div>
              <div class="form-group">
                <label for="user">Utilisateur</label>
                <select v-model="editingTask.userDeveloping" id="edit-userDeveloping" class="task-select">
                  <option disabled value="">Sélectionner un utilisateur</option>
                  <option value="">Aucun</option>
                  <option v-for="user in users" :key="user.id" :value="user.id">{{ user.username }}</option>
                </select>
              </div>
              <div class="modal-actions">
                <button type="submit" class="button">Enregistrer les modifications</button>
                <button type="button" @click="closeEditModal" class="button-danger">Annuler</button>
              </div>
            </form>
          </div>
        </div>

        <!-- Task List -->
        <div class="task-list">
          <div 
            v-for="task in tasks" 
            :key="task.id" 
            class="task-card"
          >
            <div class="task-header">
              <h2 class="task-title">{{ task.title }}</h2>
              <div class="task-actions">
                <button @click="openEditModal(task)" class="edit-button">
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M17 3a2.828 2.828 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5L17 3z"></path>
                  </svg>
                </button>
                <button 
                  @click="deleteTask(projectId, task.id)" 
                  class="delete-button"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="3 6 5 6 21 6">
                    </polyline>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                  </svg>
                </button>
              </div>
            </div>
            <div class="task-body">
              <p class="task-description">{{ task.description }}</p>
              <div class="task-meta">
                <span :class="['task-status', `task-status-${task.status}`]">
                  Statut: {{ getStatusLabel(task.status) }}
                </span>
                <span class="task-deadline">Échéance: {{ formatDate(task.deadline) }}</span>
                <span class="task-creation">Créé le: {{ formatDate(task.creationDate) }}</span>
                <span class="task-assigned-to">
                  Assigné à : {{ task.userDeveloping?.username || 'Aucun utilisateur' }}
                </span>
              </div>
            </div>
            <div class="task-footer">
              <label class="checkbox-container">
                <button 
                class="toggle-status-button" 
                @click="toggleTaskStatus(task)"
              >
                {{ task.completed ? 'Marquer comme incomplet' : 'Marquer comme complet' }}
              </button>
                <span class="checkmark"></span>
                Marquer comme {{ task.completed ? 'incomplet' : 'complet' }}
              </label>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import AppSidebar from '../dashcomp/Sidebar.vue';
import AppHeader from '../dashcomp/Header.vue';
import { taskService } from '@/services/api';

const tasks = ref([]);
const error = ref(null);
const route = useRoute();
const projectId = route.params.id;
const users = ref([]);
const selectedUserId = ref(null);
const isEditModalOpen = ref(false);
const editingTask = ref({});

const newTask = ref({
  title: '',
  description: '',
  status: '',
  deadline: '',
  completed: false
});

const isModalOpen = ref(false);

const openEditModal = (task) => {
  editingTask.value = { ...task };
  isEditModalOpen.value = true;
};

const closeEditModal = () => {
  isEditModalOpen.value = false;
  editingTask.value = {}; // Réinitialiser la tâche en cours d'édition
};

const fetchTasks = async () => {
  try {
    const response = await taskService.getAllTasks(projectId);
    tasks.value = response.data;
    console.log("tasks : ")
    console.log( tasks.value)
  } catch (err) {
    error.value = 'Error fetching tasks: ' + err.message;
  }
};

const addTask = async () => {
  if (!newTask.value.title.trim()) return;

  try {
    const taskData = {
      ...newTask.value,
      creationDate: new Date().toISOString(),
      userId: selectedUserId.value,
      projectId: projectId
    };
    console.log(taskData)
    const response = await taskService.createTask(projectId, taskData);
    tasks.value.push(response.data);
    newTask.value = { title: '', description: '', status: '', deadline: '', completed: false, userDeveloping: '' };
    selectedUserId.value = null;  // Réinitialiser la sélection de l'utilisateur
    closeModal(); // Fermer le modal après la création de la tâche
  } catch (err) {
    error.value = 'Error adding task: ' + err.message;
  }
};

const editTask = async () => {
  try {
    const updatedTask = { ...editingTask.value, userId: editingTask.value.userDeveloping };
    const response = await taskService.updateTask(projectId, updatedTask.id, updatedTask);
    const index = tasks.value.findIndex(task => task.id === updatedTask.id);
    if (index !== -1) {
      tasks.value[index] = response.data;
    }
    closeEditModal(); // Fermer le modal après la mise à jour
    fetchTasks();
  } catch (err) {
    error.value = 'Erreur lors de la mise à jour de la tâche : ' + err.message;
  }
};

const fetchUsers = async () => {
  try {
    const response = await taskService.getUsers();  // API pour récupérer les utilisateurs
    users.value = response;
  } catch (err) {
    error.value = 'Erreur lors de la récupération des utilisateurs: ' + err.message;
  }
};
const toggleTaskStatus = async (task) => {
  try {
    const updatedTask = { 
      ...task, 
      completed: !task.completed, 
      userId: task.userDeveloping?.id 
    };

    const response = await taskService.updateTask(projectId, task.id, updatedTask);

    const index = tasks.value.findIndex(t => t.id === task.id);
    
    if (index !== -1) {
      tasks.value[index] = response.data; 
    }
  } catch (err) {
    error.value = 'Error updating task: ' + err.message; 
  }
};

const deleteTask = async (projectId, id) => {
  try {
    await taskService.deleteTask(projectId, id);
    tasks.value = tasks.value.filter(task => task.id !== id);
  } catch (err) {
    error.value = 'Error deleting task: ' + err.message;
  }
};

const formatDate = (date) => {
  return date ? new Date(date).toLocaleString() : 'Non spécifié';
};

const openModal = () => {
  isModalOpen.value = true;
};

const closeModal = () => {
  isModalOpen.value = false;
};

const getStatusLabel = (status) => {
  const statusLabels = {
    PENDING: 'En attente',
    IN_PROGRESS: 'En cours',
    COMPLETED: 'Terminé'
  };
  return statusLabels[status] || status;
};

onMounted(() => {
  fetchTasks();
  fetchUsers();
});
</script>

<style scoped>
.task-layout {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #121212 0%, #1e1e1e 100%);
  color: #e6e6e6;
}

.main-content {
  flex: 1;
  background-color: #1b1b1b;
}

.task {
  padding: 2rem;
}

.title {
  text-align: center;
  max-width: 100%;
  margin: 0 auto 2rem;
  padding: 1rem;
  font-size: 2.5rem;
  font-weight: 700;
  color: transparent;
  background: linear-gradient(45deg, #21b8ff, #1e90ff);
  background-clip: text;
  -webkit-background-clip: text;
  letter-spacing: 1px;
  text-transform: uppercase;
  position: relative;
}

.title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 100px;
  height: 4px;
  background: linear-gradient(45deg, #21b8ff, #1e90ff);
  border-radius: 2px;
}

.add-task-button {
  position: fixed;
  bottom: 2rem;
  right: 2rem;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(45deg, #21b8ff, #1e90ff);
  color: white;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 20px rgba(33, 184, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 100;
}

.add-task-button:hover {
  transform: scale(1.1) rotate(90deg);
  box-shadow: 0 15px 25px rgba(33, 184, 255, 0.4);
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(5px);
}

.modal {
  position: relative;
  width: 100%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  background: linear-gradient(135deg, #2a2a2a 0%, #1e1e1e 100%);
  border-radius: 1rem;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.3);
  padding: 2rem;
  animation: modalSlideIn 0.3s ease-out;
}

.modal h2 {
  position: relative;
  margin-bottom: 1.5rem;
}

.modal-close {
  position: absolute;
  top: 0;
  right: 0;
  background: none;
  border: none;
  color: #ff4444;
  font-size: 1.5rem;
  cursor: pointer;
  transition: color 0.3s ease;
}

.modal-close:hover {
  color: #ff6b6b;
}



.task-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr); /* Changed from auto-fit to a fixed 2-column layout */
  gap: 1rem;
}

@media (max-width: 1200px) {
  .task-list {
    grid-template-columns: 1fr; /* Single column on smaller screens */
  }
}

.task-card {
  background: #2a2a2a;
  border-radius: 1rem;
  padding: 1.5rem;
  padding-bottom: 3rem; /* Extra space for checkbox */
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  border: 1px solid #404040;
  position: relative;
  overflow: hidden;
}

.task-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.task-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #21b8ff;
}

.task-actions {
  display: flex;
  gap: 0.5rem;
}

.edit-button {
  background-color: #f0ad4e;
  color: white;
  border: none;
  padding: 5px 10px;
  border-radius: 0.25rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.edit-button:hover {
  background-color: #ec971f;
}

.delete-button {
  background: none;
  border: none;
  color: #ff4444;
  cursor: pointer;
  font-size: 1.5rem;
  transition: color 0.3s ease;
}

.delete-button:hover {
  color: #ff6b6b;
}

.task-body {
  background: #252525;
  border-radius: 0.5rem;
  padding: 1rem;
  margin-bottom: 1rem;
}

.task-meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: #a0a0a0;
}

.task-status {
  display: inline-block;
  padding: 0.25rem 0.5rem;
  border-radius: 0.25rem;
  font-size: 0.75rem;
  font-weight: 600;
}

.task-status-PENDING {
  background-color: rgba(255, 165, 0, 0.2);
  color: #ffa500;
}

.task-status-IN_PROGRESS {
  background-color: rgba(33, 184, 255, 0.2);
  color: #21b8ff;
}

.task-status-COMPLETED {
  background-color: rgba(0, 255, 0, 0.2);
  color: #00ff00;
}

.task-footer {
  position: absolute;
  bottom: 0.5rem;
  right: 0.5rem;
  display: flex;
  align-items: center;
}

.toggle-status-button {
  background-color: #3b82f6;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 0.25rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.toggle-status-button:hover {
  background-color: #2563eb;
}
.button {
  background-color: #3b82f6;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 0.25rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.button:hover {
  background-color: #2563eb;
}

.button-danger {
  background-color: #ef4444;
  color: white;
  border: none;
  padding: 0 .5rem 1rem;
  border-radius: 0.25rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.button-danger:hover {
  background-color: #dc2626;
}
</style>