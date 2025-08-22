<template>
  <div class="release-layout">
    <AppSidebar />
    <div class="main-content">
      <AppHeader />
      <div class="release-page">
        <div class="title">
          <h1>Project Releases</h1>
        </div>
        

        <!-- Upload Release Section -->
        <section class="add-release-form upload-release">
          <h2>Upload Release Archive</h2>
          <form @submit.prevent="uploadRelease">
            <input
              v-model="releaseName"
              type="text"
              placeholder="Enter a release name"
              required
            />
            <input
              type="file"
              @change="handleFileChange"
              accept=".zip,.tar.gz,.tar,.rar"
              required
            />
            <button type="submit" :disabled="isUploading || !file">
              {{ isUploading ? 'Uploading...' : 'Upload Release' }}
            </button>
          </form>

          <p v-if="uploadMessage" :class="['message', uploadStatus]">
            {{ uploadMessage }}
          </p>
        </section>

        <!-- Releases List Section -->
        <div v-if="isFetching" class="no-releases">Loading releases...</div>

        <div v-else-if="files.length === 0" class="no-releases">
          No releases have been uploaded yet.
        </div>

        <div v-else class="release-list">
          <div
            v-for="file in sortedFiles"
            :key="file.id"
            class="release-item release-item"
          >
            <div class="release-header">
              <div class="release-title-section">
                <h2 class="release-title">
                  {{ file.name || `Release ${file.id}` }}
                </h2>
                <span class="release-date">{{ formatReleaseDate(file.createdAt) }}</span>
              </div>
              <div class="release-actions">
                <button
                  @click="downloadFile(file.id)"
                  :disabled="isDownloading[file.id]"
                >
                  {{ isDownloading[file.id] ? 'Downloading...' : 'Download' }}
                </button>
                <button @click="openIssueAssociationModal(file.id)">
                  Link to Issue
                </button>
                <button
                  @click="viewAssociatedIssues(file.id)"
                >
                  View Associated Issues
                </button>
                <button
                  @click="deleteFile(file.id)"
                  :disabled="isDeleting[file.id]"
                >
                  {{ isDeleting[file.id] ? 'Deleting...' : 'Delete' }}
                </button>
              </div>
            </div>
          </div>
        </div>

        <p v-if="fetchError" class="release-error">
          {{ fetchError }}
        </p>

        <!-- Issue Association Modal -->
        <div v-if="showIssueModal" class="modal">
          <div class="modal-content">
            <h2>Link Release to Issue</h2>
            <select v-model="selectedIssue">
              <option 
                v-for="issue in projectIssues" 
                :key="issue.id" 
                :value="issue.id"
              >
                {{ issue.title }}
              </option>
            </select>
            <div class="modal-actions">
              <button @click="associateFileWithIssue">Link</button>
              <button @click="closeIssueModal">Cancel</button>
            </div>
          </div>
        </div>

        <!-- Associated Issues Modal -->
        <div v-if="showAssociatedIssuesModal" class="modal">
          <div class="modal-content">
            <h2>Associated Issues</h2>
            <div v-if="associatedIssues.length === 0">
              No issues associated with this release.
            </div>
            <ul v-else>
              <li 
                v-for="issue in associatedIssues" 
                :key="issue.id"
                class="associated-issue"
              >
                {{ issue.title }}
                <button 
                  @click="removeFileFromIssue(issue.id)"
                  class="remove-btn"
                >
                  Remove
                </button>
              </li>
            </ul>
            <button @click="closeAssociatedIssuesModal">Close</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { fileService } from '@/services/api'
import { issueService } from '@/services/api'
import AppSidebar from '../dashcomp/Sidebar.vue'
import AppHeader from '../dashcomp/Header.vue'

