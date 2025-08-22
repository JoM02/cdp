<template>
  <div>
    <!-- Toggle button -->
    <button @click="toggleSidebar" class="sidebar-toggle" :aria-label="isSidebarOpen ? 'Close sidebar' : 'Open sidebar'">
      <Menu v-if="!isSidebarOpen" />
      <X v-else />
    </button>

    <!-- Sidebar -->
    <aside :class="['sidebar', { 'sidebar-open': isSidebarOpen }]">
      <router-link to="/" class="sidebar-title">{{ title }}</router-link>
      <nav>
        <router-link 
          v-for="item in navItems" 
          :key="item.name" 
          :to="item.href" 
          class="nav-item"
          @click="closeSidebar"
        >
          <component :is="item.icon" class="nav-icon" />
          {{ item.name }}
        </router-link>
      </nav>
    </aside>

    <!-- Overlay -->
    <div 
      v-if="isSidebarOpen" 
      class="sidebar-overlay"
      @click="closeSidebar"
    ></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { Menu, X, CheckSquare, Users, Settings } from 'lucide-vue-next';

const props = defineProps({
  title: {
    type: String,
    default: 'DevManager'
  }
});

const isSidebarOpen = ref(false);

const navItems = [
  { name: 'Projets', href: '/projects', icon: CheckSquare },
  { name: 'Équipe', href: '/team', icon: Users },
  { name: 'Paramètres', href: '/settings', icon: Settings },
];

const toggleSidebar = () => {
  isSidebarOpen.value = !isSidebarOpen.value;
};

const closeSidebar = () => {
  isSidebarOpen.value = false;
};

// Close sidebar on escape key press
const handleEscKey = (event) => {
  if (event.key === 'Escape' && isSidebarOpen.value) {
    closeSidebar();
  }
};

// Close sidebar when window is resized to larger than mobile breakpoint
const handleResize = () => {
  if (window.innerWidth > 768 && isSidebarOpen.value) {
    closeSidebar();
  }
};

onMounted(() => {
  window.addEventListener('keydown', handleEscKey);
  window.addEventListener('resize', handleResize);
});

onUnmounted(() => {
  window.removeEventListener('keydown', handleEscKey);
  window.removeEventListener('resize', handleResize);
});
</script>

<style scoped>
.sidebar-toggle {
  position: fixed;
  top: 1rem;
  left: 1rem;
  z-index: 1002;
  background-color: #2a2a2a;
  color: #21b8ff;
  border: none;
  border-radius: 50%;
  width: 2.5rem;
  height: 2.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s;
}

.sidebar-toggle:hover {
  background-color: #404040;
}

.sidebar {
  width: 240px;
  background-color: #2a2a2a;
  padding: 1.5rem;
  border-right: 1px solid #404040;
  height: 100vh;
  position: fixed;
  top: 0;
  left: 0;
  transform: translateX(-100%);
  transition: transform 0.3s ease;
  z-index: 1000;
}

.sidebar-open {
  transform: translateX(0);
}

.sidebar-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin-bottom: 2rem;
  color: #21b8ff;
  text-decoration: none;
  display: block;
}

.nav-item {
  display: flex;
  align-items: center;
  color: #d1d5db;
  padding: 0.75rem 1rem;
  margin-bottom: 0.5rem;
  border-radius: 0.375rem;
  transition: background-color 0.2s;
  text-decoration: none;
}

.nav-item:hover {
  background-color: #404040;
  color: #21b8ff;
}

.nav-icon {
  width: 1.25rem;
  height: 1.25rem;
  margin-right: 0.75rem;
}

.sidebar-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 999;
}

@media (min-width: 769px) {
  .sidebar {
    padding-top: 5rem; /* Adjust based on your header height */
  }
}
</style>