<template>
  <div class="dashboard">
    <AppSidebar />
    <div class="main-content">
      <AppHeader />
      <main class="main">
        <div class="header-actions">
          <h1 class="main-title">Projects</h1>
          <button @click="showCreateForm = true" class="button">
            <PlusSquare class="w-4 h-4 mr-2" />
            New Project
          </button>
        </div>

        <!-- Error Alert -->
        <div v-if="error" class="error-alert">
          <span>{{ error }}</span>
          <button @click="error = null" class="button-icon">
            <span class="sr-only">Close</span>
            <X class="h-5 w-5" />
          </button>
        </div>

        <!-- Success Alert -->
        <div v-if="successMessage" class="success-alert">
          <span>{{ successMessage }}</span>
          <button @click="successMessage = null" class="button-icon">
            <span class="sr-only">Close</span>
            <X class="h-5 w-5" />
          </button>
        </div>

        <!-- Create Project Modal -->
        <div v-if="showCreateForm" class="modal-overlay">
          <div class="modal">
            <div class="modal-header">
              <h2>Create New Project</h2>
              <button @click="closeCreateModal" class="button-icon">
                <X class="h-5 w-5" />
              </button>
            </div>
            <form @submit.prevent="createNewProject" class="create-form">
              <div class="form-group">
                <label for="name">Project Name</label>
                <input 
                  v-model="newProject.name" 
                  type="text" 
                  id="name" 
                  required 
                  class="input"
                  :class="{ 'error': validationErrors.name }"
                />
                <span v-if="validationErrors.name" class="error-text">
                  {{ validationErrors.name }}
                </span>
              </div>
              
              <div class="form-group">
                <label for="description">Description</label>
                <textarea 
                  v-model="newProject.description" 
                  id="description" 
                  class="input"
                  :class="{ 'error': validationErrors.description }"
                ></textarea>
                <span v-if="validationErrors.description" class="error-text">
                  {{ validationErrors.description }}
                </span>
              </div>

              <div class="form-group">
                <label for="status">Status</label>
                <select v-model="newProject.status" id="status" class="input">
                  <option value="PLANNING">Planning</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="COMPLETED">Completed</option>
                  <option value="ON_HOLD">On Hold</option>
                </select>
              </div>

              <div class="modal-actions">
                <button type="button" @click="closeCreateModal" class="button secondary">
                  Cancel
                </button>
                <button type="submit" class="button" :disabled="isSubmitting">
                  {{ isSubmitting ? 'Creating...' : 'Create Project' }}
                </button>
              </div>
            </form>
          </div>
        </div>

        <!-- Edit Project Modal -->
        <div v-if="showEditForm" class="modal-overlay">
          <div class="modal">
            <div class="modal-header">
              <h2>Edit Project</h2>
              <button @click="closeEditModal" class="button-icon">
                <X class="h-5 w-5" />
              </button>
            </div>
            <form @submit.prevent="saveProjectChanges" class="edit-form">
              <div class="form-group">
                <label for="edit-name">Project Name</label>
                <input 
                  v-model="editProject.name" 
                  type="text" 
                  id="edit-name" 
                  required 
                  class="input"
                  :class="{ 'error': validationErrors.name }"
                />
                <span v-if="validationErrors.name" class="error-text">
                  {{ validationErrors.name }}
                </span>
              </div>
              
              <div class="form-group">
                <label for="edit-description">Description</label>
                <textarea 
                  v-model="editProject.description" 
                  id="edit-description" 
                  class="input"
                  :class="{ 'error': validationErrors.description }"
                ></textarea>
                <span v-if="validationErrors.description" class="error-text">
                  {{ validationErrors.description }}
                </span>
              </div>

              <div class="form-group">
                <label for="edit-status">Status</label>
                <select v-model="editProject.status" id="edit-status" class="input">
                  <option value="PLANNING">Planning</option>
                  <option value="IN_PROGRESS">In Progress</option>
                  <option value="COMPLETED">Completed</option>
                  <option value="ON_HOLD">On Hold</option>
                </select>
              </div>

              <div class="modal-actions">
                <button type="button" @click="closeEditModal" class="button secondary">
                  Cancel
                </button>
                <button type="submit" class="button">
                  Save
                </button>
              </div>
            </form>
          </div>
        </div>

        <!-- Projects Grid -->
        <div class="grid">
          <AppCard 
            v-for="project in sortedProjects" 
            :key="project.id"
            :title="project.name"
            :icon="FolderIcon"
          >
            <p class="project-description">{{ project.description }}</p>
            <div class="project-stats">
              <div class="stat-item">
                <AlertCircle class="w-4 h-4" />
                <span>{{ project.openIssues || 0 }} Issues</span>
              </div>
              <div class="stat-item">
                <CheckSquare class="w-4 h-4" />
                <span>{{ project.pendingTasks || 0 }} Tasks</span>
              </div>
            </div>
            <div class="status-bar">
              <span class="status" :class="getStatusClass(project.status)"></span>
              <span class="status-text">{{ formatStatus(project.status) }}</span>
            </div>
            <div class="card-actions">
              <button @click="viewProjectDashboard(project.id)" class="button">
                <LayoutDashboard class="w-4 h-4 mr-2" />
                Dashboard
              </button>
              <button 
                v-if="project.status !== 'ARCHIVED'"
                @click="confirmArchive(project)" 
                class="button secondary"
              >
                <Archive class="w-4 h-4 mr-2" />
                Archive
              </button>
              <button 
                @click="openEditModal(project)" 
                class="button secondary"
              >
                <Edit class="w-4 h-4 mr-2" />
                Edit
              </button>
              <button 
                @click="confirmDelete(project)" 
                class="button-danger"
              >
                <Trash2 class="w-4 h-4 mr-2" />
                Delete
              </button>
            </div>
          </AppCard>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { 
  Folder as FolderIcon, 
  X, 
  Archive, 
  Trash2, 
  AlertCircle,
  CheckSquare,
  LayoutDashboard,
  PlusSquare, 
  Edit
} from 'lucide-vue-next';
import AppSidebar from './dashcomp/Sidebar.vue';
import AppHeader from './dashcomp/Header.vue';
import AppCard from './dashcomp/Card.vue';
import { authentificationService, projectService, taskService, issueService } from '@/services/api';

