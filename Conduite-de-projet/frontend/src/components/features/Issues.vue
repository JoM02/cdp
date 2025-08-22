<template>
  <div class="issues-layout">
    <AppSidebar />
  <div class="main-content">
    <AppHeader />
  <div class="issues">

    <h1 class="title">Gestion des Issues</h1>
 
    <div v-if="error" class="error">{{ error }}</div>

            <!-- Floating Add issue Button -->
      <button class="add-issue-button" @click="openModal">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
        </button>

        <div v-if="error" class="error">{{ error }}</div>


    <!-- Modal to Create Issue -->
    <div v-if="isModalOpen" class="modal-overlay" @click="closeModal">
      <div class="modal" @click.stop>
        <h2>Créer une nouvelle issue</h2>
        <form @submit.prevent="addIssue" class="issue-form">
          <div class="form-group">
            <label for="title">Titre de l'issue</label>
            <input 
              v-model="newIssue.title" 
              id="title" 
              type="text" 
              placeholder="Saisir un titre" 
              class="issue-input" 
              required 
            />
          </div>
          <div class="form-group">
            <label for="description">Description</label>
            <textarea 
              v-model="newIssue.description" 
              id="description" 
              placeholder="Ajouter une description"
              class="issue-textarea"
            ></textarea>
          </div>
          <div class="form-group">
            <label for="priority">Priorité</label>
            <select v-model="newIssue.priority" id="priority" class="issue-select">
              <option disabled value="">Sélectionner une priorité</option>
              <option value="HIGH">Haute</option>
              <option value="MEDIUM">Moyenne</option>
              <option value="LOW">Basse</option>
            </select>
          </div>
          <button type="submit" class="button">Ajouter l'issue</button>
          <button type="button" @click="closeModal" class="button-danger">Annuler</button>
        </form>
      </div>
    </div>

    <!-- Ajouter un modal similaire à celui pour ajouter une issue -->
  <div v-if="isEditModalOpen" class="modal-overlay" @click="closeEditModal">
    <div class="modal" @click.stop>
      <h2>Modifier une issue</h2>
      <form @submit.prevent="editIssue" class="issue-form">
        <div class="form-group">
          <label for="edit-title">Titre de l'issue</label>
          <input
            v-model="currentIssue.title"
            id="edit-title"
            type="text"
            placeholder="Modifier le titre"
            class="issue-input"
            required
          />
        </div>
        <div class="form-group">
          <label for="edit-description">Description</label>
          <textarea
            v-model="currentIssue.description"
            id="edit-description"
            placeholder="Modifier la description"
            class="issue-textarea"
          ></textarea>
        </div>
        <div class="form-group">
          <label for="edit-priority">Priorité</label>
          <select v-model="currentIssue.priority" id="edit-priority" class="issue-select">
            <option value="HIGH">Haute</option>
            <option value="MEDIUM">Moyenne</option>
            <option value="LOW">Basse</option>
          </select>
        </div>
        <button type="submit" class="button">Enregistrer</button>
        <button type="button" @click="closeEditModal" class="button-danger">Annuler</button>
      </form>
    </div>
  </div>

    <!-- Issue List -->
    <div class="issue-list">
      <div 
        v-for="issue in issues" 
        :key="issue.id" 
        class="issue-card"
      >
        <div class="issue-header">
          <h2 class="issue-title">{{ issue.title }}</h2>
          <button 
            @click="deleteIssue(projectId, issue.id)" 
            class="delete-button"
          >
            ×
          </button>
        </div>
        <div class="issue-body">
          <p class="issue-description">{{ issue.description }}</p>
          <div class="issue-meta">
            <span class="issue-priority">Priorité: {{ issue.priority }}</span>
            <span class="issue-status">Statut: {{ issue.status }}</span>
          </div>
        </div>
        <div class="issue-footer">
          <button 
            @click="updateIssueStatus(issue)" 
            class="button"
          >
            Marquer comme {{ issue.status === 'OPEN' ? 'Résolue' : 'Ouverte' }}
          </button>
          <button @click="openEditModal(issue)" class="button">Modifier</button>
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
import { issueService } from '@/services/api';

