<template>
  <div class="document-management">
    <AppSidebar />
    <div class="main-content">
      <AppHeader />
      <main class="main">
        <div class="header-actions">
          <h1 class="main-title">Project Documentation</h1>
        </div>
        <!-- Floating Add documentation Button -->
        <button class="add-documentation-button" @click="showCreateForm = true">
          <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
        </button>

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

        <!-- Create Document Modal -->
        <div v-if="showCreateForm" class="modal-overlay">
          <div class="modal">
            <div class="modal-header">
              <h2>Create New Document</h2>
              <button @click="closeCreateModal" class="button-icon">
                <X class="h-5 w-5" />
              </button>
            </div>
            <form @submit.prevent="createNewDocument" class="create-form">
              <div class="form-group">
                <label for="name">Document Title</label>
                <input 
                  v-model="newDocument.name" 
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
                <label for="content">Content</label>
                <textarea 
                  v-model="newDocument.content" 
                  id="content" 
                  class="input"
                  :class="{ 'error': validationErrors.content }"
                  rows="10"
                ></textarea>
                <span v-if="validationErrors.content" class="error-text">
                  {{ validationErrors.content }}
                </span>
              </div>

              <div class="modal-actions">
                <button type="button" @click="closeCreateModal" class="button secondary">
                  Cancel
                </button>
                <button type="submit" class="button" :disabled="isSubmitting">
                  {{ isSubmitting ? 'Creating...' : 'Create Document' }}
                </button>
              </div>
            </form>
          </div>
        </div>

        <!-- Edit Document Modal -->
        <div v-if="showEditForm" class="modal-overlay">
          <div class="modal">
            <div class="modal-header">
              <h2>Edit Document</h2>
              <button @click="closeEditModal" class="button-icon">
                <X class="h-5 w-5" />
              </button>
            </div>
            <form @submit.prevent="saveDocumentChanges" class="edit-form">
              <div class="form-group">
                <label for="edit-name">Document Title</label>
                <input 
                  v-model="editDocument.name" 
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
                <label for="edit-content">Content</label>
                <textarea 
                  v-model="editDocument.content" 
                  id="edit-content" 
                  class="input"
                  :class="{ 'error': validationErrors.content }"
                  rows="10"
                ></textarea>
                <span v-if="validationErrors.content" class="error-text">
                  {{ validationErrors.content }}
                </span>
              </div>

              <div class="modal-actions">
                <button type="button" @click="closeEditModal" class="button secondary">
                  Cancel
                </button>
                <button type="submit" class="button">
                  Save Changes
                </button>
              </div>
            </form>
          </div>
        </div>

        <!-- Documents Grid -->
        <div class="grid">
        <AppCard 
          v-for="doc in sortedDocuments" 
          :key="doc.id"
          :title="doc.name"
          :icon="FileTextIcon"
        >
          <div class="documentation-header">
            <h2 class="documentation-title">{{ doc.name }}</h2>
            <button 
              @click="confirmDelete(doc)" 
              class="delete-button"
            >
              ×
            </button>
          </div>
          <p class="document-preview">{{ truncateContent(doc.content) }}</p>
          <div class="document-meta">
            <span class="document-version">Version: {{ doc.version }}</span>
            <span class="document-date">Last updated: {{ formatDate(doc.updatedAt) }}</span>
          </div>
          <div class="card-actions">
            <button @click="viewDocument(doc)" class="button">
              <Eye class="w-4 h-4 mr-2" />
              View
            </button>
            <button @click="openEditModal(doc)" class="button secondary">
              <Edit class="w-4 h-4 mr-2" />
              Edit
            </button>
            <button v-if="!doc.archived" @click="confirmArchive(doc)" class="button secondary">
              <Archive class="w-4 h-4 mr-2" />
              Archive
            </button>
            <button v-else @click="confirmUnarchive(doc)" class="button secondary">
              <RotateCcw class="w-4 h-4 mr-2" />
              Unarchive
            </button>
          </div>
        </AppCard>
        </div>
      </main>
    </div>

    <!-- View Document Modal -->
    <div v-if="viewingDocument" class="modal-overlay">
      <div class="modal large-modal">
        <div class="modal-header">
          <h2>{{ viewingDocument.name }}</h2>
          <button @click="closeViewModal" class="button-icon">
            <X class="h-5 w-5" />
          </button>
        </div>
        <div class="document-content">
          {{ viewingDocument.content }}
        </div>
        <div class="modal-actions">
          <button @click="closeViewModal" class="button">
            Close
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { 
  FileText as FileTextIcon,
  X, 
  Archive, 
  Eye,
  Edit,
  PlusSquare,
  RotateCcw
} from 'lucide-vue-next';
import AppSidebar from '../dashcomp/Sidebar.vue';
import AppHeader from '../dashcomp/Header.vue';
import AppCard from '../dashcomp/Card.vue';
import { documentService } from '@/services/api';