// Vue Router
const router = useRouter();
const route = useRoute();

// State Variables
const user = ref(null);
const projects = ref([]);
const error = ref(null);
const successMessage = ref(null);
const showCreateForm = ref(false);
const showEditForm = ref(false);
const isSubmitting = ref(false);
const validationErrors = ref({});
const selectedProject = ref(null);
const localUser = route.state?.user || JSON.parse(localStorage.getItem('user'));


// New Project Form
const newProject = ref({
  name: '',
  description: '',
  status: 'PLANNING'
});

// Edit Project Form
const editProject = ref({
  name: '',
  description: '',
  status: 'PLANNING',
});

/**
 * Validates a project object and returns validation errors.
 * @param {Object} project - The project object to validate.
 * @returns {Object} - Errors object.
 */
const validateProject = (project) => {
  const errors = {};

  if (!project.name?.trim()) {
    errors.name = 'Project name is required';
  }

  if (!project.description?.trim()) {
    errors.description = 'Project description is required';
  }

  return errors;
};

/**
 * Handles creating a new project.
 */
 const createNewProject = async () => {
  try {
    isSubmitting.value = true;
    validationErrors.value = {};

    // Validate the project details
    const errors = validateProject(newProject.value);
    if (Object.keys(errors).length > 0) {
      validationErrors.value = errors;
      return;
    }

    // Create the project via the service
    const response = await projectService.createProject(localUser.username,newProject.value);

    // Add the new project to the list
    const createdProject = response.data;
    projects.value.unshift(createdProject);
    //await projectService.assignUserToProject(localUser.username,createdProject.id)



    // Emit project ID or index
    const projectIndex = projects.value.findIndex(p => p.id === createdProject.id);
    console.log(`New Project Created: ID - ${createdProject.id}, Index - ${projectIndex}`);

    // Optionally call additional APIs with ID or index
    await fetchProjectStats(createdProject.id);

    // Reset form and display success message
    closeCreateModal();
    successMessage.value = "Project created successfully";
  } catch (err) {
    error.value = err.response?.data?.message || 'Error creating project';
    console.error('Error:', err);
  } finally {
    isSubmitting.value = false;
  }
};
const viewProjectDashboard = (id) => {
  router.push(`/projects/${id}/dashboard`);
};

const getStatusClass = (status) => {
  return `status-${status.toLowerCase().replace('_', '-')}`;
};

const formatStatus = (status) => {
  return status.replace('_', ' ');
};


/**
 * Closes the create project modal and resets the form.
 */