export default {
  components: {
    AppSidebar,
    AppHeader,
  },
  setup() {
    const route = useRoute()
    const projectId = ref(route.params.id)

    const releaseName = ref('')
    const file = ref(null)
    const files = ref([])

    const isUploading = ref(false)
    const uploadMessage = ref('')
    const uploadStatus = ref('')

    const isFetching = ref(false)
    const fetchError = ref('')

    const isDeleting = ref({})
    const isDownloading = ref({})

    const showIssueModal = ref(false)
    const showAssociatedIssuesModal = ref(false)
    const projectIssues = ref([])
    const selectedIssue = ref(null)
    const selectedFileForAssociation = ref(null)
    const associatedIssues = ref([])

       const handleFileChange = event => {
      const selectedFile = event.target.files[0]


      const maxSize = 900 * 1024 * 1024 // 900 MB valeur max back = 1GB

      if (selectedFile) {
        if (selectedFile.size > maxSize) {
          uploadMessage.value = 'File is too large. Maximum file size is 900 MB.'
          uploadStatus.value = 'error'
          event.target.value = null
          return
        }

        file.value = selectedFile
      }
    }


    // Fetch project issues
    const fetchProjectIssues = async () => {
      try {
        const response = await issueService.getAllIssues(projectId.value)
        projectIssues.value = response.data
      } catch (error) {
        console.error('Error fetching issues:', error)
        uploadMessage.value = 'Failed to fetch project issues.'
        uploadStatus.value = 'error'
      }
    }

    // Open issue association modal
    const openIssueAssociationModal = (fileId) => {
      selectedFileForAssociation.value = fileId
      showIssueModal.value = true
      fetchProjectIssues()
    }

    const closeIssueModal = () => {
      showIssueModal.value = false
      selectedIssue.value = null
      selectedFileForAssociation.value = null
    }

  // Associate file with issue
const associateFileWithIssue = async () => {
  if (!selectedFileForAssociation.value || !selectedIssue.value) {
    uploadMessage.value = 'Please select an issue.'
    uploadStatus.value = 'error'
    return
  }

  try {
     await fileService.associateFileWithIssue(
      selectedIssue.value,  
      selectedFileForAssociation.value  
    )

    uploadMessage.value = 'Release associated with issue successfully.'
    uploadStatus.value = 'success'
    
  
    
    closeIssueModal()
  } catch (error) {
    console.error('Error associating file with issue:', error)
    uploadMessage.value = error.response?.data?.message || 'Failed to associate release with issue.'
    uploadStatus.value = 'error'
  }
}

const removeFileFromIssue = async (issueId) => {
  if (!selectedFileForAssociation.value) return

  try {
    await fileService.removeFileFromIssue(
      issueId,  
      selectedFileForAssociation.value  
    )

    uploadMessage.value = 'Release removed from issue successfully.'
    uploadStatus.value = 'success'
    
    await viewAssociatedIssues(selectedFileForAssociation.value)
  } catch (error) {
    console.error('Error removing file from issue:', error)
    uploadMessage.value = error.response?.data?.message || 'Failed to remove release from issue.'
    uploadStatus.value = 'error'
  }
}

const viewAssociatedIssues = async (fileId) => {
  try {
    selectedFileForAssociation.value = fileId

    const response = await fileService.getIssuesByFile(fileId)
    
    associatedIssues.value = response.data || []
    
    showAssociatedIssuesModal.value = true

    // release
    console.log('Associated Issues:', associatedIssues.value)

    if (associatedIssues.value.length === 0) {
      uploadMessage.value = 'No issues are currently associated with this release.'
      uploadStatus.value = 'info'
    }
  } catch (error) {
    console.error('Detailed error in viewAssociatedIssues:', error)
    
    if (error.response) {
      switch (error.response.status) {
        case 404:
          uploadMessage.value = 'Release or issues not found.'
          break
        case 500:
          uploadMessage.value = 'Server error occurred while fetching issues.'
          break
        default:
          uploadMessage.value = 'Failed to fetch associated issues.'
      }
    } else {
      uploadMessage.value = 'Network error. Please check your connection.'
    }
    
    associatedIssues.value = []
    showAssociatedIssuesModal.value = false
    uploadStatus.value = 'error'
  }
}
    const closeAssociatedIssuesModal = () => {
      showAssociatedIssuesModal.value = false
      associatedIssues.value = []
    }

    const uploadRelease = async () => {
  if (!file.value || !releaseName.value) return;

  // Ensure releaseName is a string
  const releaseNameStr = String(releaseName.value).trim();
  if (!releaseNameStr) {
    uploadMessage.value = 'Release name cannot be empty.';
    uploadStatus.value = 'error';
    return;
  }

  // Validate release name format
  if (!validateReleaseName(releaseNameStr)) {
    uploadMessage.value = 'Release name must follow the format XXXX_1.x.x';
    uploadStatus.value = 'error';
    return;
  }

  isUploading.value = true;
  uploadMessage.value = '';

  try {
    // Get date
    const createdAt = new Date().toISOString();
    const result = await fileService.uploadFile(
      projectId.value,
      'ARCHIVE',
      file.value,
      createdAt,
      releaseNameStr 
    );

    console.log('Upload result:', result); // release

    uploadMessage.value = 'Release uploaded successfully.';
    uploadStatus.value = 'success';
    file.value = null;
    releaseName.value = '';
    await fetchFiles();
  } catch (error) {
    console.error('Upload error:', error);
    uploadMessage.value = 'Failed to upload release.';
    uploadStatus.value = 'error';
  } finally {
    isUploading.value = false;
  }
};

    const fetchFiles = async () => {
      isFetching.value = true
      fetchError.value = ''

      try {
        const response = await fileService.getFilesByType(
          projectId.value,
          'ARCHIVE'
        )
        files.value = response.data
      } catch (error) {
        console.error('Fetch error:', error)
        fetchError.value = 'Failed to fetch releases.'
        files.value = []
      } finally {
        isFetching.value = false
      }
    }

    const downloadFile = async fileId => {
      isDownloading.value[fileId] = true

      try {
        const response = await fileService.getFile(
          projectId.value,
          'ARCHIVE',
          fileId
        )

        const blob = new Blob([response.data], {
          type: response.headers['content-type'],
        })
        const link = document.createElement('a')
        link.href = window.URL.createObjectURL(blob)
        link.download = `release_${fileId}`
        link.click()
      } catch (error) {
        console.error('Download error:', error)
        alert('Failed to download release.')
      } finally {
        isDownloading.value[fileId] = false
      }
    }

    const deleteFile = async fileId => {
      if (!confirm('Are you sure you want to delete this release?')) return

      isDeleting.value[fileId] = true

      try {
        await fileService.deleteFile(projectId.value, 'ARCHIVE', fileId);
        await fetchFiles();
      } catch (error) {
        console.error('Delete error:', error ,alert('Failed to delete release.'))
      } finally {
        isDeleting.value[fileId] = false
      }
    }

    const sortedFiles = computed(() => {
      return [...files.value].sort(
        (a, b) => new Date(b.createdAt) - new Date(a.createdAt)
      )
    })

    const formatReleaseDate = (dateString) => {
  const options = { year: 'numeric', month: '2-digit', day: '2-digit' };
  return new Date(dateString).toLocaleDateString('en-US', options);
};
const validateReleaseName = (releaseName) => {
  const regex = /^[a-zA-Z]+_\d+\.\d+\.\d+$/; 
  return regex.test(releaseName);
};
    // Fetch files on mount
    onMounted(fetchFiles)

    return {
      projectId,
      releaseName,
      file,
      files,
      sortedFiles,
      isUploading,
      isFetching,
      isDeleting,
      formatReleaseDate,
      isDownloading,
      uploadMessage,
      uploadStatus,
      fetchError,
      handleFileChange,
      uploadRelease,
      fetchFiles,
      downloadFile,
      deleteFile,
      showIssueModal,
      showAssociatedIssuesModal,
      projectIssues,
      selectedIssue,
      associatedIssues,
      openIssueAssociationModal,
      closeIssueModal,
      associateFileWithIssue,
      viewAssociatedIssues,
      removeFileFromIssue,
      closeAssociatedIssuesModal,
    }
  },
}
</script>