const route = useRoute();
const projectId = route.params.id;

const documents = ref([]);
const error = ref(null);
const successMessage = ref(null);
const showCreateForm = ref(false);
const showEditForm = ref(false);
const isSubmitting = ref(false);
const validationErrors = ref({});
const selectedDocument = ref(null);
const viewingDocument = ref(null);

const newDocument = ref({
  name: '',
  content: '',
});

const editDocument = ref({
  name: '',
  content: '',
});

// Sort documents with archived ones at the bottom
const sortedDocuments = computed(() => {
  return [...documents.value].sort((a, b) => {
    if (a.archived && !b.archived) return 1;
    if (!a.archived && b.archived) return -1;
    return new Date(b.updatedAt) - new Date(a.updatedAt);
  });
});

const validateDocument = (document) => {
  const errors = {};
  
  if (!document.name?.trim()) {
    errors.name = 'Document title is required';
  }
  
  if (!document.content?.trim()) {
    errors.content = 'Document content is required';
  }
  
  return errors;
};

const createNewDocument = async () => {
  try {
    isSubmitting.value = true;
    validationErrors.value = {};

    const errors = validateDocument(newDocument.value);
    if (Object.keys(errors).length > 0) {
      validationErrors.value = errors;
      return;
    }

    const response = await documentService.createDocument(projectId, newDocument.value);
    documents.value.unshift(response.data);

    closeCreateModal();
    successMessage.value = "Document created successfully";
  } catch (err) {
    error.value = err.response?.data?.message || 'Error creating document';
    console.error('Error:', err);
  } finally {
    isSubmitting.value = false;
  }
};

const closeCreateModal = () => {
  showCreateForm.value = false;
  validationErrors.value = {};
  newDocument.value = {
    name: '',
    content: '',
  };
};

const fetchDocuments = async () => {
  try {
    const response = await documentService.getDocumentsByProject(projectId);
    documents.value = response.data;
  } catch (err) {
    error.value = err.response?.data?.message || 'Error fetching documents';
    console.error('Error:', err);
  }
};

const openEditModal = (document) => {
  selectedDocument.value = document;
  editDocument.value = { ...document };
  showEditForm.value = true;
};

const closeEditModal = () => {
  showEditForm.value = false;
  selectedDocument.value = null;
  editDocument.value = {
    name: '',
    content: '',
  };
};

const saveDocumentChanges = async () => {
  try {
    validationErrors.value = {};

    const errors = validateDocument(editDocument.value);
    if (Object.keys(errors).length > 0) {
      validationErrors.value = errors;
      return;
    }

    const response = await documentService.updateDocument(projectId, selectedDocument.value.id, editDocument.value);

    const documentIndex = documents.value.findIndex(d => d.id === selectedDocument.value.id);
    if (documentIndex !== -1) {
      documents.value[documentIndex] = response.data;
    }

    closeEditModal();
    successMessage.value = "Document updated successfully";
  } catch (err) {
    error.value = err.response?.data?.message || 'Error updating document';
    console.error('Error updating document:', err);
  }
};