const closeCreateModal = () => {
  showCreateForm.value = false;
  validationErrors.value = {};
  newProject.value = {
    name: '',
    description: '',
    status: 'PLANNING'
  };
};

/**
 * Fetches project statistics (tasks and issues) for a specific project.
 * @param {number} projectId - ID of the project to fetch stats for.
 */
 const fetchProjectStats = async (projectId) => {
  if (!projectId) {
    console.error('Project ID is undefined');
    return;
  }

  try {
    const [tasks, issues] = await Promise.all([
      taskService.getAllTasks(projectId),
      issueService.getAllIssues(projectId)
    ]);

    const projectIndex = projects.value.findIndex(p => p.id === projectId);
    if (projectIndex !== -1) {
      projects.value[projectIndex] = {
        ...projects.value[projectIndex],
        pendingTasks: tasks.data?.filter(task => !task.completed).length || 0,
        openIssues: issues.data?.filter(issue => issue.status === 'OPEN').length || 0
      };
    }
  } catch (err) {
    console.error(`Error fetching stats for project ${projectId}:`, err);
  }
};
/**
 * Fetches the currently authenticated user.
 */


/**
 * Fetches all projects for the authenticated user.
 */
 const fetchProjects = async () => {
  try {
    if (!localUser  || !localUser .username) {
      error.value = 'User  not authenticated';
      return;
    }

    const response = await projectService.getProjectsByID(localUser .username);
    projects.value = response.data;

    // Log the fetched projects to verify their structure
    console.log('Fetched Projects:', projects.value);


    // Fetch stats for each project using the correct project ID
    await Promise.all(projects.value.map(project => {
      // Ensure we access the id property correctly
      const projectId = project.id; // Access the id property
      console.log('Fetching stats for project ID:', projectId); // Log the project ID
      return fetchProjectStats(projectId);
    }));
  } catch (err) {
    error.value = err.response?.data?.message || 'Error fetching projects';
    console.error('Error:', err);
  }
};
const confirmArchive = async (project) => {
  if (confirm(`Are you sure you want to archive "${project.name}"?`)) {
    try {
      await projectService.archiveProject(project.id);
      await fetchProjects();
      successMessage.value = "Project archived successfully";
    } catch (err) {
      error.value = err.response?.data?.message || 'Error archiving project';
      console.error('Archive error:', err);
    }
  }
};

const openEditModal = (project) => {
  selectedProject.value = project;
  editProject.value = { ...project }; // Copier les données pour ne pas modifier directement l'original
  showEditForm.value = true;
};

const closeEditModal = () => {
  showEditForm.value = false;
  selectedProject.value = null;
  editProject.value = {
    name: '',
    description: '',
    status: 'PLANNING',
  };
};

const saveProjectChanges = async () => {
  try {
    validationErrors.value = {};

    // Valider les données
    const errors = validateProject(editProject.value);
    if (Object.keys(errors).length > 0) {
      validationErrors.value = errors;
      return;
    }

    // Mettre à jour via le service API
    await projectService.updateProject(selectedProject.value.id, editProject.value);

    // Mettre à jour la liste locale des projets
    const projectIndex = projects.value.findIndex(p => p.id === selectedProject.value.id);
    if (projectIndex !== -1) {
      projects.value[projectIndex] = { ...editProject.value };
    }

    // Réinitialiser et afficher un message de succès
    closeEditModal();
    successMessage.value = "Project updated successfully";
  } catch (err) {
    error.value = err.response?.data?.message || 'Error updating project';
    console.error('Error updating project:', err);
  }
};

const confirmDelete = async (project) => {
  if (confirm(`Are you sure you want to delete "${project.name}"? This action cannot be undone.`)) {
    try {
      await projectService.deleteProject(project.id);
      projects.value = projects.value.filter(p => p.id !== project.id);
      successMessage.value = "Project deleted successfully";
    } catch (err) {
      error.value = err.response?.data?.message || 'Error deleting project';
      console.error('Delete error:', err);
    }
  }
};



/**
 * Computed property to sort projects by status and creation date.
 */
const sortedProjects = computed(() => {
  return [...projects.value].sort((a, b) => {
    if (a.status === 'ARCHIVED') return 1;
    if (b.status === 'ARCHIVED') return -1;
    return new Date(b.createdAt) - new Date(a.createdAt);
  });
});

// Lifecycle Hook
onMounted(async () => {
  await fetchProjects();
});

