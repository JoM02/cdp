<template>
  <div class="auth-container">
    <div class="auth-form-container">
      <h2>{{ isLogin ? 'Login' : 'Register' }}</h2>
      <form @submit.prevent="handleSubmit" class="auth-form">
        <div class="input-container">
          <label :for="isLogin ? 'login-username' : 'register-username'">Username</label>
          <input
            :id="isLogin ? 'login-username' : 'register-username'"
            v-model="username"
            type="text"
            :placeholder="isLogin ? 'Enter your username' : 'Choose a username'"
            required
          />
        </div>
        <div v-if="!isLogin" class="input-container">
          <label for="register-email">Email</label>
          <input
            id="register-email"
            v-model="email"
            type="email"
            placeholder="Enter your email"
            required
          />
        </div>
        <div class="input-container">
          <label :for="isLogin ? 'login-password' : 'register-password'">Password</label>
          <input
            :id="isLogin ? 'login-password' : 'register-password'"
            v-model="password"
            type="password"
            :placeholder="isLogin ? 'Enter your password' : 'Choose a password'"
            required
          />
        </div>
        <button type="submit" :disabled="loading">
          <span v-if="!loading">{{ isLogin ? 'Login' : 'Register' }}</span>
          <span v-else class="loading-spinner"></span>
        </button>
      </form>
      <p>
        {{ isLogin ? "Don't have an account? " : "Already have an account? " }}
        <span @click="toggleLogin" class="toggle-link">
          {{ isLogin ? 'Register here' : 'Login here' }}
        </span>
      </p>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { authentificationService } from '@/services/api.js';

export default {
  setup() {
    const router = useRouter();
    const isLogin = ref(true);
    const username = ref('');
    const password = ref('');
    const email = ref('');
    const loading = ref(false);
    const error = ref(null);

    onMounted(() => {
      const token = localStorage.getItem('authToken');
      if (token) {
        console.log('User is already logged in');
        router.push('/projects');
      }
    });

    const toggleLogin = () => {
      isLogin.value = !isLogin.value;
      error.value = null;
    };

    const handleSubmit = async () => {
      try {
        loading.value = true;
        error.value = null;

        if (isLogin.value) {
          const data = await authentificationService.login(username.value, password.value);
          if (data.token) {
            router.push('/projects');
          }
        } else {
          const user = { username: username.value, email: email.value, password: password.value };
          const data = await authentificationService.register(user);
          console.log('Registration successful:', data);
          isLogin.value = true;
        }
      } catch (err) {
      alert("Login failed. Please check your username and password.");
        console.error(isLogin.value ? 'Login error:' : 'Registration error:', err);
        error.value = isLogin.value
          ? "Login failed. Please check your username and password."
          : "Registration failed. Please check the details and try again.";
      } finally {
        loading.value = false;
      }
    };

    return {
      isLogin,
      username,
      password,
      email,
      loading,
      error,
      toggleLogin,
      handleSubmit
    };
  }
};
</script>

<style scoped>
.auth-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background-color: #1b1b1b;
  color: #e6e6e6;
}

.auth-form-container {
  background: #2b2b2b;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  width: 100%;
  max-width: 400px;
}

h2 {
  color: #e6e6e6;
  text-align: center;
  margin-bottom: 20px;
  font-size: 1.5rem;
  font-weight: bold;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.input-container {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.input-container label {
  font-size: 0.875rem;
  color: #a0a0a0;
}

input {
  width: 100%;
  padding: 0.75rem;
  background-color: #3b3b3b;
  border: 1px solid #4b4b4b;
  border-radius: 4px;
  font-size: 1rem;
  color: #e6e6e6;
  outline: none;
  transition: border-color 0.3s;
}

input:focus {
  border-color: #21b8ff;
}

button {
  width: 100%;
  padding: 0.75rem;
  background-color: #21b8ff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.3s;
}

button:hover {
  background-color: #1a9cdc;
}

button:disabled {
  background-color: #4b5563;
  cursor: not-allowed;
}

.toggle-link {
  color: #21b8ff;
  cursor: pointer;
}

.toggle-link:hover {
  text-decoration: underline;
}

.loading-spinner {
  display: inline-block;
  width: 1rem;
  height: 1rem;
  border: 2px solid #ffffff;
  border-top: 2px solid #21b8ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>