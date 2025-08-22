<template>
  <div class="dashboard">
    <AppSidebar />
    <div class="main-content">
      <AppHeader />
      <main class="main">
        <!-- Project Header -->
        <div class="header-actions">
          <h1 class="main-title">{{ project?.name || 'Project Dashboard' }}</h1>
          <div class="header-buttons">
            <button @click="fetchProjectData" class="button secondary">
              <RefreshCw class="w-4 h-4 mr-2" />
              Refresh
            </button>
          </div>
        </div>

        <!-- Error Alert -->
        <div v-if="error" class="error-alert">
          <span>{{ error }}</span>
          <button @click="error = null" class="button-icon">
            <span class="sr-only">Close</span>
            <X class="h-5 w-5" />
          </button>
        </div>

        <!-- Loading State -->
        <div v-if="loading" class="loading-state">
          <Loader class="w-8 h-8 animate-spin" />
          <p>Loading project data...</p>
        </div>

        <!-- Dashboard Grid -->
        <div v-else class="dashboard-grid">
          <!-- Tasks Card -->
          <AppCard title="Tasks Overview" :icon="CheckSquare">
            <div class="stat-grid">
              <div class="stat-item">
                <h3>Pending</h3>
                <p class="stat-value">{{ taskStats.pending }}</p>
              </div>
              <div class="stat-item">
                <h3>In progress</h3>
                <p class="stat-value">{{ taskStats.inprogress }}</p>
              </div>
              <div class="stat-item">
                <h3>Completed</h3>
                <p class="stat-value">{{ taskStats.completed }}</p>
              </div>
            </div>
            <div class="card-actions">
              <button @click="navigateToTasks" class="button">
                <List class="w-4 h-4 mr-2" />
                View Tasks
              </button>
            </div>
          </AppCard>

          <!-- Issues Card -->
          <AppCard title="Issues" :icon="AlertCircle">
            <div class="stat-grid">
              <div class="stat-item">
                <h3>Open</h3>
                <p class="stat-value">{{ issueStats.open }}</p>
              </div>
              <div class="stat-item">
                <h3>Resolved</h3>
                <p class="stat-value text-red-500">{{ issueStats.resolved }}</p>
              </div>
            </div>
            <div class="card-actions">
              <button @click="navigateToIssues" class="button">
                <ExternalLink class="w-4 h-4 mr-2" />
                View Issues
              </button>
            </div>
          </AppCard>

          <!-- Documents Card -->
          <AppCard title="Documents" :icon="File">
            <div class="stat-grid">
              <div class="stat-item">
                <h3>Total</h3>
                <p class="stat-value">{{ documentStats.total }}</p>
              </div>
              <div class="stat-item">
                <h3>Recent</h3>
                <p class="stat-value">{{ documentStats.recent }}</p>
              </div>
            </div>
            <div class="card-actions">
              <button @click="navigateToDocuments" class="button">
                <FolderOpen class="w-4 h-4 mr-2" />
                View Documents
              </button>
            </div>
          </AppCard>

          <!-- Release Card -->
          <AppCard title="Recent Releases" :icon="Tag">
            <div class="recent-files">
              <div v-for="file in recentFiles" :key="file.id" class="file-item">
                <span class="file-name">{{ file.name }}</span>
                <span :class="['status', `status-${file.status}`]">
                  {{ file.status }}
                </span>
              </div>
            </div>
            <div class="card-actions">
              <button @click="navigateToReleases" class="button">
                <Package class="button-icon" />
                View Files
              </button>
            </div>
          </AppCard>

          <!-- Tests Card -->
          <AppCard title="Tests" :icon="Beaker">
            <div class="card-content">
              <div class="empty-state">
                <Beaker class="empty-icon" />
                <p class="empty-text">Add your tests here.</p>
                <p class="empty-subtext">Get started by adding your test results!</p>
              </div>
            </div>
            <div class="card-actions">
              <button @click="navigateToTests" class="button">
                <ClipboardList class="button-icon" />
                View Tests
              </button>
            </div>
          </AppCard>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import {
  CheckSquare,
  AlertCircle,
  File,
  Tag,
  RefreshCw,
  X,
  List,
  ExternalLink,
  FolderOpen,
  Package,
  Loader,
  Beaker,
  ClipboardList,
  PlusCircle
} from 'lucide-vue-next';
import AppSidebar from './dashcomp/Sidebar.vue';
import AppHeader from './dashcomp/Header.vue';
import AppCard from './dashcomp/Card.vue';
import {
  taskService,
  issueService,
  documentService,
  fileService
} from '@/services/api';

