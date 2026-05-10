import { ref } from 'vue'

const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

export const useUser = () => {
  const setUser = (userData: any) => {
    user.value = userData
    if (userData) {
      localStorage.setItem('user', JSON.stringify(userData))
    } else {
      localStorage.removeItem('user')
    }
  }

  return {
    user,
    setUser
  }
}