<style scoped>
.release-layout {
  display: flex;
  min-height: 100vh;
  background-color: #1b1b1b;
  color: #e6e6e6;
}

.main-content {
  flex: 1;
  background-color: #1b1b1b;
}

.release-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
  background-color: #1a1a1a;
  color: #e6e6e6;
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

.add-release-form {
  background-color: #2b2b2b;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.add-release-form h2 {
  font-size: 18px;
  margin-bottom: 10px;
}

.add-release-form form {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.add-release-form input {
  padding: 8px;
  border: 1px solid #444;
  border-radius: 4px;
  background-color: #333;
  color: #e6e6e6;
}

button {
  padding: 8px 16px;
  margin: 5px;
  background-color: #21b8ff;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

button:hover {
  background-color: #1a94d6;
}

button:disabled {
  background-color: #555;
  cursor: not-allowed;
}

.message {
  margin-top: 10px;
  text-align: center;
}

.message.success {
  color: #4caf50;
}

.message.error {
  color: #f44336;
}

.release-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.release-item {
  background-color: #2b2b2b;
  border-radius: 8px;
  padding: 20px;
}

.release-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.release-title-section {
  display: flex;
  flex-direction: column;
}

.release-title {
  font-size: 20px;
  color: #21b8ff;
  margin-bottom: 5px;
}

.release-date {
  font-size: 14px;
  color: #888;
}

.release-actions {
  display: flex;
  gap: 10px;
}

.release-error {
  color: #ff6b6b;
  text-align: center;
  margin-top: 20px;
}

.no-releases {
  text-align: center;
  color: #888;
  margin-top: 40px;
}

.modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: #2b2b2b;
  padding: 20px;
  border-radius: 8px;
  width: 400px;
  color: #e6e6e6;
}

.modal-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
}


.remove-btn {
  background-color: #ff4c4c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.remove-btn:hover {
  background-color: #e63939;
}

.no-issues-message {
  text-align: center;
  color: #888;
  padding: 20px;
}

.issues-list {
  list-style-type: none;
  padding: 0;
  max-height: 300px;
  overflow-y: auto;
}

.associated-issue {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  border-bottom: 1px solid #444;
}

.issue-title {
  flex-grow: 1;
  margin-right: 10px;
}


</style>