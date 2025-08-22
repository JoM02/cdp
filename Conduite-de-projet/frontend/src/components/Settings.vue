<template>
    <div class="dashboard">
      <AppSidebar />
      <div class="main-content">
        <AppHeader />
        <main class="main">
          <h1 class="main-title">Account Settings</h1>
          <AppCard title="User Information" :icon="UserIcon">
            <form @submit.prevent="saveSettings" class="settings-form">
              <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" v-model="username" class="input">
              </div>
              <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" v-model="email" class="input">
              </div>
              <button type="submit" class="button">Save Changes</button>
            </form>
          </AppCard>
        </main>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref } from 'vue';
  import { UserIcon } from 'lucide-vue-next';
  import AppSidebar from './dashcomp/Sidebar.vue';
  import AppHeader from './dashcomp/Header.vue';
  import AppCard from './dashcomp/Card.vue';
  
  
  const username = ref("user123");
  const email = ref("user@example.com");
  
  const saveSettings = () => {
    alert("Settings saved!");
  };
  </script>
  
  <style scoped>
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
  
  .settings-form {
    display: flex;
    flex-direction: column;
    gap: 1.5rem;
  }
  
  .form-group {
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .form-group label {
    font-size: 0.875rem;
    color: #d1d5db;
  }
  
  .input {
    width: 100%;
    padding: 0.75rem 1rem;
    background-color: #404040;
    border: 1px solid #606060;
    border-radius: 0.375rem;
    color: #e6e6e6;
  }
  
  .input:focus {
    outline: none;
    border-color: #21b8ff;
  }
  
  .button {
    display: inline-block;
    background-color: #21b8ff;
    color: #fff;
    border: none;
    padding: 0.75rem 1.25rem;
    border-radius: 0.375rem;
    cursor: pointer;
    transition: background-color 0.2s;
    text-decoration: none;
    font-size: 0.875rem;
  }
  
  .button:hover {
    background-color: #1a9ed8;
  }
  </style>