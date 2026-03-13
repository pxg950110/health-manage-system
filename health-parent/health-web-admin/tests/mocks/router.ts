import { vi } from 'vitest'
import { ref } from 'vue'

// Mock vue-router
const mockRouter = {
  push: vi.fn(),
  replace: vi.fn(),
  go: vi.fn(),
  back: vi.fn(),
  forward: vi.fn(),
  beforeEach: vi.fn(),
  afterEach: vi.fn(),
  beforeResolve: vi.fn(),
  currentRoute: ref({
    path: '/',
    params: {},
    query: {},
    meta: {},
    name: 'home'
  }),
  addRoute: vi.fn(),
  removeRoute: vi.fn(),
  hasRoute: vi.fn(() => true),
  getRoutes: vi.fn(() => []),
  resolve: vi.fn()
}

vi.mock('vue-router', () => ({
  createRouter: vi.fn(() => mockRouter),
  createWebHistory: vi.fn(),
  createWebHashHistory: vi.fn(),
  useRouter: vi.fn(() => mockRouter),
  useRoute: vi.fn(() => mockRouter.currentRoute.value),
  onBeforeRouteLeave: vi.fn(),
  onBeforeRouteUpdate: vi.fn(),
  RouterLink: {
    name: 'RouterLink',
    props: ['to'],
    template: '<a><slot /></a>'
  },
  RouterView: {
    name: 'RouterView',
    template: '<router-view><slot /></router-view>'
  }
}))

export default mockRouter