const confirmArchive = async (document) => {
  if (confirm(`Are you sure you want to archive "${document.name}"?`)) {
    try {
      await documentService.archiveDocument(projectId, document.id);
      const updatedDoc = { ...document, archived: true };
      const index = documents.value.findIndex(d => d.id === document.id);
      if (index !== -1) {
        documents.value[index] = updatedDoc;
      }
      successMessage.value = "Document archived successfully";
    } catch (err) {
      error.value = err.response?.data?.message || 'Error archiving document';
      console.error('Archive error:', err);
    }
  }
};

const confirmUnarchive = async (document) => {
  if (confirm(`Are you sure you want to unarchive "${document.name}"?`)) {
    try {
      await documentService.unarchiveDocument(projectId, document.id);
      const updatedDoc = { ...document, archived: false };
      const index = documents.value.findIndex(d => d.id === document.id);
      if (index !== -1) {
        documents.value[index] = updatedDoc;
      }
      successMessage.value = "Document unarchived successfully";
    } catch (err) {
      error.value = err.response?.data?.message || 'Error unarchiving document';
      console.error('Unarchive error:', err);
    }
  }
};

const confirmDelete = async (document) => {
  if (confirm(`Are you sure you want to delete "${document.name}"?`)) {
    try {
      await documentService.deleteDocument(projectId, document.id);
      documents.value = documents.value.filter(doc => doc.id !== document.id);
      successMessage.value = "Document deleted successfully";
    } catch (err) {
      error.value = err.response?.data?.message || 'Error deleting document';
      console.error('Delete error:', err);
    }
  }
};

const viewDocument = (document) => {
  viewingDocument.value = document;
};

const closeViewModal = () => {
  viewingDocument.value = null;
};

const truncateContent = (content, maxLength = 100) => {
  if (content.length <= maxLength) return content;
  return content.substr(0, maxLength) + '...';
};

const formatDate = (dateString) => {
  return new Date(dateString).toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric'
  });
};

onMounted(async () => {
  await fetchDocuments();
});
</script>

<style scoped>
.document-management {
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
.add-documentation-button {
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

.add-documentation-button:hover {
  transform: scale(1.1) rotate(90deg);
  box-shadow: 0 15px 25px rgba(33, 184, 255, 0.4);
}
.document-preview {
  color: #9ca3af;
  margin-bottom: 1rem;
  line-height: 1.5;
}

.document-meta {
  display: flex;
  justify-content: space-between;
  color: #9ca3af;
  font-size: 0.875rem;
  margin-bottom: 1rem;
}
.grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr); 
  gap: 2rem; 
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

.success-alert, .error-alert {
padding: 1rem;
  border-radius: 0.5rem;
  margin-bottom: 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.success-alert {
  background-color: rgba(34, 197, 94, 0.1);
  border: 1px solid #22c55e;
  color: #22c55e;
}

.error-alert {
  background-color: rgba(220, 38, 38, 0.1);
  border: 1px solid #dc2626;
  color: #dc2626;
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

.button:hover {
  background-color: #1a9cdc;
}

.button.secondary {
  background-color: #4b5563;
}

.button.secondary:hover {
  background-color: #374151;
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

.large-modal {
  max-width: 800px;
}

.create-form, .edit-form {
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

.input.error {
  border-color: #dc2626;
}

.error-text {
  color: #dc2626;
  font-size: 0.875rem;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
  margin-top: 1rem;
}

.document-content {
  max-height: 60vh;
  overflow-y: auto;
  padding: 1rem;
  background: #1b1b1b;
  border-radius: 0.25rem;
  margin-bottom: 1rem;
}
.delete-button {
  background: none;
  border: none;
  color: #ff4444; /* Red color for the delete button */
  font-size: 1.5rem; /* Adjust size as needed */
  cursor: pointer;
  position: absolute; /* Position it absolutely */
  top: 1rem; /* Adjust top position */
  right: 1rem; /* Adjust right position */
  transition: color 0.3s ease;
}

.delete-button:hover {
  color: #ff6b6b; 
}

.documentation-header {
  position: relative; 
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.main-title {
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

.main-title::after {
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
</style>