const issues = ref([]);
const error = ref(null);
const route = useRoute();
const projectId = route.params.id;
const isEditModalOpen = ref(false);
const currentIssue = ref({});

const newIssue = ref({
  title: '',
  description: '',
  priority: '',
  status: 'OPEN', // Default to OPEN
});

const isModalOpen = ref(false);

const openEditModal = (issue) => {
  currentIssue.value = { ...issue }; // Copier les données de l'issue pour édition
  isEditModalOpen.value = true;
};

const closeEditModal = () => {
  isEditModalOpen.value = false;
};

const fetchIssues = async () => {
  try {
    const response = await issueService.getIssuesByProject(projectId);
    issues.value = response.data;
  } catch (err) {
    error.value = 'Error fetching issues: ' + err.message;
    console.error('Error:', err);
  }
};

const addIssue = async () => {
  if (!newIssue.value.title.trim()) return;

  try {
    const issueData = {
      ...newIssue.value,
    };

    const response = await issueService.createIssue(projectId, issueData);
    issues.value.push(response.data);
    newIssue.value = { title: '', description: '', priority: '', status: '' };
    closeModal(); // Close modal after issue creation
  } catch (err) {
    console.error('Error adding issue:', err);
    error.value = 'Error adding issue: ' + err.message;
  }
};

const editIssue = async () => {
  try {
    const response = await issueService.updateIssue(projectId, currentIssue.value.id, currentIssue.value);
    const index = issues.value.findIndex((i) => i.id === currentIssue.value.id);
    if (index !== -1) {
      issues.value[index] = response.data;
    }
    closeEditModal();
  } catch (err) {
    console.error('Error editing issue:', err);
    error.value = 'Error editing issue: ' + err.message;
  }
};


const updateIssueStatus = async (issue) => {
  try {
    const updatedStatus = issue.status === 'OPEN' ? 'RESOLVED' : 'OPEN';
    const updatedIssue = { ...issue, status: updatedStatus };

    const response = await issueService.updateIssue(projectId, issue.id, updatedIssue);

    const index = issues.value.findIndex((i) => i.id === issue.id);
    if (index !== -1) {
      issues.value[index] = response.data; 
    }
  } catch (err) {
    console.error('Error updating issue status:', err);
  }
};

const deleteIssue = async (projectId, id) => {
  try {
    await issueService.deleteIssue(projectId, id);
    issues.value = issues.value.filter(issue => issue.id !== id);
  } catch (err) {
    error.value = 'Error deleting issue: ' + err.message;
    console.error('Error:', err);
  }
};


const openModal = () => {
  isModalOpen.value = true;
};

const closeModal = () => {
  isModalOpen.value = false;
};

onMounted(() => {
  fetchIssues();
});
</script>

<style scoped>
.issues-layout {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #121212 0%, #1e1e1e 100%);
  color: #e6e6e6;
}

.main-content {
  flex: 1;
  background-color: #1b1b1b;
}

.issues {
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

.error {
  color: #ff4444;
  margin-bottom: 1rem;
}

.issue-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  margin-bottom: 2rem;
}

.issue-input,
.issue-select,
.issue-textarea {
  padding: 0.5rem;
  border: 1px solid #404040;
  border-radius: 0.25rem;
  background: #2d2d2d;
  color: #e6e6e6;
}

.issue-textarea {
  resize: none;
}

.issue-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1rem;
}

.issue-card {
  background: #2a2a2a;
  border-radius: 1rem;
  padding: 1.5rem;
  padding-bottom: 3rem; /* Extra space for checkbox */
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  border: 1px solid #404040;
  position: relative;
  overflow: hidden;
}

.issue-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
}

.issue-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.issue-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #21b8ff;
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

.issue-body {
  background: #252525;
  border-radius: 0.5rem;
  padding: 1rem;
  margin-bottom: 1rem;
}

.issue-meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: #a0a0a0;
}

.issue-footer {
  display: flex;
  align-items: center;
  gap: 1rem; 
  margin-top: 1rem; 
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
  padding: 0.5rem 1rem;
  border-radius: 0.25rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.button-danger:hover {
  background-color: #dc2626;
}
.add-issue-button {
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

.add-issue-button:hover {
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

</style>