const route = useRoute();
const router = useRouter();
const projectId = route.params.id;

const project = ref(null);
const error = ref(null);
const loading = ref(true);

// Stats
const taskStats = ref({ pending: 0, inprogress: 0, completed: 0 });
const issueStats = ref({ open: 0, resolved: 0 });
const documentStats = ref({ total: 0, recent: 0 });
const recentFiles = ref([]);


// Navigation functions
const navigateToTasks = () => router.push(`/projects/${projectId}/tasks`);
const navigateToIssues = () => router.push(`/projects/${projectId}/issues`);
const navigateToDocuments = () => router.push(`/projects/${projectId}/documents`);
const navigateToReleases = () => router.push(`/projects/${projectId}/releases`);
const navigateToTests = () => router.push(`/projects/${projectId}/tests`);
const fetchProjectData = async () => {
  try {
    loading.value = true;
    error.value = null;

    // Fetch tasks
    const [pendingTasks, inprogressTasks, completedTasks] = await Promise.all([
      taskService.getPendingTasks(projectId),
      taskService.getInProgressTasks(projectId),
      taskService.getCompletedTasks(projectId)
    ]);
    taskStats.value = {
      pending: pendingTasks.data.length,
      inprogress: inprogressTasks.data.length,
      completed: completedTasks.data.length
    };

    // Fetch issues
    const [openIssues, resolved] = await Promise.all([
      issueService.getIssuesByProject(projectId),
      issueService.getIssuesByProject(projectId)
    ]);
    issueStats.value = {
      open: openIssues.data.filter(issue => issue.status === 'OPEN').length,
      resolved: resolved.data.filter(issue => issue.status === 'RESOLVED').length
    };

    // Fetch documents
    const documents = await documentService.getDocumentsByProject(projectId);
    const oneWeekAgo = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000);
    documentStats.value = {
      total: documents.data.length,
      recent: documents.data.filter(doc => new Date(doc.createdAt) > oneWeekAgo).length
    };

 // Fetch files
 const files = await fileService.getFilesByType(projectId, 'ARCHIVE');
    recentFiles.value = files.data
      .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
      .slice(0, 3);

  } catch (err) {
    error.value = 'Error fetching project data. Please try again.';
    console.error('Dashboard data fetch error:', err);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchProjectData();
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

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2rem;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1rem;
  margin-bottom: 1rem;
}

.stat-item {
  text-align: center;
  padding: 1rem;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 0.5rem;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 600;
  margin-top: 0.5rem;
}

.recent-releases {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.release-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 0.25rem;
}

.version {
  font-family: monospace;
}

.status {
  padding: 0.25rem 0.5rem;
  border-radius: 0.25rem;
  font-size: 0.875rem;
}

.status-deployed { background-color: #059669; }
.status-pending { background-color: #d97706; }
.status-failed { background-color: #dc2626; }

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem;
  color: #9ca3af;
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
}

.header-buttons {
  display: flex;
  gap: 1rem;
}

.error-alert {
  background-color: rgba(220, 38, 38, 0.1);
  border: 1px solid #dc2626;
  color: #dc2626;
  padding: 1rem;
  border-radius: 0.5rem;
  margin-bottom: 2rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.button {
  display: inline-flex;
  align-items: center;
  padding: 0.5rem 1rem;
  background-color: #21b8ff;
  color: white;
  border-radius: 0.375rem;
  font-weight: 500;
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

.card-actions {
  display: flex;
  gap: 0.5rem;
  margin-top: 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.animate-spin {
  animation: spin 1s linear infinite;
}



.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  padding: 2rem;
}

.empty-icon {
  width: 3rem;
  height: 3rem;
  color: #4b5563;
  margin-bottom: 1rem;
}

.empty-text {
  font-size: 1.1rem;
  font-weight: 500;
  color: #e6e6e6;
  margin-bottom: 0.5rem;
}

.empty-subtext {
  font-size: 0.9rem;
  color: #9ca3af;
}

.button-icon {
  width: 1rem;
  height: 1rem;
  margin-right: 0.5rem;
}
</style>