</script>



<style scoped>
.dashboard {
  display: flex;
  min-height: 100vh;
  background-color: #1b1b1b;
  color: #e6e6e6;
}

.main-content {
  flex: 1;
  background-color: #1b1b1b;
}

.main {
  padding: 2.5rem;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
}

.project-description {
  color: #9ca3af;
  margin-bottom: 1rem;
  line-height: 1.5;
}

.project-stats {
  display: flex;
  gap: 1rem;
  margin-bottom: 1rem;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #9ca3af;
}

.status-bar {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.status {
  display: inline-block;
  width: 0.75rem;
  height: 0.75rem;
  border-radius: 50%;
}

.status-planning { background-color: #64748b; }
.status-in-progress { background-color: #3b82f6; }
.status-completed { background-color: #22c55e; }
.status-on-hold { background-color: #f59e0b; }
.status-archived { background-color: #6b7280; }

.status-text {
  color: #9ca3af;
  font-size: 0.875rem;
}

.card-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1rem;
  flex-wrap: wrap;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.success-alert {
  background-color: rgba(34, 197, 94, 0.1);
  border: 1px solid #22c55e;
  color: #22c55e;
  padding: 1rem;
  border-radius: 0.5rem;
  margin-bottom: 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.button-danger {
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #dc2626;
  color: white;
  padding: 0.5rem 1rem;
  border-radius: 0.375rem;
  border: none;
  cursor: pointer;
  transition: background-color 0.2s;
}

.button-danger:hover {
  background-color: #b91c1c;
}

.button {
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1rem;
  flex-wrap: wrap;
}
.dashboard {
  display: flex;
  min-height: 100vh;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Helvetica, Arial, sans-serif;
  background-color: #1b1b1b;
  color: #e6e6e6;
}

.main-content {
  flex: 1;
  background-color: #1b1b1b;
}

.main {
  padding: 2.5rem;
}

.error-text {
  color: #ff4444;
  font-size: 0.875rem;
  margin-top: 0.25rem;
}

.input.error {
  border-color: #ff4444;
}

.status {
  display: inline-block;
  width: 0.75rem;
  height: 0.75rem;
  border-radius: 50%;
  margin-right: 0.5rem;
}

.status-planning { background-color: #64748b; }
.status-in-progress { background-color: #3b82f6; }
.status-completed { background-color: #22c55e; }
.status-on-hold { background-color: #f59e0b; }
.status-archived { background-color: #6b7280; }

.button-icon {
  background: transparent;
  border: none;
  color: currentColor;
  padding: 0.25rem;
  cursor: pointer;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border: 0;
}
 .dashboard {
    display: flex;
    min-height: 100vh;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Helvetica, Arial, sans-serif;
    background-color: #1b1b1b;
    color: #e6e6e6;
  }
  .main-content {
    flex: 1;
    background-color: #1b1b1b;
  }
  .main {
    padding: 2.5rem;
  }
  .main-title {
    font-size: 1.5rem;
    font-weight: 600;
    margin-bottom: 2rem;
    color: #e6e6e6;
  }
  .grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
    gap: 2rem;
  }
  
  
.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: #2d2d2d;
  padding: 2rem;
  border-radius: 0.5rem;
  width: 90%;
  max-width: 500px;
}

.create-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.input {
  padding: 0.75rem;
  border: 1px solid #404040;
  border-radius: 0.25rem;
  background: #1b1b1b;
  color: #e6e6e6;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
}

.button.secondary {
  background-color: #404040;
}

.error-alert {
  background-color: #ff44444d;
  color: #ff4444;
  padding: 1rem;
  border-radius: 0.25rem;
  margin-bottom: 1rem;
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.card-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1rem;
}

.button-danger {
  background-color: #dc2626;
}

.button-danger:hover {
  background-color: #b91c1c;
}

.button-secondary {
  background-color: #4b5563;
}

.button-secondary:hover {
  background-color: #374151;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.input {
  width: 100%;
  padding: 0.75rem;
  background-color: #374151;
  border: 1px solid #4b5563;
  border-radius: 0.375rem;
  color: #e5e7eb;
}

.input:focus {
  outline: none;
  border-color: #21b8ff;
}
.button {
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #21b8ff;
  color: white;
  padding: 0.5rem 1rem;
  border-radius: 0.375rem;
  border: none;
  cursor: pointer;
  transition: background-color 0.2s;
}

</style>