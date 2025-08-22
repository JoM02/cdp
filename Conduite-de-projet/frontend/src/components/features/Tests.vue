<template>
  <div class="test-layout">
    <AppSidebar />
    <div class="main-content">
      <AppHeader />
      <div class="github-test-runner">
        <div class="title"> 
          <h1>GitHub Test Runner</h1>
        </div>
        <div class="add-test-form">
          <h2>Add Test Results URL</h2>
          <form @submit.prevent="addTestResultUrl">
            <input
              v-model="newTestTitle"
              type="text"
              placeholder="Enter a test title"
            />
            <input
              v-model="newTestResultUrl"
              type="text"
              placeholder="Enter GitHub file URL (e.g., https://github.com/user/repo/blob/main/test-results.json)"
            />
            <button type="submit">Add URL</button>
          </form>
        </div>

        <div v-if="tests.length > 0" class="test-list">
          <div v-for="(test, index) in tests" :key="test.id" class="test-item">
            <div class="test-header">
              <div class="test-title-section">
                <h2 class="test-title">{{ test.title }}</h2>
                <a 
                  :href="test.repoUrl" 
                  target="_blank" 
                  rel="noopener noreferrer" 
                  class="test-repo-link"
                >
                  {{ test.repoUrl }}
                </a>
              </div>
              <div class="test-actions">
                <button @click="test.summary ? closeTestSummary(index) : fetchTestSummary(index)" :disabled="test.loading">
                  {{ test.loading ? 'Fetching...' : (test.summary ? 'Close Summary' : 'Fetch Summary') }}
                </button> <button @click="deleteTest(index)">Delete</button>
              </div>
            </div>
            <div v-if="test.error" class="test-error">{{ test.error }}</div>

            <div v-if="test.summary" class="test-summary">
              <h3>Test Summary</h3>
              <table class="summary-table">
                <thead>
                  <tr>
                    <th>Field</th>
                    <th>Value</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(value, key) in test.summary" :key="key">
                    <td>{{ key }}</td>
                    <td :class="getClassForValue(key, value)">{{ value }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <div v-else class="no-tests">
          No test results added yet. Add a URL to get started.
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
import { testService } from '@/services/api';
//test url : https://github.com/numirias/pytest-json-report/blob/master/sample_report.json
//https://github.com/ctrf-io/github-test-reporter/blob/main/ctrf-reports/ctrf-report.json
const route = useRoute();
const projectId = route.params.id;
const newTestTitle = ref('');  
const newTestResultUrl = ref('');
const tests = ref([]);

onMounted(async () => {
  await fetchTests();
});

const fetchTests = async () => {
  try {
    const response = await testService.getAllTests(projectId);
    tests.value = response.data.map(test => {
      return {
        id: test.id,
        url: test.repoUrl || test.url, // Use repoUrl if available
        title: test.title || 'Unnamed Test',
        description: test.description || 'No description',
        summary: null,
        loading: false,
        error: null,
      };
    });
  } catch (err) {
    console.error('Error fetching tests:', err);
    tests.value = []; // Ensure tests is always an array
  }
};
const addTestResultUrl = async () => {
  const trimmedUrl = newTestResultUrl.value.trim();
  const testTitle = newTestTitle.value.trim() || 'Unnamed Test'; // Ensure a default title

  if (trimmedUrl && isValidGitHubUrl(trimmedUrl)) {
    try {
      const rawUrl = trimmedUrl
        .replace('github.com', 'raw.githubusercontent.com')
        .replace('/blob/', '/');

      const response = await fetch(rawUrl);
      if (!response.ok) {
        throw new Error(`Failed to fetch test results: ${response.statusText}`);
      }
      const resultData = await response.json();

      const testDescription = extractTestDescription(resultData);
      const testStatus = determineTestStatus(resultData);

      const createResponse = await testService.createTest(projectId, { 
        url: rawUrl, 
        repoUrl: trimmedUrl,
        title: testTitle, // Use the user-provided title
        description: testDescription,
        status: testStatus,
        result: JSON.stringify(resultData)
      });

      tests.value.push({
        id: createResponse.data.id,
        url: rawUrl,
        repoUrl: trimmedUrl,
        title: testTitle, // Consistently use the user-provided title
        description: testDescription,
        summary: null,
        loading: false,
        error: null,
      });

      // Reset form fields
      newTestTitle.value = '';
      newTestResultUrl.value = '';
    } catch (err) {
      console.error('Error creating test:', err);
      alert(`Failed to add test: ${err.message}`);
    }
  } else {
    alert('Please enter a valid GitHub URL.');
  }
};


const extractTestDescription = (data) => {
  return data.description || 
         data.summary?.description || 
         'No description provided';
};

const determineTestStatus = (data) => {
  const summary = data.summary || data.testSummary || {};
  
  if (summary.passed === summary.total) return 'PASSED';
  if (summary.failed > 0) return 'FAILED';
  if (summary.skipped > 0) return 'SKIPPED';
  
  return 'UNKNOWN';
};
const isValidGitHubUrl = (url) => {
  const githubUrlPattern = /^(https:\/\/github\.com\/.+\/.+\/blob\/.+\.json)$/;
  return githubUrlPattern.test(url);
};

const deleteTest = async (index) => {
  const testToDelete = tests.value[index];
  if (testToDelete && testToDelete.id) {
    try {
      await testService.deleteTest(projectId, testToDelete.id);
      tests.value.splice(index, 1);
    } catch (err) {
      console.error('Error deleting test:', err);
      alert('Failed to delete test. Please try again.');
    }
  }
};

const fetchTestSummary = async (index) => {
  const test = tests.value[index];
  if (!test) return;

  test.loading = true;
  test.error = null;
  test.summary = null;

  try {
    if (!test.url) {
      throw new Error('No URL provided for the test');
    }

    let rawUrl;
    if (test.url.includes('github.com')) {
      rawUrl = test.url
        .replace('github.com', 'raw.githubusercontent.com')
        .replace('/blob/', '/');
    } else if (test.url.includes('raw.githubusercontent.com')) {
      rawUrl = test.url;
    } else {
      throw new Error('Invalid GitHub URL');
    }

    const response = await fetch(rawUrl);
    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`);
    }
    const resultData = await response.json();

    test.summary = extractTestSummary(resultData);
  } catch (err) {
    console.error('Fetch test summary error:', err);
    test.error = `Failed to fetch results: ${err.message}`;
    
    test.summary = {
      url: test.url,
      error: err.message
    };
  } finally {
    test.loading = false;
  }
};
const closeTestSummary = (index) => {
  const test = tests.value[index];
  if (test) {
    test.summary = null; // Reset the summary
  }
};

const extractTestSummary = (data) => {
  return data.summary || 
         data.results?.summary || 
         data.tests?.summary || 
         data.test_results?.summary || 
         data.testSummary || 
         data.testResults?.summary || 
         {};
};

const getClassForValue = (key, value) => {
  const classMap = {
    'passed': 'pass',
    'failed': 'fail',
    'xfailed': 'xfailed',
    'xpassed': 'xpassed',
    'error': 'error',
    'skipped': 'skipped'
  };
  return classMap[key] || '';
};
</script>



<style scoped>
.test-layout {
  display: flex;
  min-height: 100vh;
  background-color: #1b1b1b;
  color: #e6e6e6;
}
.main-content {
  flex: 1;
  background-color: #1b1b1b;
}
.github-test-runner {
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
.add-test-form {
  background-color: #2b2b2b;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.add-test-form h2 {
  font-size: 18px;
  margin-bottom: 10px;
}

.add-test-form form {
  display: flex;
  gap: 10px;
}

.add-test-form input {
  flex-grow: 1;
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

.test-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.test-item {
  background-color: #2b2b2b;
  border-radius: 8px;
  padding: 20px;
}

.test-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.test-title-section {
  display: flex;
  flex-direction: column;
}

.test-title {
  font-size: 20px;
  margin-bottom: 5px;
  color: #21b8ff;
}

.test-repo-link {
  color: #888;
  font-size: 12px;
  text-decoration: none;
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.test-repo-link:hover {
  text-decoration: underline;
}

.test-error {
  color: #ff6b6b;
  margin-bottom: 10px;
}

.test-summary {
  margin-top: 10px;
}

.summary-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 10px;
}

.summary-table th,
.summary-table td {
  padding: 10px;
  text-align: center;
  border: 1px solid #444;
}

.summary-table th {
  background-color: #3b3b3b;
}

.pass {
  color: #4caf50;
}

.fail {
  color: #f44336; 
}

.xfailed {
  color: #ff9800; 
}

.xpassed {
  color: #2196f3; 
}

.error {
  color: #ff5722;
}

.skipped {
  color: #9e9e9e; 
}

.no-tests {
  text-align: center;
  color: #888;
  margin-top: 40px;
}
</style>