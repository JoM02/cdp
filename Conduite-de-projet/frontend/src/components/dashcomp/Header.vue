<template>
  <header class="header">
    <div class="main-content">
      <div class="header-left">
      </div>
      <div class="user-menu">
        <span class="username" v-if="userName">{{ userName }}</span>
        <button @click="logout" class="logout-button">
          <span>Logout</span>
          <LogOut class="logout-icon" />
        </button>
      </div>
    </div>
  </header>
</template>

<script setup>
import { Search, LogOut } from 'lucide-vue-next';
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { authentificationService } from '@/services/api.js';

const userName = ref('Guest');
const router = useRouter();

const getUserInfo = async () => {
  const user = JSON.parse(localStorage.getItem('user'));
  if (user && user.username) {
    try {
      const response = await authentificationService.getUserByUsername(user.username); 
      userName.value = response.name || user.username;
    } catch (error) {
      console.error('Failed to fetch user info:', error);
    }
  }
};

const logout = () => {
  localStorage.removeItem('user');
  localStorage.removeItem('authToken');
  router.push('/');
};

onMounted(() => {
  getUserInfo();
});
</script>

<style scoped>
.header {
  background-color: #2a2a2a;
  border-bottom: 1px solid #404040;
}

.main-content {
  padding: 1rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding-left: 3.5rem; /* space for the sidebar toggle button */
}

.search-wrapper {
  position: relative;
  width: 100%;
  max-width: 300px;
}

.search-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  color: #808080;
}

.search-input {
  width: 100%;
  padding: 0.75rem 1rem 0.75rem 2.75rem;
  background-color: #404040;
  border: 1px solid #606060;
  border-radius: 0.375rem;
  color: #e6e6e6;
}

.search-input:focus {
  outline: none;
  border-color: #21b8ff;
}

.user-menu {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.username {
  color: #e6e6e6;
  margin-right: 1rem;
}

.logout-button {
  background: linear-gradient(45deg, #ff5e62, #ff9966);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 0.5rem;
  font-size: 1rem;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.logout-button:hover {
  background: linear-gradient(45deg, #ff9966, #ff5e62);
  transform: scale(1.05);
}

.logout-button span {
  margin-right: 8px;
}

.logout-icon {
  width: 18px;
  height: 18px;
  color: white;
  transition: transform 0.3s ease;
}

.logout-button:hover .logout-icon {
  transform: rotate(90deg);
}

@media (max-width: 768px) {
  .main-content {
    flex-direction: column;
    align-items: center;
  }

  .header-left {
    width: 100%;
    justify-content: center;
    padding-left: 0;
    margin-bottom: 1rem;
  }

  .search-wrapper {
    display: none; /* for mobile */
  }

  .user-menu {
    width: 100%;
    justify-content: center;
    flex-direction: column;
    align-items: center;
  }

  .username {
    width: 100%;
    text-align: center;
    margin-right: 0;
    margin-bottom: 0.5rem;
  }
}
</style>

