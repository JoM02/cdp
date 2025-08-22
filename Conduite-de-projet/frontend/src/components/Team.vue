<template>
    <div class="dashboard">
      <AppSidebar />
      <div class="main-content">
        <AppHeader />
        <main class="main">
          <h1 class="main-title">Team Members</h1>
          <div class="grid">
            <AppCard v-for="member in teamMembers" :key="member.id" :title="member.name" :icon="UserIcon">
              <div class="member-info">
                <p class="member-role">{{ member.role }}</p>
                <p class="member-email">
                  <Mail class="icon" />
                  {{ member.email }}
                </p>
              </div>
            </AppCard>
          </div>
        </main>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref } from 'vue';

  import AppSidebar from './dashcomp/Sidebar.vue';
  import AppHeader from './dashcomp/Header.vue';
  import AppCard from './dashcomp/Card.vue';
  
  const teamMembers = ref([
    { id: 1, name: "Alice Smith", role: "Project Manager", email: "alice@example.com" },
    { id: 2, name: "Bob Johnson", role: "Developer", email: "bob@example.com" },
    { id: 3, name: "Charlie Davis", role: "Designer", email: "charlie@example.com" }
  ]);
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
  
  .grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
    gap: 2rem;
  }
  
  .member-info {
    margin-top: 1rem;
  }
  
  .member-role {
    font-weight: 600;
    color: #21b8ff;
    margin-bottom: 0.5rem;
  }
  
  .member-email {
    display: flex;
    align-items: center;
    color: #d1d5db;
  }
  
  .icon {
    width: 1rem;
    height: 1rem;
    margin-right: 0.5rem;
  }
  </style>